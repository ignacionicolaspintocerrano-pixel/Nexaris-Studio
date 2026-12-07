package com.nexaries.nexaris.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.text.Element;
import java.util.Set;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** Editor liviano Swing con resaltado léxico básico para los lenguajes de Nexaris. */
final class CodeEditorPane extends JTextPane {
    private static final Color TEXT = new Color(220, 223, 230);
    private static final Color KEYWORD = new Color(198, 120, 221);
    private static final Color STRING = new Color(152, 195, 121);
    private static final Color COMMENT = new Color(125, 135, 145);
    private static final Color NUMBER = new Color(209, 154, 102);
    private static final Color TYPE = new Color(86, 182, 194);

    private static final Set<String> KEYWORDS = Set.copyOf(Arrays.asList((
            "abstract assert async await break case catch class const continue def default " +
            "do else enum extends final finally for foreach from fun func function if " +
            "implements import in instanceof interface let native new package pass private " +
            "protected public raise return static super switch synchronized this throw throws " +
            "try var void while with yield lambda self True False None null true false " +
            "echo print include require namespace using public private protected static " +
            "int long short byte char float double boolean string auto constexpr struct " +
            "typedef typename template virtual override operator sizeof extern volatile " +
            "def elif global nonlocal and or not is as del "
    ).trim().split("\\s+")));

    private static final Pattern TOKEN = Pattern.compile(
            "//[^\\n]*|/\\*[\\s\\S]*?\\*/|#[^\\n]*|" +
            "'(?:\\\\.|[^'\\\\])*'|\"(?:\\\\.|[^\"\\\\])*\"|" +
            "\\b[A-Za-z_$][A-Za-z0-9_$]*\\b|\\b\\d+(?:\\.\\d+)?\\b");

    private final SimpleAttributeSet normal = style(TEXT, false);
    private final SimpleAttributeSet keyword = style(KEYWORD, true);
    private final SimpleAttributeSet string = style(STRING, false);
    private final SimpleAttributeSet comment = style(COMMENT, false);
    private final SimpleAttributeSet number = style(NUMBER, false);
    private final SimpleAttributeSet type = style(TYPE, false);

    CodeEditorPane() {
        setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        setBackground(new Color(30, 32, 38));
        setForeground(TEXT);
        setCaretColor(Color.WHITE);
        setSelectionColor(new Color(65, 85, 115));
        getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { scheduleHighlight(); }
            @Override public void removeUpdate(DocumentEvent e) { scheduleHighlight(); }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
        installEditingShortcuts();
    }

    /** Gutter liviano con números de línea; no crea un componente por línea. */
    JComponent createLineNumberGutter() {
        return new LineNumberGutter(this);
    }

    private void installEditingShortcuts() {
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "nexaris-auto-indent");
        getActionMap().put("nexaris-auto-indent", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                try {
                    int caret = getCaretPosition();
                    String text = getDocument().getText(0, caret);
                    int lineStart = text.lastIndexOf('\n') + 1;
                    String line = text.substring(lineStart);
                    StringBuilder indent = new StringBuilder();
                    for (int i = 0; i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t'); i++) {
                        indent.append(line.charAt(i));
                    }
                    if (line.stripTrailing().endsWith("{") || line.stripTrailing().endsWith(":")) indent.append("    ");
                    getDocument().insertString(caret, "\n" + indent, null);
                    setCaretPosition(caret + 1 + indent.length());
                } catch (BadLocationException ignored) { }
            }
        });
        getInputMap().put(KeyStroke.getKeyStroke("TAB"), "nexaris-indent");
        getActionMap().put("nexaris-indent", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                try {
                    int start = getSelectionStart();
                    int end = getSelectionEnd();
                    if (start != end) {
                        getDocument().remove(start, end - start);
                    }
                    getDocument().insertString(start, "    ", null);
                    setCaretPosition(start + 4);
                } catch (BadLocationException ignored) { }
            }
        });
    }

    private static final class LineNumberGutter extends JComponent {
        private final CodeEditorPane editor;
        private final Font numberFont = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        private final Color numberColor = new Color(115, 123, 136);
        private final Color gutterColor = new Color(36, 38, 45);

        LineNumberGutter(CodeEditorPane editor) {
            this.editor = editor;
            setFont(numberFont);
            setOpaque(true);
            setBackground(gutterColor);
            editor.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { refresh(); }
                @Override public void removeUpdate(DocumentEvent e) { refresh(); }
                @Override public void changedUpdate(DocumentEvent e) { refresh(); }
                private void refresh() { revalidate(); repaint(); }
            });
        }

        @Override public Dimension getPreferredSize() {
            int lines = editor.getDocument().getDefaultRootElement().getElementCount();
            int digits = Math.max(2, String.valueOf(lines).length());
            return new Dimension(12 + digits * 9, editor.getHeight());
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(gutterColor);
            graphics.fillRect(0, 0, getWidth(), getHeight());
            graphics.setFont(numberFont);
            graphics.setColor(numberColor);
            Element root = editor.getDocument().getDefaultRootElement();
            Rectangle clip = graphics.getClipBounds();
            int first = Math.max(0, editor.viewToModel2D(new java.awt.Point(0, clip.y)));
            int last = Math.max(first, editor.viewToModel2D(new java.awt.Point(0, clip.y + clip.height)));
            int firstLine = root.getElementIndex(first);
            int lastLine = root.getElementIndex(last);
            for (int line = firstLine; line <= lastLine; line++) {
                try {
                    Rectangle r = editor.modelToView2D(root.getElement(line).getStartOffset()).getBounds();
                    String label = Integer.toString(line + 1);
                    graphics.drawString(label, getWidth() - 7 - graphics.getFontMetrics().stringWidth(label), r.y + r.height - 4);
                } catch (BadLocationException ignored) { }
            }
        }
    }

    private static SimpleAttributeSet style(Color color, boolean bold) {
        SimpleAttributeSet set = new SimpleAttributeSet();
        StyleConstants.setForeground(set, color);
        StyleConstants.setBold(set, bold);
        return set;
    }

    private void scheduleHighlight() {
        SwingUtilities.invokeLater(this::highlight);
    }

    private void highlight() {
        StyledDocument document = getStyledDocument();
        String source;
        try { source = document.getText(0, document.getLength()); }
        catch (BadLocationException ex) { return; }
        document.setCharacterAttributes(0, source.length(), normal, true);
        Matcher matcher = TOKEN.matcher(source);
        while (matcher.find()) {
            String token = matcher.group();
            SimpleAttributeSet attributes;
            if (token.startsWith("//") || token.startsWith("/*") || token.startsWith("#")) attributes = comment;
            else if (token.startsWith("'") || token.startsWith("\"")) attributes = string;
            else if (Character.isDigit(token.charAt(0))) attributes = number;
            else if (KEYWORDS.contains(token)) attributes = keyword;
            else if (!token.isEmpty() && Character.isUpperCase(token.charAt(0))) attributes = type;
            else continue;
            document.setCharacterAttributes(matcher.start(), matcher.end() - matcher.start(), attributes, true);
        }
    }
}

package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

/** Panel funcional para crear/abrir proyectos y administrar archivos locales. */
public final class ProjectManagerPanel extends JPanel {
    private final Preferences preferences = Preferences.userNodeForPackage(ProjectManagerPanel.class);
    private final JTree tree = new JTree(new DefaultMutableTreeNode("Sin proyecto abierto"));
    private final JTabbedPane editorTabs = new JTabbedPane();
    private final JLabel projectLabel = new JLabel("Ningún proyecto abierto");
    private final JLabel status = new JLabel("Listo");
    private final JPanel welcome = createWelcomePanel();
    private Path projectRoot;

    public ProjectManagerPanel() {
        super(new BorderLayout(6, 6));
        setBackground(new Color(17, 20, 27));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(createToolbar(), BorderLayout.NORTH);
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.addTreeSelectionListener(e -> status.setText(selectedPath() == null ? "Listo" : selectedPath().toString()));
        tree.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) openSelectedFile();
            }
        });
        editorTabs.addTab("Inicio", welcome);
        editorTabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        editorTabs.setBackground(new Color(22, 26, 34));
        editorTabs.setForeground(new Color(215, 224, 237));
        editorTabs.setFont(editorTabs.getFont().deriveFont(Font.PLAIN, 12f));
        editorTabs.getInputMap(JTabbedPane.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save-current");
        editorTabs.getActionMap().put("save-current", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { saveCurrentFile(); }
        });
        bindEditorShortcut(KeyEvent.VK_F, "find-current", this::findInCurrentFile);
        bindEditorShortcut(KeyEvent.VK_H, "replace-current", this::replaceInCurrentFile);
        bindEditorShortcut(KeyEvent.VK_G, "goto-line", this::goToLine);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createExplorer(), editorTabs);
        split.setResizeWeight(0.22);
        split.setDividerLocation(250);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setDividerSize(5);
        add(split, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(7, 10, 2, 10));
        footer.add(projectLabel, BorderLayout.WEST);
        footer.add(status, BorderLayout.EAST);
        projectLabel.setForeground(new Color(155, 166, 184));
        status.setForeground(new Color(105, 190, 255));
        add(footer, BorderLayout.SOUTH);
        restoreLastProject();
    }

    private JPanel createWelcomePanel() {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setBackground(new Color(17, 20, 27));
        page.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));

        JPanel hero = new JPanel();
        hero.setOpaque(false);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("NEXARIES TECHNOLOGIES  /  DEVELOPMENT ENVIRONMENT");
        eyebrow.setForeground(new Color(91, 171, 255));
        eyebrow.setFont(eyebrow.getFont().deriveFont(Font.BOLD, 10.5f));
        JLabel title = new JLabel("Bienvenido a Nexaris Studio");
        title.setForeground(new Color(238, 243, 250));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 27f));
        JLabel subtitle = new JLabel("Tu espacio de trabajo para crear, explorar y construir software.");
        subtitle.setForeground(new Color(153, 166, 185));
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 13f));
        hero.add(eyebrow);
        hero.add(Box.createVerticalStrut(12));
        hero.add(title);
        hero.add(Box.createVerticalStrut(7));
        hero.add(subtitle);
        page.add(hero, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        JLabel section = new JLabel("EMPEZAR");
        section.setForeground(new Color(130, 153, 180));
        section.setFont(section.getFont().deriveFont(Font.BOLD, 11f));
        content.add(section, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 12, 12));
        cards.setOpaque(false);
        cards.add(createActionCard("01", "Crear proyecto", "Empezá un espacio de trabajo nuevo.", "Crear ahora", this::createProject));
        cards.add(createActionCard("02", "Abrir proyecto", "Continuá trabajando desde una carpeta.", "Explorar carpetas", this::openProject));
        cards.add(createActionCard("03", "Nuevo archivo", "Creá un archivo dentro del proyecto actual.", "Crear archivo", this::createFile));
        cards.add(createActionCard("04", "Explorar herramientas", "Búsqueda, terminal, Git y herramientas de desarrollo.", "Ver herramientas", () ->
                JOptionPane.showMessageDialog(this,
                        "Encontrás las herramientas en el menú Herramientas y en la barra superior.",
                        "Herramientas de Nexaris", JOptionPane.INFORMATION_MESSAGE)));
        content.add(cards, BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel tip = new JLabel("CONSEJO  ·  Abrí una carpeta de proyecto para activar el explorador y el editor.");
        tip.setForeground(new Color(112, 130, 153));
        tip.setFont(tip.getFont().deriveFont(11f));
        bottom.add(tip, BorderLayout.WEST);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createActionCard(String number, String heading, String description, String actionLabel, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(new Color(25, 31, 42));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(48, 61, 81)),
                BorderFactory.createEmptyBorder(16, 17, 15, 17)));
        JLabel numberLabel = new JLabel(number + "  /  NEXARIS");
        numberLabel.setForeground(new Color(91, 171, 255));
        numberLabel.setFont(numberLabel.getFont().deriveFont(Font.BOLD, 10f));
        JLabel title = new JLabel(heading);
        title.setForeground(new Color(232, 239, 248));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel descriptionLabel = new JLabel("<html><div style='width:220px'>" + description + "</div></html>");
        descriptionLabel.setForeground(new Color(151, 165, 185));
        descriptionLabel.setFont(descriptionLabel.getFont().deriveFont(11.5f));
        JButton button = new JButton(actionLabel + "  →");
        button.setFocusPainted(false);
        button.setForeground(new Color(224, 240, 255));
        button.setBackground(new Color(36, 91, 145));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.addActionListener(e -> action.run());
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(numberLabel);
        text.add(Box.createVerticalStrut(8));
        text.add(title);
        text.add(Box.createVerticalStrut(6));
        text.add(descriptionLabel);
        card.add(text, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        bar.setBackground(new Color(23, 27, 36));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(42, 51, 66)),
                BorderFactory.createEmptyBorder(3, 5, 3, 5)));
        addButton(bar, "+ Nuevo proyecto", this::createProject);
        addButton(bar, "Abrir", this::openProject);
        addButton(bar, "＋ Archivo", this::createFile);
        addButton(bar, "＋ Carpeta", this::createFolder);
        addButton(bar, "Guardar", this::saveCurrentFile);
        addButton(bar, "Buscar", this::findInCurrentFile);
        addButton(bar, "Reemplazar", this::replaceInCurrentFile);
        addButton(bar, "Ir a línea", this::goToLine);
        return bar;
    }

    private JPanel createExplorer() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(22, 26, 34));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(42, 51, 66)),
                BorderFactory.createEmptyBorder(9, 8, 8, 8)));
        JLabel heading = new JLabel("  EXPLORADOR");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 11f));
        heading.setForeground(new Color(130, 153, 180));
        panel.add(heading, BorderLayout.NORTH);
        tree.setBackground(new Color(22, 26, 34));
        tree.setForeground(new Color(215, 224, 237));
        tree.setFont(tree.getFont().deriveFont(12f));
        tree.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));
        JScrollPane treeScroll = new JScrollPane(tree);
        treeScroll.setBorder(BorderFactory.createEmptyBorder());
        treeScroll.getViewport().setBackground(new Color(22, 26, 34));
        panel.add(treeScroll, BorderLayout.CENTER);
        return panel;
    }

    private static void addButton(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 11.5f));
        button.setForeground(new Color(220, 231, 245));
        button.setBackground(new Color(39, 50, 68));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(59, 77, 102)),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    private void createProject() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Elegir ubicación del nuevo proyecto");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String name = JOptionPane.showInputDialog(this, "Nombre del proyecto:", "Nuevo proyecto", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        name = name.trim();
        if (!validName(name)) {
            showError("El nombre del proyecto no es válido."); return;
        }
        Path target = chooser.getSelectedFile().toPath().resolve(name).normalize();
        try {
            if (Files.exists(target)) { showError("La carpeta ya existe. Elegí otro nombre o abrila como proyecto."); return; }
            Files.createDirectories(target.resolve("src"));
            Files.createDirectories(target.resolve("docs"));
            Files.writeString(target.resolve("README.md"), "# " + name + "\n\nProyecto creado con Nexaris Studio.\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW);
            Files.writeString(target.resolve(".nexaris-project"), "name=" + name + "\nversion=1\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW);
            setProject(target);
        } catch (IOException ex) { showError("No se pudo crear el proyecto: " + ex.getMessage()); }
    }

    private void openProject() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir carpeta de proyecto");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        String last = preferences.get("lastProject", "");
        if (!last.isBlank() && Files.isDirectory(Path.of(last))) chooser.setCurrentDirectory(Path.of(last).toFile());
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) setProject(chooser.getSelectedFile().toPath());
    }

    private void setProject(Path path) {
        try {
            projectRoot = path.toRealPath();
            preferences.put("lastProject", projectRoot.toString());
            projectLabel.setText("Proyecto: " + projectRoot.getFileName());
            refreshTree();
            status.setText("Proyecto abierto");
        } catch (IOException ex) { showError("No se pudo abrir la carpeta: " + ex.getMessage()); }
    }

    private void restoreLastProject() {
        String last = preferences.get("lastProject", "");
        if (!last.isBlank()) {
            Path path = Path.of(last);
            if (Files.isDirectory(path)) setProject(path);
        }
    }

    private void refreshTree() {
        if (projectRoot == null) return;
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(projectRoot);
        populate(root, projectRoot, 0);
        tree.setModel(new DefaultTreeModel(root));
        tree.expandPath(new TreePath(root.getPath()));
    }

    private void populate(DefaultMutableTreeNode node, Path directory, int depth) {
        if (depth >= 5) return;
        try (var stream = Files.list(directory)) {
            List<Path> entries = stream.sorted(Comparator.comparing((Path p) -> !Files.isDirectory(p)).thenComparing(p -> p.getFileName().toString().toLowerCase())).toList();
            for (Path entry : entries) {
                String filename = entry.getFileName().toString();
                if (Files.isSymbolicLink(entry)) continue;
                if (filename.equals(".git") || filename.equals("target") || filename.equals(".idea")) continue;
                DefaultMutableTreeNode child = new DefaultMutableTreeNode(entry);
                node.add(child);
                if (Files.isDirectory(entry)) populate(child, entry, depth + 1);
            }
        } catch (IOException ex) { status.setText("No se pudo leer: " + directory.getFileName()); }
    }

    private Path selectedPath() {
        Object selected = tree.getLastSelectedPathComponent();
        if (selected instanceof DefaultMutableTreeNode node && node.getUserObject() instanceof Path path) return path;
        return projectRoot;
    }

    private Path selectedDirectory() {
        Path selected = selectedPath();
        return selected != null && Files.isDirectory(selected) ? selected : selected == null ? null : selected.getParent();
    }

    private void createFile() {
        Path directory = selectedDirectory();
        if (directory == null) { showError("Primero abrí un proyecto."); return; }
        String name = JOptionPane.showInputDialog(this, "Nombre del archivo:", "Nuevo archivo", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        name = name.trim();
        if (!validName(name)) { showError("Nombre de archivo no válido."); return; }
        Path file = directory.resolve(name).normalize();
        if (!file.startsWith(projectRoot)) { showError("La ruta no es válida."); return; }
        try { Files.createFile(file); refreshTree(); openFile(file); }
        catch (IOException ex) { showError("No se pudo crear el archivo: " + ex.getMessage()); }
    }

    private void createFolder() {
        Path directory = selectedDirectory();
        if (directory == null) { showError("Primero abrí un proyecto."); return; }
        String name = JOptionPane.showInputDialog(this, "Nombre de la carpeta:", "Nueva carpeta", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        name = name.trim();
        if (!validName(name)) { showError("Nombre de carpeta no válido."); return; }
        Path folder = directory.resolve(name).normalize();
        if (!folder.startsWith(projectRoot)) { showError("La ruta no es válida."); return; }
        try { Files.createDirectory(folder); refreshTree(); status.setText("Carpeta creada: " + name); }
        catch (IOException ex) { showError("No se pudo crear la carpeta: " + ex.getMessage()); }
    }

    private static boolean validName(String name) {
        return name != null && !name.isBlank() && !name.equals(".") && !name.equals("..")
                && name.chars().noneMatch(ch -> Character.isISOControl(ch) || "<>:\"|?*".indexOf(ch) >= 0)
                && !name.contains("/") && !name.contains("\\");
    }

    private void openSelectedFile() {
        Path path = selectedPath();
        if (path != null && Files.isRegularFile(path)) openFile(path);
    }

    private void openFile(Path path) {
        try {
            if (Files.size(path) > 2_000_000) { showError("Por ahora no se abren archivos de más de 2 MB en el editor integrado."); return; }
            String content = Files.readString(path, StandardCharsets.UTF_8);
            CodeEditorPane area = new CodeEditorPane();
            area.setText(content);
            area.putClientProperty("nexaris.path", path);
            JScrollPane scroll = new JScrollPane(area);
            scroll.setRowHeaderView(area.createLineNumberGutter());
            String title = path.getFileName().toString();
            int existing = findTab(path);
            if (existing >= 0) editorTabs.setSelectedIndex(existing);
            else {
                editorTabs.addTab(title, scroll);
                int index = editorTabs.getTabCount() - 1;
                editorTabs.setToolTipTextAt(index, path.toString());
                editorTabs.setTabComponentAt(index, createTabHeader(title, scroll));
                editorTabs.setSelectedComponent(scroll);
            }
            status.setText("Abierto: " + path.getFileName());
        } catch (IOException ex) { showError("No se pudo abrir el archivo: " + ex.getMessage()); }
    }

    private int findTab(Path path) {
        for (int i = 0; i < editorTabs.getTabCount(); i++) {
            if (editorTabs.getComponentAt(i) instanceof JScrollPane scroll
                    && scroll.getViewport().getView() instanceof CodeEditorPane area
                    && path.equals(area.getClientProperty("nexaris.path"))) return i;
        }
        return -1;
    }

    private JPanel createTabHeader(String title, java.awt.Component component) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        header.setOpaque(false);
        JLabel label = new JLabel(title);
        JButton close = new JButton("×");
        close.setFocusable(false);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setMargin(new java.awt.Insets(0, 3, 0, 3));
        close.setToolTipText("Cerrar pestaña");
        close.addActionListener(e -> {
            int index = editorTabs.indexOfComponent(component);
            if (index >= 0) editorTabs.removeTabAt(index);
        });
        header.add(label);
        header.add(close);
        return header;
    }

    private void bindEditorShortcut(int key, String actionName, Runnable action) {
        editorTabs.getInputMap(JTabbedPane.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK), actionName);
        editorTabs.getActionMap().put(actionName, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { action.run(); }
        });
    }

    private CodeEditorPane activeEditor() {
        if (editorTabs.getSelectedComponent() instanceof JScrollPane scroll
                && scroll.getViewport().getView() instanceof CodeEditorPane area) return area;
        return null;
    }

    private void findInCurrentFile() {
        CodeEditorPane area = activeEditor();
        if (area == null) { status.setText("Abrí un archivo para buscar."); return; }
        String query = JOptionPane.showInputDialog(this, "Texto que querés buscar:", "Buscar", JOptionPane.PLAIN_MESSAGE);
        if (query == null || query.isEmpty()) return;
        String source = area.getText();
        int start = Math.max(0, area.getCaretPosition());
        int found = source.indexOf(query, start);
        if (found < 0 && start > 0) found = source.indexOf(query);
        if (found < 0) { status.setText("No se encontró: " + query); return; }
        area.requestFocusInWindow();
        area.select(found, found + query.length());
        status.setText("Coincidencia encontrada: posición " + (found + 1));
    }

    private void replaceInCurrentFile() {
        CodeEditorPane area = activeEditor();
        if (area == null) { status.setText("Abrí un archivo para reemplazar texto."); return; }
        String query = JOptionPane.showInputDialog(this, "Texto que querés reemplazar:", "Reemplazar", JOptionPane.PLAIN_MESSAGE);
        if (query == null || query.isEmpty()) return;
        String replacement = JOptionPane.showInputDialog(this, "Reemplazar por:", "Reemplazar", JOptionPane.PLAIN_MESSAGE);
        if (replacement == null) return;
        String source = area.getText();
        int count = 0;
        for (int at = 0; (at = source.indexOf(query, at)) >= 0; at += query.length()) count++;
        if (count == 0) { status.setText("No se encontró: " + query); return; }
        area.setText(source.replace(query, replacement));
        status.setText("Reemplazos realizados: " + count + " (guardá con Ctrl+S)");
    }

    private void goToLine() {
        CodeEditorPane area = activeEditor();
        if (area == null) { status.setText("Abrí un archivo para ir a una línea."); return; }
        String input = JOptionPane.showInputDialog(this, "Número de línea:", "Ir a línea", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            int requested = Integer.parseInt(input.trim());
            int lineCount = area.getDocument().getDefaultRootElement().getElementCount();
            if (requested < 1 || requested > lineCount) {
                showError("La línea debe estar entre 1 y " + lineCount + ".");
                return;
            }
            int offset = area.getDocument().getDefaultRootElement().getElement(requested - 1).getStartOffset();
            area.setCaretPosition(Math.min(offset, area.getDocument().getLength()));
            area.requestFocusInWindow();
            status.setText("Línea " + requested + " de " + lineCount);
        } catch (NumberFormatException ex) { showError("Ingresá un número de línea válido."); }
    }

    private void saveCurrentFile() {
        if (!(editorTabs.getSelectedComponent() instanceof JScrollPane scroll)
                || !(scroll.getViewport().getView() instanceof CodeEditorPane area)) return;
        Object value = area.getClientProperty("nexaris.path");
        if (!(value instanceof Path path)) return;
        try {
            Files.writeString(path, area.getText(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            status.setText("Guardado: " + path.getFileName());
        } catch (IOException ex) { showError("No se pudo guardar el archivo: " + ex.getMessage()); }
    }

    /** Abre un archivo del proyecto y posiciona el cursor en la línea indicada. */
    public void openFileAt(Path path, int lineNumber) {
        if (path == null || projectRoot == null) return;
        Path normalized = path.toAbsolutePath().normalize();
        if (!normalized.startsWith(projectRoot.toAbsolutePath().normalize())) {
            showError("El archivo seleccionado está fuera del proyecto.");
            return;
        }
        openFile(normalized);
        CodeEditorPane area = activeEditor();
        if (area == null) return;
        int count = area.getDocument().getDefaultRootElement().getElementCount();
        int safeLine = Math.max(1, Math.min(lineNumber, count));
        int offset = area.getDocument().getDefaultRootElement().getElement(safeLine - 1).getStartOffset();
        area.setCaretPosition(Math.min(offset, area.getDocument().getLength()));
        area.requestFocusInWindow();
    }

    /** Devuelve la carpeta del proyecto abierto, o null si no hay proyecto. */
    public Path getProjectRoot() { return projectRoot; }

    private void showError(String message) { JOptionPane.showMessageDialog(this, message, "Nexaris Studio", JOptionPane.ERROR_MESSAGE); }
}

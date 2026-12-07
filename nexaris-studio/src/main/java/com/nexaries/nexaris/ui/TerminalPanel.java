package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Terminal integrada con sesiones independientes de CMD y PowerShell. */
public final class TerminalPanel extends JPanel {
    private static final int MAX_OUTPUT_CHARS = 1_000_000;
    private final JComboBox<String> shellSelector = new JComboBox<>(new String[]{"CMD", "PowerShell"});
    private final JTabbedPane sessions = new JTabbedPane();
    private final List<TerminalSession> openSessions = new ArrayList<>();
    private int sessionNumber = 1;

    public TerminalPanel() {
        super(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.add(new JLabel("Terminal"));
        toolbar.add(shellSelector);
        JButton newSession = new JButton("Nueva terminal");
        newSession.addActionListener(e -> createSession());
        toolbar.add(newSession);
        JButton closeSession = new JButton("Cerrar sesión");
        closeSession.addActionListener(e -> closeSelectedSession());
        toolbar.add(closeSession);
        add(toolbar, BorderLayout.NORTH);
        add(sessions, BorderLayout.CENTER);
        add(new JLabel("Los comandos solo se ejecutan cuando los escribís y presionás Enter."), BorderLayout.SOUTH);
    }

    private void createSession() {
        String shell = (String) shellSelector.getSelectedItem();
        TerminalSession session = new TerminalSession(shell);
        try {
            session.start();
            openSessions.add(session);
            sessions.addTab(shell + " " + sessionNumber++, session);
            sessions.setSelectedComponent(session);
        } catch (IOException ex) {
            session.append("No se pudo iniciar " + shell + ": " + ex.getMessage() + "\n");
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error al iniciar terminal", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void closeSelectedSession() {
        int index = sessions.getSelectedIndex();
        if (index < 0) return;
        TerminalSession session = (TerminalSession) sessions.getComponentAt(index);
        session.stop();
        openSessions.remove(session);
        sessions.removeTabAt(index);
    }

    /** Cierra los procesos de terminal al cerrar Nexaris Studio. */
    public void shutdown() {
        for (TerminalSession session : List.copyOf(openSessions)) session.stop();
        openSessions.clear();
        sessions.removeAll();
    }

    private static final class TerminalSession extends JPanel {
        private final String shellName;
        private final JTextArea output = new JTextArea();
        private final JTextField command = new JTextField();
        private Process process;
        private BufferedWriter writer;

        TerminalSession(String shell) {
            super(new BorderLayout(4, 4));
            this.shellName = shell;
            output.setEditable(false);
            output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            output.setLineWrap(false);
            add(new JScrollPane(output), BorderLayout.CENTER);
            command.setToolTipText("Escribí un comando y presioná Enter para ejecutarlo");
            command.addActionListener(this::sendCommand);
            add(command, BorderLayout.SOUTH);
        }

        void start() throws IOException {
            ProcessBuilder builder;
            if ("PowerShell".equals(shellName)) {
                builder = new ProcessBuilder("powershell.exe", "-NoLogo", "-NoExit");
            } else {
                builder = new ProcessBuilder("cmd.exe");
            }
            builder.directory(new java.io.File(System.getProperty("user.dir")));
            builder.redirectErrorStream(true);
            Process activeProcess = builder.start();
            process = activeProcess;
            writer = new BufferedWriter(new OutputStreamWriter(activeProcess.getOutputStream(), Charset.defaultCharset()));
            append("Terminal " + shellName + " iniciada. Directorio: " + builder.directory() + "\n");
            Thread reader = new Thread(() -> {
                try (BufferedReader input = new BufferedReader(new InputStreamReader(
                        activeProcess.getInputStream(), Charset.defaultCharset()))) {
                    String line;
                    while ((line = input.readLine()) != null) append(line + "\n");
                } catch (IOException ex) {
                    if (activeProcess.isAlive()) append("\nError leyendo la terminal: " + ex.getMessage() + "\n");
                } finally {
                    append("\n[La sesión de terminal finalizó.]\n");
                }
            }, "Nexaris-Terminal-Output");
            reader.setDaemon(true);
            reader.start();
            command.requestFocusInWindow();
        }

        private void sendCommand(ActionEvent event) {
            String text = command.getText();
            if (text == null || text.isBlank() || writer == null || process == null || !process.isAlive()) return;
            try {
                writer.write(text);
                writer.newLine();
                writer.flush();
                command.setText("");
            } catch (IOException ex) {
                append("\nNo se pudo enviar el comando: " + ex.getMessage() + "\n");
            }
        }

        void append(String text) {
            SwingUtilities.invokeLater(() -> {
                output.append(text);
                int excess = output.getDocument().getLength() - MAX_OUTPUT_CHARS;
                if (excess > 0) {
                    try { output.getDocument().remove(0, excess); }
                    catch (javax.swing.text.BadLocationException ignored) { }
                }
                output.setCaretPosition(output.getDocument().getLength());
            });
        }

        void stop() {
            if (process != null) {
                process.destroy();
                try {
                    if (!process.waitFor(700, java.util.concurrent.TimeUnit.MILLISECONDS)) process.destroyForcibly();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    process.destroyForcibly();
                }
                process = null;
            }
            try { if (writer != null) writer.close(); } catch (IOException ignored) { }
            writer = null;
        }
    }
}

package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/** Depurador inicial bajo demanda, usando jdb incluido en el JDK. */
public final class DebuggerManagerDialog extends JDialog {
    private final Path project;
    private final JTextField mainClass = new JTextField("", 28);
    private final JTextArea output = new JTextArea();
    private final JTextField command = new JTextField();
    private final JLabel status = new JLabel();
    private final JButton start = new JButton("Iniciar depuración Java");
    private Process process;
    private OutputStreamWriter writer;
    private Thread readerThread;

    public DebuggerManagerDialog(java.awt.Frame owner, Path project) {
        super(owner, "Debugger Manager", false);
        this.project = project;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(780, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(new JLabel("Clase principal Java (ej.: com.ejemplo.Main):"), BorderLayout.NORTH);
        top.add(mainClass, BorderLayout.CENTER);
        top.add(new JLabel("JDK / jdb: " + detectJdb()), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton send = new JButton("Enviar comando");
        JButton close = new JButton("Cerrar sesión");
        send.addActionListener(e -> sendCommand());
        close.addActionListener(e -> stopDebugger());
        start.addActionListener(e -> startDebugger());
        actions.add(start);
        actions.add(send);
        actions.add(close);
        bottom.add(status, BorderLayout.NORTH);
        bottom.add(command, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.SOUTH);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        add(bottom, BorderLayout.SOUTH);
        command.addActionListener(e -> sendCommand());
        send.setEnabled(false);
        status.setText("Depuración Java inicial; requiere JDK y clases compiladas en target/classes.");
        append("Comandos admitidos: run, stop at, stop in, step, next, cont, locals, where, threads, print, quit.\n");
        append("No se ejecutan comandos de terminal desde este panel.\n");
        if (!detectJdb().equals("Disponible")) start.setEnabled(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { stopDebugger(); }
        });
        // El botón de envío queda habilitado solo tras iniciar la sesión.
        send.setEnabled(false);
        this.command.putClientProperty("sendButton", send);
    }

    private String detectJdb() {
        String exe = isWindows() ? "jdb.exe" : "jdb";
        Path home = Path.of(System.getProperty("java.home", ""));
        if (java.nio.file.Files.isExecutable(home.resolve("bin").resolve(exe))) return "Disponible";
        Path parent = home.getParent();
        if (parent != null && java.nio.file.Files.isExecutable(parent.resolve("bin").resolve(exe))) return "Disponible";
        return "No encontrado en el JDK actual";
    }

    private void startDebugger() {
        if (process != null && process.isAlive()) return;
        String className = mainClass.getText().trim();
        if (className.isEmpty() || !className.matches("[A-Za-z_$][A-Za-z0-9_$.]*")) {
            JOptionPane.showMessageDialog(this, "Ingresá el nombre completo de una clase Java válida.",
                    "Debugger Manager", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Path classes = project.resolve("target").resolve("classes");
        if (!java.nio.file.Files.isDirectory(classes)) {
            JOptionPane.showMessageDialog(this, "No existe target/classes. Compilá el proyecto primero.",
                    "Debugger Manager", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Se iniciará jdb para la clase " + className + " dentro del proyecto.\n"
                + "La depuración ejecutará el programa y sus inicializadores. ¿Continuar?",
                "Confirmar depuración", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            Path javaHome = Path.of(System.getProperty("java.home", ""));
            Path executable = javaHome.resolve("bin").resolve(isWindows() ? "jdb.exe" : "jdb");
            if (!java.nio.file.Files.isExecutable(executable) && javaHome.getParent() != null)
                executable = javaHome.getParent().resolve("bin").resolve(isWindows() ? "jdb.exe" : "jdb");
            ProcessBuilder pb = new ProcessBuilder(executable.toString(), "-classpath", classes.toString(), className);
            pb.directory(project.toFile());
            pb.redirectErrorStream(true);
            process = pb.start();
            writer = new OutputStreamWriter(process.getOutputStream(), Charset.defaultCharset());
            start.setEnabled(false);
            command.putClientProperty("active", Boolean.TRUE);
            JButton send = (JButton) command.getClientProperty("sendButton");
            if (send != null) send.setEnabled(true);
            status.setText("Sesión jdb activa");
            readerThread = new Thread(() -> readOutput(process), "Nexaris-jdb-output");
            readerThread.setDaemon(true);
            readerThread.start();
        } catch (IOException ex) {
            append("No se pudo iniciar jdb: " + ex.getMessage() + "\n");
            status.setText("No se pudo iniciar el depurador");
            start.setEnabled(true);
        }
    }

    private void readOutput(Process current) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(current.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String text = line + "\n";
                javax.swing.SwingUtilities.invokeLater(() -> append(text));
            }
        } catch (IOException ex) {
            javax.swing.SwingUtilities.invokeLater(() -> append("Error leyendo jdb: " + ex.getMessage() + "\n"));
        } finally {
            javax.swing.SwingUtilities.invokeLater(() -> {
                if (process == current) {
                    process = null;
                    writer = null;
                    start.setEnabled(true);
                    status.setText("Sesión finalizada");
                    JButton send = (JButton) command.getClientProperty("sendButton");
                    if (send != null) send.setEnabled(false);
                }
            });
        }
    }

    private void sendCommand() {
        if (process == null || !process.isAlive() || writer == null) return;
        String value = command.getText().trim();
        if (value.isEmpty()) return;
        if (!isAllowed(value)) {
            append("Comando no permitido en esta versión.\n");
            return;
        }
        try {
            writer.write(value);
            writer.write(System.lineSeparator());
            writer.flush();
            append("> " + value + "\n");
            command.setText("");
        } catch (IOException ex) {
            append("No se pudo enviar el comando: " + ex.getMessage() + "\n");
        }
    }

    private boolean isAllowed(String value) {
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        return lower.matches("(run|step|stepi|next|nexti|cont|continue|where|wherei|locals|threads|quit|exit)")
                || lower.matches("(stop at|clear)\\s+[A-Za-z0-9_.$:]+")
                || lower.matches("(stop in|print|dump|eval)\\s+[A-Za-z0-9_.$():, ]+")
                || lower.matches("(up|down)(\\s+\\d+)?");
    }

    private void stopDebugger() {
        Process current = process;
        process = null;
        writer = null;
        if (current != null && current.isAlive()) current.destroy();
        start.setEnabled(detectJdb().equals("Disponible"));
        status.setText("Sesión cerrada");
    }

    private boolean isWindows() { return System.getProperty("os.name", "").toLowerCase().contains("win"); }
    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }
}

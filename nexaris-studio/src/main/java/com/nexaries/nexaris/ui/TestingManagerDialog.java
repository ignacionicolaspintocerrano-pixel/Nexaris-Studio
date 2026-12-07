package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

/** Ejecutor inicial de pruebas Maven. Nunca ejecuta pruebas automáticamente. */
public final class TestingManagerDialog extends JDialog {
    private final Path project;
    private final JTextArea output = new JTextArea();
    private final JLabel status = new JLabel("Listo. Las pruebas solo se ejecutan cuando lo solicites.");
    private final JButton run = new JButton("Ejecutar pruebas Maven");
    private Process process;

    public TestingManagerDialog(java.awt.Frame owner, Path project) {
        super(owner, "Testing Manager", false);
        this.project = project;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(new JLabel("Proyecto: " + project), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(output), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 8, 8));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clear = new JButton("Limpiar");
        clear.addActionListener(e -> output.setText(""));
        run.addActionListener(e -> runTests());
        actions.add(clear);
        actions.add(run);
        bottom.add(status, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    private void runTests() {
        if (process != null && process.isAlive()) return;
        if (!Files.isDirectory(project) || !Files.exists(project.resolve("pom.xml"))) {
            JOptionPane.showMessageDialog(this, "No se encontró pom.xml en el proyecto.",
                    "Testing Manager", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Se ejecutará 'mvn test' en el proyecto. ¿Continuar?",
                "Confirmar ejecución de pruebas", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        output.append("> mvn test\n");
        status.setText("Ejecutando pruebas...");
        run.setEnabled(false);
        new SwingWorker<Integer, String>() {
            @Override protected Integer doInBackground() throws Exception {
                ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", "mvn test");
                builder.directory(project.toFile());
                builder.redirectErrorStream(true);
                process = builder.start();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        process.getInputStream(), Charset.defaultCharset()))) {
                    String line;
                    while ((line = reader.readLine()) != null) publish(line);
                }
                return process.waitFor();
            }
            @Override protected void process(java.util.List<String> chunks) {
                for (String line : chunks) output.append(line + "\n");
            }
            @Override protected void done() {
                try {
                    int code = get();
                    status.setText(code == 0 ? "BUILD SUCCESS · Pruebas finalizadas" : "BUILD FAILED · Revisá la salida");
                } catch (Exception ex) {
                    status.setText("No se pudo ejecutar Maven: " + ex.getMessage());
                    output.append("Error: " + ex + "\n");
                } finally { process = null; run.setEnabled(true); }
            }
        }.execute();
    }
}

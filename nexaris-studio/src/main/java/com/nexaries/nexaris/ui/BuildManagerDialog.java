package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

/** Compilación manual y bajo demanda para proyectos Maven, Gradle y CMake. */
public final class BuildManagerDialog extends JDialog {
    private final Path project;
    private final JTextArea output = new JTextArea();
    private final JLabel status = new JLabel("Esperando acción");
    private final JButton buildButton = new JButton("Compilar proyecto");
    private SwingWorker<Boolean, String> worker;

    public BuildManagerDialog(java.awt.Frame owner, Path project) {
        super(owner, "Build & Release Manager", true);
        this.project = project;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(new JLabel("Proyecto: " + project), BorderLayout.NORTH);
        top.add(new JLabel("Sistema detectado: " + detectBuildSystem()), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(output), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Cerrar");
        close.addActionListener(e -> dispose());
        buildButton.addActionListener(e -> startBuild());
        actions.add(buildButton);
        actions.add(close);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        bottom.add(status, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        append("La compilación solo comienza cuando pulsás el botón.\n");
        append("Los scripts y plugins de compilación del proyecto pueden ejecutar código.\n");
        if (detectBuildSystem().equals("No compatible")) buildButton.setEnabled(false);
    }

    private String detectBuildSystem() {
        if (Files.isRegularFile(project.resolve("pom.xml"))) return "Maven";
        if (Files.isRegularFile(project.resolve("gradlew")) || Files.isRegularFile(project.resolve("gradlew.bat"))
                || Files.isRegularFile(project.resolve("build.gradle")) || Files.isRegularFile(project.resolve("build.gradle.kts"))) return "Gradle";
        if (Files.isRegularFile(project.resolve("CMakeLists.txt"))) return "CMake";
        return "No compatible";
    }

    private void startBuild() {
        if (worker != null && !worker.isDone()) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Se ejecutará el sistema de compilación detectado dentro de:\n" + project
                + "\n\nLos archivos de configuración, plugins o scripts del proyecto pueden ejecutar código y modificar archivos de salida.\n¿Continuar?",
                "Confirmar compilación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        List<List<String>> commands = buildCommands();
        if (commands.isEmpty()) return;
        buildButton.setEnabled(false);
        output.setText("");
        status.setText("Compilando...");
        worker = new SwingWorker<>() {
            @Override protected Boolean doInBackground() {
                for (List<String> command : commands) {
                    publish("\n> " + String.join(" ", command) + "\n");
                    ProcessBuilder pb = new ProcessBuilder(command);
                    pb.directory(project.toFile());
                    pb.redirectErrorStream(true);
                    try {
                        Process process = pb.start();
                        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                            String line;
                            while ((line = reader.readLine()) != null) publish(line + "\n");
                        }
                        int exit = process.waitFor();
                        publish("Código de salida: " + exit + "\n");
                        if (exit != 0) return false;
                    } catch (IOException ex) {
                        publish("No se pudo iniciar la herramienta: " + ex.getMessage() + "\n");
                        return false;
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        publish("Compilación interrumpida.\n");
                        return false;
                    }
                }
                return true;
            }
            @Override protected void process(List<String> chunks) { for (String chunk : chunks) append(chunk); }
            @Override protected void done() {
                buildButton.setEnabled(true);
                try {
                    boolean success = get();
                    status.setText(success ? "Compilación finalizada correctamente" : "La compilación terminó con errores");
                    append(success ? "\nBUILD SUCCESS\n" : "\nBUILD FAILED\n");
                } catch (Exception ex) {
                    status.setText("Error de compilación");
                    append("\nError: " + ex.getMessage() + "\n");
                }
            }
        };
        worker.execute();
    }

    private List<List<String>> buildCommands() {
        String os = System.getProperty("os.name", "").toLowerCase();
        boolean windows = os.contains("win");
        List<List<String>> commands = new ArrayList<>();
        switch (detectBuildSystem()) {
            case "Maven" -> commands.add(windows
                    ? List.of("cmd.exe", "/c", "mvn.cmd", "-B", "package")
                    : List.of("mvn", "-B", "package"));
            case "Gradle" -> {
                Path wrapper = project.resolve(windows ? "gradlew.bat" : "gradlew");
                String executable = Files.isRegularFile(wrapper) ? wrapper.toAbsolutePath().toString() : (windows ? "gradle.bat" : "gradle");
                commands.add(windows && executable.toLowerCase().endsWith(".bat")
                        ? List.of("cmd.exe", "/c", executable, "build")
                        : List.of(executable, "build"));
            }
            case "CMake" -> {
                commands.add(List.of("cmake", "-S", ".", "-B", "build"));
                commands.add(List.of("cmake", "--build", "build"));
            }
            default -> { append("No se detectó Maven, Gradle ni CMake.\n"); return List.of(); }
        }
        return commands;
    }

    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }
}

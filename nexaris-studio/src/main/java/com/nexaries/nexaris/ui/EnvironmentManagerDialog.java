package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Consulta versiones de toolchains solo cuando el usuario lo solicita. */
public final class EnvironmentManagerDialog extends JDialog {
    private record Tool(String category, String name, String executable, String argument) { }

    private static final List<Tool> TOOLS = List.of(
            new Tool("Java", "Java Runtime", "java", "-version"),
            new Tool("Java", "Java Compiler", "javac", "-version"),
            new Tool("Python", "Python", "python", "--version"),
            new Tool("Python", "Python 3", "python3", "--version"),
            new Tool("Python", "Python Launcher", "py", "--version"),
            new Tool("PHP", "PHP CLI", "php", "--version"),
            new Tool("C", "GCC", "gcc", "--version"),
            new Tool("C++", "G++", "g++", "--version"),
            new Tool("C / C++", "Clang", "clang", "--version"),
            new Tool("C++", "Clang++", "clang++", "--version"),
            new Tool("Build", "CMake", "cmake", "--version"),
            new Tool("Build", "Ninja", "ninja", "--version"),
            new Tool("Build", "Maven", "mvn", "--version"),
            new Tool("Build", "Gradle", "gradle", "--version")
    );

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Categoría", "Herramienta", "Estado", "Versión", "Ubicación"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JLabel status = new JLabel("No se ejecutó ninguna herramienta. Pulsa consultar para empezar.");
    private final JButton scanButton = new JButton("Consultar versiones");

    public EnvironmentManagerDialog(java.awt.Frame owner) {
        super(owner, "Environment Manager", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(status, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Cerrar");
        close.addActionListener(e -> dispose());
        scanButton.addActionListener(e -> confirmAndScan());
        actions.add(scanButton);
        actions.add(close);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        for (Tool tool : TOOLS) {
            model.addRow(new Object[]{tool.category(), tool.name(), "Pendiente", "—", "—"});
        }
    }

    private void confirmAndScan() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Nexaris consultará las herramientas encontradas en PATH ejecutando únicamente su opción de versión.\n"
                + "No instalará, descargará ni modificará archivos o configuraciones.\n\n¿Continuar?",
                "Confirmar consulta del entorno", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        scanButton.setEnabled(false);
        status.setText("Consultando versiones... puede tardar unos segundos.");
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                for (Tool tool : TOOLS) {
                    Path executable = findExecutable(tool.executable());
                    if (executable == null) {
                        rows.add(new Object[]{tool.category(), tool.name(), "No detectada", "—", "—"});
                        continue;
                    }
                    boolean storeAlias = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
                            && executable.toString().toLowerCase(Locale.ROOT).contains("\\microsoft\\windowsapps\\");
                    if (storeAlias) {
                        rows.add(new Object[]{tool.category(), tool.name(), "Alias omitido", "Puede abrir Microsoft Store",
                                executable.toString()});
                        continue;
                    }
                    VersionResult result = readVersion(executable, tool.argument());
                    rows.add(new Object[]{tool.category(), tool.name(), result.ok ? "Disponible" : "Detectada",
                            result.version, executable.toString()});
                }
                return rows;
            }

            @Override protected void done() {
                try {
                    List<Object[]> rows = get();
                    model.setRowCount(0);
                    int available = 0;
                    for (Object[] row : rows) {
                        model.addRow(row);
                        if (!"No detectada".equals(row[2])) available++;
                    }
                    status.setText("Consulta terminada: " + available + " de " + TOOLS.size()
                            + " herramientas detectadas. No se realizaron cambios.");
                } catch (Exception ex) {
                    status.setText("No se pudo consultar el entorno: " + ex.getMessage());
                } finally {
                    scanButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private record VersionResult(boolean ok, String version) { }

    private static VersionResult readVersion(Path executable, String argument) {
        Process process = null;
        try {
            List<String> command = new ArrayList<>();
            String lowerPath = executable.toString().toLowerCase(Locale.ROOT);
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
                    && (lowerPath.endsWith(".cmd") || lowerPath.endsWith(".bat"))) {
                command.add("cmd.exe");
                command.add("/d");
                command.add("/c");
                command.add("\"" + executable + "\" " + argument);
            } else {
                command.add(executable.toString());
                command.add(argument);
            }
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (!process.waitFor(4, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return new VersionResult(false, "Tiempo agotado");
            }
            byte[] bytes = process.getInputStream().readAllBytes();
            String output = new String(bytes, StandardCharsets.UTF_8).strip();
            if (output.isEmpty()) output = "Sin información de versión";
            String firstLine = output.lines().findFirst().orElse(output);
            if (firstLine.length() > 140) firstLine = firstLine.substring(0, 137) + "...";
            return new VersionResult(process.exitValue() == 0, firstLine);
        } catch (Exception ex) {
            if (process != null) process.destroyForcibly();
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            return new VersionResult(false, message.length() > 140 ? message.substring(0, 137) + "..." : message);
        }
    }

    private static Path findExecutable(String name) {
        String pathValue = System.getenv("PATH");
        if (pathValue == null || pathValue.isBlank()) return null;
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        String[] extensions = windows
                ? System.getenv().getOrDefault("PATHEXT", ".COM;.EXE;.BAT;.CMD").split(";")
                : new String[]{""};
        for (String directory : pathValue.split(java.io.File.pathSeparator)) {
            if (directory.isBlank()) continue;
            Path folder;
            try { folder = Path.of(directory); }
            catch (RuntimeException ignored) { continue; }
            for (String extension : extensions) {
                Path candidate = folder.resolve(name + extension);
                if (Files.isRegularFile(candidate) && (windows || Files.isExecutable(candidate))) return candidate;
            }
        }
        return null;
    }
}

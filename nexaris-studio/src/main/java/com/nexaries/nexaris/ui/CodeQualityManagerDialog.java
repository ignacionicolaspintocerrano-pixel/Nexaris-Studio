package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Detecta herramientas de calidad disponibles sin instalarlas ni ejecutarlas. */
public final class CodeQualityManagerDialog extends JDialog {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Lenguaje", "Herramienta", "Comando", "Estado", "Ubicación"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JLabel status = new JLabel("La detección solo consulta archivos del PATH; no ejecuta herramientas.");
    private final JButton scanButton = new JButton("Detectar herramientas");

    private record Tool(String language, String name, String executable) { }

    private static final List<Tool> TOOLS = List.of(
            new Tool("Java", "Checkstyle", "checkstyle"),
            new Tool("Java", "SpotBugs", "spotbugs"),
            new Tool("Java", "PMD", "pmd"),
            new Tool("Python", "Ruff", "ruff"),
            new Tool("PHP", "PHPStan", "phpstan"),
            new Tool("PHP", "PHP_CodeSniffer", "phpcs"),
            new Tool("C / C++", "Cppcheck", "cppcheck"),
            new Tool("C / C++", "Clang-Tidy", "clang-tidy")
    );

    public CodeQualityManagerDialog(java.awt.Frame owner, Path projectRoot) {
        super(owner, "Code Quality Manager", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 430);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(status, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Cerrar");
        close.addActionListener(e -> dispose());
        scanButton.addActionListener(e -> scanTools());
        actions.add(scanButton);
        actions.add(close);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        status.setText("Proyecto: " + projectRoot.toAbsolutePath() + " | Detección local, sin instalaciones.");
        scanTools();
    }

    private void scanTools() {
        scanButton.setEnabled(false);
        status.setText("Buscando herramientas en PATH...");
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                for (Tool tool : TOOLS) {
                    Path found = findExecutable(tool.executable());
                    rows.add(new Object[]{tool.language(), tool.name(), tool.executable(),
                            found == null ? "No detectada" : "Disponible", found == null ? "—" : found.toString()});
                }
                return rows;
            }
            @Override protected void done() {
                try {
                    model.setRowCount(0);
                    for (Object[] row : get()) model.addRow(row);
                    long available = model.getDataVector().stream()
                            .filter(row -> "Disponible".equals(((java.util.Vector<?>) row).get(3))).count();
                    status.setText("Detección terminada: " + available + " de " + TOOLS.size()
                            + " herramientas disponibles. No se ejecutó ninguna.");
                } catch (Exception ex) {
                    status.setText("No se pudo completar la detección: " + ex.getMessage());
                } finally {
                    scanButton.setEnabled(true);
                }
            }
        }.execute();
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

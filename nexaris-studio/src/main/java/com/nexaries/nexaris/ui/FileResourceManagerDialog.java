package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.files.FileResourceService;
import com.nexaries.nexaris.files.ProjectFileEntry;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;

/** Explorador de recursos del proyecto: consulta, filtra y abre archivos; no modifica recursos. */
public final class FileResourceManagerDialog extends JDialog {
    private final Path project;
    private final ProjectManagerPanel projectPanel;
    private final FileResourceService service = new FileResourceService();
    private final JTextField filter = new JTextField(22);
    private final JCheckBox hidden = new JCheckBox("Incluir ocultos");
    private final JLabel status = new JLabel("Inventario local de solo lectura");
    private final EntryTableModel model = new EntryTableModel();
    private final JTable table = new JTable(model);
    private List<ProjectFileEntry> allEntries = List.of();

    public FileResourceManagerDialog(Frame owner, Path project, ProjectManagerPanel projectPanel) {
        super(owner, "File & Resource Manager", true);
        this.project = project;
        this.projectPanel = projectPanel;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("Filtrar:")); toolbar.add(filter); toolbar.add(hidden);
        JButton refresh = new JButton("Actualizar");
        JButton open = new JButton("Abrir archivo");
        toolbar.add(refresh); toolbar.add(open);
        add(toolbar, BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refresh.addActionListener(e -> reload());
        hidden.addActionListener(e -> reload());
        filter.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        open.addActionListener(e -> openSelected());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) openSelected(); }
        });
        reload();
    }

    private void reload() {
        status.setText("Leyendo archivos...");
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new SwingWorker<List<ProjectFileEntry>, Void>() {
            @Override protected List<ProjectFileEntry> doInBackground() throws Exception { return service.scan(project, hidden.isSelected()); }
            @Override protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                try { allEntries = get(); applyFilter(); status.setText(allEntries.size() + " archivo(s) encontrados. Solo lectura; máximo " + FileResourceService.DEFAULT_MAX_ENTRIES + "."); }
                catch (Exception ex) { status.setText("No se pudo leer el proyecto."); JOptionPane.showMessageDialog(FileResourceManagerDialog.this, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage(), "File & Resource Manager", JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }

    private void applyFilter() {
        String term = filter.getText().trim().toLowerCase(java.util.Locale.ROOT);
        model.setEntries(allEntries.stream().filter(e -> term.isEmpty() || e.name().toLowerCase(java.util.Locale.ROOT).contains(term) || e.path().toString().toLowerCase(java.util.Locale.ROOT).contains(term)).toList());
    }

    private void openSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        ProjectFileEntry entry = model.entryAt(table.convertRowIndexToModel(row));
        String extension = entry.type().toLowerCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("txt", "md", "java", "py", "php", "c", "h", "cpp", "hpp", "js", "ts", "html", "css", "json", "xml", "yml", "yaml", "properties", "sql", "bat", "sh", "gradle", "toml", "ini", "gitignore", "editorconfig").contains(extension)
                && !entry.name().startsWith(".")) {
            JOptionPane.showMessageDialog(this, "Este tipo de archivo no se abre en el editor de texto de Nexaris.",
                    "Archivo no compatible", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        projectPanel.openFileAt(project.resolve(entry.path()), 1);
        dispose();
    }

    private static final class EntryTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Nombre", "Tipo", "Tamaño", "Modificado", "Ruta"};
        private List<ProjectFileEntry> entries = List.of();
        void setEntries(List<ProjectFileEntry> values) { entries = List.copyOf(values); fireTableDataChanged(); }
        ProjectFileEntry entryAt(int row) { return entries.get(row); }
        @Override public int getRowCount() { return entries.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int column) { return COLUMNS[column]; }
        @Override public Object getValueAt(int row, int column) {
            ProjectFileEntry e = entries.get(row);
            return switch (column) {
                case 0 -> e.name(); case 1 -> e.type(); case 2 -> formatSize(e.sizeBytes());
                case 3 -> DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault()).format(e.modifiedAt());
                default -> e.path().toString();
            };
        }
        private static String formatSize(long bytes) { return bytes < 1024 ? bytes + " B" : String.format(java.util.Locale.ROOT, "%.1f KB", bytes / 1024.0); }
    }
}

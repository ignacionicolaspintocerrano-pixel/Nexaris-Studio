package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.search.ProjectSearchService;
import com.nexaries.nexaris.search.SearchResult;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

/** Busca texto en los archivos del proyecto y permite saltar a cada coincidencia. */
public final class SearchNavigationDialog extends JDialog {
    private final Path project;
    private final ProjectManagerPanel projectPanel;
    private final ProjectSearchService service = new ProjectSearchService();
    private final JTextField query = new JTextField(28);
    private final JCheckBox matchCase = new JCheckBox("Distinguir mayúsculas", false);
    private final JLabel status = new JLabel("Búsqueda local de solo lectura");
    private final JList<SearchResult> results = new JList<>();
    private final JButton searchButton = new JButton("Buscar");

    public SearchNavigationDialog(java.awt.Frame owner, Path project, ProjectManagerPanel projectPanel) {
        super(owner, "Search & Navigation Manager", true);
        this.project = project;
        this.projectPanel = projectPanel;
        setSize(760, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Buscar en el proyecto:"));
        top.add(query);
        top.add(matchCase);
        top.add(searchButton);
        add(top, BorderLayout.NORTH);
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        results.setVisibleRowCount(14);
        results.setCellRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value.file() + ":" + value.lineNumber() + "   " + value.lineText());
            label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            if (selected) { label.setOpaque(true); label.setBackground(list.getSelectionBackground()); label.setForeground(list.getSelectionForeground()); }
            return label;
        });
        add(new JScrollPane(results), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        searchButton.addActionListener(e -> runSearch());
        query.addActionListener(e -> runSearch());
        results.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) openSelected();
            }
        });
        results.getInputMap().put(javax.swing.KeyStroke.getKeyStroke("ENTER"), "open-result");
        results.getActionMap().put("open-result", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { openSelected(); }
        });
    }

    private void runSearch() {
        String text = query.getText();
        if (text == null || text.isBlank()) { status.setText("Escribí algo para buscar."); return; }
        searchButton.setEnabled(false);
        status.setText("Buscando...");
        results.setListData(new SearchResult[0]);
        boolean sensitive = matchCase.isSelected();
        new SwingWorker<List<SearchResult>, Void>() {
            @Override protected List<SearchResult> doInBackground() throws Exception {
                return service.search(project, text, sensitive);
            }
            @Override protected void done() {
                searchButton.setEnabled(true);
                try {
                    List<SearchResult> found = get();
                    results.setListData(found.toArray(SearchResult[]::new));
                    status.setText(found.size() + " coincidencia(s). Doble clic para abrir. Límite: 1.000 resultados.");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(SearchNavigationDialog.this, cause.getMessage(),
                            "Error de búsqueda", JOptionPane.ERROR_MESSAGE);
                    status.setText("La búsqueda no pudo completarse.");
                }
            }
        }.execute();
    }

    private void openSelected() {
        SearchResult selected = results.getSelectedValue();
        if (selected == null) return;
        projectPanel.openFileAt(project.resolve(selected.file()), selected.lineNumber());
        dispose();
    }
}

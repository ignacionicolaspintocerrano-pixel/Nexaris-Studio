package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.diagnostics.CrashDiagnosticsManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Interfaz de diagnóstico: genera y exporta informes únicamente por acción explícita. */
public final class CrashDiagnosticsDialog extends JDialog {
    private final CrashDiagnosticsManager manager = new CrashDiagnosticsManager();
    private final JTextArea reportArea = new JTextArea(22, 76);

    public CrashDiagnosticsDialog(java.awt.Frame owner) {
        super(owner, "Crash & Diagnostics Manager", true);
        setLayout(new BorderLayout(8, 8));
        reportArea.setEditable(false);
        reportArea.setLineWrap(false);
        reportArea.setText(manager.createCurrentReport());
        add(new JLabel("Diagnóstico local. No se envía información automáticamente."), BorderLayout.NORTH);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
        JButton refresh = new JButton("Actualizar informe");
        refresh.addActionListener(event -> reportArea.setText(manager.createCurrentReport()));
        JButton save = new JButton("Guardar informe...");
        save.addActionListener(event -> saveReport());
        JButton close = new JButton("Cerrar");
        close.addActionListener(event -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(refresh);
        actions.add(save);
        actions.add(close);
        add(actions, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    private void saveReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar informe de diagnóstico");
        chooser.setSelectedFile(new java.io.File("nexaris-diagnostico.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Informe de texto (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path destination = chooser.getSelectedFile().toPath();
        if (!destination.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            destination = destination.resolveSibling(destination.getFileName() + ".txt");
        }
        try {
            manager.saveReport(destination, reportArea.getText());
            JOptionPane.showMessageDialog(this, "Informe guardado en:\n" + destination,
                    "Diagnóstico", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "No se pudo guardar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

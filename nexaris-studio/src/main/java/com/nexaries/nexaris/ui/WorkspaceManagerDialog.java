package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.workspace.WorkspaceLayout;
import com.nexaries.nexaris.workspace.WorkspaceManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Administración simple del layout actual y su persistencia JSON. */
public final class WorkspaceManagerDialog extends JDialog {
    private final WorkspaceManager manager;
    private final Runnable applyLayout;
    private final JTextField name = new JTextField(24);
    private final JLabel path = new JLabel();
    public WorkspaceManagerDialog(java.awt.Frame owner, WorkspaceManager manager) {
        this(owner, manager, () -> { });
    }
    public WorkspaceManagerDialog(java.awt.Frame owner, WorkspaceManager manager, Runnable applyLayout) {
        super(owner, "Workspace Manager", true);
        this.manager = manager;
        this.applyLayout = applyLayout == null ? () -> { } : applyLayout;
        setLayout(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Nombre del espacio:")); form.add(name);
        add(form, BorderLayout.CENTER);
        path.setText("Archivo JSON: " + manager.getStorageFile());
        add(path, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton load = new JButton("Cargar"); load.addActionListener(e -> load());
        JButton save = new JButton("Guardar"); save.addActionListener(e -> save());
        JButton close = new JButton("Cerrar"); close.addActionListener(e -> dispose());
        actions.add(load); actions.add(save); actions.add(close); add(actions, BorderLayout.SOUTH);
        name.setText(manager.current().getName());
        setSize(620, 170); setLocationRelativeTo(owner);
    }
    private void save() {
        try { manager.current().setName(name.getText()); manager.save(); JOptionPane.showMessageDialog(this, "Espacio guardado."); }
        catch (IOException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar", JOptionPane.ERROR_MESSAGE); }
    }
    private void load() {
        try { WorkspaceLayout layout = manager.load(); name.setText(layout.getName()); applyLayout.run(); JOptionPane.showMessageDialog(this, "Espacio cargado."); }
        catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo cargar", JOptionPane.ERROR_MESSAGE); }
    }
}

package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.notifications.NotificationCenter;
import com.nexaries.nexaris.notifications.NotificationLevel;
import com.nexaries.nexaris.notifications.StudioNotification;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Historial persistente con búsqueda, filtros por nivel y control de lectura. */
public final class NotificationCenterDialog extends JDialog {
    private final NotificationCenter center;
    private final DefaultListModel<StudioNotification> model = new DefaultListModel<>();
    private final JList<StudioNotification> list = new JList<>(model);
    private final JTextArea details = new JTextArea(5, 48);
    private final JTextField search = new JTextField(20);
    private final JComboBox<String> level = new JComboBox<>(new String[]{"Todos", "INFO", "SUCCESS", "WARNING", "ERROR"});
    private final JCheckBox unreadOnly = new JCheckBox("Solo no leídas");
    private final JCheckBox groupRepeated = new JCheckBox("Agrupar repetidas");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss").withZone(ZoneId.systemDefault());

    public NotificationCenterDialog(java.awt.Frame owner, NotificationCenter center) {
        super(owner, "Centro de notificaciones", true);
        this.center = center;
        setLayout(new BorderLayout(8, 8));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer((items, value, index, selected, focus) -> {
            long count = center.groupCount(value);
            String grouped = groupRepeated.isSelected() && count > 1 ? " (" + count + ")" : "";
            javax.swing.JLabel label = new javax.swing.JLabel((value.read() ? "  " : "● ") + "[" + value.level() + "] " + value.title() + grouped + " — " + TIME.format(value.createdAt()));
            label.setOpaque(true);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 7, 5, 7));
            if (selected) { label.setBackground(items.getSelectionBackground()); label.setForeground(items.getSelectionForeground()); }
            else { label.setBackground(items.getBackground()); label.setForeground(items.getForeground()); }
            return label;
        });
        list.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showSelected(); });
        list.setComponentPopupMenu(createContextMenu());
        details.setEditable(false); details.setLineWrap(true); details.setWrapStyleWord(true);
        javax.swing.JSplitPane content = new javax.swing.JSplitPane(javax.swing.JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(list), new JScrollPane(details));
        content.setResizeWeight(0.72);
        add(content, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new javax.swing.JLabel("Buscar:")); filters.add(search); filters.add(level); filters.add(unreadOnly); filters.add(groupRepeated);
        add(filters, BorderLayout.NORTH);
        DocumentListener searchListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        };
        search.getDocument().addDocumentListener(searchListener);
        level.addActionListener(e -> refresh());
        unreadOnly.addActionListener(e -> refresh());
        groupRepeated.addActionListener(e -> refresh());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton markSelected = new JButton("Marcar seleccionada leída");
        markSelected.addActionListener(e -> {
            StudioNotification selected = list.getSelectedValue();
            if (selected != null) { center.markRead(selected.id()); refresh(); }
        });
        JButton markAll = new JButton("Marcar todo leído");
        markAll.addActionListener(e -> { center.markAllRead(); refresh(); });
        JButton clear = new JButton("Vaciar historial");
        clear.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Vaciar todas las notificaciones?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { center.clear(); refresh(); }
        });
        JButton close = new JButton("Cerrar"); close.addActionListener(e -> dispose());
        actions.add(markSelected); actions.add(markAll); actions.add(clear); actions.add(close);
        add(actions, BorderLayout.SOUTH);
        setSize(800, 520); setLocationRelativeTo(owner);
        refresh();
    }

    private void refresh() {
        String selectedId = list.getSelectedValue() == null ? null : list.getSelectedValue().id();
        model.clear();
        String selectedLevel = (String) level.getSelectedItem();
        NotificationLevel filterLevel = selectedLevel == null || "Todos".equals(selectedLevel) ? null : NotificationLevel.valueOf(selectedLevel);
        for (StudioNotification item : center.filter(search.getText(), filterLevel, unreadOnly.isSelected(), groupRepeated.isSelected())) model.addElement(item);
        if (selectedId != null) {
            for (int i = 0; i < model.size(); i++) if (model.get(i).id().equals(selectedId)) { list.setSelectedIndex(i); return; }
        }
        if (!model.isEmpty()) list.setSelectedIndex(0); else details.setText("");
    }

    private javax.swing.JPopupMenu createContextMenu() {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem markRead = new javax.swing.JMenuItem("Marcar como leída");
        markRead.addActionListener(e -> {
            StudioNotification selected = list.getSelectedValue();
            if (selected != null) { center.markRead(selected.id()); refresh(); }
        });
        javax.swing.JMenuItem copy = new javax.swing.JMenuItem("Copiar mensaje");
        copy.addActionListener(e -> {
            StudioNotification selected = list.getSelectedValue();
            if (selected != null) {
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                        new java.awt.datatransfer.StringSelection(selected.title() + "\n" + selected.message()), null);
            }
        });
        menu.add(markRead); menu.add(copy);
        return menu;
    }

    private void showSelected() {
        StudioNotification item = list.getSelectedValue();
        if (item == null) { details.setText(""); return; }
        details.setText(item.message());
    }
}

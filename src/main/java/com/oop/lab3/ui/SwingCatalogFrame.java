package com.oop.lab3.ui;

import com.oop.lab3.model.LibraryItem;
import com.oop.lab3.registry.LibraryItemRegistry;
import com.oop.lab3.serialization.JsonPersistenceService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Optional Swing UI: list editing, add/remove, JSON save/load using the same services as the console.
 */
public class SwingCatalogFrame extends JFrame {

    private final DefaultListModel<LibraryItem> listModel = new DefaultListModel<>();
    private final JList<LibraryItem> itemList = new JList<>(listModel);
    private final JsonPersistenceService persistence = new JsonPersistenceService();
    private final JComboBox<LibraryItemRegistry.Registration> typeCombo = new JComboBox<>();

    public SwingCatalogFrame() {
        super("Library catalog (JSON)");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(720, 480);
        setLocationRelativeTo(null);

        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LibraryItem item) {
                    label.setText(item.toString());
                }
                return label;
            }
        });

        for (LibraryItemRegistry.Registration reg : LibraryItemRegistry.allRegistrations()) {
            typeCombo.addItem(reg);
        }
        typeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LibraryItemRegistry.Registration reg) {
                    label.setText(reg.type().getSimpleName());
                }
                return label;
            }
        });

        JPanel top = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton removeBtn = new JButton("Remove");
        JButton saveBtn = new JButton("Save JSON…");
        JButton loadBtn = new JButton("Load JSON…");

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        removeBtn.addActionListener(e -> onRemove());
        saveBtn.addActionListener(e -> onSave());
        loadBtn.addActionListener(e -> onLoad());

        top.add(new JLabel("Type:"));
        top.add(typeCombo);
        top.add(addBtn);
        top.add(editBtn);
        top.add(removeBtn);
        top.add(saveBtn);
        top.add(loadBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(itemList), BorderLayout.CENTER);

        JLabel hint = new JLabel("Variant 4 (JSON). Registry-driven types — no per-class UI switches.");
        hint.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        add(hint, BorderLayout.SOUTH);
    }

    /**
     * Inserts a new item created from the selected registration factory.
     */
    private void onAdd() {
        Object sel = typeCombo.getSelectedItem();
        if (!(sel instanceof LibraryItemRegistry.Registration reg)) {
            return;
        }
        LibraryItem created = reg.factory().get();
        if (showPropertyDialog(created, "Add " + reg.type().getSimpleName())) {
            listModel.addElement(created);
        }
    }

    /**
     * Opens the property editor for the selected list row.
     */
    private void onEdit() {
        LibraryItem item = itemList.getSelectedValue();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select an item first.", "Edit", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showPropertyDialog(item, "Edit " + item.getClass().getSimpleName());
    }

    /**
     * Removes the selected item after confirmation.
     */
    private void onRemove() {
        int idx = itemList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.", "Remove", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Remove this item?", "Confirm", JOptionPane.OK_CANCEL_OPTION);
        if (confirm == JOptionPane.OK_OPTION) {
            listModel.remove(idx);
        }
    }

    /**
     * Writes the current list to a user-chosen file.
     */
    private void onSave() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save catalog JSON");
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        List<LibraryItem> snapshot = new ArrayList<>();
        for (int i = 0; i < listModel.size(); i++) {
            snapshot.add(listModel.get(i));
        }
        try {
            persistence.save(path, snapshot);
            JOptionPane.showMessageDialog(this, "Saved " + snapshot.size() + " item(s).", "Save", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Replaces the list from a user-chosen JSON file.
     */
    private void onLoad() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load catalog JSON");
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            List<LibraryItem> loaded = persistence.load(path);
            listModel.clear();
            for (LibraryItem item : loaded) {
                listModel.addElement(item);
            }
            JOptionPane.showMessageDialog(this, "Loaded " + loaded.size() + " item(s).", "Load", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Builds a dynamic form from {@link LibraryItem#toProperties()} and applies {@link LibraryItem#fromProperties(Map)}.
     *
     * @return true if the user confirmed the dialog
     */
    private boolean showPropertyDialog(LibraryItem item, String title) {
        Map<String, String> working = new LinkedHashMap<>(item.toProperties());
        JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
        List<JTextField> fields = new ArrayList<>();
        for (Map.Entry<String, String> entry : working.entrySet()) {
            form.add(new JLabel(entry.getKey()));
            JTextField tf = new JTextField(entry.getValue(), 24);
            fields.add(tf);
            form.add(tf);
        }
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        int option = JOptionPane.showConfirmDialog(this, scroll, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return false;
        }
        int i = 0;
        for (String key : working.keySet()) {
            working.put(key, fields.get(i).getText());
            i++;
        }
        item.fromProperties(working);
        return true;
    }

    /**
     * Starts the Swing UI on the event dispatch thread.
     */
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            SwingCatalogFrame frame = new SwingCatalogFrame();
            frame.setVisible(true);
        });
    }
}

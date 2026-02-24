package gui;

import models.College;
import models.Program;
import utils.CSVUtil;
import utils.Validator;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class CollegePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchByCombo;
    private JComboBox<String> sortByCombo;
    private JComboBox<String> sortOrderCombo;
    private List<College> allColleges = new ArrayList<>();

    public CollegePanel() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Theme.OFF_WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initUI();
        loadData();
    }

    private void initUI() {
        // ── Search & Sort bar ────────────────────────────────────────────────
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        topPanel.setBackground(Theme.OFF_WHITE);
        topPanel.setBorder(Theme.titledBorder("Search & Sort"));

        topPanel.add(makeLabel("Search:"));
        searchField = makeTextField(15);
        topPanel.add(searchField);

        topPanel.add(makeLabel("By:"));
        searchByCombo = makeCombo(new String[]{"All", "Code", "Name"});
        topPanel.add(searchByCombo);

        JButton searchBtn = new JButton("Search");
        Theme.styleBtn(searchBtn);
        topPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        Theme.styleBtnSecondary(clearBtn);
        topPanel.add(clearBtn);

        topPanel.add(Box.createHorizontalStrut(18));
        topPanel.add(makeLabel("Sort By:"));
        sortByCombo = makeCombo(new String[]{"Code", "Name"});
        topPanel.add(sortByCombo);

        sortOrderCombo = makeCombo(new String[]{"Ascending", "Descending"});
        topPanel.add(sortOrderCombo);

        JButton sortBtn = new JButton("Sort");
        Theme.styleBtn(sortBtn);
        topPanel.add(sortBtn);

        add(topPanel, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {"Code", "Name"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(370);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        // ── CRUD buttons ─────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnPanel.setBackground(Theme.OFF_WHITE);

        JButton addBtn    = new JButton("Add College");
        JButton editBtn   = new JButton("Edit College");
        JButton deleteBtn = new JButton("Delete College");
        JButton refreshBtn = new JButton("Refresh");

        Theme.styleBtn(addBtn);
        Theme.styleBtn(editBtn);
        Theme.styleBtnDanger(deleteBtn);
        Theme.styleBtnSecondary(refreshBtn);

        btnPanel.add(addBtn); btnPanel.add(editBtn);
        btnPanel.add(deleteBtn); btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // ── Listeners ────────────────────────────────────────────────────────
        searchBtn.addActionListener(e -> applyFilters());
        clearBtn.addActionListener(e -> { searchField.setText(""); applyFilters(); });
        sortBtn.addActionListener(e -> applyFilters());
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { applyFilters(); }
        });
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> loadData());
    }

    // ── Widget helpers ───────────────────────────────────────────────────────
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_LABEL);
        l.setForeground(Theme.BLACK);
        return l;
    }

    private JTextField makeTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(Theme.FONT_LABEL);
        tf.setForeground(Theme.BLACK);
        tf.setBackground(Theme.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)));
        return tf;
    }

    private JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(Theme.FONT_LABEL);
        cb.setForeground(Theme.BLACK);
        cb.setBackground(Theme.WHITE);
        return cb;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(Theme.ROW_SELECTED);
                    c.setForeground(Theme.BLACK);
                } else {
                    c.setBackground(row % 2 == 0 ? Theme.ROW_EVEN : Theme.ROW_ODD);
                    c.setForeground(Theme.BLACK);
                }
                return c;
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.setRowHeight(26);
        t.setFont(Theme.FONT_TABLE);
        t.setBackground(Theme.WHITE);
        t.setGridColor(Theme.BORDER_COLOR);
        t.setShowGrid(true);

        JTableHeader th = t.getTableHeader();
        th.setFont(Theme.FONT_HEADER);
        th.setBackground(Theme.MAROON);
        th.setForeground(Theme.BLACK);
        th.setOpaque(true);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.MAROON_DARK));
        return t;
    }

    // ── Data ─────────────────────────────────────────────────────────────────
    public void loadData() {
        allColleges = CSVUtil.loadColleges();
        applyFilters();
    }

    private void applyFilters() {
        String query   = searchField.getText().trim().toLowerCase();
        String searchBy = (String) searchByCombo.getSelectedItem();
        String sortBy   = (String) sortByCombo.getSelectedItem();
        boolean asc     = sortOrderCombo.getSelectedItem().equals("Ascending");

        List<College> filtered = allColleges.stream().filter(c -> {
            if (query.isEmpty()) return true;
            switch (searchBy) {
                case "Code": return c.getCode().toLowerCase().contains(query);
                case "Name": return c.getName().toLowerCase().contains(query);
                default: return c.getCode().toLowerCase().contains(query)
                             || c.getName().toLowerCase().contains(query);
            }
        }).sorted((a, b) -> {
            String va = sortBy.equals("Code") ? a.getCode() : a.getName();
            String vb = sortBy.equals("Code") ? b.getCode() : b.getName();
            return asc ? va.compareToIgnoreCase(vb) : vb.compareToIgnoreCase(va);
        }).collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (College c : filtered)
            tableModel.addRow(new Object[]{c.getCode(), c.getName()});
    }

    private College getSelectedCollege() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        String code = (String) tableModel.getValueAt(row, 0);
        return allColleges.stream().filter(c -> c.getCode().equals(code)).findFirst().orElse(null);
    }

    // ── Dialogs ──────────────────────────────────────────────────────────────
    private JDialog makeDialog(String title, int w, int h) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), title,
                                  Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.OFF_WHITE);
        return dlg;
    }

    private JPanel makeFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.OFF_WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        return p;
    }

    private JPanel makeBtnPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        p.setBackground(Theme.OFF_WHITE2);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        return p;
    }

    private void showAddDialog() {
        JDialog dlg = makeDialog("Add College", 420, 210);

        JPanel form = makeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField codeField = makeTextField(15);
        JTextField nameField = makeTextField(25);

        gbc.gridx = 0; gbc.gridy = 0; form.add(makeLabel("Code:"), gbc);
        gbc.gridx = 1; form.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(makeLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        dlg.add(form, BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save);
        Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        save.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            String name = nameField.getText().trim();
            if (!Validator.isValidCode(code)) { error(dlg, "College code cannot be empty or contain commas."); return; }
            if (!Validator.isNotEmpty(name))   { error(dlg, "College name cannot be empty."); return; }
            if (allColleges.stream().anyMatch(c -> c.getCode().equalsIgnoreCase(code))) {
                error(dlg, "College code '" + code + "' already exists."); return;
            }
            if (confirm(dlg, "Add college: " + code + " – " + name + "?")) {
                allColleges.add(new College(code, name));
                CSVUtil.saveColleges(allColleges);
                applyFilters();
                dlg.dispose();
                info(this, "College added successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void showEditDialog() {
        College sel = getSelectedCollege();
        if (sel == null) { warn(this, "Please select a college to edit."); return; }

        JDialog dlg = makeDialog("Edit College", 420, 210);

        JPanel form = makeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField codeField = makeTextField(15); codeField.setText(sel.getCode());
        JTextField nameField = makeTextField(25); nameField.setText(sel.getName());

        gbc.gridx = 0; gbc.gridy = 0; form.add(makeLabel("Code:"), gbc);
        gbc.gridx = 1; form.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(makeLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        dlg.add(form, BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save Changes");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save);
        Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        String oldCode = sel.getCode();
        save.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            String name = nameField.getText().trim();
            if (!Validator.isValidCode(code)) { error(dlg, "College code cannot be empty or contain commas."); return; }
            if (!Validator.isNotEmpty(name))   { error(dlg, "College name cannot be empty."); return; }
            if (allColleges.stream().anyMatch(c -> c.getCode().equalsIgnoreCase(code) && !c.getCode().equalsIgnoreCase(oldCode))) {
                error(dlg, "College code '" + code + "' already exists."); return;
            }
            if (confirm(dlg, "Save changes to college '" + oldCode + "'?")) {
                if (!code.equals(oldCode)) {
                    List<Program> progs = CSVUtil.loadPrograms();
                    progs.forEach(p -> { if (p.getCollegeCode().equals(oldCode)) p.setCollegeCode(code); });
                    CSVUtil.savePrograms(progs);
                }
                sel.setCode(code); sel.setName(name);
                CSVUtil.saveColleges(allColleges);
                applyFilters();
                dlg.dispose();
                info(this, "College updated successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        College sel = getSelectedCollege();
        if (sel == null) { warn(this, "Please select a college to delete."); return; }

        boolean inUse = CSVUtil.loadPrograms().stream()
            .anyMatch(p -> p.getCollegeCode().equalsIgnoreCase(sel.getCode()));
        if (inUse) {
            error(this, "Cannot delete college '" + sel.getCode()
                + "' — it is used by one or more programs.\nDelete or reassign those programs first.");
            return;
        }
        if (confirm(this, "Delete college: " + sel.getCode() + " – " + sel.getName() + "?")) {
            allColleges.remove(sel);
            CSVUtil.saveColleges(allColleges);
            applyFilters();
            info(this, "College deleted successfully.");
        }
    }

    // ── Dialog shortcuts ─────────────────────────────────────────────────────
    private void error(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private void warn(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    private void info(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}

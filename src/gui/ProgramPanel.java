package gui;

import models.College;
import models.Program;
import models.Student;
import utils.CSVUtil;
import utils.Validator;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ProgramPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchByCombo;
    private JComboBox<String> sortByCombo;
    private JComboBox<String> sortOrderCombo;
    private List<Program> allPrograms = new ArrayList<>();

    public ProgramPanel() {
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
        searchByCombo = makeCombo(new String[]{"All", "Code", "Name", "College"});
        topPanel.add(searchByCombo);

        JButton searchBtn = new JButton("Search");
        Theme.styleBtn(searchBtn);
        topPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        Theme.styleBtnSecondary(clearBtn);
        topPanel.add(clearBtn);

        topPanel.add(Box.createHorizontalStrut(18));
        topPanel.add(makeLabel("Sort By:"));
        sortByCombo = makeCombo(new String[]{"Code", "Name", "College"});
        topPanel.add(sortByCombo);
        sortOrderCombo = makeCombo(new String[]{"Ascending", "Descending"});
        topPanel.add(sortOrderCombo);

        JButton sortBtn = new JButton("Sort");
        Theme.styleBtn(sortBtn);
        topPanel.add(sortBtn);

        add(topPanel, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {"Code", "Name", "College Code"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(390);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        // ── CRUD buttons ─────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnPanel.setBackground(Theme.OFF_WHITE);

        JButton addBtn    = new JButton("Add Program");
        JButton editBtn   = new JButton("Edit Program");
        JButton deleteBtn = new JButton("Delete Program");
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
        allPrograms = CSVUtil.loadPrograms();
        applyFilters();
    }

    private void applyFilters() {
        String query    = searchField.getText().trim().toLowerCase();
        String searchBy = (String) searchByCombo.getSelectedItem();
        String sortBy   = (String) sortByCombo.getSelectedItem();
        boolean asc     = sortOrderCombo.getSelectedItem().equals("Ascending");

        List<Program> filtered = allPrograms.stream().filter(p -> {
            if (query.isEmpty()) return true;
            switch (searchBy) {
                case "Code":    return p.getCode().toLowerCase().contains(query);
                case "Name":    return p.getName().toLowerCase().contains(query);
                case "College": return p.getCollegeCode().toLowerCase().contains(query);
                default: return p.getCode().toLowerCase().contains(query)
                             || p.getName().toLowerCase().contains(query)
                             || p.getCollegeCode().toLowerCase().contains(query);
            }
        }).sorted((a, b) -> {
            String va, vb;
            switch (sortBy) {
                case "Name":    va = a.getName();        vb = b.getName();        break;
                case "College": va = a.getCollegeCode(); vb = b.getCollegeCode(); break;
                default:        va = a.getCode();        vb = b.getCode();
            }
            return asc ? va.compareToIgnoreCase(vb) : vb.compareToIgnoreCase(va);
        }).collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (Program p : filtered)
            tableModel.addRow(new Object[]{p.getCode(), p.getName(), p.getCollegeCode()});
    }

    private Program getSelectedProgram() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        String code = (String) tableModel.getValueAt(row, 0);
        return allPrograms.stream().filter(p -> p.getCode().equals(code)).findFirst().orElse(null);
    }

    private String[] getCollegeCodes() {
        return CSVUtil.loadColleges().stream().map(College::getCode).sorted().toArray(String[]::new);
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
        String[] collegeCodes = getCollegeCodes();
        if (collegeCodes.length == 0) {
            warn(this, "No colleges found. Please add a college first.");
            return;
        }
        JDialog dlg = makeDialog("Add Program", 460, 235);

        JPanel form = makeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField codeField = makeTextField(15);
        JTextField nameField = makeTextField(25);
        JComboBox<String> collegeCombo = makeCombo(collegeCodes);

        gbc.gridx = 0; gbc.gridy = 0; form.add(makeLabel("Code:"), gbc);
        gbc.gridx = 1; form.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(makeLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(makeLabel("College:"), gbc);
        gbc.gridx = 1; form.add(collegeCombo, gbc);
        dlg.add(form, BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save); Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        save.addActionListener(e -> {
            String code        = codeField.getText().trim();
            String name        = nameField.getText().trim();
            String collegeCode = (String) collegeCombo.getSelectedItem();
            if (!Validator.isValidCode(code)) { error(dlg, "Program code cannot be empty or contain commas."); return; }
            if (!Validator.isNotEmpty(name))   { error(dlg, "Program name cannot be empty."); return; }
            if (allPrograms.stream().anyMatch(p -> p.getCode().equalsIgnoreCase(code))) {
                error(dlg, "Program code '" + code + "' already exists."); return;
            }
            if (confirm(dlg, "Add program: " + code + "?")) {
                allPrograms.add(new Program(code, name, collegeCode));
                CSVUtil.savePrograms(allPrograms);
                applyFilters();
                dlg.dispose();
                info(this, "Program added successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void showEditDialog() {
        Program sel = getSelectedProgram();
        if (sel == null) { warn(this, "Please select a program to edit."); return; }

        String[] collegeCodes = getCollegeCodes();
        JDialog dlg = makeDialog("Edit Program", 460, 235);

        JPanel form = makeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField codeField = makeTextField(15); codeField.setText(sel.getCode());
        JTextField nameField = makeTextField(25); nameField.setText(sel.getName());
        JComboBox<String> collegeCombo = makeCombo(collegeCodes);
        collegeCombo.setSelectedItem(sel.getCollegeCode());

        gbc.gridx = 0; gbc.gridy = 0; form.add(makeLabel("Code:"), gbc);
        gbc.gridx = 1; form.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(makeLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(makeLabel("College:"), gbc);
        gbc.gridx = 1; form.add(collegeCombo, gbc);
        dlg.add(form, BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save Changes");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save); Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        String oldCode = sel.getCode();
        save.addActionListener(e -> {
            String code        = codeField.getText().trim();
            String name        = nameField.getText().trim();
            String collegeCode = (String) collegeCombo.getSelectedItem();
            if (!Validator.isValidCode(code)) { error(dlg, "Program code cannot be empty or contain commas."); return; }
            if (!Validator.isNotEmpty(name))   { error(dlg, "Program name cannot be empty."); return; }
            if (allPrograms.stream().anyMatch(p -> p.getCode().equalsIgnoreCase(code) && !p.getCode().equalsIgnoreCase(oldCode))) {
                error(dlg, "Program code '" + code + "' already exists."); return;
            }
            if (confirm(dlg, "Save changes to program '" + oldCode + "'?")) {
                if (!code.equals(oldCode)) {
                    List<Student> studs = CSVUtil.loadStudents();
                    studs.forEach(s -> { if (s.getProgramCode().equals(oldCode)) s.setProgramCode(code); });
                    CSVUtil.saveStudents(studs);
                }
                sel.setCode(code); sel.setName(name); sel.setCollegeCode(collegeCode);
                CSVUtil.savePrograms(allPrograms);
                applyFilters();
                dlg.dispose();
                info(this, "Program updated successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        Program sel = getSelectedProgram();
        if (sel == null) { warn(this, "Please select a program to delete."); return; }

        boolean inUse = CSVUtil.loadStudents().stream()
            .anyMatch(s -> s.getProgramCode().equalsIgnoreCase(sel.getCode()));
        if (inUse) {
            error(this, "Cannot delete program '" + sel.getCode()
                + "' — it is used by one or more students.\nDelete or reassign those students first.");
            return;
        }
        if (confirm(this, "Delete program: " + sel.getCode() + " – " + sel.getName() + "?")) {
            allPrograms.remove(sel);
            CSVUtil.savePrograms(allPrograms);
            applyFilters();
            info(this, "Program deleted successfully.");
        }
    }

    // ── Dialog shortcuts ─────────────────────────────────────────────────────
    private void error(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void warn(Component p,  String msg) { JOptionPane.showMessageDialog(p, msg, "Warning", JOptionPane.WARNING_MESSAGE); }
    private void info(Component p,  String msg) { JOptionPane.showMessageDialog(p, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}

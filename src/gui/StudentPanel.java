package gui;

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

public class StudentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchByCombo;
    private JComboBox<String> sortByCombo;
    private JComboBox<String> sortOrderCombo;
    private List<Student> allStudents = new ArrayList<>();

    public StudentPanel() {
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
        searchByCombo = makeCombo(new String[]{"All", "ID", "First Name", "Last Name", "Program", "Year", "Gender"});
        topPanel.add(searchByCombo);

        JButton searchBtn = new JButton("Search");
        Theme.styleBtn(searchBtn);
        topPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        Theme.styleBtnSecondary(clearBtn);
        topPanel.add(clearBtn);

        topPanel.add(Box.createHorizontalStrut(18));
        topPanel.add(makeLabel("Sort By:"));
        sortByCombo = makeCombo(new String[]{"ID", "First Name", "Last Name", "Program", "Year", "Gender"});
        topPanel.add(sortByCombo);
        sortOrderCombo = makeCombo(new String[]{"Ascending", "Descending"});
        topPanel.add(sortOrderCombo);

        JButton sortBtn = new JButton("Sort");
        Theme.styleBtn(sortBtn);
        topPanel.add(sortBtn);

        add(topPanel, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {"ID", "First Name", "Last Name", "Program", "Year", "Gender"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        // ── CRUD buttons ─────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnPanel.setBackground(Theme.OFF_WHITE);

        JButton addBtn    = new JButton("Add Student");
        JButton editBtn   = new JButton("Edit Student");
        JButton deleteBtn = new JButton("Delete Student");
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
        allStudents = CSVUtil.loadStudents();
        applyFilters();
    }

    private void applyFilters() {
        String query    = searchField.getText().trim().toLowerCase();
        String searchBy = (String) searchByCombo.getSelectedItem();
        String sortBy   = (String) sortByCombo.getSelectedItem();
        boolean asc     = sortOrderCombo.getSelectedItem().equals("Ascending");

        List<Student> filtered = allStudents.stream().filter(s -> {
            if (query.isEmpty()) return true;
            switch (searchBy) {
                case "ID":         return s.getId().toLowerCase().contains(query);
                case "First Name": return s.getFirstname().toLowerCase().contains(query);
                case "Last Name":  return s.getLastname().toLowerCase().contains(query);
                case "Program":    return s.getProgramCode().toLowerCase().contains(query);
                case "Year":       return String.valueOf(s.getYear()).contains(query);
                case "Gender":     return s.getGender().toLowerCase().contains(query);
                default: return s.getId().toLowerCase().contains(query)
                             || s.getFirstname().toLowerCase().contains(query)
                             || s.getLastname().toLowerCase().contains(query)
                             || s.getProgramCode().toLowerCase().contains(query)
                             || String.valueOf(s.getYear()).contains(query)
                             || s.getGender().toLowerCase().contains(query);
            }
        }).sorted((a, b) -> {
            int cmp;
            switch (sortBy) {
                case "First Name": cmp = a.getFirstname().compareToIgnoreCase(b.getFirstname()); break;
                case "Last Name":  cmp = a.getLastname().compareToIgnoreCase(b.getLastname());  break;
                case "Program":    cmp = a.getProgramCode().compareToIgnoreCase(b.getProgramCode()); break;
                case "Year":       cmp = Integer.compare(a.getYear(), b.getYear()); break;
                case "Gender":     cmp = a.getGender().compareToIgnoreCase(b.getGender()); break;
                default:           cmp = a.getId().compareToIgnoreCase(b.getId());
            }
            return asc ? cmp : -cmp;
        }).collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (Student s : filtered)
            tableModel.addRow(new Object[]{s.getId(), s.getFirstname(), s.getLastname(),
                    s.getProgramCode(), s.getYear(), s.getGender()});
    }

    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        String id = (String) tableModel.getValueAt(row, 0);
        return allStudents.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
    }

    private String[] getProgramCodes() {
        return CSVUtil.loadPrograms().stream().map(Program::getCode).sorted().toArray(String[]::new);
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

    private JPanel buildStudentForm(JTextField idField, JTextField firstField,
                                    JTextField lastField, JComboBox<String> programCombo,
                                    JComboBox<String> yearCombo, JComboBox<String> genderCombo) {
        JPanel form = makeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(makeLabel("ID (YYYY-NNNN):"), gbc);
        gbc.gridx = 1; form.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(makeLabel("First Name:"), gbc);
        gbc.gridx = 1; form.add(firstField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(makeLabel("Last Name:"), gbc);
        gbc.gridx = 1; form.add(lastField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; form.add(makeLabel("Program:"), gbc);
        gbc.gridx = 1; form.add(programCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 4; form.add(makeLabel("Year Level:"), gbc);
        gbc.gridx = 1; form.add(yearCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 5; form.add(makeLabel("Gender:"), gbc);
        gbc.gridx = 1; form.add(genderCombo, gbc);
        return form;
    }

    private void showAddDialog() {
        String[] programs = getProgramCodes();
        if (programs.length == 0) {
            warn(this, "No programs found. Please add a program first.");
            return;
        }
        JDialog dlg = makeDialog("Add Student", 440, 335);

        JTextField idField      = makeTextField(12);
        JTextField firstField   = makeTextField(15);
        JTextField lastField    = makeTextField(15);
        JComboBox<String> programCombo = makeCombo(programs);
        JComboBox<String> yearCombo    = makeCombo(new String[]{"1","2","3","4","5"});
        JComboBox<String> genderCombo  = makeCombo(new String[]{"Male","Female","Other"});

        dlg.add(buildStudentForm(idField, firstField, lastField, programCombo, yearCombo, genderCombo), BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save); Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        save.addActionListener(e -> {
            String id     = idField.getText().trim();
            String first  = firstField.getText().trim();
            String last   = lastField.getText().trim();
            String prog   = (String) programCombo.getSelectedItem();
            int    year   = Integer.parseInt((String) yearCombo.getSelectedItem());
            String gender = (String) genderCombo.getSelectedItem();

            if (!Validator.isValidStudentId(id))      { error(dlg, "Invalid ID format. Must be YYYY-NNNN (e.g. 2025-1234)."); return; }
            if (!Validator.isNotEmpty(first) || !Validator.isNotEmpty(last)) { error(dlg, "First and last name cannot be empty."); return; }
            if (allStudents.stream().anyMatch(s -> s.getId().equalsIgnoreCase(id))) {
                error(dlg, "Student ID '" + id + "' already exists."); return;
            }
            if (confirm(dlg, "Add student: " + id + " – " + first + " " + last + "?")) {
                allStudents.add(new Student(id, first, last, prog, year, gender));
                CSVUtil.saveStudents(allStudents);
                applyFilters();
                dlg.dispose();
                info(this, "Student added successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void showEditDialog() {
        Student sel = getSelectedStudent();
        if (sel == null) { warn(this, "Please select a student to edit."); return; }

        String[] programs = getProgramCodes();
        JDialog dlg = makeDialog("Edit Student", 440, 335);

        JTextField idField      = makeTextField(12);  idField.setText(sel.getId());
        JTextField firstField   = makeTextField(15);  firstField.setText(sel.getFirstname());
        JTextField lastField    = makeTextField(15);  lastField.setText(sel.getLastname());
        JComboBox<String> programCombo = makeCombo(programs);
        programCombo.setSelectedItem(sel.getProgramCode());
        JComboBox<String> yearCombo = makeCombo(new String[]{"1","2","3","4","5"});
        yearCombo.setSelectedItem(String.valueOf(sel.getYear()));
        JComboBox<String> genderCombo = makeCombo(new String[]{"Male","Female","Other"});
        genderCombo.setSelectedItem(sel.getGender());

        dlg.add(buildStudentForm(idField, firstField, lastField, programCombo, yearCombo, genderCombo), BorderLayout.CENTER);

        JPanel btnP = makeBtnPanel();
        JButton save   = new JButton("Save Changes");
        JButton cancel = new JButton("Cancel");
        Theme.styleBtn(save); Theme.styleBtnSecondary(cancel);
        btnP.add(save); btnP.add(cancel);
        dlg.add(btnP, BorderLayout.SOUTH);

        String oldId = sel.getId();
        save.addActionListener(e -> {
            String id     = idField.getText().trim();
            String first  = firstField.getText().trim();
            String last   = lastField.getText().trim();
            String prog   = (String) programCombo.getSelectedItem();
            int    year   = Integer.parseInt((String) yearCombo.getSelectedItem());
            String gender = (String) genderCombo.getSelectedItem();

            if (!Validator.isValidStudentId(id))      { error(dlg, "Invalid ID format. Must be YYYY-NNNN (e.g. 2025-1234)."); return; }
            if (!Validator.isNotEmpty(first) || !Validator.isNotEmpty(last)) { error(dlg, "First and last name cannot be empty."); return; }
            if (allStudents.stream().anyMatch(s -> s.getId().equalsIgnoreCase(id) && !s.getId().equalsIgnoreCase(oldId))) {
                error(dlg, "Student ID '" + id + "' already exists."); return;
            }
            if (confirm(dlg, "Save changes to student '" + oldId + "'?")) {
                sel.setId(id); sel.setFirstname(first); sel.setLastname(last);
                sel.setProgramCode(prog); sel.setYear(year); sel.setGender(gender);
                CSVUtil.saveStudents(allStudents);
                applyFilters();
                dlg.dispose();
                info(this, "Student updated successfully.");
            }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        Student sel = getSelectedStudent();
        if (sel == null) { warn(this, "Please select a student to delete."); return; }
        if (confirm(this, "Delete student: " + sel.getId() + " – " + sel.getFirstname() + " " + sel.getLastname() + "?")) {
            allStudents.remove(sel);
            CSVUtil.saveStudents(allStudents);
            applyFilters();
            info(this, "Student deleted successfully.");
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

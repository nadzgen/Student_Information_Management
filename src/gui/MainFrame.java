package gui;

import utils.CSVUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private CollegePanel collegePanel;
    private ProgramPanel programPanel;
    private StudentPanel studentPanel;

    public MainFrame() {

        super("Student Information Management System");
        setIconImage(Toolkit.getDefaultToolkit()
        .getImage(getClass().getResource("/students.png")));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(970, 660);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.OFF_WHITE);
        initUI();

    }

    private void initUI() {
        // ── Header bar ──────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.MAROON);
        header.setPreferredSize(new Dimension(0, 58));
        header.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JLabel title = new JLabel("Student Information Management System");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.WHITE);
        header.add(title, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // ── Tabbed pane ─────────────────────────────────────────────────────
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BOLD);
        tabbedPane.setBackground(Theme.OFF_WHITE);
        tabbedPane.setForeground(Theme.BLACK);

        // Color the tab strip background
        UIManager.put("TabbedPane.selected",           Theme.MAROON);
        UIManager.put("TabbedPane.background",         Theme.OFF_WHITE2);
        UIManager.put("TabbedPane.contentAreaColor",   Theme.OFF_WHITE);
        UIManager.put("TabbedPane.tabAreaBackground",  Theme.OFF_WHITE2);
        tabbedPane.updateUI();

        collegePanel = new CollegePanel();
        programPanel = new ProgramPanel();
        studentPanel = new StudentPanel();

        tabbedPane.addTab("  Colleges  ", collegePanel);
        tabbedPane.addTab("  Programs  ", programPanel);
        tabbedPane.addTab("  Students  ", studentPanel);

        tabbedPane.setForegroundAt(0, Theme.BLACK);
        tabbedPane.setForegroundAt(1, Theme.BLACK);
        tabbedPane.setForegroundAt(2, Theme.BLACK);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            // Selected tab text white, others black
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                tabbedPane.setForegroundAt(i, i == idx ? Theme.BLACK : Theme.BLACK);
            }
            if (idx == 0) collegePanel.loadData();
            else if (idx == 1) programPanel.loadData();
            else if (idx == 2) studentPanel.loadData();
        });
        // Initialise first tab as selected (white text)
        tabbedPane.setForegroundAt(0, Theme.WHITE);

        add(tabbedPane, BorderLayout.CENTER);

        // ── Status bar ──────────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        statusBar.setBackground(Theme.OFF_WHITE2);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));

        JLabel statusLabel = new JLabel("Data: " + new File(CSVUtil.getDataDir()).getAbsolutePath());
        statusLabel.setFont(Theme.FONT_STATUS);
        statusLabel.setForeground(Theme.DARK_GRAY);
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);
    }
}

package gui;

import java.awt.*;

public class Theme {

    // ── Core palette ────────────────────────────────────────────────────────
    public static final Color MAROON        = new Color(128,  0,  0);   // primary accent
    public static final Color MAROON_DARK   = new Color( 90,  0,  0);   // hover / pressed
    public static final Color MAROON_LIGHT  = new Color(180, 60, 60);   // secondary buttons
    public static final Color OFF_WHITE     = new Color(245, 242, 238);  // background
    public static final Color OFF_WHITE2    = new Color(235, 230, 225);  // panel / row alt
    public static final Color WHITE         = Color.WHITE;
    public static final Color BLACK         = new Color( 20,  20,  20);  // body text
    public static final Color DARK_GRAY     = new Color( 80,  80,  80);  // secondary text
    public static final Color LIGHT_GRAY    = new Color(200, 190, 185); // disabled text
    public static final Color BORDER_COLOR  = new Color(200, 190, 185);  // subtle border

    // ── Table row colors ─────────────────────────────────────────────────────
    public static final Color ROW_EVEN      = WHITE;
    public static final Color ROW_ODD       = new Color(250, 245, 243);
    public static final Color ROW_SELECTED  = new Color(200, 140, 140);  // maroon-tinted selection

    // ── Fonts ────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("SansSerif", Font.BOLD,  22);
    public static final Font FONT_SUBTITLE  = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_LABEL     = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD      = new Font("SansSerif", Font.BOLD,  13);
    public static final Font FONT_BTN       = new Font("SansSerif", Font.BOLD,  12);
    public static final Font FONT_STATUS    = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_TABLE     = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_HEADER    = new Font("SansSerif", Font.BOLD,  13);

    // ── Button factory ───────────────────────────────────────────────────────
    public static void styleBtn(javax.swing.JButton btn) {
        btn.setBackground(MAROON);
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setFont(FONT_BTN);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
    }

    public static void styleBtnDanger(javax.swing.JButton btn) {
        btn.setBackground(MAROON_DARK);
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setFont(FONT_BTN);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
    }

    public static void styleBtnSecondary(javax.swing.JButton btn) {
        btn.setBackground(WHITE);
        btn.setForeground(MAROON);
        btn.setFocusPainted(false);
        btn.setFont(FONT_BTN);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
    }

    /** Titled border in maroon. */
    public static javax.swing.border.TitledBorder titledBorder(String title) {
        javax.swing.border.TitledBorder b =
            javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(MAROON, 1), title);
        b.setTitleColor(MAROON);
        b.setTitleFont(FONT_BOLD);
        return b;
    }
}

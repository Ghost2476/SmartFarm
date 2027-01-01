package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.metal.MetalLookAndFeel;

// Colors, fonts and button style shared by every window
public class Theme {
    public static final Color DEEP = new Color(15, 80, 64);
    public static final Color TEAL = new Color(31, 122, 108);
    public static final Color LEAF = new Color(111, 168, 31);
    public static final Color CREAM = new Color(253, 247, 234);   // logo background
    public static final Color LINE = new Color(221, 220, 205);
    public static final Color ALERT = new Color(176, 79, 48);
    public static final Color WARN = new Color(179, 124, 24);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            // keep the default look
        }
        for (String k : new String[] { "Label", "TextField", "ComboBox", "Table",
                "Menu", "MenuItem", "OptionPane", "CheckBox", "Spinner" }) {
            UIManager.put(k + ".font", new FontUIResource(font(Font.PLAIN, 13)));
        }
        for (String k : new String[] { "Panel", "OptionPane", "MenuBar", "Menu",
                "MenuItem", "Viewport", "ScrollPane", "CheckBox" }) {
            UIManager.put(k + ".background", new ColorUIResource(CREAM));
        }
        UIManager.put("Button.font", new FontUIResource(font(Font.BOLD, 13)));
        UIManager.put("ButtonUI", FlatButton.class.getName());
        UIManager.put("Table.gridColor", new ColorUIResource(LINE));
        UIManager.put("Table.alternateRowColor", new Color(241, 244, 232));
        UIManager.put("Table.selectionBackground", new ColorUIResource(new Color(207, 227, 177)));
        UIManager.put("TableHeader.background", new ColorUIResource(CREAM));
        UIManager.put("TableHeader.foreground", new ColorUIResource(DEEP));
        UIManager.put("TableHeader.font", new FontUIResource(font(Font.BOLD, 13)));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createLineBorder(LINE)));
    }

    // Flat rounded button; "nav" buttons belong to the dark sidebar
    public static class FlatButton extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) {
            return new FlatButton();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            boolean nav = b.getClientProperty("nav") != null;
            boolean over = b.getModel().isRollover() || b.isFocusOwner();
            Color fill = nav ? (b.isSelected() ? DEEP : over ? new Color(226, 237, 204) : CREAM)
                             : (!b.isEnabled() ? Color.GRAY : over ? DEEP : TEAL);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
            g2.dispose();
            Color text = nav && !b.isSelected() ? DEEP : Color.WHITE;
            if (!text.equals(b.getForeground())) {
                b.setForeground(text);
            }
            super.paint(g, c);
        }

        @Override
        protected void paintFocus(Graphics g, AbstractButton b, Rectangle v, Rectangle t, Rectangle i) {
        }
    }
}

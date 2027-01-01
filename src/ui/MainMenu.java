package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import util.DatabaseManager;

public class MainMenu extends JFrame implements ActionListener {

    private CardLayout cardLayout = new CardLayout();
    private JPanel cards = new JPanel(cardLayout);     // the centre area
    private DashboardPanel dashboard = new DashboardPanel();

    public MainMenu() {
        super("SmartFarm - Irrigation Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1250, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ----- NORTH: header -----
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(Theme.DEEP);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.LEAF));
        JLabel title = new JLabel("  Irrigation Manager");
        title.setForeground(Color.WHITE);
        title.setFont(Theme.font(Font.BOLD, 24));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ----- WEST: sidebar with navigation buttons -----
        Color sidebarColor = Theme.CREAM;
        // The original logo, only scaled (run the app from the project folder)
        Image logo = new ImageIcon("assets/logo.png").getImage();
        setIconImage(logo);
        JPanel nav = new JPanel(new GridLayout(0, 1, 5, 5));
        nav.setBackground(sidebarColor);
        String[] names = { "Dashboard", "Parcels", "Irrigation",
                           "Crops", "Water tanks", "Valves" };
        for (String name : names) {
            JButton b = new JButton(name);
            b.putClientProperty("nav", true);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setSelected(name.equals("Dashboard"));
            b.addActionListener(this);
            nav.add(b);
        }
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(sidebarColor);
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));
        sidebar.setPreferredSize(new Dimension(240, 0));
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setBackground(sidebarColor);
        top.add(new JLabel(new ImageIcon(
                logo.getScaledInstance(220, 147, Image.SCALE_SMOOTH))), BorderLayout.NORTH);
        top.add(nav, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);     // keeps everything at the top
        add(sidebar, BorderLayout.WEST);

        // ----- CENTER: the cards (one per screen) -----
        cards.add(dashboard, "Dashboard");
        add(cards, BorderLayout.CENTER);

        // ----- Menu bar: File > Exit -----
        JMenuBar mb = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(
                KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(this);
        fileMenu.add(exitItem);
        mb.add(fileMenu);
        setJMenuBar(mb);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("Dashboard")) {
            dashboard.refresh();                    // always show fresh data
            cardLayout.show(cards, "Dashboard");
        } else if (command.equals("Parcels")) {
            new ParcelFrame();                      // temporary: old window
        } else if (command.equals("Irrigation")) {
            new IrrigationFrame();                  // temporary: old window
        } else if (command.equals("Crops")) {
            new CropFrame();                        // temporary: old window
        } else if (command.equals("Water tanks")) {
            new WaterTankFrame();                   // temporary: old window
        } else if (command.equals("Valves")) {
            new ValveFrame();                       // temporary: old window
        } else if (command.equals("Exit")) {
            DatabaseManager.closeConnection();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        Theme.install();                  // before creating any window
        new MainMenu();
    }
}
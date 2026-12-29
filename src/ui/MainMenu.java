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
        header.setBackground(new Color(27, 94, 32));
        JLabel title = new JLabel("  SmartFarm - Irrigation Manager");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ----- WEST: sidebar with navigation buttons -----
        Color sidebarColor = new Color(232, 245, 233);
        JPanel nav = new JPanel(new GridLayout(0, 1, 5, 5));
        nav.setBackground(sidebarColor);
        String[] names = { "Dashboard", "Parcels", "Irrigation",
                           "Crops", "Water tanks", "Valves" };
        for (String name : names) {
            JButton b = new JButton(name);
            b.addActionListener(this);
            nav.add(b);
        }
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(170, 0));
        sidebar.add(nav, BorderLayout.NORTH);     // keeps the buttons at the top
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
        // Nimbus look and feel: must be set BEFORE creating any window
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is unavailable, Swing keeps its default look
        }
        new MainMenu();
    }
}
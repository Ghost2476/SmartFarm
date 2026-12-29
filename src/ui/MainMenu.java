package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import util.DatabaseManager;

public class MainMenu extends JFrame implements ActionListener {

    public MainMenu() {
        super("SmartFarm - Irrigation Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(600, 400));
        setLocationRelativeTo(null);

        JPanel p = (JPanel) getContentPane();
        p.setLayout(new BorderLayout());
        p.add(new JLabel("Welcome to SmartFarm - use the menus above",
                         SwingConstants.CENTER), BorderLayout.CENTER);

        JMenuBar mb = new JMenuBar();

        // ----- Dashboard menu -----
        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic('V');
        JMenuItem dashItem = new JMenuItem("Dashboard");
        dashItem.setAccelerator(KeyStroke.getKeyStroke(
                KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        dashItem.addActionListener(this);
        viewMenu.add(dashItem);
        mb.add(viewMenu);

        // ----- Manage menu -----
        JMenu manageMenu = new JMenu("Manage");
        manageMenu.setMnemonic('M');

        String[] items = { "Parcels", "Irrigation", "Crops", "Water tanks", "Valves" };
        for (String name : items) {
            JMenuItem item = new JMenuItem(name);
            item.addActionListener(this);
            manageMenu.add(item);
        }
        mb.add(manageMenu);

        // ----- File menu -----
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(
                KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(this);
        fileMenu.add(exitItem);
        mb.add(fileMenu);

        setJMenuBar(mb);
        pack();
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("Dashboard")) {
            new DashboardFrame();
        } else if (command.equals("Parcels")) {
            new ParcelFrame();
        } else if (command.equals("Irrigation")) {
            new IrrigationFrame();
        } else if (command.equals("Crops")) {
            new CropFrame();
        } else if (command.equals("Water tanks")) {
            new WaterTankFrame();
        } else if (command.equals("Valves")) {
            new ValveFrame();
        } else if (command.equals("Exit")) {
            DatabaseManager.closeConnection();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new MainMenu();
    }
}
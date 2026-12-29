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
        p.add(new JLabel("Welcome to SmartFarm - use the Manage menu",
                         SwingConstants.CENTER), BorderLayout.CENTER);

        JMenuBar mb = new JMenuBar();

        // ----- Manage menu -----
        JMenu manageMenu = new JMenu("Manage");
        manageMenu.setMnemonic('M');

        JMenuItem parcelItem = new JMenuItem("Parcels");
        parcelItem.addActionListener(this);
        manageMenu.add(parcelItem);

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

        if (command.equals("Parcels")) {
            new ParcelFrame();
        } else if (command.equals("Exit")) {
            DatabaseManager.closeConnection();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new MainMenu();
    }
}
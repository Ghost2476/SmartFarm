package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

import dao.IrrigationEventDAO;
import dao.ParcelDAO;
import dao.StatsDAO;
import dao.WaterTankDAO;
import model.IrrigationEvent;
import model.Parcel;
import model.WaterTank;

// Dashboard: counts, alerts, recent events and statistics
public class DashboardFrame extends JFrame implements ActionListener {

    private StatsDAO statsDAO = new StatsDAO();
    private ParcelDAO parcelDAO = new ParcelDAO();
    private IrrigationEventDAO eventDAO = new IrrigationEventDAO();
    private WaterTankDAO tankDAO = new WaterTankDAO();

    private JLabel lblCounts, lblTanks;
    private JTextArea areaAlerts, areaRecent, areaByCrop, areaByParcel;
    private JButton btnRefresh;

    public DashboardFrame() {
        setTitle("Dashboard");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- NORTH: counts, tank levels, refresh -----
        lblCounts = new JLabel(" ");
        lblTanks = new JLabel(" ");
        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(this);

        JPanel north = new JPanel(new GridLayout(3, 1));
        north.add(lblCounts);
        north.add(lblTanks);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(btnRefresh);
        north.add(btnPanel);
        add(north, BorderLayout.NORTH);

        // ----- CENTER: four blocks in a 2x2 grid -----
        areaAlerts = new JTextArea();
        areaRecent = new JTextArea();
        areaByCrop = new JTextArea();
        areaByParcel = new JTextArea();
        JTextArea[] areas = { areaAlerts, areaRecent, areaByCrop, areaByParcel };
        for (JTextArea a : areas) {
            a.setEditable(false);
        }

        JPanel center = new JPanel(new GridLayout(2, 2, 10, 10));
        center.add(block("Parcels below their moisture threshold (to irrigate)", areaAlerts));
        center.add(block("Recent irrigation events", areaRecent));
        center.add(block("Water used by crop", areaByCrop));
        center.add(block("Water used by parcel", areaByParcel));
        add(center, BorderLayout.CENTER);

        load();
        setVisible(true);
    }

    // A title label above a scrollable text area
    private JPanel block(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRefresh) {
            load();
        }
    }

    // Reads everything from the database and fills the screen
    private void load() {
        try {
            lblCounts.setText("Parcels: " + statsDAO.countParcels()
                + "   |   Crops: " + statsDAO.countCrops()
                + "   |   Tanks: " + statsDAO.countTanks()
                + "   |   Valves: " + statsDAO.countValves()
                + "   |   Irrigation events: " + statsDAO.countEvents()
                + "   |   Total water used: " + statsDAO.totalWaterUsed() + " L");

            StringBuilder sb = new StringBuilder("Tank levels:   ");
            for (WaterTank t : tankDAO.findAll()) {
                sb.append(t).append("     ");
            }
            lblTanks.setText(sb.toString());

            areaAlerts.setText("");
            for (Parcel p : parcelDAO.findBelowThreshold()) {
                areaAlerts.append(p + "\n");
            }

            areaRecent.setText("");
            for (IrrigationEvent ev : eventDAO.findRecent(5)) {
                areaRecent.append(ev + "\n");
            }

            areaByCrop.setText("");
            for (String line : statsDAO.waterByCrop()) {
                areaByCrop.append(line + "\n");
            }

            areaByParcel.setText("");
            for (String line : statsDAO.waterByParcel()) {
                areaByParcel.append(line + "\n");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
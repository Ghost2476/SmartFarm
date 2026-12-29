package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import javax.swing.*;

import dao.IrrigationEventDAO;
import dao.ParcelDAO;
import dao.WaterTankDAO;
import model.IrrigationEvent;
import model.Parcel;
import model.WaterTank;
import util.IrrigationException;

// Window to record irrigations and see the history
public class IrrigationFrame extends JFrame implements ActionListener {

    private IrrigationEventDAO eventDAO = new IrrigationEventDAO();
    private ParcelDAO parcelDAO = new ParcelDAO();
    private WaterTankDAO tankDAO = new WaterTankDAO();

    // Search bar
    private JTextField txtSearch;
    private JButton btnSearch, btnShowAll;

    // History list
    private JList<IrrigationEvent> eventList;

    // Form
    private JComboBox<Parcel> cmbParcel;
    private JTextField txtStart, txtEnd, txtWater;
    private JButton btnIrrigate, btnClear;

    // Tank levels shown at the bottom
    private JLabel lblTanks;

    public IrrigationFrame() {
        setTitle("Irrigation");
        setSize(1100, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- NORTH: search by parcel -----
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show all");
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("Parcel code or name:"));
        north.add(txtSearch);
        north.add(btnSearch);
        north.add(btnShowAll);
        add(north, BorderLayout.NORTH);

        // ----- CENTER: history -----
        eventList = new JList<>();
        add(new JScrollPane(eventList), BorderLayout.CENTER);

        // ----- EAST: form -----
        cmbParcel = new JComboBox<>();
        txtStart = new JTextField();
        txtEnd = new JTextField();
        txtWater = new JTextField();
        btnIrrigate = new JButton("Irrigate");
        btnClear = new JButton("Clear");

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.add(new JLabel("Parcel:"));            form.add(cmbParcel);
        form.add(new JLabel("Start (yyyy-MM-dd HH:mm):")); form.add(txtStart);
        form.add(new JLabel("End (yyyy-MM-dd HH:mm):"));   form.add(txtEnd);
        form.add(new JLabel("Water (L):"));         form.add(txtWater);
        form.add(btnIrrigate);                      form.add(btnClear);
        form.setPreferredSize(new Dimension(450, 220));

        JPanel east = new JPanel(new FlowLayout(FlowLayout.LEFT));
        east.add(form);
        add(east, BorderLayout.EAST);

        // ----- SOUTH: tank levels -----
        lblTanks = new JLabel(" ");
        add(lblTanks, BorderLayout.SOUTH);

        // ----- Listeners -----
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);
        btnIrrigate.addActionListener(this);
        btnClear.addActionListener(this);

        // ----- Load data -----
        try {
            for (Parcel p : parcelDAO.findAll()) {
                cmbParcel.addItem(p);
            }
            refreshAll();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }

        setVisible(true);
    }

    // Reloads the history list and the tank levels
    private void refreshAll() throws SQLException {
        showEvents(eventDAO.findAll());

        StringBuilder sb = new StringBuilder("Tank levels:   ");
        for (WaterTank t : tankDAO.findAll()) {
            sb.append(t).append("     ");
        }
        lblTanks.setText(sb.toString());
    }

    private void showEvents(List<IrrigationEvent> events) {
        eventList.setListData(events.toArray(new IrrigationEvent[0]));
    }

    // ==================== EVENT HANDLING ====================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnIrrigate) {
            irrigate();
        } else if (e.getSource() == btnSearch) {
            search();
        } else if (e.getSource() == btnShowAll) {
            txtSearch.setText("");
            try {
                refreshAll();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else if (e.getSource() == btnClear) {
            clearFields();
        }
    }

    private void search() {
        try {
            showEvents(eventDAO.searchByParcel(txtSearch.getText().trim()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Turns "2026-12-30 06:00" into a Timestamp (adds the seconds)
    private Timestamp parseTime(String text) {
        text = text.trim();
        if (text.length() == 16) {
            text = text + ":00";
        }
        return Timestamp.valueOf(text);   // throws IllegalArgumentException if invalid
    }

    // ==================== IRRIGATE ====================
    private void irrigate() {
        // ----- Input validation -----
        Parcel parcel = (Parcel) cmbParcel.getSelectedItem();
        if (parcel == null) {
            JOptionPane.showMessageDialog(this, "Choose a parcel!");
            return;
        }
        if (txtStart.getText().trim().isEmpty() || txtEnd.getText().trim().isEmpty()
                || txtWater.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        Timestamp start;
        Timestamp end;
        int water;
        try {
            start = parseTime(txtStart.getText());
            end = parseTime(txtEnd.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid date. Use the format yyyy-MM-dd HH:mm (example: 2026-12-30 06:00)");
            return;
        }
        try {
            water = Integer.parseInt(txtWater.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Water must be a whole number of liters!");
            return;
        }

        // ----- Call the DAO (transaction + business rules) -----
        IrrigationEvent ev = new IrrigationEvent(0, parcel.getId(), 0, start, end, water);
        try {
            eventDAO.addIrrigation(ev);
            JOptionPane.showMessageDialog(this, "Irrigation recorded successfully!");
            clearFields();
            refreshAll();
        } catch (IrrigationException ex) {
            // A business rule was broken: warning message for the user
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Rule violated", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            // Technical problem
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtStart.setText("");
        txtEnd.setText("");
        txtWater.setText("");
        if (cmbParcel.getItemCount() > 0) {
            cmbParcel.setSelectedIndex(0);
        }
    }
}
package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

import dao.WaterTankDAO;
import model.WaterTank;

// Window to manage water tanks (use Update to refill a tank)
public class WaterTankFrame extends JFrame implements ActionListener {

    private WaterTankDAO tankDAO = new WaterTankDAO();

    private JTextField txtCode, txtCapacity, txtLevel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnLoad;
    private JList<WaterTank> tankList;

    public WaterTankFrame() {
        setTitle("Water tanks");
        setSize(850, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        tankList = new JList<>();
        add(new JScrollPane(tankList), BorderLayout.CENTER);

        txtCode = new JTextField();
        txtCapacity = new JTextField();
        txtLevel = new JTextField();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update / Refill");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnLoad = new JButton("Load selected");

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.add(new JLabel("Code:"));            form.add(txtCode);
        form.add(new JLabel("Capacity (L):"));    form.add(txtCapacity);
        form.add(new JLabel("Current level (L):")); form.add(txtLevel);
        form.add(btnAdd);    form.add(btnUpdate);
        form.add(btnDelete); form.add(btnClear);
        form.add(btnLoad);   form.add(new JLabel(""));
        form.setPreferredSize(new Dimension(380, 240));
        JPanel east = new JPanel(new FlowLayout(FlowLayout.LEFT));
        east.add(form);
        add(east, BorderLayout.EAST);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnLoad.addActionListener(this);

        refresh();
        setVisible(true);
    }

    private void refresh() {
        try {
            List<WaterTank> tanks = tankDAO.findAll();
            tankList.setListData(tanks.toArray(new WaterTank[0]));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addTank();
        } else if (e.getSource() == btnUpdate) {
            updateTank();
        } else if (e.getSource() == btnDelete) {
            deleteTank();
        } else if (e.getSource() == btnLoad) {
            loadSelected();
        } else if (e.getSource() == btnClear) {
            clearFields();
        }
    }

    private WaterTank readForm() {
        String code = txtCode.getText().trim();
        if (code.isEmpty() || txtCapacity.getText().trim().isEmpty()
                || txtLevel.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return null;
        }
        int capacity;
        int level;
        try {
            capacity = Integer.parseInt(txtCapacity.getText().trim());
            level = Integer.parseInt(txtLevel.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacity and level must be whole numbers!");
            return null;
        }
        if (capacity <= 0) {
            JOptionPane.showMessageDialog(this, "Capacity must be greater than 0!");
            return null;
        }
        if (level < 0 || level > capacity) {
            JOptionPane.showMessageDialog(this,
                "Level must be between 0 and the capacity (" + capacity + " L)!");
            return null;
        }
        return new WaterTank(0, code, capacity, level);
    }

    private void addTank() {
        WaterTank t = readForm();
        if (t == null) {
            return;
        }
        try {
            if (tankDAO.findByCode(t.getCode()) != null) {
                JOptionPane.showMessageDialog(this, "This tank code already exists!");
                return;
            }
            if (tankDAO.add(t)) {
                JOptionPane.showMessageDialog(this, "Tank added successfully!");
                clearFields();
                refresh();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateTank() {
        WaterTank t = readForm();
        if (t == null) {
            return;
        }
        try {
            if (tankDAO.update(t)) {
                JOptionPane.showMessageDialog(this, "Tank updated successfully!");
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "No tank updated. Check the code.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteTank() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load or type a tank code first!");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
            "Do you want to delete tank " + code + "?", "Confirmation",
            JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (tankDAO.delete(code)) {
                JOptionPane.showMessageDialog(this, "Tank deleted successfully!");
                clearFields();
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Tank not found!");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("foreign key")) {
                JOptionPane.showMessageDialog(this, "Cannot delete: valves use this tank.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadSelected() {
        WaterTank t = tankList.getSelectedValue();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Select a tank in the list first!");
            return;
        }
        txtCode.setText(t.getCode());
        txtCode.setEditable(false);
        txtCapacity.setText(String.valueOf(t.getCapacityL()));
        txtLevel.setText(String.valueOf(t.getLevelL()));
    }

    private void clearFields() {
        txtCode.setText("");
        txtCode.setEditable(true);
        txtCapacity.setText("");
        txtLevel.setText("");
    }
}
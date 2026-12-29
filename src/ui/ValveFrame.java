package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

import dao.ValveDAO;
import dao.WaterTankDAO;
import model.Valve;
import model.WaterTank;

// Window to manage valves (each valve belongs to one tank)
public class ValveFrame extends JFrame implements ActionListener {

    private ValveDAO valveDAO = new ValveDAO();
    private WaterTankDAO tankDAO = new WaterTankDAO();

    private JTextField txtCode;
    private JComboBox<WaterTank> cmbTank;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnLoad;
    private JList<Valve> valveList;

    public ValveFrame() {
        setTitle("Valves");
        setSize(800, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        valveList = new JList<>();
        add(new JScrollPane(valveList), BorderLayout.CENTER);

        txtCode = new JTextField();
        cmbTank = new JComboBox<>();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnLoad = new JButton("Load selected");

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("Code:"));  form.add(txtCode);
        form.add(new JLabel("Tank:"));  form.add(cmbTank);
        form.add(btnAdd);    form.add(btnUpdate);
        form.add(btnDelete); form.add(btnClear);
        form.add(btnLoad);   form.add(new JLabel(""));
        form.setPreferredSize(new Dimension(360, 200));
        JPanel east = new JPanel(new FlowLayout(FlowLayout.LEFT));
        east.add(form);
        add(east, BorderLayout.EAST);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnLoad.addActionListener(this);

        try {
            for (WaterTank t : tankDAO.findAll()) {
                cmbTank.addItem(t);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
        refresh();
        setVisible(true);
    }

    private void refresh() {
        try {
            List<Valve> valves = valveDAO.findAll();
            valveList.setListData(valves.toArray(new Valve[0]));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addValve();
        } else if (e.getSource() == btnUpdate) {
            updateValve();
        } else if (e.getSource() == btnDelete) {
            deleteValve();
        } else if (e.getSource() == btnLoad) {
            loadSelected();
        } else if (e.getSource() == btnClear) {
            clearFields();
        }
    }

    private Valve readForm() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The valve code is required!");
            return null;
        }
        WaterTank tank = (WaterTank) cmbTank.getSelectedItem();
        if (tank == null) {
            JOptionPane.showMessageDialog(this, "Create a tank first!");
            return null;
        }
        return new Valve(0, code, tank.getId());
    }

    private void addValve() {
        Valve v = readForm();
        if (v == null) {
            return;
        }
        try {
            if (valveDAO.findByCode(v.getCode()) != null) {
                JOptionPane.showMessageDialog(this, "This valve code already exists!");
                return;
            }
            if (valveDAO.add(v)) {
                JOptionPane.showMessageDialog(this, "Valve added successfully!");
                clearFields();
                refresh();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateValve() {
        Valve v = readForm();
        if (v == null) {
            return;
        }
        try {
            if (valveDAO.update(v)) {
                JOptionPane.showMessageDialog(this, "Valve updated successfully!");
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "No valve updated. Check the code.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteValve() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load or type a valve code first!");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
            "Do you want to delete valve " + code + "?", "Confirmation",
            JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (valveDAO.delete(code)) {
                JOptionPane.showMessageDialog(this, "Valve deleted successfully!");
                clearFields();
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Valve not found!");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("foreign key")) {
                JOptionPane.showMessageDialog(this,
                    "Cannot delete: parcels or irrigation events use this valve.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadSelected() {
        Valve v = valveList.getSelectedValue();
        if (v == null) {
            JOptionPane.showMessageDialog(this, "Select a valve in the list first!");
            return;
        }
        txtCode.setText(v.getCode());
        txtCode.setEditable(false);
        for (int i = 0; i < cmbTank.getItemCount(); i++) {
            if (cmbTank.getItemAt(i).getId() == v.getTankId()) {
                cmbTank.setSelectedIndex(i);
            }
        }
    }

    private void clearFields() {
        txtCode.setText("");
        txtCode.setEditable(true);
        if (cmbTank.getItemCount() > 0) {
            cmbTank.setSelectedIndex(0);
        }
    }
}
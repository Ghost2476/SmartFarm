package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

import dao.CropDAO;
import dao.ParcelDAO;
import dao.ValveDAO;
import model.Crop;
import model.Parcel;
import model.Valve;

// Window to manage parcels: list, search, add, update, delete
public class ParcelFrame extends JFrame implements ActionListener {

    // DAOs: the only way this window reaches the database
    private ParcelDAO parcelDAO = new ParcelDAO();
    private CropDAO cropDAO = new CropDAO();
    private ValveDAO valveDAO = new ValveDAO();

    // Search components
    private JTextField txtSearch;
    private JComboBox<Crop> cmbFilterCrop;
    private JButton btnSearch, btnShowAll;

    // List of parcels
    private JList<Parcel> parcelList;

    // Form components
    private JTextField txtCode, txtName, txtArea, txtMoisture, txtMinMoisture;
    private JComboBox<Crop> cmbCrop;
    private JComboBox<Valve> cmbValve;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnLoad;

    public ParcelFrame() {
        setTitle("Parcels");
        setSize(1050, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- NORTH: search bar -----
        txtSearch = new JTextField(15);
        cmbFilterCrop = new JComboBox<>();
        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show all");

        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("Code or name:"));
        north.add(txtSearch);
        north.add(new JLabel("Crop:"));
        north.add(cmbFilterCrop);
        north.add(btnSearch);
        north.add(btnShowAll);
        add(north, BorderLayout.NORTH);

        // ----- CENTER: list inside a scroll pane -----
        parcelList = new JList<>();
        parcelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(parcelList), BorderLayout.CENTER);

        // ----- EAST: form -----
        txtCode = new JTextField();
        txtName = new JTextField();
        txtArea = new JTextField();
        txtMoisture = new JTextField();
        txtMinMoisture = new JTextField();
        cmbCrop = new JComboBox<>();
        cmbValve = new JComboBox<>();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnLoad = new JButton("Load selected");

        JPanel form = new JPanel(new GridLayout(10, 2, 5, 5));
        form.add(new JLabel("Code:"));          form.add(txtCode);
        form.add(new JLabel("Name:"));          form.add(txtName);
        form.add(new JLabel("Area (m2):"));     form.add(txtArea);
        form.add(new JLabel("Crop:"));          form.add(cmbCrop);
        form.add(new JLabel("Valve:"));         form.add(cmbValve);
        form.add(new JLabel("Moisture (%):"));  form.add(txtMoisture);
        form.add(new JLabel("Min moisture (%):")); form.add(txtMinMoisture);
        form.add(btnAdd);    form.add(btnUpdate);
        form.add(btnDelete); form.add(btnClear);
        form.add(btnLoad);   form.add(new JLabel(""));
        form.setPreferredSize(new Dimension(380, 300));
        add(form, BorderLayout.EAST);

        // ----- Register listeners: this class handles all button clicks -----
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnLoad.addActionListener(this);

        // ----- Fill combo boxes and list from the database -----
        try {
            cmbFilterCrop.addItem(new Crop(0, "All crops", 0));
            for (Crop c : cropDAO.findAll()) {
                cmbFilterCrop.addItem(c);
                cmbCrop.addItem(c);
            }
            for (Valve v : valveDAO.findAll()) {
                cmbValve.addItem(v);
            }
            refreshList(parcelDAO.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }

        setVisible(true);
    }

    // Puts a list of parcels into the JList
    private void refreshList(List<Parcel> parcels) {
        parcelList.setListData(parcels.toArray(new Parcel[0]));
    }

    // ==================== EVENT HANDLING ====================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            search();
        } else if (e.getSource() == btnShowAll) {
            txtSearch.setText("");
            cmbFilterCrop.setSelectedIndex(0);
            search();
        } else if (e.getSource() == btnAdd) {
            addParcel();
        } else if (e.getSource() == btnUpdate) {
            updateParcel();
        } else if (e.getSource() == btnDelete) {
            deleteParcel();
        } else if (e.getSource() == btnLoad) {
            loadSelected();
        } else if (e.getSource() == btnClear) {
            clearFields();
        }
    }

    // ==================== SEARCH ====================
    private void search() {
        try {
            Crop crop = (Crop) cmbFilterCrop.getSelectedItem();
            refreshList(parcelDAO.search(txtSearch.getText().trim(), crop.getId()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ==================== INPUT VALIDATION ====================
    // Reads the form and returns a Parcel, or null if something is invalid
    private Parcel readForm() {
        String code = txtCode.getText().trim();
        String name = txtName.getText().trim();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Code and name are required!");
            return null;
        }
        if (cmbCrop.getSelectedItem() == null || cmbValve.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Choose a crop and a valve!");
            return null;
        }

        double area;
        int moisture;
        int minMoisture;
        try {
            area = Double.parseDouble(txtArea.getText().trim());
            moisture = Integer.parseInt(txtMoisture.getText().trim());
            minMoisture = Integer.parseInt(txtMinMoisture.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Area, moisture and min moisture must be numbers!");
            return null;
        }

        if (area <= 0) {
            JOptionPane.showMessageDialog(this, "Area must be greater than 0!");
            return null;
        }
        if (moisture < 0 || moisture > 100 || minMoisture < 0 || minMoisture > 100) {
            JOptionPane.showMessageDialog(this, "Moisture values must be between 0 and 100!");
            return null;
        }

        Crop crop = (Crop) cmbCrop.getSelectedItem();
        Valve valve = (Valve) cmbValve.getSelectedItem();
        return new Parcel(0, code, name, area, crop.getId(), valve.getId(),
                          moisture, minMoisture);
    }

    // ==================== ADD ====================
    private void addParcel() {
        Parcel p = readForm();
        if (p == null) {
            return;
        }
        try {
            // Business rule: unique code
            if (parcelDAO.findByCode(p.getCode()) != null) {
                JOptionPane.showMessageDialog(this, "This parcel code already exists!");
                return;
            }
            if (parcelDAO.add(p)) {
                JOptionPane.showMessageDialog(this, "Parcel added successfully!");
                clearFields();
                refreshList(parcelDAO.findAll());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ==================== UPDATE ====================
    private void updateParcel() {
        Parcel p = readForm();
        if (p == null) {
            return;
        }
        try {
            if (parcelDAO.update(p)) {
                JOptionPane.showMessageDialog(this, "Parcel updated successfully!");
                refreshList(parcelDAO.findAll());
            } else {
                JOptionPane.showMessageDialog(this, "No parcel updated. Check the code.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ==================== DELETE ====================
    private void deleteParcel() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load or type a parcel code first!");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
            "Do you want to delete parcel " + code + "?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (parcelDAO.delete(code)) {
                JOptionPane.showMessageDialog(this, "Parcel deleted successfully!");
                clearFields();
                refreshList(parcelDAO.findAll());
            } else {
                JOptionPane.showMessageDialog(this, "Parcel not found!");
            }
        } catch (SQLException ex) {
            // A foreign key blocks deletion when irrigation events reference the parcel
            if (ex.getMessage().toLowerCase().contains("foreign key")) {
                JOptionPane.showMessageDialog(this,
                    "Cannot delete: this parcel has irrigation events.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    // ==================== LOAD SELECTED ROW INTO THE FORM ====================
    private void loadSelected() {
        Parcel p = parcelList.getSelectedValue();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Select a parcel in the list first!");
            return;
        }
        txtCode.setText(p.getCode());
        txtCode.setEditable(false);          // the code is the key: not editable
        txtName.setText(p.getName());
        txtArea.setText(String.valueOf(p.getAreaM2()));
        txtMoisture.setText(String.valueOf(p.getMoisture()));
        txtMinMoisture.setText(String.valueOf(p.getMinMoisture()));
        for (int i = 0; i < cmbCrop.getItemCount(); i++) {
            if (cmbCrop.getItemAt(i).getId() == p.getCropId()) {
                cmbCrop.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < cmbValve.getItemCount(); i++) {
            if (cmbValve.getItemAt(i).getId() == p.getValveId()) {
                cmbValve.setSelectedIndex(i);
            }
        }
    }

    // ==================== CLEAR ====================
    private void clearFields() {
        txtCode.setText("");
        txtCode.setEditable(true);
        txtName.setText("");
        txtArea.setText("");
        txtMoisture.setText("");
        txtMinMoisture.setText("");
        if (cmbCrop.getItemCount() > 0) {
            cmbCrop.setSelectedIndex(0);
        }
        if (cmbValve.getItemCount() > 0) {
            cmbValve.setSelectedIndex(0);
        }
    }
}
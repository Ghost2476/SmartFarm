package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

import dao.CropDAO;
import model.Crop;

// Window to manage crops: list, search, add, update, delete
public class CropFrame extends JFrame implements ActionListener {

    private CropDAO cropDAO = new CropDAO();

    private JTextField txtSearch, txtName, txtNeed;
    private JButton btnSearch, btnShowAll, btnAdd, btnUpdate, btnDelete, btnClear, btnLoad;
    private JList<Crop> cropList;
    private int selectedId = 0;     // id of the crop loaded in the form (0 = none)

    public CropFrame() {
        setTitle("Crops");
        setSize(850, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- NORTH: search -----
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show all");
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("Crop name:"));
        north.add(txtSearch);
        north.add(btnSearch);
        north.add(btnShowAll);
        add(north, BorderLayout.NORTH);

        // ----- CENTER: list -----
        cropList = new JList<>();
        add(new JScrollPane(cropList), BorderLayout.CENTER);

        // ----- EAST: form -----
        txtName = new JTextField();
        txtNeed = new JTextField();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnLoad = new JButton("Load selected");

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("Name:"));            form.add(txtName);
        form.add(new JLabel("Daily need (L):"));  form.add(txtNeed);
        form.add(btnAdd);    form.add(btnUpdate);
        form.add(btnDelete); form.add(btnClear);
        form.add(btnLoad);   form.add(new JLabel(""));
        form.setPreferredSize(new Dimension(340, 200));
        JPanel east = new JPanel(new FlowLayout(FlowLayout.LEFT));
        east.add(form);
        add(east, BorderLayout.EAST);

        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnLoad.addActionListener(this);

        refresh("");
        setVisible(true);
    }

    private void refresh(String keyword) {
        try {
            List<Crop> crops = cropDAO.search(keyword);
            cropList.setListData(crops.toArray(new Crop[0]));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            refresh(txtSearch.getText().trim());
        } else if (e.getSource() == btnShowAll) {
            txtSearch.setText("");
            refresh("");
        } else if (e.getSource() == btnAdd) {
            addCrop();
        } else if (e.getSource() == btnUpdate) {
            updateCrop();
        } else if (e.getSource() == btnDelete) {
            deleteCrop();
        } else if (e.getSource() == btnLoad) {
            loadSelected();
        } else if (e.getSource() == btnClear) {
            clearFields();
        }
    }

    // Reads and validates the form; returns null if invalid
    private Crop readForm() {
        String name = txtName.getText().trim();
        if (name.isEmpty() || txtNeed.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return null;
        }
        int need;
        try {
            need = Integer.parseInt(txtNeed.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Daily need must be a whole number!");
            return null;
        }
        if (need <= 0) {
            JOptionPane.showMessageDialog(this, "Daily need must be greater than 0!");
            return null;
        }
        return new Crop(selectedId, name, need);
    }

    private void addCrop() {
        Crop c = readForm();
        if (c == null) {
            return;
        }
        try {
            if (cropDAO.add(c)) {
                JOptionPane.showMessageDialog(this, "Crop added successfully!");
                clearFields();
                refresh("");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                JOptionPane.showMessageDialog(this, "This crop name already exists!");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void updateCrop() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Load a crop from the list first!");
            return;
        }
        Crop c = readForm();
        if (c == null) {
            return;
        }
        try {
            if (cropDAO.update(c)) {
                JOptionPane.showMessageDialog(this, "Crop updated successfully!");
                refresh("");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                JOptionPane.showMessageDialog(this, "This crop name already exists!");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void deleteCrop() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Load a crop from the list first!");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
            "Do you want to delete this crop?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (cropDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Crop deleted successfully!");
                clearFields();
                refresh("");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("foreign key")) {
                JOptionPane.showMessageDialog(this, "Cannot delete: parcels use this crop.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadSelected() {
        Crop c = cropList.getSelectedValue();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Select a crop in the list first!");
            return;
        }
        selectedId = c.getId();
        txtName.setText(c.getName());
        txtNeed.setText(String.valueOf(c.getDailyNeedL()));
    }

    private void clearFields() {
        selectedId = 0;
        txtName.setText("");
        txtNeed.setText("");
    }
}
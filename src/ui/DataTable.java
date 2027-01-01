package ui;

import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// A read-only table with column headers, inside a scroll pane.
// OUTSIDE THE CHAPTERS: JTable and DefaultTableModel.
public class DataTable extends JScrollPane {

    private DefaultTableModel model;   // holds the data
    private JTable table;              // displays the data

    public DataTable(String[] columns) {
        // Anonymous subclass: same idea as "new ActionListener() { ... }" in the course
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;          // cells cannot be edited by typing
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        getViewport().setBackground(java.awt.Color.WHITE);
        table.setAutoCreateRowSorter(true);   // click a header to sort
        setViewportView(table);
    }

    // Replaces all rows
    public void setRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    // Index of the selected row in the ORIGINAL data order (-1 if none)
    public int getSelectedIndex() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }
}
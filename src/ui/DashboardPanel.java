package ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import dao.IrrigationEventDAO;
import dao.ParcelDAO;
import dao.StatsDAO;
import dao.WaterTankDAO;
import model.IrrigationEvent;
import model.Parcel;
import model.WaterTank;

// Dashboard screen: KPI cards, tank cards and four tables
public class DashboardPanel extends JPanel implements ActionListener {

    private StatsDAO statsDAO = new StatsDAO();
    private ParcelDAO parcelDAO = new ParcelDAO();
    private IrrigationEventDAO eventDAO = new IrrigationEventDAO();
    private WaterTankDAO tankDAO = new WaterTankDAO();

    private static final Color GREEN = new Color(46, 125, 50);
    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color TEAL = new Color(0, 121, 107);
    private static final Color ORANGE = new Color(239, 108, 0);
    private static final Color RED = new Color(198, 40, 40);

    private JPanel kpiRow, tankRow;
    private DataTable tblAlerts, tblRecent, tblByCrop, tblByParcel;
    private JButton btnRefresh;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        // Padding around the screen. OUTSIDE THE CHAPTERS: BorderFactory
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- NORTH: two rows of cards -----
        kpiRow = new JPanel(new GridLayout(1, 4, 10, 10));
        tankRow = new JPanel();
        JPanel north = new JPanel(new GridLayout(2, 1, 10, 10));
        north.add(kpiRow);
        north.add(tankRow);
        north.setPreferredSize(new Dimension(0, 210));
        add(north, BorderLayout.NORTH);

        // ----- CENTER: four tables in a 2x2 grid -----
        tblAlerts = new DataTable(new String[] {
            "Code", "Name", "Crop", "Valve", "Moisture %", "Min %" });
        tblRecent = new DataTable(new String[] {
            "Parcel", "Valve", "Start", "End", "Water (L)" });
        tblByCrop = new DataTable(new String[] { "Crop", "Water (L)", "Irrigations" });
        tblByParcel = new DataTable(new String[] {
            "Parcel", "Name", "Water (L)", "Irrigations" });

        JPanel center = new JPanel(new GridLayout(2, 2, 10, 10));
        center.add(block("Parcels to irrigate (below moisture threshold)", tblAlerts));
        center.add(block("Recent irrigation events", tblRecent));
        center.add(block("Water used by crop", tblByCrop));
        center.add(block("Water used by parcel", tblByParcel));
        add(center, BorderLayout.CENTER);

        // ----- SOUTH: refresh -----
        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(this);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(btnRefresh);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    // A coloured card: small title on top, big value below
    private JPanel card(String title, String value, Color background, int fontSize) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(background);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, fontSize)); // outside the chapters

        c.add(lblTitle, BorderLayout.NORTH);
        c.add(lblValue, BorderLayout.CENTER);
        return c;
    }

    // A title label above a table
    private JPanel block(String title, DataTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(table, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRefresh) {
            refresh();
        }
    }

    // Reads everything from the database and redraws the screen
    public void refresh() {
        try {
            List<Parcel> alerts = parcelDAO.findBelowThreshold();

            // ----- KPI cards -----
            kpiRow.removeAll();
            kpiRow.add(card("Parcels", String.valueOf(statsDAO.countParcels()), BLUE, 30));
            kpiRow.add(card("Parcels to irrigate", String.valueOf(alerts.size()),
                            alerts.isEmpty() ? GREEN : RED, 30));
            kpiRow.add(card("Irrigations", String.valueOf(statsDAO.countEvents()), BLUE, 30));
            kpiRow.add(card("Water used (L)", String.valueOf(statsDAO.totalWaterUsed()),
                            TEAL, 30));

            // ----- Tank cards: green > 50 %, orange 20-50 %, red < 20 % -----
            List<WaterTank> tanks = tankDAO.findAll();
            tankRow.removeAll();
            tankRow.setLayout(new GridLayout(1, Math.max(1, tanks.size()), 10, 10));
            for (WaterTank t : tanks) {
                int percent = t.getLevelL() * 100 / t.getCapacityL();
                Color color = GREEN;
                if (percent < 20) {
                    color = RED;
                } else if (percent < 50) {
                    color = ORANGE;
                }
                tankRow.add(card("Tank " + t.getCode(),
                    t.getLevelL() + " / " + t.getCapacityL() + " L  (" + percent + "%)",
                    color, 22));
            }

            // ----- Tables -----
            List<Object[]> rows = new ArrayList<>();
            for (Parcel p : alerts) {
                rows.add(new Object[] { p.getCode(), p.getName(), p.getCropName(),
                    p.getValveCode(), p.getMoisture(), p.getMinMoisture() });
            }
            tblAlerts.setRows(rows);

            rows = new ArrayList<>();
            for (IrrigationEvent ev : eventDAO.findRecent(5)) {
                rows.add(new Object[] { ev.getParcelCode(), ev.getValveCode(),
                    String.valueOf(ev.getStartTime()).substring(0, 16),
                    String.valueOf(ev.getEndTime()).substring(0, 16),
                    ev.getWaterUsedL() });
            }
            tblRecent.setRows(rows);

            tblByCrop.setRows(statsDAO.waterByCropRows());
            tblByParcel.setRows(statsDAO.waterByParcelRows());

            // Redraw the cards after adding/removing components
            kpiRow.revalidate();
            kpiRow.repaint();
            tankRow.revalidate();
            tankRow.repaint();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
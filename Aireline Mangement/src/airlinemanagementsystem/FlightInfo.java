package airlinemanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FlightInfo extends JFrame {

    public FlightInfo() {
        // Window setup
        setTitle("Flight Information");
        setSize(800, 500);
        setLocation(400, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout()); // use BorderLayout for scrollpane to expand

        // Table
        JTable table = new JTable();
        JScrollPane jsp = new JScrollPane(table);
        add(jsp, BorderLayout.CENTER);

        // Load data from DB and set model
        try {
            Conn conn = new Conn(); // your existing Conn class
            ResultSet rs = conn.s.executeQuery("SELECT * FROM flight");

            // Convert ResultSet to TableModel and assign to table
            DefaultTableModel model = buildTableModel(rs);
            table.setModel(model);

            // close resultset (Conn keeps connection open as before)
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }

        setVisible(true);
    }

    /**
     * Helper: convert a ResultSet into a DefaultTableModel (no external libs needed).
     */
    private DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        // Column names
        String[] columnNames = new String[columnCount];
        for (int i = 1; i <= columnCount; i++) {
            columnNames[i - 1] = meta.getColumnLabel(i);
        }

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        // Rows
        while (rs.next()) {
            Object[] row = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }
            model.addRow(row);
        }

        return model;
    }

    public static void main(String[] args) {
        // Run GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new FlightInfo());
    }
}

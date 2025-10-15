package airlinemanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class JourneyDetails extends JFrame implements ActionListener {
    JTable table;
    JTextField pnr;
    JButton show;

    public JourneyDetails() {
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);

        JLabel lblpnr = new JLabel("PNR Details");
        lblpnr.setFont(new Font("Tahoma", Font.PLAIN, 16));
        lblpnr.setBounds(50, 50, 100, 25);
        add(lblpnr);

        pnr = new JTextField();
        pnr.setBounds(160, 50, 120, 25);
        add(pnr);

        show = new JButton("Show Details");
        show.setBackground(Color.BLACK);
        show.setForeground(Color.WHITE);
        show.setBounds(290, 50, 120, 25);
        show.addActionListener(this);
        add(show);

        table = new JTable();

        JScrollPane jsp = new JScrollPane(table);
        jsp.setBounds(0, 100, 800, 150);
        jsp.setBackground(Color.WHITE);
        add(jsp);

        setSize(800, 600);
        setLocation(400, 150);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        String pnrText = pnr.getText().trim();

        if (pnrText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number.");
            return;
        }

        Conn conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = new Conn();
            // Use PreparedStatement to avoid SQL injection & whitespace/case mismatch issues
            pst = conn.c.prepareStatement("SELECT * FROM reservation WHERE PNR = ?");
            pst.setString(1, pnrText);
            rs = pst.executeQuery();

            // Check if result set has any row
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "No Information Found");
                // clear table
                table.setModel(new DefaultTableModel());
                return;
            }

            // Build table model starting with current row (we already called rs.next())
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            // Column names
            String[] columnNames = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i - 1] = meta.getColumnLabel(i);
            }

            DefaultTableModel model = new DefaultTableModel(columnNames, 0);

            // Add first row (current row)
            Object[] firstRow = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                firstRow[i - 1] = rs.getObject(i);
            }
            model.addRow(firstRow);

            // Add remaining rows
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

            table.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            // close resources safely
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (pst != null) pst.close(); } catch (SQLException ignored) {}
            // do NOT close conn.c or conn.s here because Conn class might be used elsewhere;
            // if you want to close connection, add a close() method in Conn class.
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JourneyDetails());
    }
}

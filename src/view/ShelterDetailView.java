package view;

import model.Shelter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ShelterDetailView extends JPanel {

    private final DefaultTableModel tableModel;

    public ShelterDetailView() {
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Shelter Detail (current occupants / capacity)");
        header.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));

        tableModel = new DefaultTableModel(
                new String[]{"ShelterID", "RiskLevel", "Current", "CapacityMax", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(22);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setData(List<Shelter> shelters) {
        tableModel.setRowCount(0);
        for (Shelter s : shelters) {
            tableModel.addRow(new Object[]{
                    s.getShelterId(),
                    s.getRiskLevel(),
                    s.getCurrent(),
                    s.getCapacityMax(),
                    s.hasSpace() ? "AVAILABLE" : "FULL"
            });
        }
    }
}

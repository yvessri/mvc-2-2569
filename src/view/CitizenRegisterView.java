package view;

import model.Citizen;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class CitizenRegisterView extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> filter;

    public CitizenRegisterView() {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter type:"));
        filter = new JComboBox<>(new String[]{"ALL", "general", "risk", "VIP"});
        top.add(filter);

        tableModel = new DefaultTableModel(
                new String[]{"CitizenID", "Age", "Health", "RegisteredDate", "Type", "Assigned"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(22);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setData(List<Citizen> citizens) {
        // keep citizens list reference in local closure for filtering
        Runnable renderAll = () -> render(citizens);

        filter.addActionListener(e -> renderAll.run());
        renderAll.run();
    }

    private void render(List<Citizen> citizens) {
        tableModel.setRowCount(0);

        String selected = (String) filter.getSelectedItem();
        List<Citizen> filtered = citizens;

        if (selected != null && !"ALL".equals(selected)) {
            filtered = citizens.stream()
                    .filter(c -> c.normalizedType().equals(selected))
                    .collect(Collectors.toList());
        }

        for (Citizen c : filtered) {
            tableModel.addRow(new Object[]{
                    c.getCitizenId(),
                    c.getAge(),
                    c.getHealthStatus(),
                    c.getRegisteredDate(),
                    c.getType(),
                    c.isAssigned() ? "YES" : "NO"
            });
        }
    }
}

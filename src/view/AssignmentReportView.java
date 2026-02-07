package view;

import model.Assignment;
import model.Citizen;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;      // <<< สำคัญ
import java.util.Map;
import java.util.Set;

public class AssignmentReportView extends JPanel {

    private final JLabel summaryLabel;

    private final DefaultTableModel citizenReportModel;
    private final DefaultTableModel assignmentModel;

    public AssignmentReportView() {
        setLayout(new BorderLayout());

        summaryLabel = new JLabel("Summary: ");
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD, 14f));

        citizenReportModel = new DefaultTableModel(
                new String[]{"CitizenID", "Age", "Health", "Type", "Result", "ShelterID"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable citizenTable = new JTable(citizenReportModel);
        citizenTable.setRowHeight(22);

        assignmentModel = new DefaultTableModel(
                new String[]{"CitizenID", "ShelterID", "AssignedDate"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable assignmentTable = new JTable(assignmentModel);
        assignmentTable.setRowHeight(22);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(citizenTable),
                new JScrollPane(assignmentTable)
        );
        split.setResizeWeight(0.6);

        add(summaryLabel, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    // <<< เมธอดนี้ต้องมี ไม่งั้น Controller จะเรียกไม่ได้
    public void setData(List<Citizen> citizens, List<Assignment> assignments) {

        Map<String, String> citizenToShelter = new HashMap<>();
        for (Assignment a : assignments) citizenToShelter.put(a.getCitizenId(), a.getShelterId());

        int assigned = 0;
        int unassigned = 0;

        citizenReportModel.setRowCount(0);
        for (Citizen c : citizens) {
            boolean isAssigned = citizenToShelter.containsKey(c.getCitizenId());
            String shelterId = citizenToShelter.getOrDefault(c.getCitizenId(), "-");

            if (isAssigned) assigned++; else unassigned++;

            citizenReportModel.addRow(new Object[]{
                    c.getCitizenId(),
                    c.getAge(),
                    c.getHealthStatus(),
                    c.getType(),
                    isAssigned ? "ASSIGNED" : "UNASSIGNED",
                    shelterId
            });
        }

        assignmentModel.setRowCount(0);
        for (Assignment a : assignments) {
            assignmentModel.addRow(new Object[]{
                    a.getCitizenId(),
                    a.getShelterId(),
                    a.getAssignedDate()
            });
        }

        Set<String> usedShelters = new HashSet<>();
        for (Assignment a : assignments) usedShelters.add(a.getShelterId());

        summaryLabel.setText("Summary: assigned=" + assigned +
                " | unassigned=" + unassigned +
                " | total citizens=" + citizens.size() +
                " | shelters used=" + usedShelters.size());
    }
}

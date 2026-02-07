package controller;

import model.*;
import view.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainController {

    private final CitizenModel citizenModel;
    private final ShelterModel shelterModel;
    private final AssignmentModel assignmentModel;

    private List<Citizen> citizens;
    private List<Shelter> shelters;
    private List<Assignment> assignments;

    private CitizenRegisterView citizenRegisterView;
    private ShelterDetailView shelterDetailView;
    private AssignmentReportView assignmentReportView;

    public MainController() {
        citizenModel = new CitizenModel("data/citizens.csv");
        shelterModel = new ShelterModel("data/shelters.csv");
        assignmentModel = new AssignmentModel("data/assignment.csv");
    }

    public void start() {
        smartReload();

        JFrame frame = new JFrame("Emergency Shelter Allocation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Emergency Shelter Allocation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton reload = new JButton("Reload Data");
        actions.add(reload);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        citizenRegisterView = new CitizenRegisterView();
        shelterDetailView = new ShelterDetailView();
        assignmentReportView = new AssignmentReportView();

        refreshViews();

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Citizen Registration", citizenRegisterView);
        tabs.add("Shelter Detail", shelterDetailView);
        tabs.add("Assignment Report", assignmentReportView);

        reload.addActionListener(e -> {
            smartReload();
            refreshViews();
            tabs.setSelectedIndex(2);
        });

        frame.setLayout(new BorderLayout());
        frame.add(top, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void smartReload() {
        citizens = citizenModel.load();
        shelters = shelterModel.load();
        assignments = assignmentModel.ensureFileAndLoad();

        assignmentModel.cascadeDeleteMissingCitizens(citizens, assignments);
        deriveState();

        boolean hasUnassigned = false;
        for (Citizen c : citizens) {
            if (!c.isAssigned()) {
                hasUnassigned = true;
                break;
            }
        }

        if (hasUnassigned) {
            assignmentModel.assignCitizens(citizens, shelters, assignments);
            deriveState();
        }

        saveAll();
    }

    private void deriveState() {
        assignmentModel.recomputeShelterCurrent(shelters, assignments);
        assignmentModel.syncCitizenAssignedFlags(citizens, assignments);
    }

    private void saveAll() {
        citizenModel.save(citizens);
        shelterModel.save(shelters);
        assignmentModel.save(assignments);
    }

    private void refreshViews() {
        citizenRegisterView.setData(citizens);
        shelterDetailView.setData(shelters);
        assignmentReportView.setData(citizens, assignments);
    }
}

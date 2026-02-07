package model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class AssignmentModel {

    private final String path;

    public AssignmentModel(String path) {
        this.path = path;
        ensureFile();
    }

    public List<Assignment> ensureFileAndLoad() {
        ensureFile();
        return load();
    }

    public List<Assignment> load() {
        List<Assignment> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 3) {
                    list.add(new Assignment(p[0], p[1], p[2]));
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public void save(List<Assignment> assignments) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            bw.write("citizenId,shelterId,assignedDate\n");
            for (Assignment a : assignments) {
                bw.write(a.getCitizenId() + "," + a.getShelterId() + "," + a.getAssignedDate() + "\n");
            }
        } catch (IOException ignored) {}
    }

    public boolean cascadeDeleteMissingCitizens(List<Citizen> citizens, List<Assignment> assignments) {
        Set<String> valid = new HashSet<>();
        for (Citizen c : citizens) valid.add(c.getCitizenId());
        int before = assignments.size();
        assignments.removeIf(a -> !valid.contains(a.getCitizenId()));
        return before != assignments.size();
    }

    public void recomputeShelterCurrent(List<Shelter> shelters, List<Assignment> assignments) {
        Map<String, Integer> count = new HashMap<>();
        for (Assignment a : assignments) {
            count.put(a.getShelterId(), count.getOrDefault(a.getShelterId(), 0) + 1);
        }
        for (Shelter s : shelters) {
            s.setCurrent(count.getOrDefault(s.getShelterId(), 0));
        }
    }

    public void syncCitizenAssignedFlags(List<Citizen> citizens, List<Assignment> assignments) {
        Set<String> assigned = new HashSet<>();
        for (Assignment a : assignments) assigned.add(a.getCitizenId());
        for (Citizen c : citizens) c.setAssigned(assigned.contains(c.getCitizenId()));
    }

    public void assignCitizens(List<Citizen> citizens, List<Shelter> shelters, List<Assignment> assignments) {
        Set<String> already = new HashSet<>();
        for (Assignment a : assignments) already.add(a.getCitizenId());

        citizens.sort((a, b) -> {
            int pa = a.isPriorityAge() ? 1 : 0;
            int pb = b.isPriorityAge() ? 1 : 0;
            if (pa != pb) return pb - pa;
            int ha = a.isHealthRisk() ? 1 : 0;
            int hb = b.isHealthRisk() ? 1 : 0;
            if (ha != hb) return hb - ha;
            return a.getCitizenId().compareTo(b.getCitizenId());
        });

        shelters.sort(Comparator.comparingInt(s -> riskRank(s.getRiskLevel())));

        String today = LocalDate.now().toString();

        for (Citizen c : citizens) {
            if (already.contains(c.getCitizenId())) continue;
            for (Shelter s : shelters) {
                if (!s.hasSpace()) continue;
                if (c.isHealthRisk() && !s.getRiskLevel().equalsIgnoreCase("low")) continue;
                s.addOne();
                assignments.add(new Assignment(c.getCitizenId(), s.getShelterId(), today));
                already.add(c.getCitizenId());
                break;
            }
        }
    }

    private int riskRank(String r) {
        if (r == null) return 99;
        switch (r.toLowerCase()) {
            case "low": return 0;
            case "medium": return 1;
            case "high": return 2;
            default: return 99;
        }
    }

    private void ensureFile() {
        try {
            File f = new File(path);
            File p = f.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            if (!f.exists()) {
                f.createNewFile();
                save(new ArrayList<>());
            }
        } catch (IOException ignored) {}
    }
}

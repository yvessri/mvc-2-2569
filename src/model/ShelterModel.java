package model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ShelterModel {
    private final String path;

    public ShelterModel(String path) {
        this.path = path;
        ensureFile();
    }

    public List<Shelter> load() {
        File f = new File(path);
        if (!f.exists()) return new ArrayList<>();

        List<Shelter> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null) return list;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 4) continue;

                String id = p[0].trim();
                int cap = Integer.parseInt(p[1].trim());
                int cur = Integer.parseInt(p[2].trim());
                String risk = p[3].trim();

                list.add(new Shelter(id, cap, cur, risk));
            }
        } catch (IOException e) {
            System.out.println("[ERROR] load shelters: " + e.getMessage());
        }
        return list;
    }

    public void save(List<Shelter> shelters) {
        ensureFile();
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8))) {
            bw.write("shelterId,capacityMax,current,riskLevel");
            bw.newLine();
            for (Shelter s : shelters) {
                bw.write(String.join(",",
                        s.getShelterId(),
                        String.valueOf(s.getCapacityMax()),
                        String.valueOf(s.getCurrent()),
                        s.getRiskLevel()
                ));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[ERROR] save shelters: " + e.getMessage());
        }
    }

    // seed >=5 and total capacity intentionally < 30 to ensure unassigned exist
    public List<Shelter> seedIfEmpty() {
        List<Shelter> existing = load();
        if (!existing.isEmpty()) return existing;

        List<Shelter> shelters = new ArrayList<>();
        shelters.add(new Shelter("S001", 4, 0, "low"));
        shelters.add(new Shelter("S002", 4, 0, "low"));
        shelters.add(new Shelter("S003", 4, 0, "medium"));
        shelters.add(new Shelter("S004", 4, 0, "high"));
        shelters.add(new Shelter("S005", 4, 0, "medium"));
        // total 20 -> guaranteed leftover from 30 citizens

        save(shelters);
        return shelters;
    }

    private void ensureFile() {
        File f = new File(path);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (!f.exists()) {
            try {
                f.createNewFile();
                save(new ArrayList<>());
            } catch (IOException ignored) {}
        }
    }
}

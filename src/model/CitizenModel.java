package model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class CitizenModel {
    private final String path;

    public CitizenModel(String path) {
        this.path = path;
        ensureFile();
    }

    public List<Citizen> load() {
        File f = new File(path);
        if (!f.exists()) return new ArrayList<>();

        List<Citizen> list = new ArrayList<>();
        Set<String> seen = new HashSet<>(); // rule: register once (unique citizenId)

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String header = br.readLine(); // skip
            if (header == null) return list;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;

                String id = p[0].trim();
                if (id.isEmpty() || seen.contains(id)) continue;
                seen.add(id);

                int age = Integer.parseInt(p[1].trim());
                String health = p[2].trim();
                String date = p[3].trim();
                String type = p[4].trim();
                boolean assigned = Boolean.parseBoolean(p[5].trim());

                list.add(new Citizen(id, age, health, date, type, assigned));
            }
        } catch (IOException e) {
            System.out.println("[ERROR] load citizens: " + e.getMessage());
        }
        return list;
    }

    public void save(List<Citizen> citizens) {
        ensureFile();
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8))) {
            bw.write("citizenId,age,healthStatus,registeredDate,type,assigned");
            bw.newLine();
            for (Citizen c : citizens) {
                bw.write(String.join(",",
                        c.getCitizenId(),
                        String.valueOf(c.getAge()),
                        c.getHealthStatus(),
                        c.getRegisteredDate(),
                        c.getType(),
                        String.valueOf(c.isAssigned())
                ));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[ERROR] save citizens: " + e.getMessage());
        }
    }

    // seed >=30
    public List<Citizen> seedIfEmpty() {
        List<Citizen> existing = load();
        if (!existing.isEmpty()) return existing;

        List<Citizen> citizens = new ArrayList<>();
        // some priority ages + health risk + VIP
        citizens.add(new Citizen("C001", 8,  "normal", "2026-02-07", "general", false));
        citizens.add(new Citizen("C002", 70, "normal", "2026-02-07", "general", false));
        citizens.add(new Citizen("C003", 35, "risk",   "2026-02-07", "risk",    false));
        citizens.add(new Citizen("C004", 62, "risk",   "2026-02-07", "VIP",     false));
        citizens.add(new Citizen("C005", 28, "normal", "2026-02-07", "VIP",     false));

        for (int i = 6; i <= 30; i++) {
            String id = String.format("C%03d", i);
            int age;
            if (i % 5 == 0) age = 5 + (i % 8);         // kids
            else if (i % 6 == 0) age = 60 + (i % 15);  // elderly
            else age = 18 + (i % 40);

            String health = (i % 7 == 0) ? "risk" : "normal";
            String type = (i % 11 == 0) ? "VIP" : (health.equals("risk") ? "risk" : "general");
            citizens.add(new Citizen(id, age, health, "2026-02-07", type, false));
        }

        save(citizens);
        return citizens;
    }

    private void ensureFile() {
        File f = new File(path);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (!f.exists()) {
            try {
                f.createNewFile();
                // write header only
                save(new ArrayList<>());
            } catch (IOException ignored) {}
        }
    }
}

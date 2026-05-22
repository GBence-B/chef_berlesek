import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        String csvPath = (args.length > 0) ? args[0] : "../chef_berlesek_2025.csv";

        List<Berles> berlesek;
        try {
            berlesek = readBerlesek(csvPath);
        } catch (Exception e) {
            System.out.println("Hiba a CSV beolvasasakor: " + e.getMessage());

            return;
        }

        Scanner scanner = new Scanner(System.in);
        int month;
        while (true) {
            System.out.print("Adjon meg egy hónapot (1-12): ");
            if (!scanner.hasNextInt()) {
                scanner.next();
                continue;
            }
            month = scanner.nextInt();
            if (month >= 1 && month <= 12) break;
        }

     
        double monthRevenue = calculateRevenueForMonth(berlesek, month);
        System.out.println("A(z) " + month + ". hónap bevétele: " + formatEur(monthRevenue) + " euró");

        double annualRevenue = calculateRevenueForYear(berlesek, 2025);
        System.out.println("A teljes 2025-es éves bevétel: " + formatEur(annualRevenue) + " euró");


        Berles max = null;
        for (Berles b : berlesek) {
            if (max == null || b.getTotalPrice() > max.getTotalPrice()) {
                max = b;
            }
        }
        if (max != null) {
            System.out.println(
                    "A legdrágább bérlés " + max.getName() + " séftől volt, teljes ár: " + formatEur(max.getTotalPrice()) + " euró"
            );
        }


        Set<Integer> distinctChefs = new HashSet<>();
        for (Berles b : berlesek) distinctChefs.add(b.getChefid());
        System.out.println("Összesen " + distinctChefs.size() + " különböző séfet béreltek ki.");


        Map<String, Integer> countByName = new HashMap<>();
        for (Berles b : berlesek) {
            countByName.merge(b.getName(), 1, Integer::sum);
        }
        String mostFrequentName = null;
        int best = -1;
        for (Map.Entry<String, Integer> e : countByName.entrySet()) {
            if (e.getValue() > best) {
                best = e.getValue();
                mostFrequentName = e.getKey();
            }
        }
        if (mostFrequentName != null) {
            System.out.println("A legtöbbször bérelt séf: " + mostFrequentName + " (" + best + " bérlés) ");
        }


        Map<String, Integer> countByCuisine = new TreeMap<>();
        for (Berles b : berlesek) {
            countByCuisine.merge(b.getCuisine(), 1, Integer::sum);
        }
        System.out.println("Bérlések száma konyhatípusonként:");
        for (Map.Entry<String, Integer> e : countByCuisine.entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue() + " bérlés");
        }



        double avgDuration = calculateAverageDurationDaysInYear(berlesek, 2025);
       
        System.out.println("Atlagos berlesi idotartam: " + formatDecimal(avgDuration) + " nap");

    }

    private static List<Berles> readBerlesek(String csvPath) throws IOException {
        Path path = java.nio.file.Paths.get(csvPath);

        if (!Files.exists(path)) {
            throw new IOException("Nem találom a CSV fájlt: " + path.toAbsolutePath());
        }

        List<Berles> result = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean headerSkipped = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 7) {
                    
                    continue;
                }

                int uid = Integer.parseInt(parts[0].trim());
                int chefid = Integer.parseInt(parts[1].trim());
                LocalDate startdate = parseDate(parts[2].trim());
                LocalDate enddate = parseDate(parts[3].trim());
                double daily_rate = Double.parseDouble(parts[4].trim());
                String name = parts[5].trim();
                String cuisine = parts[6].trim();

                result.add(new Berles(uid, chefid, startdate, enddate, daily_rate, name, cuisine));
            }
        }
        return result;
    }

    private static LocalDate parseDate(String s) {
        try {

            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException ex2) {
                if (s.startsWith("2025-02-29")) return LocalDate.of(2025, 2, 28);
                throw ex2;
            }


        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Rossz dátumformátum: " + s);
        }
    }

    private static double calculateRevenueForMonth(List<Berles> berlesek, int month) {
        LocalDate monthStart = LocalDate.of(2025, month, 1);
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

        double sum = 0.0;
        for (Berles b : berlesek) {
            if (!b.overlapsInclusive(monthStart, monthEnd)) continue;
            long overlapDays = b.getOverlapDaysInclusive(monthStart, monthEnd);
            sum += overlapDays * b.getDailyRate();
        }
        return sum;
    }

    private static double calculateRevenueForYear(List<Berles> berlesek, int year) {
        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        double sum = 0.0;
        for (Berles b : berlesek) {
            if (!b.overlapsInclusive(yearStart, yearEnd)) continue;
            long overlapDays = b.getOverlapDaysInclusive(yearStart, yearEnd);
            sum += overlapDays * b.getDailyRate();
        }
        return sum;
    }


    private static double calculateAverageDurationDaysInYear(List<Berles> berlesek, int year) {
        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        long totalDays = 0;
        int cnt = 0;
        for (Berles b : berlesek) {
            if (!b.overlapsInclusive(yearStart, yearEnd)) continue;
            totalDays += b.getDurationDays();
            cnt++;
        }
        if (cnt == 0) return 0.0;
        return (double) totalDays / cnt;
    }

    private static String formatEur(double value) {
     
        long rounded = Math.round(value);
        return String.valueOf(rounded);
    }

    private static String formatDecimal(double v) {
        
        double rounded = Math.round(v * 100.0) / 100.0;
        return String.format(Locale.GERMANY, "%.2f", rounded);
    }
}


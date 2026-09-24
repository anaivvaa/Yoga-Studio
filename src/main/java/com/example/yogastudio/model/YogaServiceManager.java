package com.example.yogastudio.model;

import com.example.yogastudio.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class YogaServiceManager {
    private static final String FILE_NAME = "/Files/YogaService.txt";

    public static List<YogaService> readServices(List<Trainer> allTrainers, List<YogaBranch> allBranches) {
        List<YogaService> services = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(FileManager.class.getResourceAsStream(FILE_NAME)))) {

            if (reader == null) {
                System.err.println("Не удалось найти файл: " + FILE_NAME);
                return services;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("Reading line: " + line);
                String[] parts = line.split("\\|");

                if (parts.length != 9) continue;

                String name = parts[0].trim();
                YogaService.YogaType type = YogaService.YogaType.valueOf(parts[1].trim());
                String location = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim());
                String trainerName = parts[4].trim();
                int maxParticipants = Integer.parseInt(parts[5].trim());
                LocalDateTime dateTime = LocalDateTime.parse(parts[6].trim());
                double duration = Double.parseDouble(parts[7].trim());
                String branchName = parts[8].trim();

                // Поиск тренера по имени
                Trainer trainer = allTrainers.stream()
                        .filter(t -> t.getName().equals(trainerName))
                        .findFirst()
                        .orElse(new Trainer(trainerName, "", "", type, 0)); // временный объект

                // Поиск филиала по имени
                YogaBranch branch = allBranches.stream()
                        .filter(b -> b.getName().equals(branchName))
                        .findFirst()
                        .orElse(new YogaBranch(branchName, "", ""));

                YogaService service = new YogaService(name, type, location, price, trainer,
                        maxParticipants, dateTime, branch, duration);
                services.add(service);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return services;
    }


    public static void addService(YogaService service) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(formatService(service));
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void editService(YogaService oldService, YogaService newService) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
            String oldKey = oldService.getName() + "|" + oldService.getDateTime();
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).startsWith(oldKey)) {
                    lines.set(i, formatService(newService));
                    break;
                }
            }
            Files.write(Paths.get(FILE_NAME), lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static void deleteService(YogaService service) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
            String key = service.getName() + "|" + service.getDateTime();
            lines.removeIf(line -> line.startsWith(key));
            Files.write(Paths.get(FILE_NAME), lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String formatService(YogaService service) {
        return String.join("|",
                service.getName(),
                service.getType().name(),
                service.getLocation(),
                String.valueOf(service.getPricePerHour()),
                service.getTrainer().getName(),
                String.valueOf(service.getMaxParticipants()),
                service.getDateTime().toString(),
                String.valueOf(service.getDurationInHours()),
                service.getBranch().getName()
        );
    }
    public static int getBookedCount(YogaService service) {
        // Здесь можно интегрировать с системой бронирования
        return 0; // Пока нет данных — считаем, что никто не записан
    }

    public static void updateService(YogaService updatedService) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
            String key = updatedService.getName() + "|" + updatedService.getDateTime();
            boolean found = false;

            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).startsWith(key)) {
                    lines.set(i, formatService(updatedService));
                    found = true;
                    break;
                }
            }

            if (!found) {
                lines.add(formatService(updatedService));
            }

            Files.write(Paths.get(FILE_NAME), lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}


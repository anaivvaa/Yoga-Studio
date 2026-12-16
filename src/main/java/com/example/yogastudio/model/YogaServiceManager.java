package com.example.yogastudio.model;

import java.time.LocalDateTime;
import java.util.*;

public class YogaServiceManager {
    private static final String FILE_NAME = "YogaService.txt";
    // участники занятия записываются десятым полем: Имя~Телефон;Имя~Телефон
    private static final String PARTICIPANT_SEPARATOR = ";";
    private static final String FIELD_SEPARATOR = "~";

    public static List<YogaService> readServices(List<Trainer> allTrainers, List<YogaBranch> allBranches) {
        List<YogaService> services = new ArrayList<>();
        List<Client> allClients = null;

        for (String line : Storage.readLines(FILE_NAME)) {
            String[] parts = line.split("\\|");

            if (parts.length != 9 && parts.length != 10) {
                System.err.println("Неверный формат строки: " + line);
                continue;
            }

            try {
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

                if (parts.length == 10) {
                    if (allClients == null) {
                        allClients = FileManager.readClients();
                    }
                    for (String entry : parts[9].split(PARTICIPANT_SEPARATOR)) {
                        String[] key = entry.split(FIELD_SEPARATOR);
                        if (key.length != 2) continue;
                        service.getParticipants().add(allClients.stream()
                                .filter(c -> c.getName().equals(key[0]) && c.getPhone().equals(key[1]))
                                .findFirst()
                                .orElse(new Client(key[0], key[1], "", "", null)));
                    }
                }
                services.add(service);
            } catch (RuntimeException e) {
                System.err.println("Ошибка в строке услуги: " + line);
            }
        }

        return services;
    }


    public static void addService(YogaService service) {
        Storage.appendLine(FILE_NAME, formatService(service));
    }

    public static void editService(YogaService oldService, YogaService newService) {
        List<String> lines = Storage.readLines(FILE_NAME);
        int index = indexOf(lines, oldService);
        if (index < 0) {
            throw new IllegalStateException("Услуга не найдена в файле. Откройте окно заново.");
        }
        lines.set(index, formatService(newService));
        Storage.writeLines(FILE_NAME, lines);
    }


    public static void deleteService(YogaService service) {
        List<String> lines = Storage.readLines(FILE_NAME);
        int index = indexOf(lines, service);
        if (index >= 0) {
            lines.remove(index);
            Storage.writeLines(FILE_NAME, lines);
        }
    }

    /** Сохраняет изменения того же занятия (например, список участников). */
    public static void updateService(YogaService updatedService) {
        editService(updatedService, updatedService);
    }

    // занятие определяется названием, датой со временем и филиалом
    private static int indexOf(List<String> lines, YogaService service) {
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\\|");
            if (parts.length >= 9
                    && parts[0].trim().equals(service.getName())
                    && parts[6].trim().equals(service.getDateTime().toString())
                    && parts[8].trim().equals(service.getBranch().getName())) {
                return i;
            }
        }
        return -1;
    }

    private static String formatService(YogaService service) {
        String line = String.join("|",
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
        if (service.getParticipants().isEmpty()) {
            return line;
        }
        return line + "|" + service.getParticipants().stream()
                .map(c -> c.getName() + FIELD_SEPARATOR + c.getPhone())
                .collect(java.util.stream.Collectors.joining(PARTICIPANT_SEPARATOR));
    }

    public static int getBookedCount(YogaService service) {
        return service.getParticipants().size();
    }

    public static void renameTrainer(String oldName, String newName) {
        rename(4, oldName, newName);
    }

    public static void renameBranch(String oldName, String newName) {
        rename(8, oldName, newName);
    }

    private static void rename(int column, String oldName, String newName) {
        if (oldName.equals(newName)) return;
        List<String> lines = Storage.readLines(FILE_NAME);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\\|");
            if (parts.length >= 9 && parts[column].trim().equals(oldName)) {
                parts[column] = newName;
                lines.set(i, String.join("|", parts));
            }
        }
        Storage.writeLines(FILE_NAME, lines);
    }

    /** Перенос изменённых имени и телефона клиента в списки участников. */
    public static void renameParticipant(Client oldClient, Client newClient) {
        String from = oldClient.getName() + FIELD_SEPARATOR + oldClient.getPhone();
        String to = newClient == null ? null : newClient.getName() + FIELD_SEPARATOR + newClient.getPhone();
        List<String> lines = Storage.readLines(FILE_NAME);
        boolean changed = false;
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\\|");
            if (parts.length != 10) continue;
            List<String> entries = new ArrayList<>(Arrays.asList(parts[9].split(PARTICIPANT_SEPARATOR)));
            int index = entries.indexOf(from);
            if (index < 0) continue;
            if (to == null) {
                entries.remove(index);
            } else {
                entries.set(index, to);
            }
            String head = String.join("|", Arrays.copyOf(parts, 9));
            lines.set(i, entries.isEmpty() ? head : head + "|" + String.join(PARTICIPANT_SEPARATOR, entries));
            changed = true;
        }
        if (changed) {
            Storage.writeLines(FILE_NAME, lines);
        }
    }
}

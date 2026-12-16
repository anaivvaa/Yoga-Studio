package com.example.yogastudio.model;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FileManager {


    private static final String FILE_NAME = "Client.txt";

    public static List<Client> readClients() {
        List<Client> clients = new ArrayList<>();

        for (String line : Storage.readLines(FILE_NAME)) {
            String[] parts = line.split("\\|");

            if (parts.length == 5) {
                String name = parts[0].trim();
                String phone = parts[1].trim();
                String email = parts[2].trim();
                String address = parts[3].trim();
                String dobString = parts[4].trim();

                DateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
                dateFormat.setLenient(false);
                try {
                    Date birthDate = dateFormat.parse(dobString);
                    Client client = new Client(name, phone, email, address, birthDate);
                    clients.add(client);
                } catch (ParseException e) {
                    System.err.println("Ошибка при разборе даты: " + dobString);
                }
            } else {
                System.err.println("Неверный формат строки: " + line);
            }
        }

        System.out.println("Loaded clients: " + clients.size());
        return clients;
    }

    public static void writeClients(List<Client> clients) {
        List<String> lines = new ArrayList<>();
        for (Client client : clients) {
            lines.add(String.join("|",
                    client.getName(),
                    client.getPhone(),
                    client.getEmail(),
                    client.getAddress(),
                    // тот же формат, в котором дата читается в readClients
                    new SimpleDateFormat("dd.MM.yyyy").format(client.getBirthDate())));
        }
        Storage.writeLines(FILE_NAME, lines);
    }

    public static void addClient(Client client) {
        List<Client> clients = readClients();
        clients.add(client);
        writeClients(clients);
    }

    public static void deleteClient(Client target) {
        List<Client> clients = readClients();
        clients.removeIf(c -> c.getName().equals(target.getName())
                && c.getPhone().equals(target.getPhone())
                && c.getEmail().equals(target.getEmail()));
        writeClients(clients);
    }

    public static void updateClient(Client oldClient, Client newClient) {
        List<Client> clients = readClients();
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getName().equals(oldClient.getName())
                    && clients.get(i).getPhone().equals(oldClient.getPhone())
                    && clients.get(i).getEmail().equals(oldClient.getEmail())) {
                clients.set(i, newClient);
                break;
            }
        }
        writeClients(clients);
    }

    private static final String BRANCHES_FILE = "YogaBranch.txt";

    public static List<YogaBranch> readBranches() {
        List<YogaBranch> branches = new ArrayList<>();

        for (String line : Storage.readLines(BRANCHES_FILE)) {
            String[] parts = line.split("\\|");

            if (parts.length == 5) {
                String name = parts[0].trim();
                String address = parts[1].trim();
                String phone = parts[2].trim();
                String manager = parts[3].trim();
                String city = parts[4].trim();

                YogaBranch branch = new YogaBranch(name, address, phone, manager, city);
                branches.add(branch);
            } else {
                System.err.println("Неверный формат строки: " + line);
            }
        }

        System.out.println("Loaded branches: " + branches.size());
        return branches;
    }


    // Добавление филиала
    public static void addBranch(YogaBranch branch) {
        Storage.appendLine(BRANCHES_FILE, formatBranch(branch));
    }

    private static String formatBranch(YogaBranch branch) {
        return String.join("|",
                branch.getName(),
                branch.getAddress(),
                branch.getPhone(),
                branch.getContactPerson(),
                branch.getCity());
    }

    // Удаление филиала по всем полям (точное совпадение)
    public static void deleteBranch(YogaBranch target) {
        List<YogaBranch> branches = readBranches();
        branches.removeIf(branch ->
                branch.getName().equals(target.getName()) &&
                        branch.getAddress().equals(target.getAddress()) &&
                        branch.getPhone().equals(target.getPhone()) &&
                        branch.getContactPerson().equals(target.getContactPerson()) &&
                        branch.getCity().equals(target.getCity())
        );
        writeBranches(branches);
    }

    // Редактирование филиала: замена старого на новый
    public static void editBranch(YogaBranch oldBranch, YogaBranch newBranch) {
        List<YogaBranch> branches = readBranches();
        for (int i = 0; i < branches.size(); i++) {
            YogaBranch branch = branches.get(i);
            if (
                    branch.getName().equals(oldBranch.getName()) &&
                            branch.getAddress().equals(oldBranch.getAddress()) &&
                            branch.getPhone().equals(oldBranch.getPhone()) &&
                            branch.getContactPerson().equals(oldBranch.getContactPerson()) &&
                            branch.getCity().equals(oldBranch.getCity())
            ) {
                branches.set(i, newBranch);
                break;
            }
        }
        writeBranches(branches);
    }

    // Вспомогательный метод перезаписи файла
    private static void writeBranches(List<YogaBranch> branches) {
        Storage.writeLines(BRANCHES_FILE, branches.stream().map(FileManager::formatBranch).toList());
    }

    private static final String TRAINER_FILE_NAME = "Trainer.txt";

    public static List<Trainer> readTrainers() {
        List<Trainer> trainers = new ArrayList<>();

        for (String line : Storage.readLines(TRAINER_FILE_NAME)) {
            String[] parts = line.split("\\|");

            if (parts.length == 5) {
                String name = parts[0].trim();
                String phone = parts[1].trim();
                String email = parts[2].trim();
                String specializationStr = parts[3].trim();
                String rateStr = parts[4].trim();

                try {
                    YogaService.YogaType specialization = YogaService.YogaType.valueOf(specializationStr.toUpperCase());
                    double ratePerHour = Double.parseDouble(rateStr);

                    Trainer trainer = new Trainer(name, phone, email, specialization, ratePerHour);
                    trainers.add(trainer);
                } catch (IllegalArgumentException e) {
                    System.err.println("Ошибка в данных: спец. = " + specializationStr + ", ставка = " + rateStr);
                }
            } else {
                System.err.println("Неверный формат строки: " + line);
            }
        }

        System.out.println("Loaded trainers: " + trainers.size());
        return trainers;
    }

    public static void saveTrainers(List<Trainer> trainers) {
        Storage.writeLines(TRAINER_FILE_NAME, trainers.stream()
                .map(t -> String.join("|", t.getName(), t.getPhone(), t.getEmail(),
                        t.getSpecialization().name(), String.valueOf(t.getRatePerHour())))
                .toList());
    }

    public static void addTrainer(Trainer newTrainer) {
        List<Trainer> trainers = readTrainers();
        trainers.add(newTrainer);
        saveTrainers(trainers);
    }

    public static boolean editTrainer(Trainer oldTrainer, Trainer updatedTrainer) {
        List<Trainer> trainers = readTrainers();
        int index = trainers.indexOf(oldTrainer);
        if (index < 0) {
            return false;
        }
        trainers.set(index, updatedTrainer);
        saveTrainers(trainers);
        return true;
    }

    public static boolean removeTrainer(Trainer trainer) {
        List<Trainer> trainers = readTrainers();
        boolean removed = trainers.remove(trainer);
        if (removed) {
            saveTrainers(trainers);
        }
        return removed;
    }

    private static final String ACCESSORY_FILE = "Accessory.txt";

    // Чтение аксессуаров
    public static List<Accessory> readAccessories() {
        List<Accessory> accessories = new ArrayList<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (String line : Storage.readLines(ACCESSORY_FILE)) {
            String[] parts = line.split("\\|");

            if (parts.length != 5) {
                System.err.println("Неверный формат строки: " + line);
                continue;
            }

            try {
                String name = parts[0].trim();
                double price = Double.parseDouble(parts[1].trim().replace(",", ".")); // для чтения с запятой
                int quantity = Integer.parseInt(parts[2].trim());
                LocalDate date = LocalDate.parse(parts[3].trim(), dateFormatter);
                String branchName = parts[4].trim();

                YogaBranch branch = new YogaBranch(branchName, "Не указан", "Не указан");
                accessories.add(new Accessory(name, price, quantity, date, branch));
            } catch (Exception e) {
                System.err.println("Ошибка при парсинге строки: " + line);
            }
        }

        return accessories;
    }

    // Сохранение
    public static void saveAccessories(List<Accessory> accessories) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        Storage.writeLines(ACCESSORY_FILE, accessories.stream()
                .map(a -> String.join("|",
                        a.getName(),
                        String.format("%.2f", a.getPrice()).replace('.', ','), // сохранение с запятой
                        String.valueOf(a.getQuantity()),
                        a.getPurchaseDate().format(dateFormatter),
                        a.getBranch().getName()))
                .toList());
    }

    // Добавление
    public static void addAccessory(Accessory accessory) {
        List<Accessory> accessories = readAccessories();
        accessories.add(accessory);
        saveAccessories(accessories);
    }

    // Удаление
    public static void deleteAccessory(Accessory target) {
        List<Accessory> accessories = readAccessories();
        accessories.remove(target); // только одна запись, даже если есть одинаковые
        saveAccessories(accessories);
    }

    /** Перенос нового названия филиала в записи об аксессуарах. */
    public static void renameAccessoryBranch(String oldName, String newName) {
        if (oldName.equals(newName)) return;
        List<Accessory> accessories = readAccessories();
        for (Accessory a : accessories) {
            if (a.getBranch().getName().equals(oldName)) {
                a.getBranch().setName(newName);
            }
        }
        saveAccessories(accessories);
    }

    // Редактирование
    public static void editAccessory(Accessory oldAccessory, Accessory newAccessory) {
        List<Accessory> accessories = readAccessories();
        for (int i = 0; i < accessories.size(); i++) {
            Accessory a = accessories.get(i);
            if (a.getName().equals(oldAccessory.getName()) &&
                    Math.abs(a.getPrice() - oldAccessory.getPrice()) < 0.01 &&
                    a.getQuantity() == oldAccessory.getQuantity() &&
                    a.getPurchaseDate().equals(oldAccessory.getPurchaseDate()) &&
                    a.getBranch().getName().equals(oldAccessory.getBranch().getName())) {
                accessories.set(i, newAccessory);
                break;
            }
        }
        saveAccessories(accessories);
    }
}
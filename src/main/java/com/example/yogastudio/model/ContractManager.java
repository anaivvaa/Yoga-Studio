package com.example.yogastudio.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContractManager {
    private static final String F_NAME = "Contract.txt";

    public static List<Contract> readContracts(List<Client> clients, List<YogaService> services) {
        List<Contract> contracts = new ArrayList<>();

        for (String line : Storage.readLines(F_NAME)) {
            String[] parts = split(line);
            if (parts.length != 7) continue;

            Client client = clients.stream()
                    .filter(c -> c.getName().equals(parts[0]))
                    .findFirst()
                    .orElse(null);

            YogaService service = services.stream()
                    .filter(s -> s.getName().equals(parts[1]))
                    .findFirst()
                    .orElse(null);

            if (client == null || service == null) continue;

            try {
                contracts.add(new Contract(client, service,
                        LocalDate.parse(parts[2]),
                        LocalDate.parse(parts[3]),
                        Contract.PaymentType.valueOf(parts[4]),
                        Double.parseDouble(parts[5]),
                        Boolean.parseBoolean(parts[6])));
            } catch (RuntimeException e) {
                System.err.println("Ошибка в строке договора: " + line);
            }
        }

        return contracts;
    }


    public static void addContract(Contract contract) {
        Storage.appendLine(F_NAME, formatContract(contract));
    }

    public static void editContract(Contract oldContract, Contract newContract) {
        List<String> lines = Storage.readLines(F_NAME);
        int index = indexOf(lines, oldContract);
        if (index < 0) {
            throw new IllegalStateException("Договор не найден в файле. Откройте окно заново.");
        }
        lines.set(index, formatContract(newContract));
        Storage.writeLines(F_NAME, lines);
    }

    public static void deleteContract(Contract contract) {
        List<String> lines = Storage.readLines(F_NAME);
        int index = indexOf(lines, contract);
        if (index >= 0) {
            lines.remove(index);
            Storage.writeLines(F_NAME, lines);
        }
    }

    public static boolean hasContractsForClient(String clientName) {
        return Storage.readLines(F_NAME).stream()
                .map(ContractManager::split)
                .anyMatch(p -> p.length == 7 && p[0].equals(clientName));
    }

    public static boolean hasContractsForService(String serviceName) {
        return Storage.readLines(F_NAME).stream()
                .map(ContractManager::split)
                .anyMatch(p -> p.length == 7 && p[1].equals(serviceName));
    }

    /** Договоры ссылаются на клиента по имени, поэтому переименование нужно перенести и сюда. */
    public static void renameClient(String oldName, String newName) {
        rename(0, oldName, newName);
    }

    public static void renameService(String oldName, String newName) {
        rename(1, oldName, newName);
    }

    private static void rename(int column, String oldName, String newName) {
        if (oldName.equals(newName)) return;
        List<String> lines = Storage.readLines(F_NAME);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = split(lines.get(i));
            if (parts.length == 7 && parts[column].equals(oldName)) {
                parts[column] = newName;
                lines.set(i, String.join("|", parts));
            }
        }
        Storage.writeLines(F_NAME, lines);
    }

    private static int indexOf(List<String> lines, Contract contract) {
        String wanted = formatContract(contract);
        for (int i = 0; i < lines.size(); i++) {
            if (String.join("|", split(lines.get(i))).equals(wanted)) return i;
        }
        // сумма могла быть записана в другом виде (например, 0 вместо 0.0)
        for (int i = 0; i < lines.size(); i++) {
            String[] p = split(lines.get(i));
            if (p.length == 7
                    && p[0].equals(contract.getClient().getName())
                    && p[1].equals(contract.getService().getName())
                    && p[2].equals(contract.getStartDate().toString())
                    && p[3].equals(contract.getEndDate().toString())
                    && p[4].equals(contract.getPaymentType().name())) {
                return i;
            }
        }
        return -1;
    }

    private static String[] split(String line) {
        String[] parts = line.split("\\|");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private static String formatContract(Contract contract) {
        return contract.getClient().getName() + "|" +
                contract.getService().getName() + "|" +
                contract.getStartDate() + "|" +
                contract.getEndDate() + "|" +
                contract.getPaymentType() + "|" +
                contract.getTotalCost() + "|" +
                contract.isPaid();
    }
}

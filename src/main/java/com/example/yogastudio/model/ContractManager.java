package com.example.yogastudio.model;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContractManager {
    private static final String F_NAME = "/Files/Contract.txt";

        public static List<Contract> readContracts(List<Client> clients, List<YogaService> services) {
        List<Contract> contracts = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(FileManager.class.getResourceAsStream(F_NAME)))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 7) continue;

                String clientName = parts[0].trim();
                String serviceName = parts[1].trim();
                LocalDate startDate = LocalDate.parse(parts[2].trim());
                LocalDate endDate = LocalDate.parse(parts[3].trim());
                Contract.PaymentType paymentType = Contract.PaymentType.valueOf(parts[4].trim());
                double cost = Double.parseDouble(parts[5].trim());
                boolean isPaid = Boolean.parseBoolean(parts[6].trim());

                Client client = clients.stream()
                        .filter(c -> c.getName().equals(clientName))
                        .findFirst()
                        .orElse(null);

                YogaService service = services.stream()
                        .filter(s -> s.getName().equals(serviceName))
                        .findFirst()
                        .orElse(null);

                if (client != null && service != null) {
                    contracts.add(new Contract(client, service, startDate, endDate, paymentType, cost, isPaid));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return contracts;
    }


    public static void addContract(Contract contract) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(F_NAME, true))) {
            writer.write(formatContract(contract));
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void editContract(Contract oldContract, Contract newContract, List<Contract> allContracts) {
        allContracts.remove(oldContract);
        allContracts.add(newContract);
        saveAllContracts(allContracts);
    }

    public static void deleteContract(Contract contract, List<Contract> allContracts) {
        allContracts.remove(contract);
        saveAllContracts(allContracts);
    }

    private static void saveAllContracts(List<Contract> contracts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(F_NAME))) {
            for (Contract contract : contracts) {
                writer.write(formatContract(contract));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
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


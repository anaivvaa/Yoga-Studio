package com.example.yogastudio.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Contract implements Payable, Serializable {
    private Client client;
    private YogaService service;
    private LocalDate startDate;
    private LocalDate endDate;
    private PaymentType paymentType;
    private double totalCost;
    private boolean isPaid;

    public enum PaymentType {
        PER_SESSION,
        SUBSCRIPTION
    }

    public Contract() {}

    public Contract(Client client, YogaService service, LocalDate startDate, LocalDate endDate, PaymentType paymentType) {
        this.client = client;
        this.service = service;
        this.startDate = startDate;
        this.endDate = endDate;
        this.paymentType = paymentType;
        this.isPaid = false;
        this.totalCost = calculateTotalCost();
    }

    public Contract(Client client, YogaService service, LocalDate startDate, LocalDate endDate,
                    PaymentType paymentType, double totalCost, boolean isPaid) {
        this.client = client;
        this.service = service;
        this.startDate = startDate;
        this.endDate = endDate;
        this.paymentType = paymentType;
        this.totalCost = totalCost;
        this.isPaid = isPaid;
    }

    private double calculateTotalCost() {
        if (paymentType == PaymentType.PER_SESSION) {
            return service.getPricePerHour() * service.getDurationInHours();
        } else if (paymentType == PaymentType.SUBSCRIPTION) {
            long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            return days * service.getPricePerHour() * service.getDurationInHours();
        }
        return 0;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public YogaService getService() {
        return service;
    }

    public void setService(YogaService service) {
        this.service = service;
        this.totalCost = calculateTotalCost();
    }

    public LocalDate getStartDate() {
        return startDate;
    }


    public LocalDate getEndDate() {
        return endDate;
    }
    public void setStartDate(LocalDate startDate) {
        if (endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        this.startDate = startDate;
        this.totalCost = calculateTotalCost();
    }

    public void setEndDate(LocalDate endDate) {
        if (startDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.endDate = endDate;
        this.totalCost = calculateTotalCost();
    }


    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
        this.totalCost = calculateTotalCost();
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    @Override
    public double calculatePayment() {
        return isPaid ? 0 : totalCost;
    }

    @Override
    public String toString() {
        return "Contract with " + client.getName() +
                ", service: " + service.getName() +
                ", from " + startDate +
                " to " + endDate +
                ", paymentType: " + paymentType +
                ", totalCost: " + totalCost;
    }

    public boolean isValidForDate(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}

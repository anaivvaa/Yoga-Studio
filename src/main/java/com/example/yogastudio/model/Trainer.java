package com.example.yogastudio.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Trainer extends Person implements Payable {
    private YogaService.YogaType specialization;
    private List<YogaService> services;
    private double ratePerHour;

    public Trainer() {
        super("", "", "");
        this.services = new ArrayList<>();
    }

    public Trainer(String name, String phone, String email, YogaService.YogaType specialization, double ratePerHour) {
        super(name, phone, email);
        this.specialization = specialization;
        this.ratePerHour = ratePerHour;
        this.services = new ArrayList<>();
    }

    public YogaService.YogaType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(YogaService.YogaType specialization) {
        this.specialization = specialization;
    }

    public List<YogaService> getServices() {
        return services;
    }

    public void addService(YogaService service) {
        services.add(service);
    }

    public double getRatePerHour() {
        return ratePerHour;
    }

    public void setRatePerHour(double ratePerHour) {
        this.ratePerHour = ratePerHour;
    }

    public boolean isAvailable(LocalDate date) {
        for (YogaService service : services) {
            if (date.equals(service.getDateTime().toLocalDate())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double calculatePayment() {
        double totalHours = 0;
        for (YogaService service : services) {
            totalHours += service.getDurationInHours();
        }
        return totalHours * ratePerHour;
    }

    @Override
    public String getRole() {
        return "Trainer";
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trainer)) return false;
        Trainer trainer = (Trainer) o;
        return name.equalsIgnoreCase(trainer.name) &&
                phone.equals(trainer.phone) &&
                email.equalsIgnoreCase(trainer.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), phone, email.toLowerCase());
    }

}

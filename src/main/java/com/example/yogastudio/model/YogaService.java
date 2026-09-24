package com.example.yogastudio.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class YogaService {
    private String name;
    private YogaType type;
    private String location;
    private double pricePerHour;
    private Trainer trainer;
    private int maxParticipants;
    private LocalDateTime dateTime;
    private double durationInHours;
    private YogaBranch branch;
    private List<Client> participants;

    public enum YogaType {
        SHAVASANA,
        VINYASA,
        HATHA,
        ASHTANGA,
        KUNDALINI,
        BIKRAM,
        YIN,
        POWER
    }

    public YogaService() {
        this.participants = new ArrayList<>();
    }

    public YogaService(String name, YogaType type, String location, double pricePerHour,
                       Trainer trainer, int maxParticipants, LocalDateTime dateTime,YogaBranch branch, double durationInHours) {
        this.name = name;
        this.type = type;
        this.location = location;
        this.pricePerHour = pricePerHour;
        this.trainer = trainer;
        this.maxParticipants = maxParticipants;
        this.dateTime = dateTime;
        this.branch = branch;
        this.durationInHours = durationInHours;
        this.participants = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public YogaType getType() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }
    public double getDurationInHours() {
        return durationInHours;
    }
    public Trainer getTrainer() {
        return trainer;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public List<Client> getParticipants() {
        return participants;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(YogaType type) {
        this.type = type;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public YogaBranch getBranch() { return branch;}

    public void setBranch(YogaBranch branch) {this.branch = branch;}

    public void setParticipants(List<Client> participants) {
        this.participants = participants;
    }

    public int getFreeSpots() {
        return maxParticipants - participants.size();
    }


    public double calculateDuration() {
        return durationInHours;
    }

    @Override
    public String toString() {
        return "YogaService{" +
                "name='" + name + '\'' +
                ", yoga type ='" + type + '\'' +
                ", location='" + location + '\'' +
                ", pricePerHour=" + pricePerHour +
                ", trainer=" + (trainer != null ? trainer.getName() : "None") +
                ", maxParticipants=" + maxParticipants +
                ", dateTime=" + dateTime +
                ", participantsCount=" + participants.size() +
                '}';
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        YogaService that = (YogaService) o;
        return name.equals(that.name) &&
                type == that.type &&
                location.equals(that.location) &&
                dateTime.equals(that.dateTime);
    }


}

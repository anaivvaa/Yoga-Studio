package com.example.yogastudio.model;

import java.time.LocalDate;
import java.util.Objects;

public class Accessory {
    private String name;
    private double price;
    private int quantity;
    private LocalDate purchaseDate;
    private YogaBranch branch;


    public Accessory() {
    }


    public Accessory(String name, double price, int quantity, LocalDate purchaseDate, YogaBranch branch) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.purchaseDate = purchaseDate;
        this.branch = branch;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public YogaBranch getBranch() {
        return branch;
    }

    public void setBranch(YogaBranch branch) {
        this.branch = branch;
    }


    public double getTotalCost() {
        return price * quantity;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Accessory other = (Accessory) obj;
        return name.equals(other.name)
                && purchaseDate.equals(other.purchaseDate)
                && Double.compare(price, other.price) == 0
                && quantity == other.quantity
                && (branch != null ? branch.getName().equals(other.branch.getName()) : other.branch == null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, price, quantity, purchaseDate, branch != null ? branch.getName() : null);
    }

    @Override
    public String toString() {
        return "Accessory{" +
                "name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", purchaseDate=" + purchaseDate +
                ", branch=" + (branch != null ? branch.getName() : "None") +
                ", totalCost=" + getTotalCost() +
                '}';
    }
}


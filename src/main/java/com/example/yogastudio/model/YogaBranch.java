package com.example.yogastudio.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class YogaBranch {
    private String name;
    private String address;
    private String phone;
    private String contactPerson;
    private String city;
    private List<YogaService> services;

    public YogaBranch() {
        this.services = new ArrayList<>();
    }

    public YogaBranch(String name, String address, String phone, String contactPerson, String city) {
        this();
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.contactPerson = contactPerson;
        this.city = city;
    }

    public YogaBranch(String name, String city, String address) {
        this();
        this.name = name;
        this.city = city;
        this.address = address;
        this.phone = "Not specified";
        this.contactPerson = "Not specified";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<YogaService> getServices() {
        return services;
    }

    public void setServices(List<YogaService> services) {
        this.services = services;
    }

    @Override
    public String toString() {
        return name;
    }

    public double convertPriceToEuro() {
        if (services.isEmpty()) return 0;

        double total = 0;
        for (YogaService service : services) {
            total += service.getPricePerHour();
        }
        double average = total / services.size();
        double exchangeRate = 0.93;
        return average * exchangeRate;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        YogaBranch that = (YogaBranch) o;
        return name.equals(that.name)
                && address.equals(that.address)
                && phone.equals(that.phone)
                && contactPerson.equals(that.contactPerson)
                && city.equals(that.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address, phone, contactPerson, city);
    }

}

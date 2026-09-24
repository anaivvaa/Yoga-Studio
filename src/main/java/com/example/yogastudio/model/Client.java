package com.example.yogastudio.model;

import java.util.Date;
import java.util.Objects;

public class Client extends Person {
    private String address;
    private Date birthDate;

    public Client() {
        super("", "", "");
    }

    public Client(String name, String phone, String email) {
        super(name, phone, email);
    }

    public Client(String name, String phone, String email, String address, Date birthDate) {
        super(name, phone, email);
        this.address = address;
        this.birthDate = birthDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    @Override
    public String getRole() {
        return "Client.txt";
    }

    @Override
    public String toString() {
        return getName();
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Client other = (Client) obj;
        return name.equals(other.name)
                && phone.equals(other.phone)
                && email.equals(other.email)
                && address.equals(other.address);
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, phone, email, address);
    }


}

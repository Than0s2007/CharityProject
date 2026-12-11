package com.charity.model;

import java.util.ArrayList;
import java.util.List;

public class Donor extends Person {

    private String nationalId;
    private String country;
    private String city;
    private List<String> phones;

    public Donor(int id, String name, String nationalId, String country, String city, List<String> phones) {
        super(id, name);
        this.nationalId = nationalId;
        this.country = country;
        this.city = city;
        this.phones = phones;
    }
    public Donor() {
        this.phones = new ArrayList<>();
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public List<String> getPhones() {
        return phones;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }

    @Override
    public String toString() {
        return this.getName();
    }
}
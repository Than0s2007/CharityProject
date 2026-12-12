
package com.charity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Donor extends Person {

    private String nationalId;
    private String country;
    private String city;
    private final List<String> phones = new ArrayList<>();

    public Donor(int id, String name, String nationalId,
                 String country, String city, List<String> phones) {

        super(id, name);

        setNationalId(nationalId);
        setCountry(country);
        setCity(city);

        if (phones != null) {
            for (String phone : phones) {
                addPhone(phone);
            }
        }
    }
    public Donor() {
        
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
        return Collections.unmodifiableList(phones);
    }

    public void setNationalId(String nationalId) {
        this.nationalId = requireNonBlank(nationalId, "nationalId");
    }

    public void setCountry(String country) {
        this.country = requireNonBlank(country, "country");
    }

    public void setCity(String city) {
        this.city = requireNonBlank(city, "city");
    }

    public void addPhone(String phone) {
        phone = requireNonBlank(phone, "phone");

        if (phones.contains(phone)) {
            throw new IllegalArgumentException("Phone already exists");
        }

        phones.add(phone);
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be null or blank"
            );
        }

        return value;
    }

    @Override
    public String toString() {
        return getName();
    }
}

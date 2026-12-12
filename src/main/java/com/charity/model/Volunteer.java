package com.charity.model;

public class Volunteer extends Person {

    private String gender;
    private String phone;
    private String role;

    public Volunteer() {
    }

    public Volunteer(int id, String name, String gender,
                     String phone, String role) {

        super(id, name);
        this.gender = gender;
        this.phone = phone;
        this.role = role;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return getName();
    }
}
package com.example.demo;

import java.io.Serializable;

public class dairy implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, name, address, contactPhone, email;

    public dairy(String id, String name, String address, String contactPhone, String email) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.contactPhone = contactPhone;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getContactPhone() { return contactPhone; }
    public String getEmail() { return email; }

    @Override
    public String toString() { return id + " - " + name; }
}

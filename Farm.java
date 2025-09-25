package com.example.demo;

import java.io.Serializable;

public class farm implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, name, address, contactPhone;

    public farm(String id, String name, String address, String contactPhone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.contactPhone = contactPhone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getContactPhone() { return contactPhone; }

    @Override
    public String toString() { return id + " - " + name; }
}

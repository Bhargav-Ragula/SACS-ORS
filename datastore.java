package com.example.demo;

import java.io.*;
import java.util.ArrayList;

public class datastore {
    private static final String FARMS_FILE = "farms.dat";
    private static final String DAIRIES_FILE = "dairies.dat";
    private static final String SUPPLIES_FILE = "supplies.dat";
    private static final String DELIVERIES_FILE = "deliveries.dat";

    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> loadFromFile(String filename) {
        File f = new File(filename);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object o = ois.readObject();
            if (o instanceof ArrayList<?>) return (ArrayList<T>) o;
            return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static <T> void saveToFile(String filename, ArrayList<T> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Public convenience methods
    public static ArrayList<farm> loadFarms() {
        return loadFromFile(FARMS_FILE);
    }
    public static ArrayList<dairy> loadDairies() {
        return loadFromFile(DAIRIES_FILE);
    }
    public static ArrayList<supplybatch> loadSupplies() {
        return loadFromFile(SUPPLIES_FILE);
    }
    public static ArrayList<delivery> loadDeliveries() {
        return loadFromFile(DELIVERIES_FILE);
    }

    public static void saveFarms(ArrayList<farm> list) {
        saveToFile(FARMS_FILE, list);
    }
    public static void saveDairies(ArrayList<dairy> list) {
        saveToFile(DAIRIES_FILE, list);
    }
    public static void saveSupplies(ArrayList<supplybatch> list) {
        saveToFile(SUPPLIES_FILE, list);
    }
    public static void saveDeliveries(ArrayList<delivery> list) {
        saveToFile(DELIVERIES_FILE, list);
    }
}

package com.plasticsegregation.model;

public class PlasticItem {
    private final int id;
    private final String name;
    private final PlasticType type;
    private final double weightKg;

    // Used when loading from the database
    public PlasticItem(int id, String name, PlasticType type, double weightKg) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.weightKg = weightKg;
    }

    // Used for new items that aren't saved yet
    public PlasticItem(String name, PlasticType type, double weightKg) {
        this(-1, name, type, weightKg);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public PlasticType getType() { return type; }
    public double getWeightKg() { return weightKg; }

    public String getBin() { return type.getBin(); }

    @Override
    public String toString() {
        return name + " (" + type + ", " + weightKg + " kg) -> " + type.getBin();
    }
}
package com.plasticsegregation.model;

public enum PlasticType {
    PET(1, "Polyethylene Terephthalate", "Recyclable - Blue Bin"),
    HDPE(2, "High-Density Polyethylene", "Recyclable - Blue Bin"),
    PVC(3, "Polyvinyl Chloride", "Special Disposal - Red Bin"),
    LDPE(4, "Low-Density Polyethylene", "Recyclable - Green Bin"),
    PP(5, "Polypropylene", "Recyclable - Green Bin"),
    PS(6, "Polystyrene", "Special Disposal - Red Bin"),
    OTHER(7, "Other Plastics", "General Waste - Black Bin");

    private final int code;
    private final String fullName;
    private final String bin;

    PlasticType(int code, String fullName, String bin) {
        this.code = code;
        this.fullName = fullName;
        this.bin = bin;
    }

    public int getCode() { return code; }
    public String getFullName() { return fullName; }
    public String getBin() { return bin; }

    @Override
    public String toString() {
        return code + " - " + name() + " (" + fullName + ")";
    }
}
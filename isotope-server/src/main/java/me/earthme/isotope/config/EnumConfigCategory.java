package me.earthme.isotope.config;

public enum EnumConfigCategory {
    OPTIMIZATIONS("optimizations"),
    FIXES("fixes"),
    MISC("misc"),
    GAMEPLAY("gameplay");

    private final String baseKeyName;

    EnumConfigCategory(String baseKeyName) {
        this.baseKeyName = baseKeyName;
    }

    public String getBaseKeyName() {
        return this.baseKeyName;
    }
}

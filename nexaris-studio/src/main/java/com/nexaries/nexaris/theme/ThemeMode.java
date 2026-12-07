package com.nexaries.nexaris.theme;

public enum ThemeMode {
    DARK("Oscuro", "com.formdev.flatlaf.FlatDarkLaf"),
    LIGHT("Claro", "com.formdev.flatlaf.FlatLightLaf");
    private final String displayName;
    private final String lookAndFeelClass;
    ThemeMode(String displayName, String lookAndFeelClass) { this.displayName = displayName; this.lookAndFeelClass = lookAndFeelClass; }
    public String displayName() { return displayName; }
    String lookAndFeelClass() { return lookAndFeelClass; }
}

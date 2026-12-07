package com.nexaries.nexaris.theme;

import java.awt.Color;

/** Paletas de acento integradas para mantener una apariencia consistente. */
public enum ThemeAccent {
    BLUE("Azul", new Color(45, 125, 210)),
    PURPLE("Violeta", new Color(132, 91, 205)),
    GREEN("Verde", new Color(45, 155, 105)),
    ORANGE("Naranja", new Color(220, 130, 45));

    private final String displayName;
    private final Color color;
    ThemeAccent(String displayName, Color color) { this.displayName = displayName; this.color = color; }
    public String displayName() { return displayName; }
    public Color color() { return color; }
}

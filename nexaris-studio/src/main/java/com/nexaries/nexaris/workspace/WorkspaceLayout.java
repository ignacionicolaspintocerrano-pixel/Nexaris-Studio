package com.nexaries.nexaris.workspace;

import java.util.LinkedHashMap;
import java.util.Map;

/** Estado serializable de una distribución de trabajo. */
public final class WorkspaceLayout {
    private String name;
    private int dividerLocation;
    private final Map<String, Boolean> panelVisibility = new LinkedHashMap<>();
    private final Map<String, String> panelPositions = new LinkedHashMap<>();

    public WorkspaceLayout() { this("Predeterminado"); }
    public WorkspaceLayout(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("El nombre del espacio no puede estar vacío");
        this.name = name;
        this.dividerLocation = 720;
    }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("El nombre del espacio no puede estar vacío");
        this.name = name;
    }
    public int getDividerLocation() { return dividerLocation; }
    public void setDividerLocation(int value) { if (value < 0) throw new IllegalArgumentException("Divisor inválido"); dividerLocation = value; }
    public Map<String, Boolean> getPanelVisibility() { return panelVisibility; }
    public Map<String, String> getPanelPositions() { return panelPositions; }
    public void setPanelVisible(String panelId, boolean visible) { requireId(panelId); panelVisibility.put(panelId, visible); }
    public boolean isPanelVisible(String panelId, boolean defaultValue) { return panelVisibility.getOrDefault(panelId, defaultValue); }
    public void setPanelPosition(String panelId, String position) {
        requireId(panelId);
        if (position == null || position.isBlank()) throw new IllegalArgumentException("La posición no puede estar vacía");
        panelPositions.put(panelId, position);
    }
    private static void requireId(String id) { if (id == null || id.isBlank()) throw new IllegalArgumentException("El ID del panel no puede estar vacío"); }
}

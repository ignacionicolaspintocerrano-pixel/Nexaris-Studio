package com.nexaries.nexaris.marketplace;

import java.util.List;
import java.util.Locale;

/** Catálogo local demostrativo; no consulta servidores ni instala paquetes. */
public final class MarketplaceCatalog {
    public record Listing(String id, String name, String category, String description, String availability) {}
    private final List<Listing> listings = List.of(
        new Listing("sample.java-tools", "Java Tools (ejemplo)", "Desarrollo", "Ficha de ejemplo para extensiones Java.", "Ficha local; paquete no disponible"),
        new Listing("sample.python-tools", "Python Tools (ejemplo)", "Desarrollo", "Ficha de ejemplo para herramientas Python.", "Ficha local; paquete no disponible"),
        new Listing("sample.theme-blue", "Blue Workspace Theme (ejemplo)", "Apariencia", "Ejemplo de ficha de tema.", "Ficha local; paquete no disponible")
    );
    public List<Listing> search(String query) {
        String q = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        return listings.stream().filter(x -> q.isEmpty() || (x.name()+" "+x.category()+" "+x.description()).toLowerCase(Locale.ROOT).contains(q)).toList();
    }
    public List<Listing> all() { return listings; }
}

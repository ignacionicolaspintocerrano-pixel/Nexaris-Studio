package com.nexaries.nexaris.help;

import java.util.List;
import java.util.Locale;

/** Ayuda integrada y recorrido de inicio, sin conexión externa. */
public final class HelpCenter {
    public record Topic(String title, String category, String body) {}
    private final List<Topic> topics = List.of(
        new Topic("Abrir un proyecto", "Primeros pasos", "Usá Project Manager para seleccionar la carpeta raíz. Nexaris inspecciona el proyecto local."),
        new Topic("Buscar código", "Editor", "Search & Navigation permite buscar texto y abrir la coincidencia en su archivo."),
        new Topic("Terminal", "Herramientas", "La terminal no ejecuta comandos por sí sola. Revisá cada comando antes de confirmarlo."),
        new Topic("Extensiones", "Complementos", "Los paquetes se inspeccionan como archivos. No se cargan ni ejecutan automáticamente."),
        new Topic("Cloud y colaboración", "Conectividad", "La versión actual prepara planes y sesiones locales. No sube archivos ni invita usuarios."),
        new Topic("Copias de seguridad", "Seguridad", "Revisá el destino y el contenido antes de crear o restaurar una copia.")
    );
    public List<Topic> search(String query) {
        String q = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        return topics.stream().filter(t -> q.isEmpty() || (t.title()+" "+t.category()+" "+t.body()).toLowerCase(Locale.ROOT).contains(q)).toList();
    }
    public List<Topic> all() { return topics; }
}

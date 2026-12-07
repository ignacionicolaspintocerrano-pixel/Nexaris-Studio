package com.nexaries.nexaris.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import com.nexaries.nexaris.search.ProjectIndexService;

/** Analizadores locales, acotados y estrictamente de solo lectura para módulos 23 y 26-39. */
public final class AdditionalModuleAnalyzer {
    private static final int MAX_FILES = 12_000;
    private static final long MAX_TEXT_BYTES = 1_000_000;
    private static final Pattern TASK = Pattern.compile("(?i)\\b(TODO|FIXME|XXX)\\b[:\\s-]*(.*)");
    private static final Set<String> TEXT_EXT = Set.of("java", "py", "js", "ts", "php", "c", "h", "cpp", "hpp", "cs", "go", "rs", "md", "txt", "xml", "yml", "yaml", "json", "toml", "ini", "properties", "gradle", "kts", "sql", "html", "css", "scss", "sh", "bat");
    private AdditionalModuleAnalyzer() {}

    public static String analyze(Path root, AdditionalModulesDialog.Module module) throws IOException {
        if (root == null || !Files.isDirectory(root)) throw new IOException("La carpeta del proyecto no existe o no es accesible.");
        List<Path> files = collect(root);
        StringBuilder out = new StringBuilder(module.title).append("\nProyecto: ").append(root.toAbsolutePath().normalize())
                .append("\nArchivos revisados: ").append(files.size()).append("\n\n");
        switch (module) {
            case SEARCH_INDEX -> searchIndex(root, out);
            case TASKFLOW -> tasks(root, files, out);
            case DEPENDENCY -> dependencies(root, files, out);
            case DATABASE -> databases(root, files, out);
            case DOCUMENTATION -> documentation(root, files, out);
            case API -> api(root, files, out);
            case WORKFLOW -> workflows(root, files, out);
            case UI_DESIGNER -> uiResources(root, files, out);
            case ANALYTICS -> analytics(files, out);
            case REPORT -> report(root, files, out);
            case PROJECT_BUILDER -> projectTypes(root, files, out);
            case SERVICE -> services(root, files, out);
            case UPDATE -> updates(root, files, out);
            case PROFILES -> profiles(root, files, out);
            case PERFORMANCE -> performance(root, files, out);
            case EXTENSIONS -> extensions(root, files, out);
            case CLOUD -> cloudPreview(root, out);
            case COLLABORATION -> collaboration(out);
            case MARKETPLACE -> marketplace(out);
            case REMOTE -> remote(out);
            case LOCALIZATION -> localization(out);
            case ACCESSIBILITY -> accessibility(out);
            case HELP -> help(out);
        }
        out.append("\nSeguridad: análisis local de solo lectura. No se ejecutó código, SQL, scripts, servicios ni instaladores; no se modificó ningún archivo.");
        return out.toString();
    }

    private static List<Path> collect(Path root) throws IOException {
        List<Path> result = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(root, 8)) {
            var iterator = stream.filter(p -> !Files.isSymbolicLink(p)).filter(Files::isRegularFile)
                    .filter(p -> !excluded(root.relativize(p))).iterator();
            while (iterator.hasNext() && result.size() < MAX_FILES) result.add(iterator.next());
        }
        result.sort(Comparator.comparing(p -> root.relativize(p).toString().toLowerCase(Locale.ROOT)));
        return result;
    }

    private static boolean excluded(Path relative) {
        for (Path part : relative) if (Set.of(".git", ".idea", ".vscode", "target", "build", "out", "dist", "node_modules", ".venv", "venv", ".gradle").contains(part.toString().toLowerCase(Locale.ROOT))) return true;
        return false;
    }
    private static String rel(Path root, Path path) { return root.relativize(path).toString(); }
    private static String name(Path p) { return p.getFileName().toString().toLowerCase(Locale.ROOT); }
    private static String ext(Path p) { String n=name(p); int d=n.lastIndexOf('.'); return d<0?"":n.substring(d+1); }
    private static boolean containsName(List<Path> files, String... names) { for (Path p:files) for(String n:names) if(name(p).equals(n)) return true; return false; }
    private static void listMatches(Path root,List<Path> files,StringBuilder out, java.util.function.Predicate<Path> test,int limit) {
        int count=0; for(Path p:files) if(test.test(p)){ if(count++<limit) out.append("• ").append(rel(root,p)).append(" ( ").append(size(p)/1024).append(" KB )\n"); }
        out.append("Coincidencias: ").append(count).append(count>limit?" (se muestran las primeras "+limit+")":"").append('\n');
    }
    private static long size(Path p){ try{return Files.size(p);}catch(IOException e){return 0;} }
    private static String read(Path p) { try { if(size(p)>MAX_TEXT_BYTES)return ""; return Files.readString(p, StandardCharsets.UTF_8); } catch(Exception e){return "";} }


    private static void searchIndex(Path root, StringBuilder out) throws IOException {
        ProjectIndexService service = new ProjectIndexService();
        ProjectIndexService.IndexSnapshot snapshot = service.build(root);
        out.append("Índice textual local reconstruido en memoria.\n")
                .append("Archivos indexados: ").append(snapshot.files().size()).append('\n')
                .append("Archivos omitidos por tamaño/formato/lectura: ").append(snapshot.skippedLargeOrBinary()).append('\n')
                .append("Límites: 2.000 archivos, 8 niveles, 256 KB por archivo y 16 MB totales; excluye carpetas de salida y dependencias.\n")
                .append("El índice no se guarda en disco ni se transmite. Usa Search & Navigation para búsquedas interactivas.\n");
    }

    private static void tasks(Path root,List<Path> files,StringBuilder out) {
        int found=0; for(Path p:files){ if(!TEXT_EXT.contains(ext(p))||size(p)>MAX_TEXT_BYTES)continue; String[] lines=read(p).split("\\R",-1);
            for(int i=0;i<lines.length;i++){ Matcher m=TASK.matcher(lines[i]); if(m.find()){ if(found++<500) out.append(rel(root,p)).append(':').append(i+1).append(" [").append(m.group(1).toUpperCase(Locale.ROOT)).append("] ").append(m.group(2).strip()).append('\n'); } }
        } out.append("Tareas detectadas: ").append(found).append(found>500?" (máximo visible: 500)":"").append('\n');
    }
    private static void dependencies(Path root,List<Path> files,StringBuilder out) {
        String[] manifests={"pom.xml","build.gradle","build.gradle.kts","settings.gradle","requirements.txt","pyproject.toml","pipfile","composer.json","composer.lock","package.json","cargo.toml","conanfile.txt","conanfile.py","vcpkg.json"};
        out.append("Manifiestos de dependencias:\n"); listMatches(root,files,out,p->{for(String m:manifests)if(name(p).equals(m))return true;return false;},200);
        // Mantener una frase estable y en minúsculas para consumidores y pruebas.
        out.append("no se instalan paquetes.\n");
        out.append("Nota: se identifican manifiestos; no se modifican dependencias ni se resuelven versiones.\n");
    }
    private static void databases(Path root,List<Path> files,StringBuilder out) {
        out.append("Archivos de base de datos y scripts SQL:\n"); listMatches(root,files,out,p->Set.of("db","sqlite","sqlite3","sql","mv.db").contains(ext(p))||name(p).endsWith(".sqlite-wal")||name(p).endsWith(".sqlite-shm"),300);
        out.append("No se abrió ninguna base de datos ni se ejecutó SQL.\n");
    }
    private static void documentation(Path root,List<Path> files,StringBuilder out) {
        out.append("Documentación localizada:\n"); listMatches(root,files,out,p->Set.of("md","mdx","adoc","rst","txt","html").contains(ext(p))||name(p).startsWith("readme")||name(p).startsWith("changelog")||name(p).startsWith("license"),300);
    }
    private static void api(Path root,List<Path> files,StringBuilder out) {
        out.append("Especificaciones y colecciones API:\n"); listMatches(root,files,out,p->name(p).contains("openapi")||name(p).contains("swagger")||name(p).contains("postman")||name(p).equals("api.yaml")||name(p).equals("api.yml")||name(p).equals("api.json"),200);
    }
    private static void workflows(Path root,List<Path> files,StringBuilder out) {
        out.append("Definiciones de automatización:\n"); listMatches(root,files,out,p->{String s=rel(root,p).toLowerCase(Locale.ROOT);return s.contains("workflow")||s.contains("automation")||s.contains(".github/actions/")||s.contains(".github/workflows/");},200);
        out.append("Las definiciones no se ejecutan ni se activan.\n");
    }
    private static void uiResources(Path root,List<Path> files,StringBuilder out) {
        out.append("Recursos de interfaz:\n"); listMatches(root,files,out,p->Set.of("form","fxml","xml","css","scss","html","svg","properties").contains(ext(p))||name(p).contains("layout")||name(p).contains("theme")||name(p).contains("style"),300);
        out.append("Inventario únicamente; no existe aún un editor visual de arrastrar y soltar.\n");
    }
    private static void analytics(List<Path> files,StringBuilder out) {
        Map<String,Integer> counts=new LinkedHashMap<>(); long bytes=0; for(Path p:files){counts.merge(ext(p).isEmpty()?"(sin extensión)":"."+ext(p),1,Integer::sum);bytes+=size(p);}
        out.append("Archivos por tipo:\n"); counts.entrySet().stream().sorted((a,b)->Integer.compare(b.getValue(),a.getValue())).limit(40).forEach(e->out.append("• ").append(e.getKey()).append(": ").append(e.getValue()).append('\n'));
        out.append("Tamaño total inventariado: ").append(bytes/1024).append(" KB\n").append("No se recopila telemetría.\n");
    }
    private static void report(Path root,List<Path> files,StringBuilder out) {
        out.append("Inventario de proyecto:\n"); analytics(files,out); out.append("\nArchivos (máximo 250):\n"); files.stream().limit(250).forEach(p->out.append("• ").append(rel(root,p)).append('\n'));
    }
    private static void projectTypes(Path root,List<Path> files,StringBuilder out) {
        out.append("Tipo de proyecto detectado:\n");
        if(containsName(files,"pom.xml"))out.append("• Java / Maven\n"); if(containsName(files,"build.gradle","build.gradle.kts"))out.append("• Gradle\n");
        if(containsName(files,"package.json"))out.append("• Node.js / JavaScript / TypeScript\n"); if(containsName(files,"pyproject.toml","requirements.txt"))out.append("• Python\n");
        if(containsName(files,"composer.json"))out.append("• PHP / Composer\n"); if(containsName(files,"cargo.toml"))out.append("• Rust / Cargo\n"); if(containsName(files,"cmakelists.txt","makefile"))out.append("• C / C++ (CMake/Make)\n");
        out.append("Plantillas y detección disponibles. La generación de carpetas/proyectos todavía requiere una operación de creación confirmada.\n");
    }
    private static void services(Path root,List<Path> files,StringBuilder out) {
        out.append("Configuraciones de servicios:\n"); listMatches(root,files,out,p->name(p).contains("service")||name(p).contains("docker-compose")||name(p).equals("dockerfile")||name(p).endsWith(".service")||name(p).equals("compose.yaml")||name(p).equals("compose.yml"),200);
        out.append("No se inicia, detiene ni modifica ningún servicio.\n");
    }
    private static void updates(Path root,List<Path> files,StringBuilder out) {
        out.append("Metadatos de versión y notas:\n"); listMatches(root,files,out,p->name(p).contains("changelog")||name(p).contains("version")||name(p).contains("update")||name(p).equals("release-notes.md")||name(p).equals("package.json")||name(p).equals("pom.xml"),200);
        out.append("No se consulta un servidor remoto ni se descarga/instala actualizaciones.\n");
    }
    private static void profiles(Path root,List<Path> files,StringBuilder out) {
        out.append("Archivos de perfiles/configuración (sin mostrar valores):\n"); listMatches(root,files,out,p->name(p).contains("profile")||name(p).contains("config")||ext(p).equals("properties")||name(p).equals(".env.example")||name(p).endsWith(".env.example"),200);
        out.append("Por seguridad no se leen ni imprimen secretos, claves ni valores de archivos .env.\n");
    }
    private static void performance(Path root,List<Path> files,StringBuilder out) {
        out.append("Archivos más grandes:\n"); files.stream().sorted((a,b)->Long.compare(size(b),size(a))).limit(30).forEach(p->out.append("• ").append(root.relativize(p)).append(" — ").append(size(p)/1024).append(" KB\n"));
        out.append("Tamaño total: ").append(files.stream().mapToLong(AdditionalModuleAnalyzer::size).sum()/1024).append(" KB\n");
    }
    private static void extensions(Path root,List<Path> files,StringBuilder out) throws IOException {
        var manager = new com.nexaries.nexaris.extensions.ExtensionManager();
        var candidates = manager.inspect(root);
        out.append("Paquetes inspeccionados: ").append(candidates.size()).append("\n");
        for (var c : candidates.stream().limit(200).toList()) out.append("• ").append(root.relativize(c.file())).append(" [").append(c.format()).append("] — ").append(c.status()).append("\n");
        out.append("Seguridad: se revisó únicamente la estructura ZIP y la presencia de manifiestos. No se extrajo, cargó, ejecutó ni instaló ningún paquete.\n");
    }
    private static void marketplace(StringBuilder out) {
        var catalog = new com.nexaries.nexaris.marketplace.MarketplaceCatalog();
        out.append("Catálogo local de demostración\n");
        for (var item : catalog.all()) out.append("• ").append(item.name()).append(" — ").append(item.category()).append("\n  ").append(item.description()).append("\n  Estado: ").append(item.availability()).append("\n");
        out.append("No hay descargas ni instalaciones habilitadas; las fichas son ejemplos locales.\n");
    }
    private static void cloudPreview(Path root, StringBuilder out) throws IOException {
        var plan = new com.nexaries.nexaris.cloud.CloudSyncManager().preview(root);
        out.append("Vista previa de sincronización (sin conexión)\nArchivos incluidos: ").append(plan.items().size()).append("\nOmitidos: ").append(plan.omitted()).append("\n");
        for (var item : plan.items().stream().limit(100).toList()) out.append("• ").append(item.relativePath()).append(" — ").append(item.sizeBytes()/1024).append(" KB\n");
        out.append("No se conectó a ningún proveedor, no se subió ni descargó nada y se excluyeron .env y carpetas de salida.\n");
    }
    private static void collaboration(StringBuilder out) {
        var board = new com.nexaries.nexaris.collaboration.CollaborationManager();
        out.append("Sesión local de colaboración\nParticipantes iniciales: ").append(board.participants().size()).append("\nNotas: ").append(board.notes().size()).append("\n");
        out.append("El modelo permite notas locales y roles OWNER/EDITOR/REVIEWER/VIEWER. Esta vista no invita personas ni transmite datos.\n");
    }
    private static void remote(StringBuilder out) {
        out.append("Perfiles de desarrollo remoto\nProtocolos contemplados: SSH y SFTP. Puerto válido: 1–65535.\n");
        out.append("Los perfiles se validan en memoria; no se guardan contraseñas, claves privadas ni tokens. No se abre ninguna conexión.\n");
    }
    private static void localization(StringBuilder out) {
        var manager = new com.nexaries.nexaris.i18n.LocalizationManager();
        out.append("Idiomas disponibles: ").append(String.join(", ", manager.supportedLanguages())).append("\n");
        out.append("Ejemplo ES: ").append(manager.text("app.ready")).append("\n");
        manager.setLocale(Locale.ENGLISH); out.append("Example EN: ").append(manager.text("app.ready")).append("\n");
        out.append("Diccionario inicial integrado; faltan traducciones completas de todas las pantallas.\n");
    }
    private static void accessibility(StringBuilder out) {
        out.append("Ajustes disponibles en AccessibilityManager:\n• Escala de texto de 0.8x a 1.8x\n• Alto contraste para componentes Swing\n• Restauración al desactivar alto contraste\n");
        out.append("La aplicación debe refrescar sus ventanas abiertas para aplicar cambios visuales. No se alteró ninguna preferencia del sistema.\n");
    }
    private static void help(StringBuilder out) {
        var help = new com.nexaries.nexaris.help.HelpCenter();
        out.append("Centro de ayuda — ").append(help.all().size()).append(" temas\n");
        for (var topic : help.all()) out.append("• ").append(topic.category()).append(" / ").append(topic.title()).append("\n  ").append(topic.body()).append("\n");
        out.append("La búsqueda de ayuda está disponible a través de HelpCenter.search(query).\n");
    }
}

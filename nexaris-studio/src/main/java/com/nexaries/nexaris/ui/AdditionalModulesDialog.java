package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.BoxLayout;
import javax.swing.SwingUtilities;

/** Primeras interfaces de los módulos complementarios de Nexaris Studio. */
public final class AdditionalModulesDialog extends JDialog {
    public enum Module {
        SEARCH_INDEX("Search & Index Service", "Construye un índice textual local, temporal y reconstruible del proyecto; permite buscar por contenido.", true),
        DEPENDENCY("Dependency Manager", "Localiza manifiestos de dependencias. No instala, actualiza ni elimina paquetes.", true),
        DATABASE("Database Manager", "Localiza archivos de bases de datos del proyecto. Esta versión es de consulta; no ejecuta SQL ni altera datos.", true),
        DOCUMENTATION("Documentation Manager", "Localiza documentación Markdown, AsciiDoc, reStructuredText y Javadoc/Doxygen habituales.", true),
        API("API Manager", "Localiza especificaciones OpenAPI/Swagger y colecciones de API presentes en el proyecto.", true),
        WORKFLOW("Workflow & Automation Manager", "Localiza definiciones de flujos existentes. La ejecución y edición de automatizaciones quedan para una etapa posterior.", true),
        CLOUD("Cloud & Sync Manager", "Previsualiza qué archivos formarían parte de una sincronización; no transmite datos.", true),
        COLLABORATION("Collaboration Manager", "Tablero local de sesión, participantes y notas; no invita ni conecta usuarios.", false),
        MARKETPLACE("Marketplace Manager", "Catálogo local de fichas de ejemplo; no descarga ni instala extensiones.", false),
        UI_DESIGNER("UI Designer & Interface Builder", "Vista inicial para organizar recursos de interfaz. El diseñador visual editable queda pendiente.", true),
        ANALYTICS("Analytics & Insights Manager", "Genera un resumen local de archivos por tipo. No recopila telemetría ni envía datos.", true),
        REPORT("Report Generator", "Genera informes locales de inventario y estructura del proyecto, sin exportar ni modificar archivos.", true),
        TASKFLOW("TaskFlow / Task Manager", "Detecta marcadores TODO, FIXME y tareas pendientes en archivos de texto; no ejecuta tareas.", true),
        PROJECT_BUILDER("Project Builder", "Detecta manifiestos y estructuras de proyectos para orientar la creación de nuevos proyectos.", true),
        SERVICE("Service Manager", "Localiza definiciones y configuraciones de servicios; no inicia, detiene ni cambia servicios.", true),
        UPDATE("Update Manager", "Localiza archivos de versión, changelog y configuración de actualización; no descarga ni instala nada.", true),
        PROFILES("Environment & Profile Manager", "Localiza configuraciones de perfiles y entornos sin activarlos ni modificarlos.", true),
        PERFORMANCE("Performance & Resource Manager", "Analiza tamaños y distribución de archivos para detectar recursos grandes; no mide procesos externos.", true),
        EXTENSIONS("Extension & Plugin Manager", "Inspecciona paquetes y manifiestos sin extraerlos, cargarlos ni ejecutarlos.", true),
        REMOTE("Remote Development Manager", "Valida perfiles SSH/SFTP sin guardar credenciales ni conectarse.", false),
        LOCALIZATION("Localization Manager", "Consulta idiomas y textos traducidos disponibles.", false),
        ACCESSIBILITY("Accessibility Manager", "Muestra ajustes de legibilidad y alto contraste disponibles.", false),
        HELP("Help & Onboarding Center", "Ayuda integrada y guía de primeros pasos con búsqueda.", false);

        final String title;
        final String description;
        final boolean scanAvailable;
        Module(String title, String description, boolean scanAvailable) {
            this.title = title;
            this.description = description;
            this.scanAvailable = scanAvailable;
        }
    }

    private final Path projectRoot;
    private final Module module;
    private final JTextArea output = new JTextArea();
    private final JLabel status = new JLabel("Listo");
    private final com.nexaries.nexaris.marketplace.MarketplaceCatalog marketplace = new com.nexaries.nexaris.marketplace.MarketplaceCatalog();
    private final com.nexaries.nexaris.collaboration.CollaborationManager collaboration = new com.nexaries.nexaris.collaboration.CollaborationManager();
    private final com.nexaries.nexaris.remote.RemoteDevelopmentManager remote = new com.nexaries.nexaris.remote.RemoteDevelopmentManager();

    public AdditionalModulesDialog(java.awt.Frame owner, Path projectRoot, Module module) {
        super(owner, module.title, true);
        this.projectRoot = projectRoot;
        this.module = module;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 470);
        setMinimumSize(new Dimension(560, 360));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel description = new JLabel("  " + module.description);
        description.setAlignmentX(LEFT_ALIGNMENT);
        header.add(description);
        JPanel moduleActions = createModuleActions();
        if (moduleActions != null) {
            moduleActions.setAlignmentX(LEFT_ALIGNMENT);
            header.add(moduleActions);
        }
        add(header, BorderLayout.NORTH);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setText(initialMessage());
        add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (module.scanAvailable) {
            JButton scan = new JButton(module == Module.UI_DESIGNER ? "Buscar recursos de interfaz" : "Analizar proyecto");
            scan.addActionListener(e -> scanProject());
            actions.add(scan);
        }
        JButton close = new JButton("Cerrar");
        close.addActionListener(e -> dispose());
        actions.add(close);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    private String initialMessage() {
        return switch (module) {
            case MARKETPLACE -> "Catálogo local de ejemplo. Busca fichas por nombre, categoría o descripción. No hay descargas ni instalaciones.";
            case COLLABORATION -> "Sesión local en memoria. Agrega notas para esta sesión; no se comparten ni se guardan en un servidor.";
            case REMOTE -> "Valida perfiles SSH/SFTP localmente. No se abre ninguna conexión ni se guardan credenciales.";
            default -> module.scanAvailable
                    ? "Módulo inicializado.\nProyecto: " + projectRoot + "\n\nPulsa «Analizar proyecto» para una exploración local de solo lectura."
                    : "Módulo inicializado.\n\nEste componente está preparado como punto de entrada. Sus funciones conectadas se incorporarán en una fase posterior.";
        };
    }

    private JPanel createModuleActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        switch (module) {
            case MARKETPLACE -> {
                JTextField query = new JTextField(22);
                JButton search = new JButton("Buscar catálogo local");
                search.addActionListener(e -> {
                    StringBuilder text = new StringBuilder("Resultados del catálogo local\n\n");
                    var results = marketplace.search(query.getText());
                    for (var item : results) {
                        text.append("• ").append(item.name()).append(" — ").append(item.category())
                                .append("\n  ").append(item.description())
                                .append("\n  Estado: ").append(item.availability()).append("\n\n");
                    }
                    if (results.isEmpty()) text.append("No se encontraron fichas.\n");
                    text.append("No hay descargas ni instalaciones habilitadas.");
                    output.setText(text.toString());
                    status.setText(results.size() + " ficha(s) encontrada(s)");
                });
                panel.add(new JLabel("Buscar:"));
                panel.add(query);
                panel.add(search);
            }
            case COLLABORATION -> {
                JTextField author = new JTextField("Usuario local", 12);
                JTextField note = new JTextField(24);
                JButton add = new JButton("Agregar nota local");
                add.addActionListener(e -> {
                    try {
                        collaboration.addLocalNote(author.getText(), note.getText());
                        note.setText("");
                        StringBuilder text = new StringBuilder("Tablero de colaboración local\nParticipantes: ");
                        text.append(collaboration.participants().size()).append("\n\nNotas:\n");
                        for (var item : collaboration.notes()) {
                            text.append("• ").append(item.author()).append(" — ").append(item.createdAt())
                                    .append("\n  ").append(item.text()).append("\n");
                        }
                        text.append("\nLas notas permanecen en memoria y no se comparten por red.");
                        output.setText(text.toString());
                        status.setText("Nota agregada a la sesión local");
                    } catch (IllegalArgumentException ex) {
                        javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), module.title,
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                });
                panel.add(new JLabel("Autor:"));
                panel.add(author);
                panel.add(new JLabel("Nota:"));
                panel.add(note);
                panel.add(add);
            }
            case REMOTE -> {
                JTextField name = new JTextField(9);
                JTextField host = new JTextField(12);
                JTextField user = new JTextField(9);
                JTextField port = new JTextField("22", 4);
                JComboBox<String> protocol = new JComboBox<>(new String[]{"SSH", "SFTP"});
                JButton validate = new JButton("Validar perfil");
                validate.addActionListener(e -> {
                    try {
                        int portNumber = Integer.parseInt(port.getText().strip());
                        remote.validateAndAdd(name.getText(), host.getText(), portNumber, user.getText(),
                                String.valueOf(protocol.getSelectedItem()));
                        StringBuilder text = new StringBuilder("Perfiles remotos validados (solo memoria)\n\n");
                        for (var item : remote.profiles()) {
                            text.append("• ").append(item.name()).append(" — ").append(item.user())
                                    .append("@").append(item.host()).append(":").append(item.port())
                                    .append(" (").append(item.protocol()).append(")\n");
                        }
                        text.append("\nNo se guardan credenciales ni se abre ninguna conexión.");
                        output.setText(text.toString());
                        status.setText("Perfil validado");
                    } catch (NumberFormatException ex) {
                        javax.swing.JOptionPane.showMessageDialog(this, "El puerto debe ser un número.",
                                module.title, javax.swing.JOptionPane.WARNING_MESSAGE);
                    } catch (IllegalArgumentException ex) {
                        javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), module.title,
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                });
                panel.add(new JLabel("Perfil:")); panel.add(name);
                panel.add(new JLabel("Host:")); panel.add(host);
                panel.add(new JLabel("Usuario:")); panel.add(user);
                panel.add(new JLabel("Puerto:")); panel.add(port);
                panel.add(protocol); panel.add(validate);
            }
            default -> { return null; }
        }
        return panel;
    }

    private void scanProject() {
        status.setText("Analizando en modo de solo lectura...");
        output.setText("Analizando " + projectRoot + " ...\n");
        new javax.swing.SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return AdditionalModuleAnalyzer.analyze(projectRoot, module);
            }
            @Override protected void done() {
                try {
                    output.setText(get());
                    status.setText("Análisis terminado");
                    output.setCaretPosition(0);
                } catch (Exception ex) {
                    output.setText("No se pudo completar el análisis: " + ex.getMessage());
                    status.setText("Análisis incompleto");
                }
            }
        }.execute();
    }

}

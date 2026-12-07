package com.nexaries.nexaris.ui;

import com.nexaries.nexaris.events.EventManager;
import com.nexaries.nexaris.notifications.NotificationCenter;
import com.nexaries.nexaris.notifications.NotificationLevel;
import com.nexaries.nexaris.theme.ThemeManager;
import com.nexaries.nexaris.theme.ThemeMode;
import com.nexaries.nexaris.workspace.WorkspaceManager;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JSplitPane;

/** Ventana principal con Project Manager y terminal integrada. */
public final class MainWindow extends JFrame {
    private final TerminalPanel terminalPanel = new TerminalPanel();
    private final ProjectManagerPanel projectManagerPanel = new ProjectManagerPanel();
    private final JSplitPane workspaceSplit;
    private boolean terminalVisible;
    private boolean closing;
    private final EventManager eventManager = new EventManager();
    private final NotificationCenter notificationCenter = new NotificationCenter(eventManager);
    private final ThemeManager themeManager = new ThemeManager();
    private final WorkspaceManager workspaceManager = new WorkspaceManager(
            java.nio.file.Path.of(System.getProperty("user.home"), ".nexaris", "workspace.json"));
    private JMenuItem notificationMenuItem;
    private javax.swing.JDialog floatingTerminalDialog;

    public MainWindow(String applicationName, String version) {
        super(applicationName);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        restoreNotificationHistory();
        notificationCenter.addListener(item -> javax.swing.SwingUtilities.invokeLater(this::refreshNotificationMenu));
        notificationCenter.addChangeListener(() -> javax.swing.SwingUtilities.invokeLater(this::refreshNotificationMenu));
        setJMenuBar(createMenuBar(version));
        setLayout(new BorderLayout());
        workspaceSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, projectManagerPanel, terminalPanel);
        workspaceSplit.setResizeWeight(1.0);
        workspaceSplit.setDividerSize(6);
        workspaceSplit.setDividerLocation(1.0);
        add(createBrandHeader(version), BorderLayout.NORTH);
        add(workspaceSplit, BorderLayout.CENTER);
        restoreWorkspaceLayout();
        restoreThemePreference();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { closeApplication(); }
        });
    }

    /**
     * Unico punto de cierre de la aplicacion: lo usan el boton X y Archivo → Salir.
     * Cierra las sesiones de terminal, libera la ventana aunque el cierre falle y evita cierres duplicados.
     */
    private void closeApplication() {
        if (closing) return;
        closing = true;
        try {
            terminalPanel.shutdown();
        } catch (Exception error) {
            System.err.println("Error al cerrar las sesiones de terminal: " + error.getMessage());
        } finally {
            try {
                if (floatingTerminalDialog != null) {
                    floatingTerminalDialog.dispose();
                    floatingTerminalDialog = null;
                }
            } catch (RuntimeException error) {
                System.err.println("Error al cerrar la terminal flotante: " + error.getMessage());
            } finally {
                try {
                    dispose();
                } finally {
                    System.exit(0);
                }
            }
        }
    }

    private javax.swing.JPanel createBrandHeader(String version) {
        javax.swing.JPanel header = new javax.swing.JPanel(new BorderLayout(16, 0));
        header.setBackground(new java.awt.Color(20, 25, 34));
        header.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(48, 61, 81)),
                javax.swing.BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        javax.swing.JPanel identity = new javax.swing.JPanel(new BorderLayout(11, 0));
        identity.setOpaque(false);
        javax.swing.JLabel mark = new javax.swing.JLabel("N");
        mark.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        mark.setForeground(java.awt.Color.WHITE);
        mark.setFont(mark.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        mark.setOpaque(true);
        mark.setBackground(new java.awt.Color(39, 119, 198));
        mark.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 11, 5, 11));
        javax.swing.JPanel names = new javax.swing.JPanel();
        names.setOpaque(false);
        names.setLayout(new javax.swing.BoxLayout(names, javax.swing.BoxLayout.Y_AXIS));
        javax.swing.JLabel product = new javax.swing.JLabel("NEXARIS STUDIO");
        product.setForeground(new java.awt.Color(239, 245, 252));
        product.setFont(product.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        javax.swing.JLabel company = new javax.swing.JLabel("NEXARIES TECHNOLOGIES  ·  " + version);
        company.setForeground(new java.awt.Color(126, 148, 174));
        company.setFont(company.getFont().deriveFont(java.awt.Font.PLAIN, 9.5f));
        names.add(product);
        names.add(javax.swing.Box.createVerticalStrut(3));
        names.add(company);
        identity.add(mark, BorderLayout.WEST);
        identity.add(names, BorderLayout.CENTER);
        header.add(identity, BorderLayout.WEST);

        javax.swing.JPanel center = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 2));
        center.setOpaque(false);
        for (String language : new String[]{"JAVA", "PYTHON", "PHP", "C", "C++"}) {
            javax.swing.JLabel chip = new javax.swing.JLabel(language);
            chip.setForeground(new java.awt.Color(166, 190, 219));
            chip.setFont(chip.getFont().deriveFont(java.awt.Font.BOLD, 9.5f));
            chip.setOpaque(true);
            chip.setBackground(new java.awt.Color(31, 42, 57));
            chip.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(52, 70, 94)),
                    javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            center.add(chip);
        }
        header.add(center, BorderLayout.CENTER);

        javax.swing.JLabel state = new javax.swing.JLabel("●  WORKSPACE LOCAL");
        state.setForeground(new java.awt.Color(111, 201, 160));
        state.setFont(state.getFont().deriveFont(java.awt.Font.BOLD, 9.5f));
        header.add(state, BorderLayout.EAST);
        return header;
    }

    private JMenuBar createMenuBar(String version) {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("Archivo");
        JMenuItem exit = new JMenuItem("Salir");
        exit.addActionListener(e -> closeApplication());
        file.add(exit);

        JMenu tools = new JMenu("Herramientas");
        JMenuItem projectSearch = new JMenuItem("Buscar en todo el proyecto...");
        projectSearch.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Search & Navigation Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new SearchNavigationDialog(this, project, projectManagerPanel).setVisible(true);
        });
        tools.add(projectSearch);
        JMenuItem fileResources = new JMenuItem("File & Resource Manager...");
        fileResources.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "File & Resource Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new FileResourceManagerDialog(this, project, projectManagerPanel).setVisible(true);
        });
        tools.add(fileResources);
        tools.addSeparator();
        JMenuItem terminal = new JMenuItem("Mostrar / ocultar terminal");
        terminal.addActionListener(e -> toggleTerminal());
        tools.add(terminal);
        JMenuItem floatTerminal = new JMenuItem("Separar terminal (ventana flotante)");
        floatTerminal.addActionListener(e -> floatTerminal());
        tools.add(floatTerminal);
        JMenuItem dockTerminal = new JMenuItem("Acoplar terminal");
        dockTerminal.addActionListener(e -> dockTerminal());
        tools.add(dockTerminal);
        JMenuItem gitManager = new JMenuItem("Git Manager...");
        gitManager.addActionListener(e -> new GitManagerDialog(this).setVisible(true));
        tools.add(gitManager);
        JMenuItem buildManager = new JMenuItem("Build & Release Manager...");
        buildManager.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Build & Release Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new BuildManagerDialog(this, project).setVisible(true);
        });
        tools.add(buildManager);
        JMenuItem testingManager = new JMenuItem("Testing Manager...");
        testingManager.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Testing Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new TestingManagerDialog(this, project).setVisible(true);
        });
        tools.add(testingManager);

        JMenuItem codeQualityManager = new JMenuItem("Code Quality Manager...");
        codeQualityManager.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Code Quality Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new CodeQualityManagerDialog(this, project).setVisible(true);
        });
        tools.add(codeQualityManager);

        JMenuItem environmentManager = new JMenuItem("Environment Manager...");
        environmentManager.addActionListener(e -> new EnvironmentManagerDialog(this).setVisible(true));
        tools.add(environmentManager);

        JMenuItem backupManager = new JMenuItem("Backup & Recovery Manager...");
        backupManager.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Backup & Recovery Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new BackupRecoveryManagerDialog(this, project).setVisible(true);
        });
        tools.add(backupManager);

        JMenuItem debuggerManager = new JMenuItem("Debugger Manager...");
        debuggerManager.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        "Debugger Manager", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new DebuggerManagerDialog(this, project).setVisible(true);
        });
        tools.add(debuggerManager);

        tools.addSeparator();
        JMenu modules = new JMenu("Módulos adicionales");
        JMenu projectModules = new JMenu("Proyecto y código");
        for (AdditionalModulesDialog.Module module : new AdditionalModulesDialog.Module[] {
                AdditionalModulesDialog.Module.SEARCH_INDEX,
                AdditionalModulesDialog.Module.DEPENDENCY,
                AdditionalModulesDialog.Module.DATABASE,
                AdditionalModulesDialog.Module.DOCUMENTATION,
                AdditionalModulesDialog.Module.API,
                AdditionalModulesDialog.Module.WORKFLOW,
                AdditionalModulesDialog.Module.UI_DESIGNER,
                AdditionalModulesDialog.Module.ANALYTICS,
                AdditionalModulesDialog.Module.REPORT,
                AdditionalModulesDialog.Module.TASKFLOW,
                AdditionalModulesDialog.Module.PROJECT_BUILDER,
                AdditionalModulesDialog.Module.PERFORMANCE,
                AdditionalModulesDialog.Module.EXTENSIONS }) {
            addAdditionalModuleItem(projectModules, module);
        }
        JMenu collaborationModules = new JMenu("Nube y colaboración");
        for (AdditionalModulesDialog.Module module : new AdditionalModulesDialog.Module[] {
                AdditionalModulesDialog.Module.CLOUD,
                AdditionalModulesDialog.Module.COLLABORATION,
                AdditionalModulesDialog.Module.MARKETPLACE,
                AdditionalModulesDialog.Module.REMOTE }) {
            addAdditionalModuleItem(collaborationModules, module);
        }
        JMenu platformModules = new JMenu("Plataforma");
        for (AdditionalModulesDialog.Module module : new AdditionalModulesDialog.Module[] {
                AdditionalModulesDialog.Module.SERVICE,
                AdditionalModulesDialog.Module.UPDATE,
                AdditionalModulesDialog.Module.PROFILES,
                AdditionalModulesDialog.Module.LOCALIZATION,
                AdditionalModulesDialog.Module.ACCESSIBILITY,
                AdditionalModulesDialog.Module.HELP }) {
            addAdditionalModuleItem(platformModules, module);
        }
        modules.add(projectModules);
        modules.add(collaborationModules);
        modules.add(platformModules);
        tools.add(modules);

        JMenu workspace = new JMenu("Espacio de trabajo");
        JMenuItem workspaceSettings = new JMenuItem("Administrar espacio...");
        workspaceSettings.addActionListener(e -> new WorkspaceManagerDialog(this, workspaceManager, this::applyWorkspaceLayout).setVisible(true));
        workspace.add(workspaceSettings);
        JMenuItem saveLayout = new JMenuItem("Guardar distribución actual");
        saveLayout.addActionListener(e -> {
            workspaceManager.current().setDividerLocation(workspaceSplit.getDividerLocation());
            workspaceManager.current().setPanelVisible("terminal", floatingTerminalDialog == null ? terminalVisible : floatingTerminalDialog.isVisible());
            workspaceManager.current().setPanelPosition("terminal", floatingTerminalDialog == null ? "BOTTOM" : "FLOATING");
            try { workspaceManager.save(); javax.swing.JOptionPane.showMessageDialog(this, "Distribución guardada."); }
            catch (java.io.IOException ex) { javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar", javax.swing.JOptionPane.ERROR_MESSAGE); }
        });
        workspace.add(saveLayout);

        JMenu appearance = new JMenu("Apariencia");
        JMenuItem darkTheme = new JMenuItem("Tema oscuro");
        darkTheme.addActionListener(e -> applyTheme(ThemeMode.DARK));
        JMenuItem lightTheme = new JMenuItem("Tema claro");
        lightTheme.addActionListener(e -> applyTheme(ThemeMode.LIGHT));
        appearance.add(darkTheme); appearance.add(lightTheme);
        JMenu accents = new JMenu("Color de acento");
        for (com.nexaries.nexaris.theme.ThemeAccent accent : com.nexaries.nexaris.theme.ThemeAccent.values()) {
            JMenuItem accentItem = new JMenuItem(accent.displayName());
            accentItem.addActionListener(e -> applyTheme(themeManager.currentMode(), accent));
            accents.add(accentItem);
        }
        appearance.add(accents);

        JMenu notifications = new JMenu("Notificaciones");
        notificationMenuItem = new JMenuItem();
        refreshNotificationMenu();
        notificationMenuItem.addActionListener(e -> new NotificationCenterDialog(this, notificationCenter).setVisible(true));
        notifications.add(notificationMenuItem);
        JMenuItem demoNotification = new JMenuItem("Crear aviso de prueba");
        demoNotification.addActionListener(e -> notificationCenter.publish("Nexaris Studio", "El centro de notificaciones está funcionando.", NotificationLevel.SUCCESS));
        notifications.add(demoNotification);

        JMenuItem diagnostics = new JMenuItem("Crash & Diagnostics Manager...");
        diagnostics.addActionListener(e -> new CrashDiagnosticsDialog(this).setVisible(true));
        tools.addSeparator();
        tools.add(diagnostics);

        JMenu help = new JMenu("Ayuda");
        JMenuItem about = new JMenuItem("Acerca de Nexaris Studio " + version);
        about.addActionListener(e -> javax.swing.JOptionPane.showMessageDialog(this,
                "Nexaris Studio\nUna aplicación. Todo integrado.\n" + version,
                "Acerca de", javax.swing.JOptionPane.INFORMATION_MESSAGE));
        help.add(about);
        bar.add(file);
        bar.add(tools);
        bar.add(workspace);
        bar.add(appearance);
        bar.add(notifications);
        bar.add(help);
        return bar;
    }


    private void addAdditionalModuleItem(JMenu tools, AdditionalModulesDialog.Module module) {
        JMenuItem item = new JMenuItem(module.title + "...");
        item.addActionListener(e -> {
            java.nio.file.Path project = projectManagerPanel.getProjectRoot();
            if (module.scanAvailable && project == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Primero abrí un proyecto.",
                        module.title, javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new AdditionalModulesDialog(this, project, module).setVisible(true);
        });
        tools.add(item);
    }

    private void restoreNotificationHistory() {
        try {
            notificationCenter.enablePersistence(java.nio.file.Path.of(System.getProperty("user.home"), ".nexaris", "notifications.json"));
        } catch (java.io.IOException ex) {
            notificationCenter.publish("Notificaciones", "No se pudo cargar el historial: " + ex.getMessage(), NotificationLevel.WARNING);
        }
    }

    private void refreshNotificationMenu() {
        if (notificationMenuItem != null)
            notificationMenuItem.setText("Abrir centro de notificaciones (" + notificationCenter.unreadCount() + ")");
    }

    private void applyTheme(ThemeMode mode) {
        applyTheme(mode, themeManager.currentAccent());
    }

    private void applyTheme(ThemeMode mode, com.nexaries.nexaris.theme.ThemeAccent accent) {
        try {
            themeManager.apply(mode, accent, this);
            themeManager.savePreference(java.nio.file.Path.of(System.getProperty("user.home"), ".nexaris", "appearance.json"));
        } catch (com.nexaries.nexaris.theme.ThemeException | java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Apariencia", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restoreThemePreference() {
        try {
            java.nio.file.Path preference = java.nio.file.Path.of(System.getProperty("user.home"), ".nexaris", "appearance.json");
            themeManager.loadPreferences(preference);
            themeManager.apply(themeManager.currentMode(), themeManager.currentAccent(), this);
        } catch (java.io.IOException | com.nexaries.nexaris.theme.ThemeException ex) {
            notificationCenter.publish("Apariencia", "No se pudo cargar la preferencia de tema: " + ex.getMessage(), NotificationLevel.WARNING);
        }
    }

    private void restoreWorkspaceLayout() {
        try {
            workspaceManager.load();
            applyWorkspaceLayout();
        } catch (java.io.IOException ex) {
            notificationCenter.publish("Workspace", "No se pudo cargar la distribución guardada: " + ex.getMessage(), NotificationLevel.WARNING);
        }
    }

    private void applyWorkspaceLayout() {
        com.nexaries.nexaris.workspace.WorkspaceLayout layout = workspaceManager.current();
        boolean visible = layout.isPanelVisible("terminal", false);
        if ("FLOATING".equals(layout.getPanelPositions().get("terminal"))) {
            floatTerminal();
            if (!visible && floatingTerminalDialog != null) floatingTerminalDialog.setVisible(false);
        } else {
            if (floatingTerminalDialog != null) dockTerminal();
            terminalVisible = visible;
            workspaceSplit.setDividerLocation(terminalVisible ? layout.getDividerLocation() : 1.0);
        }
    }

    private void floatTerminal() {
        if (floatingTerminalDialog != null) { floatingTerminalDialog.setVisible(true); return; }
        floatingTerminalDialog = new javax.swing.JDialog(this, "Nexaris Studio — Terminal", false);
        floatingTerminalDialog.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        floatingTerminalDialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent event) { dockTerminal(); }
        });
        workspaceSplit.setBottomComponent(new javax.swing.JPanel());
        floatingTerminalDialog.setContentPane(terminalPanel);
        floatingTerminalDialog.setSize(850, 360);
        floatingTerminalDialog.setLocationRelativeTo(this);
        floatingTerminalDialog.setVisible(true);
        terminalVisible = false;
        workspaceSplit.setDividerLocation(1.0);
    }

    private void dockTerminal() {
        if (floatingTerminalDialog == null) return;
        floatingTerminalDialog.setVisible(false);
        floatingTerminalDialog.setContentPane(new javax.swing.JPanel());
        floatingTerminalDialog.dispose();
        floatingTerminalDialog = null;
        workspaceSplit.setBottomComponent(terminalPanel);
        terminalVisible = true;
        workspaceSplit.setDividerLocation(0.72);
    }

    private void toggleTerminal() {
        if (floatingTerminalDialog != null) {
            if (floatingTerminalDialog.isVisible()) floatingTerminalDialog.setVisible(false);
            else floatingTerminalDialog.setVisible(true);
            return;
        }
        terminalVisible = !terminalVisible;
        workspaceSplit.setDividerLocation(terminalVisible ? 0.72 : 1.0);
    }
}
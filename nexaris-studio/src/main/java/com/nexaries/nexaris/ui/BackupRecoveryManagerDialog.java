package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Copias ZIP manuales y verificación de integridad, sin restauración automática. */
public final class BackupRecoveryManagerDialog extends JDialog {
    private static final Set<String> GENERATED_DIRECTORIES = Set.of(".git", "target", "build", "out");
    private static final long MAX_VERIFY_BYTES = 268_435_456L;
    private static final long MAX_VERIFY_ENTRIES = 20_000L;
    private final Path projectRoot;
    private final JButton createButton = new JButton("Crear copia de seguridad...");
    private final JButton verifyButton = new JButton("Verificar copia ZIP...");
    private final JLabel status = new JLabel("Listo. No se realizará ninguna acción hasta que elijas una opción.");
    private final JTextArea details = new JTextArea(12, 64);
    private volatile String verificationSummary = "";

    public BackupRecoveryManagerDialog(java.awt.Frame owner, Path projectRoot) {
        super(owner, "Backup & Recovery Manager", true);
        this.projectRoot = projectRoot.toAbsolutePath().normalize();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setText("Proyecto: " + this.projectRoot + "\n\n"
                + "Crear copia: genera un ZIP en la ubicación que selecciones.\n"
                + "Verificar copia: lee un ZIP existente y comprueba sus entradas.\n\n"
                + "Se excluyen las carpetas .git, target, build y out. No se borran ni alteran archivos.\n"
                + "La restauración automática queda pendiente para evitar sobrescrituras accidentales.");
        details.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(details), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(createButton);
        actions.add(verifyButton);
        add(actions, BorderLayout.NORTH);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        footer.add(status, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        createButton.addActionListener(e -> chooseBackupDestination());
        verifyButton.addActionListener(e -> chooseBackupToVerify());
        pack();
        setMinimumSize(new java.awt.Dimension(700, 360));
        setLocationRelativeTo(owner);
    }

    private void chooseBackupDestination() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar copia de seguridad");
        chooser.setSelectedFile(projectRoot.getFileName() == null
                ? new java.io.File("nexaris-backup.zip")
                : new java.io.File(projectRoot.getFileName() + "-backup-"
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".zip"));
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo ZIP (*.zip)", "zip"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path destination = chooser.getSelectedFile().toPath().toAbsolutePath().normalize();
        if (!destination.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".zip")) {
            destination = destination.resolveSibling(destination.getFileName() + ".zip");
        }
        if (destination.startsWith(projectRoot)) {
            JOptionPane.showMessageDialog(this, "Elegí una ubicación fuera de la carpeta del proyecto.",
                    "Ubicación no válida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Files.exists(destination) && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Querés reemplazarlo?", "Confirmar reemplazo",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        Path finalDestination = destination;
        runTask("Creando copia de seguridad...", () -> createBackup(finalDestination),
                "Copia creada correctamente:", finalDestination.toString());
    }

    private void chooseBackupToVerify() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar copia ZIP para verificar");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo ZIP (*.zip)", "zip"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path selected = chooser.getSelectedFile().toPath();
        runTask("Verificando archivo ZIP...", () -> verifyBackup(selected),
                "Verificación completada:", selected.toAbsolutePath().normalize().toString());
    }

    private void createBackup(Path destination) throws Exception {
        Path parent = destination.getParent();
        if (parent == null || !Files.isDirectory(parent)) throw new IOException("La carpeta de destino no existe.");
        Path temporary = Files.createTempFile(parent, ".nexaris-backup-", ".tmp");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(temporary)))) {
                Files.walkFileTree(projectRoot, new SimpleFileVisitor<>() {
                    @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                        if (!dir.equals(projectRoot) && GENERATED_DIRECTORIES.contains(dir.getFileName().toString())) {
                            return FileVisitResult.SKIP_SUBTREE;
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        if (!attrs.isRegularFile() || Files.isSymbolicLink(file)) return FileVisitResult.CONTINUE;
                        String entryName = projectRoot.relativize(file).toString().replace('\\', '/');
                        zip.putNextEntry(new ZipEntry(entryName));
                        try (InputStream input = new BufferedInputStream(Files.newInputStream(file))) {
                            input.transferTo(zip);
                        }
                        zip.closeEntry();
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
            try {
                Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void verifyBackup(Path archive) throws Exception {
        if (!Files.isRegularFile(archive)) throw new IOException("No se encontró un archivo ZIP válido.");
        long entries = 0;
        long bytesRead = 0;
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            Enumeration<? extends ZipEntry> items = zip.entries();
            byte[] buffer = new byte[8192];
            while (items.hasMoreElements()) {
                ZipEntry entry = items.nextElement();
                entries++;
                if (entries > MAX_VERIFY_ENTRIES) throw new IOException("El ZIP supera el límite de 20.000 entradas.");
                if (!entry.isDirectory()) {
                    try (InputStream input = new BufferedInputStream(zip.getInputStream(entry))) {
                        int count;
                        while ((count = input.read(buffer)) != -1) {
                            bytesRead += count;
                            if (bytesRead > MAX_VERIFY_BYTES) throw new IOException("El contenido descomprimido supera el límite de 256 MB.");
                        }
                    }
                }
            }
        }
        if (entries == 0) throw new IOException("El ZIP está vacío.");
        verificationSummary = "Entradas verificadas: " + entries + "\nBytes leídos: " + bytesRead;
    }

    private void runTask(String message, Task task, String successTitle, String successDetail) {
        setBusy(true);
        status.setText(message);
        new SwingWorker<Void, Void>() {
            private Exception failure;
            @Override protected Void doInBackground() {
                try { task.run(); } catch (Exception ex) { failure = ex; }
                return null;
            }
            @Override protected void done() {
                setBusy(false);
                if (failure == null) {
                    status.setText("Operación completada.");
                    if (!verificationSummary.isBlank()) {
                        details.append("\n\n" + verificationSummary);
                        verificationSummary = "";
                    }
                    details.append("\n\n" + successTitle + "\n" + successDetail);
                    JOptionPane.showMessageDialog(BackupRecoveryManagerDialog.this,
                            successTitle + "\n" + successDetail, "Backup & Recovery Manager",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    status.setText("La operación no pudo completarse.");
                    JOptionPane.showMessageDialog(BackupRecoveryManagerDialog.this,
                            failure.getMessage() == null ? failure.toString() : failure.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        createButton.setEnabled(!busy);
        verifyButton.setEnabled(!busy);
    }

    @FunctionalInterface private interface Task { void run() throws Exception; }
}

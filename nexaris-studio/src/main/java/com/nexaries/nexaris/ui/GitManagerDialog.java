package com.nexaries.nexaris.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.BorderFactory;

/** Git Manager: operaciones de consulta y cambios explícitos con confirmación. */
public final class GitManagerDialog extends JDialog {
    private final JTextField repositoryField = new JTextField(38);
    private final JTextArea output = new JTextArea();
    private final JButton refreshButton = new JButton("Actualizar");
    private final JButton stageButton = new JButton("Preparar todos los cambios");
    private final JButton commitButton = new JButton("Crear commit");

    public GitManagerDialog(java.awt.Frame owner) {
        super(owner, "Git Manager - Nexaris Studio", false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(new JLabel("Repositorio:"));
        repositoryField.setEditable(false);
        top.add(repositoryField);
        JButton choose = new JButton("Examinar...");
        choose.addActionListener(e -> chooseRepository());
        top.add(choose);
        add(top, BorderLayout.NORTH);

        output.setEditable(false);
        output.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        output.setText("Elegí una carpeta que contenga un repositorio Git.\nLas consultas no modifican archivos.\n");
        add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton.addActionListener(e -> refresh());
        stageButton.addActionListener(e -> stageAll());
        commitButton.addActionListener(e -> commit());
        stageButton.setEnabled(false);
        commitButton.setEnabled(false);
        actions.add(refreshButton);
        actions.add(stageButton);
        actions.add(commitButton);
        add(actions, BorderLayout.SOUTH);
    }

    private void chooseRepository() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            repositoryField.setText(chooser.getSelectedFile().getAbsolutePath());
            refresh();
        }
    }

    private void refresh() {
        File repo = repository();
        if (repo == null) return;
        runGit(repo, List.of("rev-parse", "--show-toplevel"), result -> {
            if (result.exitCode != 0) {
                append("La carpeta elegida no parece ser un repositorio Git.\n" + result.text);
                stageButton.setEnabled(false);
                commitButton.setEnabled(false);
                return;
            }
            append("=== ESTADO ===\n");
            runGit(repo, List.of("status", "--short", "--branch"), status -> {
                append(status.text + "\n=== RAMA ACTUAL ===\n");
                runGit(repo, List.of("branch", "--show-current"), branch -> {
                    append(branch.text + "\n=== ÚLTIMOS COMMITS ===\n");
                    runGit(repo, List.of("log", "-5", "--oneline", "--decorate"), log -> {
                        append(log.text + "\n=== CAMBIOS ===\n");
                        runGit(repo, List.of("diff", "--stat"), diff -> {
                            append(diff.text.isBlank() ? "No hay cambios sin preparar.\n" : diff.text + "\n");
                            stageButton.setEnabled(true);
                            commitButton.setEnabled(true);
                        });
                    });
                });
            });
        });
    }

    private void stageAll() {
        File repo = repository();
        if (repo == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Esto ejecutará 'git add -A' y preparará todos los cambios del repositorio. ¿Continuar?",
                "Confirmar preparación de cambios", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        runGit(repo, List.of("add", "-A"), result -> {
            append("\n$ git add -A\n" + result.text + (result.exitCode == 0 ? "Cambios preparados.\n" : "Git devolvió un error.\n"));
            refresh();
        });
    }

    private void commit() {
        File repo = repository();
        if (repo == null) return;
        String message = JOptionPane.showInputDialog(this, "Mensaje del commit:", "Crear commit", JOptionPane.PLAIN_MESSAGE);
        if (message == null || message.isBlank()) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Se creará un commit con los cambios actualmente preparados.\nMensaje: " + message + "\n¿Continuar?",
                "Confirmar commit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        runGit(repo, List.of("commit", "-m", message.trim()), result -> {
            append("\n$ git commit\n" + result.text + (result.exitCode == 0 ? "Commit creado.\n" : "No se pudo crear el commit.\n"));
            refresh();
        });
    }

    private File repository() {
        String path = repositoryField.getText().trim();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero elegí una carpeta de repositorio.", "Git Manager", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        File repo = new File(path);
        if (!repo.isDirectory()) {
            JOptionPane.showMessageDialog(this, "La carpeta seleccionada ya no existe.", "Git Manager", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return repo;
    }

    private void runGit(File repo, List<String> arguments, java.util.function.Consumer<GitResult> callback) {
        refreshButton.setEnabled(false);
        stageButton.setEnabled(false);
        commitButton.setEnabled(false);
        new SwingWorker<GitResult, Void>() {
            @Override protected GitResult doInBackground() throws Exception {
                java.util.ArrayList<String> command = new java.util.ArrayList<>();
                command.add("git"); command.add("-C"); command.add(repo.getAbsolutePath()); command.addAll(arguments);
                Process process;
                try {
                    process = new ProcessBuilder(command).redirectErrorStream(true).start();
                } catch (IOException ex) {
                    return new GitResult(-1, "No se pudo iniciar Git. Verificá que Git esté instalado y disponible en PATH.\n" + ex.getMessage());
                }
                byte[] bytes = process.getInputStream().readAllBytes();
                int code = process.waitFor();
                return new GitResult(code, new String(bytes, Charset.defaultCharset()));
            }
            @Override protected void done() {
                refreshButton.setEnabled(true);
                try { callback.accept(get()); }
                catch (Exception ex) { append("Error ejecutando Git: " + ex.getMessage() + "\n"); }
            }
        }.execute();
    }

    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }

    private record GitResult(int exitCode, String text) { }
}

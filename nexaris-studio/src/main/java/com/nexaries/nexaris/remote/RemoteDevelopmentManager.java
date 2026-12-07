package com.nexaries.nexaris.remote;

import java.util.ArrayList;
import java.util.List;

/** Valida perfiles de conexión sin guardar credenciales ni abrir conexiones. */
public final class RemoteDevelopmentManager {
    public record ConnectionProfile(String name, String host, int port, String user, String protocol) {}
    private final List<ConnectionProfile> profiles = new ArrayList<>();
    public ConnectionProfile validateAndAdd(String name, String host, int port, String user, String protocol) {
        if (name == null || name.isBlank() || host == null || host.isBlank() || user == null || user.isBlank()) throw new IllegalArgumentException("Nombre, host y usuario son obligatorios");
        String normalizedHost = host.strip();
        if (normalizedHost.isEmpty() || normalizedHost.chars().anyMatch(Character::isWhitespace)
                || normalizedHost.chars().anyMatch(Character::isISOControl)
                || normalizedHost.contains("/") || normalizedHost.contains("\\")
                || normalizedHost.contains("@") || normalizedHost.contains("?")
                || normalizedHost.contains("#")) {
            throw new IllegalArgumentException("Host no válido");
        }
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Puerto fuera de rango");
        String p = protocol == null ? "SSH" : protocol.toUpperCase(java.util.Locale.ROOT);
        if (!List.of("SSH", "SFTP").contains(p)) throw new IllegalArgumentException("Protocolo no admitido");
        ConnectionProfile profile = new ConnectionProfile(name.strip(), normalizedHost, port, user.strip(), p);
        profiles.add(profile); return profile;
    }
    public List<ConnectionProfile> profiles() { return List.copyOf(profiles); }
}

package com.nexaries.nexaris.collaboration;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Tablero local de sesión. No invita usuarios ni transmite información. */
public final class CollaborationManager {
    public enum Role { OWNER, EDITOR, REVIEWER, VIEWER }
    public record Participant(String displayName, Role role) {}
    public record Note(String id, String author, String text, Instant createdAt) {}
    private final List<Participant> participants = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();
    public CollaborationManager() { participants.add(new Participant("Sesión local", Role.OWNER)); }
    public List<Participant> participants() { return List.copyOf(participants); }
    public List<Note> notes() { return List.copyOf(notes); }
    public Note addLocalNote(String author, String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("La nota no puede estar vacía");
        if (text.length() > 2000) throw new IllegalArgumentException("La nota supera 2000 caracteres");
        Note n = new Note(UUID.randomUUID().toString(), author == null || author.isBlank() ? "Usuario local" : author.strip(), text.strip(), Instant.now());
        notes.add(n); return n;
    }
}

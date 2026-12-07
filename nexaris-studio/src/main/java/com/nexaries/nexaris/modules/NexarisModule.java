package com.nexaries.nexaris.modules;

import java.util.List;

/** Contrato que debe implementar cada modulo integrado en Nexaris Studio. */
public interface NexarisModule {
    /** Identificador unico, estable y sin espacios (por ejemplo, "project.manager"). */
    String getId();

    /** Nombre visible del modulo. */
    String getName();

    /** Identificadores de los modulos requeridos. */
    default List<String> getDependencies() {
        return List.of();
    }

    /** Inicializa los recursos del modulo. Se llama una sola vez por carga. */
    void onLoad() throws Exception;

    /** Libera los recursos del modulo. */
    void onUnload() throws Exception;
}

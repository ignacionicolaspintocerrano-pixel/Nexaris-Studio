package com.nexaries.nexaris.modules;

import java.util.List;

/** Vista inmutable del registro de un modulo. */
public record ModuleInfo(String id, String name, List<String> dependencies, ModuleState state, String error) {
    public ModuleInfo {
        dependencies = List.copyOf(dependencies);
    }
}

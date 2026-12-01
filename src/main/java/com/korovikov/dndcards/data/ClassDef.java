package com.korovikov.dndcards.data;

import java.util.List;

import com.korovikov.dndcards.model.Stats;

public record ClassDef(String id, String name, Stats stats, String weapon,
                       List<String> abilityPool, List<String> learnable) {

    public ClassDef {
        learnable = learnable == null ? List.of() : learnable;
    }
}
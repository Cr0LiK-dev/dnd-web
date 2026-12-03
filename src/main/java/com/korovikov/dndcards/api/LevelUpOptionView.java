package com.korovikov.dndcards.api;

import com.korovikov.dndcards.model.LevelUpKind;

public record LevelUpOptionView(int index, LevelUpKind kind, String abilityId, String description) {
}
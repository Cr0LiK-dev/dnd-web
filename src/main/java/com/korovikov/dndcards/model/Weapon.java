package com.korovikov.dndcards.model;

import java.util.List;

public record Weapon(String id, String name, List<Ability> abilities) {
}

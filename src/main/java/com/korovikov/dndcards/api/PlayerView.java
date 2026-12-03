package com.korovikov.dndcards.api;

import java.util.List;

public record PlayerView(String name, String classId, int level, int hp, int maxHp, int mana, int maxMana,
                         int armorClass, int slotCount, String weapon, List<AbilityView> abilities) {
}
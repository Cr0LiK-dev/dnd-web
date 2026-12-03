package com.korovikov.dndcards.api;

import java.util.List;

import com.korovikov.dndcards.model.Stats;

public record ClassView(String id, String name, Stats stats, int maxHp, int maxMana, int armorClass,
                        String weapon, List<AbilityView> weaponAbilities, List<AbilityView> abilityPool,
                        int slots) {
}

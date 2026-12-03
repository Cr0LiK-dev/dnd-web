package com.korovikov.dndcards.api;

import com.korovikov.dndcards.model.Ability;
import com.korovikov.dndcards.model.AbilityType;

public record AbilityView(String id, String name, AbilityType type, int power, int cooldown, int cost,
                          int rank, boolean equipped, boolean weapon, int cooldownLeft, boolean usable) {

    public static AbilityView catalog(Ability ability) {
        return new AbilityView(ability.id(), ability.name(), ability.type(), ability.value(),
                ability.cooldown(), ability.cost(), 1, false, false, 0, false);
    }
}

package com.korovikov.dndcards.data;

import java.util.List;

import com.korovikov.dndcards.model.LegendaryAction;
import com.korovikov.dndcards.model.Monster;
import com.korovikov.dndcards.model.MonsterAction;

public record MonsterTemplate(
        String id,
        String name,
        int hp,
        int armorClass,
        int legendaryPoints,
        List<MonsterAction> actions,
        List<LegendaryAction> legendaryActions) {

    public MonsterTemplate {
        actions = actions == null ? List.of() : actions;
        legendaryActions = legendaryActions == null ? List.of() : legendaryActions;
    }

    public Monster create() {
        Monster monster = new Monster(name, hp, armorClass, legendaryPoints);
        actions.forEach(monster::addAction);
        legendaryActions.forEach(la -> monster.addLegendaryAction(la.action(), la.cost()));
        return monster;
    }
}

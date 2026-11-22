package com.korovikov.dndcards.model;

import java.util.ArrayList;
import java.util.List;

public class Monster extends Creature {
    private final List<MonsterAction> actions = new ArrayList<>();
    private final List<LegendaryAction> legendaryActions = new ArrayList<>();
    private final int maxLegendaryPoints;
    private int legendaryPoints;

    public Monster(String name, int maxHp, int armorClass) {
        this(name, maxHp, armorClass, 0);
    }

    public Monster(String name, int maxHp, int armorClass, int maxLegendaryPoints) {
        super(name, maxHp, armorClass);
        this.maxLegendaryPoints = maxLegendaryPoints;
        this.legendaryPoints = maxLegendaryPoints;
    }

    public void addAction(MonsterAction action) {
        actions.add(action);
    }

    public void addLegendaryAction(MonsterAction action, int cost) {
        legendaryActions.add(new LegendaryAction(action, cost));
    }

    public List<MonsterAction> getActions() {
        return List.copyOf(actions);
    }

    public List<LegendaryAction> getAffordableLegendaryActions() {
        return legendaryActions.stream()
                .filter(la -> la.cost() <= legendaryPoints)
                .toList();
    }

    public void spendLegendaryPoints(int cost) {
        legendaryPoints -= cost;
    }

    public void restoreLegendaryPoints() {
        legendaryPoints = maxLegendaryPoints;
    }
}
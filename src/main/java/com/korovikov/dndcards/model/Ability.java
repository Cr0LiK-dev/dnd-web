package com.korovikov.dndcards.model;

public record Ability(String id, String name, Stat stat, AbilityType type,
                      int value, int cooldown, int cost) {

    public int valueAtRank(int rank) {
        return value + (value / 4 + 1) * (rank - 1);
    }
}

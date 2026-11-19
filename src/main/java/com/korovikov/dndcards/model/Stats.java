package com.korovikov.dndcards.model;

public record Stats(int strength, int dexterity, int intelligence) {

    public int score(Stat stat) {
        return switch (stat) {              // switch-выражение: для enum нужно покрыть все значения
            case STRENGTH -> strength;
            case DEXTERITY -> dexterity;
            case INTELLIGENCE -> intelligence;
        };
    }

    public int modifier(Stat stat) {
        return Math.floorDiv(score(stat) - 10, 2);
    }

    public int maxHp() {
        return 24 + 2 * modifier(Stat.STRENGTH);
    }

    public int maxMana() {
        return Math.max(0, 3 + modifier(Stat.INTELLIGENCE));
    }

    public int armorClass() {
        return 12 + modifier(Stat.DEXTERITY);
    }
}

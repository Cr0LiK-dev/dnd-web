package com.korovikov.dndcards.model;

public abstract class Creature {
    private final String name;
    private int maxHp;
    private final int armorClass;
    private int hp;

    protected Creature(String name, int maxHp, int armorClass) {
        this.name = name;
        this.maxHp = maxHp;
        this.armorClass = armorClass;
        this.hp = maxHp;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getArmorClass() {
        return armorClass;
    }

    protected void increaseMaxHp(int amount) {
        maxHp += amount;
        hp += amount;
    }

    protected void setHp(int value) {
        hp = Math.max(0, Math.min(maxHp, value));
    }
}
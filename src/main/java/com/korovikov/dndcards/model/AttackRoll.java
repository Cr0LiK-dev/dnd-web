package com.korovikov.dndcards.model;

public record AttackRoll(int roll, int bonus, int targetAc, boolean hit, boolean crit) {

    public static final int CRIT_MULTIPLIER = 2;

    // статический «фабричный» метод: сам бросает кубик и создаёт готовую запись
    public static AttackRoll make(Dice dice, int bonus, int targetAc) {
        int roll = dice.roll(20);
        boolean crit = roll == 20;
        boolean hit = crit || (roll != 1 && roll + bonus >= targetAc);
        return new AttackRoll(roll, bonus, targetAc, hit, crit);
    }

    public int total() {
        return roll + bonus;
    }

    public int damage(int baseDamage) {
        return crit ? baseDamage * CRIT_MULTIPLIER : baseDamage;
    }

    public String describe() {
        return "бросок " + roll + " + " + bonus + " = " + total() + " против AC " + targetAc;
    }
}
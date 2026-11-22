package com.korovikov.dndcards.model;

public record AttackAction(String name, int attackBonus, int damage) implements MonsterAction {

    @Override
    public String perform(Monster self, Player target, Dice dice) {
        AttackRoll attack = AttackRoll.make(dice, attackBonus, target.getArmorClass());

        if (!attack.hit()) {
            return self.getName() + " использует «" + name + "» и промахивается ("
                    + attack.describe() + ")";
        }

        int dealt = attack.damage(damage);
        target.takeDamage(dealt);
        String prefix = attack.crit() ? "КРИТИЧЕСКОЕ ПОПАДАНИЕ! " : "";
        return prefix + self.getName() + " использует «" + name + "» и попадает ("
                + attack.describe() + "), урон " + dealt + ". У " + target.getName() + " "
                + target.getHp() + "/" + target.getMaxHp() + " HP";
    }
}
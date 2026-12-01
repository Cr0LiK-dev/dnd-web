package com.korovikov.dndcards.engine;

import com.korovikov.dndcards.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Battle {
    private final Player player;
    private final Monster monster;
    private final Dice dice;
    private final Map<String, Integer> cooldowns = new HashMap<>();
    private int round = 1;

    public Battle(Player player, Monster monster, Dice dice) {
        this.player = player;
        this.monster = monster;
        this.dice = dice;
    }

    public int getRound() {
        return round;
    }

    public boolean isOver() {
        return !player.isAlive() || !monster.isAlive();
    }

    public int cooldownOf(Ability ability) {
        return cooldowns.getOrDefault(ability.id(), 0);
    }

    public boolean canUse(Ability ability) {
        return cooldownOf(ability) == 0 && player.canAfford(ability.cost());
    }

    public boolean hasUsableAbility() {
        return player.getAbilities().stream().anyMatch(this::canUse);
    }

    public List<String> playerTurn(Ability ability) {
        if (!player.getAbilities().contains(ability) || !canUse(ability)) {
            throw new IllegalStateException("Способность сейчас использовать нельзя: " + ability.name());
        }

        List<String> events = new ArrayList<>();
        player.spendMana(ability.cost());
        if (ability.cooldown() > 0) {
            cooldowns.put(ability.id(), ability.cooldown());
        }

        events.add(switch (ability.type()) {
            case ATTACK -> attack(ability);
            case HEAL -> heal(ability);
        });

        if (!isOver()) {
            useLegendaryAction(events);
        }
        return events;
    }

    public List<String> monsterTurn() {
        List<String> events = new ArrayList<>();
        List<MonsterAction> actions = monster.getActions();

        if (actions.isEmpty()) {
            events.add(monster.getName() + " ничего не делает");
        } else {
            MonsterAction action = actions.get(dice.roll(actions.size()) - 1);
            events.add(action.perform(monster, player, dice));
        }

        round++;
        monster.restoreLegendaryPoints();
        cooldowns.replaceAll((id, turns) -> Math.max(0, turns - 1));
        return events;
    }

    private void useLegendaryAction(List<String> events) {
        List<LegendaryAction> options = monster.getAffordableLegendaryActions();
        // в половине случаев монстр приберегает очки
        if (options.isEmpty() || dice.roll(2) == 1) {
            return;
        }
        LegendaryAction chosen = options.get(dice.roll(options.size()) - 1);
        monster.spendLegendaryPoints(chosen.cost());
        events.add("[Легендарное действие] " + chosen.action().perform(monster, player, dice));
    }

    private String attack(Ability ability) {
        int bonus = player.modifierFor(ability);
        int power = ability.valueAtRank(player.rankOf(ability)) + bonus;
        AttackRoll attack = AttackRoll.make(dice, bonus, monster.getArmorClass());

        if (!attack.hit()) {
            return player.getName() + " использует «" + ability.name() + "» и промахивается ("
                    + attack.describe() + ")";
        }

        int damage = attack.damage(Math.max(1, power));
        monster.takeDamage(damage);
        String prefix = attack.crit() ? "КРИТИЧЕСКОЕ ПОПАДАНИЕ! " : "";
        return prefix + player.getName() + " использует «" + ability.name() + "» и попадает ("
                + attack.describe() + "), урон " + damage + ". У " + monster.getName() + " "
                + monster.getHp() + "/" + monster.getMaxHp() + " HP";
    }

    private String heal(Ability ability) {
        int amount = Math.max(1, ability.valueAtRank(player.rankOf(ability)) + player.modifierFor(ability));
        int before = player.getHp();
        player.heal(amount);
        return player.getName() + " использует «" + ability.name() + "» и восстанавливает "
                + (player.getHp() - before) + " HP. Теперь " + player.getHp() + "/" + player.getMaxHp() + " HP";
    }
}
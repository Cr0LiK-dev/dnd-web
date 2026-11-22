package com.korovikov.dndcards.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Player extends Creature {
    public static final int BASE_SLOTS = 3;
    public static final int MAX_RANK = 3;
    private static final int HP_PER_LEVEL = 4;

    private final String classId;
    private final Stats stats;
    private final Weapon weapon;
    private final List<Ability> knownAbilities;
    private final List<Ability> learnable;
    private final Map<String, Integer> ranks = new HashMap<>();
    private final List<Ability> slots = new ArrayList<>();
    private int maxMana;
    private int mana;
    private int level = 1;

    public Player(String name, String classId, Stats stats, Weapon weapon,
                  List<Ability> startingAbilities, List<Ability> learnable) {
        super(name, stats.maxHp(), stats.armorClass());
        this.classId = classId;
        this.stats = stats;
        this.weapon = weapon;
        this.knownAbilities = new ArrayList<>(startingAbilities);
        this.learnable = List.copyOf(learnable);
        this.maxMana = stats.maxMana();
        this.mana = maxMana;
    }

    // ---------- слоты ----------

    public int getSlotCount() {
        return BASE_SLOTS + (level - 1) / 2;
    }

    public boolean equipAbility(Ability ability) {
        if (!knownAbilities.contains(ability) || slots.contains(ability) || slots.size() >= getSlotCount()) {
            return false;
        }
        slots.add(ability);
        return true;
    }

    public boolean unequipAbility(Ability ability) {
        return slots.remove(ability);
    }

    public boolean isEquipped(Ability ability) {
        return slots.contains(ability);
    }

    public List<Ability> getSlots() {
        return List.copyOf(slots);
    }

    public List<Ability> getKnownAbilities() {
        return List.copyOf(knownAbilities);
    }

    public List<Ability> getAbilities() {
        List<Ability> result = new ArrayList<>(slots);
        for (Ability ability : weapon.abilities()) {
            if (!result.contains(ability)) {
                result.add(ability);
            }
        }
        return result;
    }

    // ---------- уровни и ранги ----------

    public int getLevel() {
        return level;
    }

    public int rankOf(Ability ability) {
        return ranks.getOrDefault(ability.id(), 1);
    }

    public void levelUp() {
        level++;
        increaseMaxHp(HP_PER_LEVEL);
        maxMana++;
        mana++;
    }

    public List<LevelUpOption> levelUpOptions() {
        List<LevelUpOption> options = new ArrayList<>();
        for (Ability ability : learnable) {
            if (!knownAbilities.contains(ability)) {
                options.add(new LevelUpOption(LevelUpKind.LEARN, ability));
            }
        }
        for (Ability ability : knownAbilities) {
            if (rankOf(ability) < MAX_RANK) {
                options.add(new LevelUpOption(LevelUpKind.UPGRADE, ability));
            }
        }
        return options;
    }

    public void applyLevelUp(LevelUpOption option) {
        if (!levelUpOptions().contains(option)) {
            throw new IllegalStateException("Такой награды сейчас нет");
        }
        switch (option.kind()) {
            case LEARN -> {
                knownAbilities.add(option.ability());
                equipAbility(option.ability());
            }
            case UPGRADE -> ranks.put(option.ability().id(), rankOf(option.ability()) + 1);
        }
    }

    // ---------- для сохранения ----------

    public String getClassId() {
        return classId;
    }

    public Map<String, Integer> getRanks() {
        return Map.copyOf(ranks);
    }

    public void restoreState(int savedLevel, int savedHp, int savedMana,
                             List<Ability> known, List<Ability> equipped,
                             Map<String, Integer> savedRanks) {
        while (level < savedLevel) {
            levelUp();
        }
        knownAbilities.clear();
        knownAbilities.addAll(known);
        ranks.clear();
        ranks.putAll(savedRanks);

        slots.clear();
        for (Ability ability : equipped) {
            if (!equipAbility(ability)) {
                throw new IllegalStateException("Повреждённое сохранение: «" + ability.name() + "» нельзя надеть");
            }
        }

        setHp(savedHp);
        mana = Math.max(0, Math.min(maxMana, savedMana));
    }

    // ---------- мана и бонусы ----------

    public int modifierFor(Ability ability) {
        return stats.modifier(ability.stat());
    }

    public boolean canAfford(int cost) {
        return cost <= mana;
    }

    public void spendMana(int cost) {
        if (cost > mana) {
            throw new IllegalStateException("Не хватает маны");
        }
        mana -= cost;
    }

    public void restoreMana() {
        mana = maxMana;
    }

    public void restoreMana(int amount) {
        mana = Math.min(maxMana, mana + amount);
    }

    public Weapon getWeapon() {
        return weapon;
    }

    public int getMana() {
        return mana;
    }

    public int getMaxMana() {
        return maxMana;
    }
}
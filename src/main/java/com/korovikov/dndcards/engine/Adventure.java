package com.korovikov.dndcards.engine;

import com.korovikov.dndcards.data.MonsterData;
import com.korovikov.dndcards.model.Ability;
import com.korovikov.dndcards.model.Dice;
import com.korovikov.dndcards.model.LevelUpOption;
import com.korovikov.dndcards.model.Monster;
import com.korovikov.dndcards.model.Player;
import com.korovikov.dndcards.story.Check;
import com.korovikov.dndcards.story.Choice;
import com.korovikov.dndcards.story.Ending;
import com.korovikov.dndcards.story.Scene;
import com.korovikov.dndcards.story.Story;

import java.util.ArrayList;
import java.util.List;

public class Adventure {

    public enum Phase {
        SCENE, BATTLE, LEVEL_UP, WON, LOST
    }

    private final Story story;
    private final MonsterData monsters;
    private final Player player;
    private final Dice dice;

    private Scene scene;
    private Monster monster;
    private Battle battle;
    private Phase phase;

    public Adventure(Story story, MonsterData monsters, Player player, Dice dice) {
        this.story = story;
        this.monsters = monsters;
        this.player = player;
        this.dice = dice;
    }

    public List<String> start() {
        return enterScene(story.start());
    }

    public Phase getPhase() {
        return phase;
    }

    public boolean isFinished() {
        return phase == Phase.WON || phase == Phase.LOST;
    }

    public Scene getScene() {
        return scene;
    }

    public Player getPlayer() {
        return player;
    }

    public Monster getMonster() {
        return monster;
    }

    public int getRound() {
        return battle.getRound();
    }

    // ---------- сцены ----------

    public List<String> choose(int index) {
        requirePhase(Phase.SCENE);
        Choice choice = scene.choices().get(index);
        List<String> events = new ArrayList<>();

        String nextId;
        Check check = choice.check();
        if (check != null) {
            int roll = dice.roll(20);
            boolean success = roll >= check.dc();
            events.add("Проверка: бросок " + roll + " против сложности " + check.dc()
                    + " — " + (success ? "успех" : "провал"));
            nextId = success ? check.success() : check.fail();
        } else {
            nextId = choice.next();
        }

        events.addAll(enterScene(nextId));
        return events;
    }

    // ---------- привал: смена способностей ----------

    public boolean canManageLoadout() {
        return phase == Phase.SCENE && scene.rest();
    }

    public boolean equipAbility(Ability ability) {
        requireLoadoutAccess();
        return player.equipAbility(ability);
    }

    public boolean unequipAbility(Ability ability) {
        requireLoadoutAccess();
        return player.unequipAbility(ability);
    }

    // ---------- повышение уровня ----------

    public List<LevelUpOption> getLevelUpOptions() {
        requirePhase(Phase.LEVEL_UP);
        return player.levelUpOptions();
    }

    public List<String> chooseLevelUp(int index) {
        requirePhase(Phase.LEVEL_UP);
        LevelUpOption option = player.levelUpOptions().get(index);
        player.applyLevelUp(option);

        List<String> events = new ArrayList<>();
        events.add(switch (option.kind()) {
            case LEARN -> "Изучена способность «" + option.ability().name() + "»";
            case UPGRADE -> "Способность «" + option.ability().name() + "» улучшена до ранга "
                    + player.rankOf(option.ability());
        });
        beginSceneContent(events);
        return events;
    }

    // ---------- бой ----------

    public boolean canAct() {
        requirePhase(Phase.BATTLE);
        return battle.hasUsableAbility();
    }

    public boolean canUse(Ability ability) {
        requirePhase(Phase.BATTLE);
        return battle.canUse(ability);
    }

    public int cooldownOf(Ability ability) {
        requirePhase(Phase.BATTLE);
        return battle.cooldownOf(ability);
    }

    public List<String> useAbility(Ability ability) {
        requirePhase(Phase.BATTLE);
        List<String> events = new ArrayList<>(battle.playerTurn(ability));
        if (!battle.isOver()) {
            events.addAll(battle.monsterTurn());
        }
        return finishTurn(events);
    }

    public List<String> skipTurn() {
        requirePhase(Phase.BATTLE);
        List<String> events = new ArrayList<>(battle.monsterTurn());
        return finishTurn(events);
    }

    // ---------- внутренняя кухня ----------

    private List<String> enterScene(String id) {
        scene = story.scene(id);
        List<String> events = new ArrayList<>();
        events.add(scene.text());
        applyEffects(events);

        if (scene.levelUp()) {
            player.levelUp();
            events.add("Новый уровень! " + player.getName() + " достигает уровня " + player.getLevel()
                    + " (здоровье " + player.getHp() + "/" + player.getMaxHp()
                    + ", мана " + player.getMana() + "/" + player.getMaxMana()
                    + ", слотов " + player.getSlotCount() + ")");
            if (!player.levelUpOptions().isEmpty()) {
                phase = Phase.LEVEL_UP;
                return events;
            }
        }

        beginSceneContent(events);
        return events;
    }

    private void beginSceneContent(List<String> events) {
        if (scene.ending() != null) {
            phase = scene.ending() == Ending.WIN ? Phase.WON : Phase.LOST;
        } else if (scene.battle() != null) {
            monster = monsters.create(scene.battle().monster());
            battle = new Battle(player, monster, dice);
            phase = Phase.BATTLE;
            events.add("Бой начался: " + player.getName() + " против " + monster.getName());
        } else {
            phase = Phase.SCENE;
        }
    }

    private void applyEffects(List<String> events) {
        if (scene.rest()) {
            player.heal(player.getMaxHp());
            player.restoreMana();
            events.add("Привал: здоровье " + player.getHp() + "/" + player.getMaxHp()
                    + ", мана " + player.getMana() + "/" + player.getMaxMana() + " восстановлены полностью");
        }
        if (scene.healHp() > 0) {
            int before = player.getHp();
            player.heal(scene.healHp());
            events.add("Здоровье восстановлено: " + player.getHp() + "/" + player.getMaxHp()
                    + " (+" + (player.getHp() - before) + ")");
        }
        if (scene.restoreMana() > 0) {
            int before = player.getMana();
            player.restoreMana(scene.restoreMana());
            events.add("Мана восстановлена: " + player.getMana() + "/" + player.getMaxMana()
                    + " (+" + (player.getMana() - before) + ")");
        }
    }

    private List<String> finishTurn(List<String> events) {
        if (!monster.isAlive()) {
            events.add("Победа! " + monster.getName() + " повержен.");
            events.addAll(enterScene(scene.battle().onWin()));
        } else if (!player.isAlive()) {
            phase = Phase.LOST;
            events.add("Поражение... " + player.getName() + " пал в бою.");
        }
        return events;
    }

    private void requirePhase(Phase expected) {
        if (phase != expected) {
            throw new IllegalStateException("Сейчас фаза " + phase + ", а нужна " + expected);
        }
    }

    private void requireLoadoutAccess() {
        if (!canManageLoadout()) {
            throw new IllegalStateException("Менять способности можно только на привале");
        }
    }
}
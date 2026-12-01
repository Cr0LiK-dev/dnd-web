package com.korovikov.dndcards;

import com.korovikov.dndcards.data.ClassDef;
import com.korovikov.dndcards.data.GameData;
import com.korovikov.dndcards.engine.Adventure;
import com.korovikov.dndcards.model.Ability;
import com.korovikov.dndcards.model.AbilityType;
import com.korovikov.dndcards.model.Player;
import com.korovikov.dndcards.service.AdventureFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
public class AutoplayController {

    private final GameData gameData;
    private final AdventureFactory adventureFactory;

    public AutoplayController(GameData gameData, AdventureFactory adventureFactory) {
        this.gameData = gameData;
        this.adventureFactory = adventureFactory;
    }

    @GetMapping("/api/demo/autoplay")
    public List<String> autoplay() {
        ClassDef warrior = gameData.getClasses().get(0);
        List<Ability> chosen = gameData.abilityPool(warrior).subList(0, Player.BASE_SLOTS);
        Player hero = gameData.createPlayer("Арагорн", warrior, chosen);
        Adventure adventure = adventureFactory.create(hero);

        List<String> log = new ArrayList<>(adventure.start());
        int steps = 0;
        while (!adventure.isFinished() && steps++ < 500) {      // 500: защита от бесконечного цикла
            switch (adventure.getPhase()) {
                case SCENE -> log.addAll(adventure.choose(0));
                case LEVEL_UP -> log.addAll(adventure.chooseLevelUp(0));
                case BATTLE -> log.addAll(playBattleTurn(adventure, hero));
                default -> { }
            }
        }
        log.add("Итог: " + adventure.getPhase());
        return log;
    }

    private List<String> playBattleTurn(Adventure adventure, Player hero) {
        Optional<Ability> attack = hero.getAbilities().stream()
                .filter(ability -> ability.type() == AbilityType.ATTACK && adventure.canUse(ability))
                .findFirst();
        return attack.isPresent() ? adventure.useAbility(attack.get()) : adventure.skipTurn();
    }
}
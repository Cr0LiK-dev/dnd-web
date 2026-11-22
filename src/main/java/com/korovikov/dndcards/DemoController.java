package com.korovikov.dndcards;

import com.korovikov.dndcards.model.AttackAction;
import com.korovikov.dndcards.model.Dice;
import com.korovikov.dndcards.model.Monster;
import com.korovikov.dndcards.model.MonsterAction;
import com.korovikov.dndcards.model.Player;
import com.korovikov.dndcards.model.Stats;
import com.korovikov.dndcards.model.Weapon;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class DemoController {

    private final Dice dice;

    public DemoController(Dice dice) {
        this.dice = dice;
    }

    @GetMapping("/api/demo/fight")
    public List<String> demoFight() {
        Stats stats = new Stats(16, 12, 8);
        Weapon sword = new Weapon("longsword", "Длинный меч", List.of());
        Player hero = new Player("Арагорн", "warrior", stats, sword, List.of(), List.of());

        Monster goblin = new Monster("Гоблин", 10, 13);
        MonsterAction knife = new AttackAction("Кривой нож", 2, 3);
        goblin.addAction(knife);

        List<String> events = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            events.add(knife.perform(goblin, hero, dice));
        }
        events.add("Здоровье героя: " + hero.getHp() + "/" + hero.getMaxHp());
        return events;
    }
}
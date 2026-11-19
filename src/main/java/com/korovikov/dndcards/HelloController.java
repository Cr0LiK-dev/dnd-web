package com.korovikov.dndcards;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.korovikov.dndcards.model.AttackRoll;
import com.korovikov.dndcards.model.Dice;

@RestController
public class HelloController {

    private final Dice dice;

    public HelloController(Dice dice) {      // Spring видит параметр типа Dice и передаёт готовый бин
        this.dice = dice;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Привет из Spring Boot!";
    }

    @GetMapping("/api/roll/{sides}")
    public RollResponse roll(@PathVariable int sides) {
        return new RollResponse(sides, dice.roll(sides));
    }

    @GetMapping("/api/attack-roll")
    public AttackRoll attackRoll(@RequestParam int bonus, @RequestParam int ac) {
        return AttackRoll.make(dice, bonus, ac);
    }

    public record RollResponse(int sides, int result) {
    }
}
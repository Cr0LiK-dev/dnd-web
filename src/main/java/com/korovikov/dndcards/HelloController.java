package com.korovikov.dndcards;

import java.util.Random;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final Random random = new Random();

    @GetMapping("/hello")
    public String hello() {
        return "Привет из Spring Boot!";
    }

    @GetMapping("/api/roll/{sides}")
    public RollResponse roll(@PathVariable int sides) {
        int result = random.nextInt(sides) + 1;
        return new RollResponse(sides, result);
    }

    public record RollResponse(int sides, int result) {
    }
}
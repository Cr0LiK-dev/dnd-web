package com.korovikov.dndcards.model;

import java.util.Random;

public class Dice {
    private final Random random;

    public Dice() {
        this(new Random());           // вызывает второй конструктор с новым генератором
    }

    public Dice(Random random) {
        this.random = random;
    }

    public int roll(int sides) {
        return random.nextInt(sides) + 1;    // nextInt даёт 0..sides-1, поэтому +1: получается 1..sides
    }
}
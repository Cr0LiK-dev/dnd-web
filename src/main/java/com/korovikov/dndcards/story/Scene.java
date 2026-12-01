package com.korovikov.dndcards.story;

import java.util.List;

public record Scene(
        String id,
        String text,
        List<Choice> choices,
        BattleSpec battle,
        int healHp,
        int restoreMana,
        boolean rest,
        boolean levelUp,
        Ending ending) {

    public Scene {
        choices = choices == null ? List.of() : choices;
    }
}
package com.korovikov.dndcards.service;

import com.korovikov.dndcards.data.MonsterData;
import com.korovikov.dndcards.engine.Adventure;
import com.korovikov.dndcards.model.Dice;
import com.korovikov.dndcards.model.Player;
import com.korovikov.dndcards.story.Story;
import org.springframework.stereotype.Component;

@Component
public class AdventureFactory {
    private final Story story;
    private final MonsterData monsters;
    private final Dice dice;

    public AdventureFactory(Story story, MonsterData monsters, Dice dice) {
        this.story = story;
        this.monsters = monsters;
        this.dice = dice;
    }

    public Adventure create(Player player) {
        return new Adventure(story, monsters, player, dice);
    }
}
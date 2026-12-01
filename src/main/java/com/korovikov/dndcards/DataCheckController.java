package com.korovikov.dndcards;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.korovikov.dndcards.data.ClassDef;
import com.korovikov.dndcards.data.GameData;
import com.korovikov.dndcards.data.MonsterData;
import com.korovikov.dndcards.model.Monster;
import com.korovikov.dndcards.story.Scene;
import com.korovikov.dndcards.story.Story;

import java.util.List;

@RestController
public class DataCheckController {

    private final GameData gameData;
    private final MonsterData monsterData;
    private final Story story;

    public DataCheckController(GameData gameData, MonsterData monsterData, Story story) {
        this.gameData = gameData;
        this.monsterData = monsterData;
        this.story = story;
    }

    @GetMapping("/api/data/classes")
    public List<ClassDef> classes() {
        return gameData.getClasses();
    }

    @GetMapping("/api/data/scenes/{id}")
    public Scene scene(@PathVariable String id) {
        return story.scene(id);
    }

    @GetMapping("/api/data/monsters/{id}")
    public Monster monster(@PathVariable String id) {
        return monsterData.create(id);
    }
}

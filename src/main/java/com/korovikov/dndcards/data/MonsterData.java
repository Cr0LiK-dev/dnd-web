package com.korovikov.dndcards.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.korovikov.dndcards.model.Monster;

import tools.jackson.core.type.TypeReference;

@Component
public class MonsterData {
    private final Map<String, MonsterTemplate> templates = new HashMap<>();

    public MonsterData(JsonLoader loader) {
        List<MonsterTemplate> list = loader.read("/monsters.json", new TypeReference<List<MonsterTemplate>>() {});
        for (MonsterTemplate template : list) {
            templates.put(template.id(), template);
        }
    }

    public Monster create(String id) {
        MonsterTemplate template = templates.get(id);
        if (template == null) {
            throw new IllegalStateException("Неизвестный монстр: " + id);
        }
        return template.create();
    }
}

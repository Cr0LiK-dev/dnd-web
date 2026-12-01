package com.korovikov.dndcards.config;

import com.korovikov.dndcards.data.JsonLoader;
import com.korovikov.dndcards.model.Dice;
import com.korovikov.dndcards.story.Story;

import tools.jackson.core.type.TypeReference;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameConfig {

    @Bean
    public Dice dice() {
        return new Dice();
    }

    @Bean
    public Story story(JsonLoader loader) {      // Spring передаст JsonLoader сам
        Story story = loader.read("/story.json", new TypeReference<Story>() {});
        story.validate();
        return story;
    }
}
package com.korovikov.dndcards.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AttackAction.class, name = "attack")
})
public interface MonsterAction {
    String name();

    String perform(Monster self, Player target, Dice dice);
}

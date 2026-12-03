package com.korovikov.dndcards.api;

import java.util.List;

public record CreateGameRequest(String name, String classId, List<String> abilityIds) {
}
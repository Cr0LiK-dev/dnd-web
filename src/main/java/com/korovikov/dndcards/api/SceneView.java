package com.korovikov.dndcards.api;

import java.util.List;

public record SceneView(String id, String text, List<String> choices) {
}

package com.korovikov.dndcards.api;

import java.util.List;

import com.korovikov.dndcards.engine.Adventure;

public record GameView(
        String gameId,
        Adventure.Phase phase,
        List<String> events,
        SceneView scene,
        BattleView battle,
        List<LevelUpOptionView> levelUp,
        PlayerView player,
        boolean canManageLoadout) {
}
package com.korovikov.dndcards.api;

public record BattleView(int round, String monster, int monsterHp, int monsterMaxHp, int monsterArmorClass) {
}

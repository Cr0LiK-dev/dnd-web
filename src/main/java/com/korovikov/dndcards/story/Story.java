package com.korovikov.dndcards.story;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record Story(String start, List<Scene> scenes) {

    public Scene scene(String id) {
        return scenes.stream()
                .filter(scene -> scene.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Сцена не найдена: " + id));
    }

    public void validate() {
        Set<String> ids = new HashSet<>();
        for (Scene scene : scenes) {
            if (!ids.add(scene.id())) {                  // add у Set возвращает false, если элемент уже был
                throw new IllegalStateException("Повторяющийся id сцены: " + scene.id());
            }
        }
        requireExists(ids, start, "стартовая сцена");
        for (Scene scene : scenes) {
            validateScene(scene, ids);
        }
    }

    private void validateScene(Scene scene, Set<String> ids) {
        boolean deadEnd = scene.ending() == null && scene.battle() == null && scene.choices().isEmpty();
        if (deadEnd) {
            throw new IllegalStateException(
                    "Тупиковая сцена (нет ни выборов, ни боя, ни концовки): " + scene.id());
        }
        if (scene.battle() != null) {
            requireExists(ids, scene.battle().onWin(), "onWin в сцене " + scene.id());
        }
        for (Choice choice : scene.choices()) {
            boolean hasNext = choice.next() != null;
            boolean hasCheck = choice.check() != null;
            if (hasNext == hasCheck) {
                throw new IllegalStateException("В выборе «" + choice.text() + "» (сцена "
                        + scene.id() + ") нужно указать либо next, либо check");
            }
            if (hasNext) {
                requireExists(ids, choice.next(), "выбор «" + choice.text() + "» в сцене " + scene.id());
            } else {
                requireExists(ids, choice.check().success(), "success в сцене " + scene.id());
                requireExists(ids, choice.check().fail(), "fail в сцене " + scene.id());
            }
        }
    }

    private static void requireExists(Set<String> ids, String id, String where) {
        if (id == null || !ids.contains(id)) {
            throw new IllegalStateException("Неизвестная сцена «" + id + "» (" + where + ")");
        }
    }
}

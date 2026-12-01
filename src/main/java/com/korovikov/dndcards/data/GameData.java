package com.korovikov.dndcards.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.korovikov.dndcards.model.Ability;
import com.korovikov.dndcards.model.Player;
import com.korovikov.dndcards.model.Weapon;

import tools.jackson.core.type.TypeReference;

@Component
public class GameData {
    private final Map<String, Ability> abilities = new HashMap<>();
    private final Map<String, WeaponDef> weapons = new HashMap<>();
    private final List<ClassDef> classes;

    public GameData(JsonLoader loader) {
        List<Ability> abilityList = loader.read("/abilities.json", new TypeReference<List<Ability>>() {});
        for (Ability ability : abilityList) {
            abilities.put(ability.id(), ability);
        }
        List<WeaponDef> weaponList = loader.read("/weapons.json", new TypeReference<List<WeaponDef>>() {});
        for (WeaponDef weapon : weaponList) {
            weapons.put(weapon.id(), weapon);
        }
        classes = loader.read("/classes.json", new TypeReference<List<ClassDef>>() {});

        // проверка ссылок при загрузке: опечатка в id всплывёт сразу
        for (ClassDef classDef : classes) {
            resolve(classDef.abilityPool());
            resolve(classDef.learnable());
            weapon(classDef.weapon());
        }
    }

    public List<ClassDef> getClasses() {
        return classes;
    }

    public List<Ability> abilityPool(ClassDef classDef) {
        return resolve(classDef.abilityPool());
    }

    public Player createPlayer(String name, ClassDef classDef, List<Ability> chosen) {
        Player player = new Player(name, classDef.id(), classDef.stats(), weapon(classDef.weapon()),
                resolve(classDef.abilityPool()), resolve(classDef.learnable()));
        for (Ability ability : chosen) {
            player.equipAbility(ability);
        }
        return player;
    }

    private List<Ability> resolve(List<String> ids) {
        return ids.stream().map(this::ability).toList();
    }

    private Ability ability(String id) {
        Ability ability = abilities.get(id);
        if (ability == null) {
            throw new IllegalStateException("Неизвестная способность: " + id);
        }
        return ability;
    }

    private Weapon weapon(String id) {
        WeaponDef def = weapons.get(id);
        if (def == null) {
            throw new IllegalStateException("Неизвестное оружие: " + id);
        }
        return new Weapon(def.id(), def.name(), resolve(def.abilities()));
    }
}

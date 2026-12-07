package de.fuballer.mcendgame.main.accessor;

import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType;

public interface LivingEntityDungeonEnemyAccessor {
    boolean mcendgame$isDungeonEnemy();

    void mcendgame$setDungeonEnemy(boolean enemy);

    EncounterType mcendgame$getSpawnedByEncounter();

    void mcendgame$setSpawnedByEncounter(EncounterType encounterType);

    boolean mcendgame$dropsAspectOfGhosts();

    void mcendgame$setDropsAspectOfGhosts(boolean drops);
}

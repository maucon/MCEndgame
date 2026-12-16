package de.fuballer.mcendgame.main.mixin.enemy;

import de.fuballer.mcendgame.main.accessor.LivingEntityDungeonEnemyAccessor;
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityDungeonEnemyMixin implements LivingEntityDungeonEnemyAccessor {
    @Unique
    private static final String DUNGEON_ENEMY_NBT = "isDungeonEnemy";
    @Unique
    private static final String SPAWNED_BY_ENCOUNTER_NBT = "spawnedByEncounter";
    @Unique
    private static final String DROPS_ASPECT_OF_GHOSTS_NBT = "dropsAspectOfGhosts";

    @Unique
    private boolean isDungeonEnemy = false;

    @Unique
    private EncounterType spawnedByEncounter = EncounterType.NONE;

    @Unique
    private boolean dropsAspectOfGhosts = false;

    @Override
    public boolean mcendgame$isDungeonEnemy() {
        return isDungeonEnemy;
    }

    @Override
    public void mcendgame$setDungeonEnemy(boolean enemy) {
        isDungeonEnemy = enemy;
    }

    @Override
    public EncounterType mcendgame$getSpawnedByEncounter() {
        return spawnedByEncounter;
    }

    @Override
    public void mcendgame$setSpawnedByEncounter(EncounterType encounterType) {
        spawnedByEncounter = encounterType;
    }

    @Override
    public boolean mcendgame$dropsAspectOfGhosts() {
        return dropsAspectOfGhosts;
    }

    @Override
    public void mcendgame$setDropsAspectOfGhosts(boolean drops) {
        dropsAspectOfGhosts = drops;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeNBT(ValueOutput output, CallbackInfo ci) {
        if (isDungeonEnemy) output.putBoolean(DUNGEON_ENEMY_NBT, true);
        if (dropsAspectOfGhosts) output.putBoolean(DROPS_ASPECT_OF_GHOSTS_NBT, true);
        if (spawnedByEncounter != EncounterType.NONE) output.putString(SPAWNED_BY_ENCOUNTER_NBT, spawnedByEncounter.name());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readNBT(ValueInput input, CallbackInfo ci) {
        isDungeonEnemy = input.getBooleanOr(DUNGEON_ENEMY_NBT, false);
        dropsAspectOfGhosts = input.getBooleanOr(DROPS_ASPECT_OF_GHOSTS_NBT, false);

        try {
            spawnedByEncounter = EncounterType.valueOf(input.getStringOr(SPAWNED_BY_ENCOUNTER_NBT, "none"));
        } catch (IllegalArgumentException e) {
            spawnedByEncounter = EncounterType.NONE;
        }
    }
}

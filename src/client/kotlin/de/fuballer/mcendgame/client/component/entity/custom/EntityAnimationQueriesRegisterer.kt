package de.fuballer.mcendgame.client.component.entity.custom

import com.geckolib.loading.math.MolangQueries
import de.fuballer.mcendgame.main.MCEndgame
import de.fuballer.mcendgame.main.component.entity.custom.entities.beastweaver.BeastweaverEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.demonkin.thal_veyra.ThalVeyraEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.elf_duelist.ElfDuelistEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death.RattlingDeathEntity
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer

@Injectable
class EntityAnimationQueriesRegisterer {
    @Initializer
    fun init() {
        MolangQueries.setActorVariable<ElfDuelistEntity>("query.${MCEndgame.MOD_ID}_limb_swing_amplitude")
        { actor -> actor.animatable.getLimbSwingAmplitude(actor.partialTick) }

        MolangQueries.setActorVariable<ElfDuelistEntity>("query.${MCEndgame.MOD_ID}_limb_swing_cycle")
        { actor -> actor.animatable.getLimbSwingCycle(actor.partialTick) }

        MolangQueries.setActorVariable<ElfDuelistEntity>("query.${MCEndgame.MOD_ID}_lean")
        { actor -> actor.animatable.getLean(actor.partialTick) }

        MolangQueries.setActorVariable<BeastweaverEntity>("query.${MCEndgame.MOD_ID}_transform")
        { actor -> actor.animatable.getTransformProgress(actor.partialTick).toDouble() }

        MolangQueries.setActorVariable<ThalVeyraEntity>("query.${MCEndgame.MOD_ID}_lean_right")
        { actor -> actor.animatable.getLeanRight(actor.partialTick).toDouble() }

        MolangQueries.setActorVariable<ThalVeyraEntity>("query.${MCEndgame.MOD_ID}_lean_forwards")
        { actor -> actor.animatable.getLeanForwards(actor.partialTick).toDouble() }

        for (index in 0 until 18) {
            MolangQueries.setActorVariable<RattlingDeathEntity>(
                "query.${MCEndgame.MOD_ID}_tail_${index}_x"
            ) { actor -> actor.animatable.getTailWalkRotations(actor.partialTick)[index].x }

            MolangQueries.setActorVariable<RattlingDeathEntity>(
                "query.${MCEndgame.MOD_ID}_tail_${index}_y"
            ) { actor -> actor.animatable.getTailWalkRotations(actor.partialTick)[index].y }

            MolangQueries.setActorVariable<RattlingDeathEntity>(
                "query.${MCEndgame.MOD_ID}_tail_${index}_z"
            ) { actor -> actor.animatable.getTailWalkRotations(actor.partialTick)[index].z }
        }
    }
}
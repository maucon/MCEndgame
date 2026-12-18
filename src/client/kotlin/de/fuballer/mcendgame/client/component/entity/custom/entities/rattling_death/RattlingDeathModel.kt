package de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death

import com.geckolib.model.GeoModel
import com.geckolib.renderer.base.GeoRenderState
import de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death.RattlingDeathEntity
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil

class RattlingDeathModel : GeoModel<RattlingDeathEntity>() {
    companion object {
        val MODEL_IDENTIFIER = IdentifierUtil.default("entity/rattling_death")
        val TEXTURE_IDENTIFIER = IdentifierUtil.default("textures/entity/rattling_death/rattling_death.png")
        val ANIMATION_IDENTIFIER = IdentifierUtil.default("entity/rattling_death")
    }

    override fun getModelResource(renderState: GeoRenderState) = MODEL_IDENTIFIER

    override fun getTextureResource(renderState: GeoRenderState) = TEXTURE_IDENTIFIER

    override fun getAnimationResource(entity: RattlingDeathEntity) = ANIMATION_IDENTIFIER
}
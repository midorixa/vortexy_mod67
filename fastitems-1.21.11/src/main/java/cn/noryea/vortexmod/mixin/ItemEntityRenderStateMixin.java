package cn.noryea.vortexmod.mixin;

import cn.noryea.vortexmod.util.ScaleHolder;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ScaleHolder {
    @Unique
    private float vortex_mod$scale = 1.0F;

    @Override
    public float vortex_mod$getScale() {
        return this.vortex_mod$scale;
    }

    @Override
    public void vortex_mod$setScale(float scale) {
        this.vortex_mod$scale = scale;
    }
}

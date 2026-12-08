package cn.noryea.vortexmod.mixin;

import cn.noryea.vortexmod.config.VortexModConfig;
import cn.noryea.vortexmod.util.ScaleHolder;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shadow of dropped items: can be switched off, and shrinks/grows together with the item. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "getShadowRadius", at = @At("RETURN"), cancellable = true)
    private void vortex_mod$itemShadow(EntityRenderState state, CallbackInfoReturnable<Float> cir) {
        if (!(state instanceof ItemEntityRenderState)) {
            return;
        }
        VortexModConfig config = VortexModConfig.get();
        if (!config.enable) {
            return;
        }
        if (!config.castShadows) {
            cir.setReturnValue(0.0F);
        } else {
            cir.setReturnValue(cir.getReturnValueF() * ((ScaleHolder) (Object) state).vortex_mod$getScale());
        }
    }
}

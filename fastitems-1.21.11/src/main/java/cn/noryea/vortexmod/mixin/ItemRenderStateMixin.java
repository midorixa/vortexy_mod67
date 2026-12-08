package cn.noryea.vortexmod.mixin;

import cn.noryea.vortexmod.config.VortexModConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemRenderState.class)
public abstract class ItemRenderStateMixin {
    @Shadow
    ItemDisplayContext displayContext;
    @Shadow
    private ItemRenderState.LayerRenderState[] layers;
    @Shadow
    private int layerCount;

    /**
     * Flat items on the ground: keep only the front face, the side faces are never seen
     * because the item always faces the camera.
     */
    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;III)V",
            at = @At("HEAD")
    )
    private void vortex_mod$flattenGroundItems(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                              int light, int overlay, int outlineColor, CallbackInfo ci) {
        VortexModConfig config = VortexModConfig.get();
        if (!config.enable || config.renderSidesOfItems) {
            return;
        }
        if (this.displayContext != ItemDisplayContext.GROUND || this.layerCount == 0) {
            return;
        }
        if (((ItemRenderState) (Object) this).isSideLit()) {
            return; // 3D model (blocks etc.)
        }
        for (int i = 0; i < this.layerCount; i++) {
            List<BakedQuad> quads = this.layers[i].getQuads();
            boolean hasFront = false;
            for (BakedQuad quad : quads) {
                if (quad.face() == Direction.SOUTH) {
                    hasFront = true;
                    break;
                }
            }
            if (hasFront) {
                quads.removeIf(quad -> quad.face() != Direction.SOUTH);
            }
        }
    }
}

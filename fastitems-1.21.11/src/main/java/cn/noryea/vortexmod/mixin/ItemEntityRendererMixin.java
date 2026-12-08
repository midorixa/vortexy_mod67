package cn.noryea.vortexmod.mixin;

import cn.noryea.vortexmod.config.VortexModConfig;
import cn.noryea.vortexmod.util.ScaleHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {

    /** Picks the size of this item entity once per frame, before shadows and rendering need it. */
    @Inject(
            method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",
            at = @At("HEAD")
    )
    private void vortex_mod$pickScale(ItemEntity entity, ItemEntityRenderState state, float tickProgress, CallbackInfo ci) {
        VortexModConfig config = VortexModConfig.get();
        float scale = config.enable ? config.scaleFor(entity.getStack().getItem()) : 1.0F;
        ((ScaleHolder) (Object) state).vortex_mod$setScale(scale);
    }

    /**
     * Wraps the call that draws the item(s). At this point vanilla has already moved to the hover
     * position and applied the Y spin. We undo the spin and face the camera (VORTEX MOD billboard)
     * and/or scale the item around the ground so that small or big items still rest on the floor.
     */
    @WrapOperation(
            method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/Box;)V"
            )
    )
    private void vortex_mod$transform(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                     ItemStackEntityRenderState stackState, Random random, Box box,
                                     Operation<Void> original) {
        VortexModConfig config = VortexModConfig.get();
        if (!config.enable || !(stackState instanceof ItemEntityRenderState state) || state.itemRenderState.isEmpty()) {
            original.call(matrices, queue, light, stackState, random, box);
            return;
        }

        float scale = ((ScaleHolder) (Object) state).vortex_mod$getScale();
        boolean resize = Math.abs(scale - 1.0F) > 1.0E-3F;
        boolean billboard = config.affect3DModels || !state.itemRenderState.isSideLit();
        if (!resize && !billboard) {
            original.call(matrices, queue, light, stackState, random, box);
            return;
        }

        matrices.push();
        if (resize) {
            // keep the bottom of the model at the same height above the ground
            matrices.translate(0.0F, (1.0F - scale) * (float) box.minY, 0.0F);
        }
        if (billboard) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-ItemEntity.getRotation(state.age, state.uniqueOffset)));
            matrices.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
        }
        if (resize) {
            matrices.scale(scale, scale, scale);
        }
        original.call(matrices, queue, light, stackState, random, box);
        matrices.pop();
    }
}

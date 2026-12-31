package main.walksy.lib.core.mixin.core.render.liquidglass.logical;

import main.walksy.lib.core.render.WLRenderSystem;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class SharedBlurMixin {
    @Shadow
    private int firstStratumAfterBlur;

    @Inject(method = "blurBeforeThisStratum", at = @At("HEAD"))
    private void walksylib$shareBlur(final CallbackInfo ci) {
        if (this.firstStratumAfterBlur != Integer.MAX_VALUE) {
            this.firstStratumAfterBlur = Integer.MAX_VALUE;
            WLRenderSystem.glassUniforms().requestSharedBlur();
        }
    }
}

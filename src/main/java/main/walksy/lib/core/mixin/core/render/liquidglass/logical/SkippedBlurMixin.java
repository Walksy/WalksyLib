package main.walksy.lib.core.mixin.core.render.liquidglass.logical;

import main.walksy.lib.core.render.WLRenderSystem;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class SkippedBlurMixin {
    @Inject(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;processBlurEffect()V", shift = At.Shift.AFTER), require = 0)
    private void walksylib$renderSkippedGlass(final CallbackInfo ci) {
        WLRenderSystem.renderSkippedGlass();
    }
}

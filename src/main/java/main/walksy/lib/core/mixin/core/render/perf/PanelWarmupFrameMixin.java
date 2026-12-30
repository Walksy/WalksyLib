package main.walksy.lib.core.mixin.core.render.perf;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.render.GuiContext;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ToastManager.class, priority = 100)
public abstract class PanelWarmupFrameMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void walksylib$catchUpWarmup(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        WalksyLib.getInstance().getPanelWarmup().catchUp(GuiContext.graphics(graphics));
    }
}

package main.walksy.lib.core.mixin.events;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.api.event.WalksyLibEvents;
import main.walksy.lib.core.render.GuiContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void onExtractRenderState(final GuiGraphics graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        WalksyLib.getInstance().getHudSpaces().beginHudPass();
        if (Minecraft.getInstance().options.hideGui) {
            walksylib$renderHud(graphics, deltaTracker);
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderCameraOverlays(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void afterCameraOverlays(final GuiGraphics graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        walksylib$renderHud(graphics, deltaTracker);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void walksylib$endHudPass(final GuiGraphics graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        WalksyLib.getInstance().getHudSpaces().endHudPass(GuiContext.graphics(graphics));
    }

    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void walksylib$renderWithCrosshair(final GuiGraphics graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        graphics.pose().pushMatrix();
        graphics.pose().identity();
        try {
            WalksyLib.getInstance().getHudSpaces().renderWithCrosshair(GuiContext.graphics(graphics));
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Unique
    private static void walksylib$renderHud(final GuiGraphics graphics, final DeltaTracker deltaTracker) {
        WalksyLibEvents.RENDER_HUD.invoker().render(GuiContext.graphics(graphics), deltaTracker);
        WalksyLib.getInstance().getHudSpaces().renderHud(GuiContext.graphics(graphics));
    }
}

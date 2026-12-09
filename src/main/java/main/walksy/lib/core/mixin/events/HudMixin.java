package main.walksy.lib.core.mixin.events;

import main.walksy.lib.core.render.GuiContext;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.api.event.WalksyLibEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    private boolean isHidden;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void onExtractRenderState(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        WalksyLib.getInstance().getHudSpaces().beginHudPass();
        if (this.isHidden) {
            walksylib$renderHud(graphics, deltaTracker);
        }
    }

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void afterCameraOverlays(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        walksylib$renderHud(graphics, deltaTracker);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void walksylib$endHudPass(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        WalksyLib.getInstance().getHudSpaces().endHudPass(GuiContext.graphics(graphics));
    }

    @Inject(method = "extractCrosshair", at = @At("RETURN"))
    private void walksylib$renderWithCrosshair(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        graphics.pose().pushMatrix();
        graphics.pose().identity();
        try {
            WalksyLib.getInstance().getHudSpaces().renderWithCrosshair(GuiContext.graphics(graphics));
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Unique
    private static void walksylib$renderHud(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker) {
        WalksyLibEvents.RENDER_HUD.invoker().render(GuiContext.graphics(graphics), deltaTracker);
        WalksyLib.getInstance().getHudSpaces().renderHud(GuiContext.graphics(graphics));
    }
}

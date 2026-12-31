package main.walksy.lib.core.render.font.msdf;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

final class FontTextures {
    private FontTextures() {
    }

    static AbstractTexture upload(final Identifier id, final NativeImage image) {
        final DynamicTexture texture = new DynamicTexture(id::toString, image);
        texture.setPixels(new NativeImage(1, 1, true));
        Minecraft.getInstance().getTextureManager().register(id, texture);
        return texture;
    }

    static void release(final Identifier id) {
        Minecraft.getInstance().getTextureManager().release(id);
    }
}

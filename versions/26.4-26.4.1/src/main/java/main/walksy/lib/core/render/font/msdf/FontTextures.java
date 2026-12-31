package main.walksy.lib.core.render.font.msdf;

import com.mojang.blaze3d.platform.NativeImage;
import main.walksy.lib.core.render.gpu.WLDynamicTexture;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;

final class FontTextures {
    private FontTextures() {
    }

    static TextureHandle upload(final Identifier id, final NativeImage image) {
        final WLDynamicTexture texture = WLDynamicTexture.register(id, image);
        texture.discardPixels();
        return texture;
    }

    static void release(final Identifier id) {
        WLDynamicTexture.release(id);
    }
}

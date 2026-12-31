package main.walksy.lib.core.render.gpu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class WLDynamicTexture implements TextureHandle {
    private static final Map<Identifier, WLDynamicTexture> REGISTERED = new HashMap<>();
    private final NativeImage pixels;
    private final TextureResources resources;

    private WLDynamicTexture(final Identifier id, final NativeImage pixels) {
        this.pixels = pixels;
        this.resources = TextureResources.from2dImage(id::toString, pixels);
    }

    public static WLDynamicTexture register(final Identifier id, final NativeImage pixels) {
        final WLDynamicTexture texture = new WLDynamicTexture(id, pixels);
        Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture, texture.resources::dumpContents));
        final WLDynamicTexture previous = REGISTERED.put(id, texture);
        if (previous != null) {
            previous.close();
        }
        return texture;
    }

    public static void release(final Identifier id) {
        Minecraft.getInstance().getTextureManager().release(id);
        final WLDynamicTexture texture = REGISTERED.remove(id);
        if (texture != null) {
            texture.close();
        }
    }

    public NativeImage getPixels() {
        return this.pixels;
    }

    public void discardPixels() {
        this.pixels.close();
    }

    public GpuTexture getTexture() {
        return this.resources.texture();
    }

    @Override
    public GpuTextureView textureView() {
        return this.resources.textureView();
    }

    @Override
    public GpuSampler sampler() {
        return this.resources.sampler();
    }

    private void close() {
        this.resources.close();
        this.pixels.close();
    }
}

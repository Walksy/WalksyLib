package main.walksy.lib.core.render.gpu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import main.walksy.lib.core.render.WLRenderSystem;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public final class WLUniformBuffer implements AutoCloseable {
    private final @Nullable WLHostRing host;
    private GpuBuffer buffer;
    private final ByteBuffer data;
    private final int size;

    public WLUniformBuffer(final String label, final int size) {
        this.size = size;
        this.data = MemoryUtil.memCalloc(size);
        this.host = WLRenderSystem.vulkanMod() ? new WLHostRing(label, GpuBuffer.USAGE_UNIFORM, size) : null;
        this.buffer = this.host != null ? this.host.write(this.data.clear()) : RenderSystem.getDevice().createBuffer(() -> label, GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, this.data);
    }

    public WLMapping map() {
        return new WLMapping(this.data, this::upload);
    }

    private void upload() {
        if (this.host != null) {
            this.buffer = this.host.write(this.data.clear());
            return;
        }
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(0, this.size), this.data.clear());
    }

    GpuBuffer buffer() {
        return this.buffer;
    }

    @Override
    public void close() {
        if (this.host != null) {
            this.host.close();
        } else {
            this.buffer.close();
        }
        MemoryUtil.memFree(this.data);
    }
}

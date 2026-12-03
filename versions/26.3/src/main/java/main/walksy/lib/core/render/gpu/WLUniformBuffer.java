package main.walksy.lib.core.render.gpu;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public final class WLUniformBuffer implements AutoCloseable {
    private final GpuBuffer buffer;
    private final ByteBuffer data;
    private final int size;

    public WLUniformBuffer(final String label, final int size) {
        this.size = size;
        this.data = MemoryUtil.memCalloc(size);
        this.buffer = RenderSystem.getDevice().createBuffer(() -> label, GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, this.data);
    }

    public WLMapping map() {
        return new WLMapping(this.data, this::upload);
    }

    private void upload() {
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(0, this.size), this.data.clear());
    }

    GpuBuffer buffer() {
        return this.buffer;
    }

    @Override
    public void close() {
        this.buffer.close();
        MemoryUtil.memFree(this.data);
    }
}

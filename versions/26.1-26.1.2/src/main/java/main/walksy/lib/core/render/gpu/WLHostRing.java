package main.walksy.lib.core.render.gpu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import main.walksy.lib.core.render.WLRenderSystem;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;

final class WLHostRing implements AutoCloseable {
    private static final int FRAMES_IN_FLIGHT = 8;
    private final ArrayDeque<Retired> retired = new ArrayDeque<>();
    private final String label;
    private final int usage;
    private final int size;
    private GpuBuffer current;

    WLHostRing(final String label, final int usage, final int size) {
        this.label = label;
        this.usage = usage | GpuBuffer.USAGE_MAP_WRITE;
        this.size = size;
    }

    GpuBuffer write(final ByteBuffer bytes) {
        if (this.current != null) {
            this.retired.addLast(new Retired(this.current, WLRenderSystem.frameId()));
        }
        this.current = this.next();
        try (final GpuBuffer.MappedView view = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.current, false, true)) {
            view.data().put(bytes);
        }
        return this.current;
    }

    private GpuBuffer next() {
        final Retired oldest = this.retired.peekFirst();
        if (oldest != null && WLRenderSystem.frameId() - oldest.frame() > FRAMES_IN_FLIGHT) {
            return this.retired.removeFirst().buffer();
        }
        return RenderSystem.getDevice().createBuffer(() -> this.label, this.usage, this.size);
    }

    @Override
    public void close() {
        this.retired.forEach(each -> each.buffer().close());
        this.retired.clear();
        if (this.current != null) {
            this.current.close();
            this.current = null;
        }
    }

    private record Retired(GpuBuffer buffer, long frame) {
    }
}

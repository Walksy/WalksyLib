package main.walksy.lib.core.render.gpu;

import com.mojang.blaze3d.pipeline.RenderPipeline;

public final class WLPipeline {
    private final RenderPipeline pipeline;
    private final boolean valid;

    public WLPipeline(final RenderPipeline pipeline, final boolean valid) {
        this.pipeline = pipeline;
        this.valid = valid;
    }

    public boolean valid() {
        return this.valid;
    }

    public RenderPipeline pipeline() {
        return this.pipeline;
    }
}

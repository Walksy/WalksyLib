package main.walksy.lib.core.render.gpu;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import java.util.List;

public final class WLPipeline {
    private final RenderPipeline pipeline;
    private final WLPipelineSpec spec;
    private final List<String> uniformBlocks;
    private VulkanBackend.Program vulkan;
    private boolean valid = true;

    public WLPipeline(final RenderPipeline pipeline, final WLPipelineSpec spec) {
        this.pipeline = pipeline;
        this.spec = spec;
        this.uniformBlocks = List.copyOf(spec.uniforms());
    }

    WLPipelineSpec spec() {
        return this.spec;
    }

    VulkanBackend.Program vulkan() {
        if (this.vulkan == null) {
            this.vulkan = VulkanBackend.compile(this.spec);
        }
        return this.vulkan;
    }

    void valid(final boolean value) {
        this.valid = value;
    }

    public boolean valid() {
        if (this.valid && VulkanBackend.active()) {
            this.vulkan();
        }
        return this.valid;
    }

    public RenderPipeline pipeline() {
        return this.pipeline;
    }

    List<String> uniformBlocks() {
        return this.uniformBlocks;
    }
}

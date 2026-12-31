package main.walksy.lib.core.render.glass;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.gpu.WLBlend;
import main.walksy.lib.core.render.gpu.WLPipeline;
import main.walksy.lib.core.render.gpu.WLPipelineSpec;
import main.walksy.lib.core.render.gpu.WLVertexFormat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LiquidGlassPipelines {
    private static final List<String> UNIFORMS = List.of("SamplerInfo", "CustomUniforms", "WidgetInfo", "BgConfig");
    private static final List<String> SAMPLERS = List.of("Sampler0", "Sampler1", "Sampler2", "Sampler3", "Sampler4", "Sampler5", "Sampler6", "Sampler7", "Sampler8", "Sampler9", "Sampler10", "Sampler11");
    private static final WLPipelineSpec LIQUID_GLASS_GUI = new WLPipelineSpec("liquid_glass_gui", "core/blit_fullscreen", "program/liquid_glass_gui", WLVertexFormat.POSITION, WLBlend.OPAQUE, UNIFORMS, SAMPLERS);
    private static final WLPipelineSpec LIQUID_GLASS_GUI_OVER = new WLPipelineSpec("liquid_glass_gui_over", "core/blit_fullscreen", "program/liquid_glass_gui", WLVertexFormat.POSITION, WLBlend.PREMULTIPLIED, UNIFORMS, SAMPLERS);

    private static final List<String> SIMPLE_SAMPLERS = List.of("Sampler0", "Sampler1", "Sampler2", "Sampler3", "Sampler4", "Sampler5", "Sampler6", "Sampler7", "Sampler9");
    private static final WLPipelineSpec SIMPLE_GLASS_GUI = new WLPipelineSpec("simple_glass_gui", "core/blit_fullscreen", "program/simple_glass_gui", WLVertexFormat.POSITION, WLBlend.OPAQUE, UNIFORMS, SIMPLE_SAMPLERS);
    private static final WLPipelineSpec SIMPLE_GLASS_GUI_OVER = new WLPipelineSpec("simple_glass_gui_over", "core/blit_fullscreen", "program/simple_glass_gui", WLVertexFormat.POSITION, WLBlend.PREMULTIPLIED, UNIFORMS, SIMPLE_SAMPLERS);

    private static final List<String> FLAT_SAMPLERS = List.of("Sampler0", "Sampler6", "Sampler7", "Sampler9");
    private static final WLPipelineSpec FLAT_GLASS_GUI = new WLPipelineSpec("flat_glass_gui", "core/blit_fullscreen", "program/flat_glass_gui", WLVertexFormat.POSITION, WLBlend.OPAQUE, UNIFORMS, FLAT_SAMPLERS);
    private static final WLPipelineSpec FLAT_GLASS_GUI_OVER = new WLPipelineSpec("flat_glass_gui_over", "core/blit_fullscreen", "program/flat_glass_gui", WLVertexFormat.POSITION, WLBlend.PREMULTIPLIED, UNIFORMS, FLAT_SAMPLERS);

    private static final WLPipelineSpec CLASSIC_GUI = new WLPipelineSpec("classic_gui", "core/blit_fullscreen", "program/classic_gui", WLVertexFormat.POSITION, WLBlend.OPAQUE, UNIFORMS, SAMPLERS);
    private static final WLPipelineSpec CLASSIC_GUI_OVER = new WLPipelineSpec("classic_gui_over", "core/blit_fullscreen", "program/classic_gui", WLVertexFormat.POSITION, WLBlend.PREMULTIPLIED, UNIFORMS, SAMPLERS);
    private static final Set<String> STARTED = new HashSet<>();

    private static boolean classicBroken;

    private LiquidGlassPipelines() {
    }

    public static WLPipeline getPlainPipeline(final boolean over) {
        if (SimpleGlass.active() || classicBroken) {
            return working(over);
        }
        try {
            final WLPipeline pipeline = WLRenderSystem.pipeline(over ? CLASSIC_GUI_OVER : CLASSIC_GUI);
            if (pipeline.valid()) {
                return pipeline;
            }
        } catch (final RuntimeException broken) {
            WalksyLib.getLogger().warn("Classic menu shader failed, using the glass shader: " + broken);
        }
        classicBroken = true;
        return working(over);
    }

    public static WLPipeline getGuiPipeline() {
        return working(false);
    }

    public static WLPipeline getGuiOverPipeline() {
        return working(true);
    }

    public static boolean reads(final String sampler) {
        return switch (SimpleGlass.level()) {
            case FULL -> true;
            case SIMPLE -> SIMPLE_SAMPLERS.contains(sampler);
            case FLAT -> FLAT_SAMPLERS.contains(sampler);
        };
    }

    private static WLPipeline working(final boolean over) {
        while (true) {
            final WLPipelineSpec spec = spec(over);
            if (STARTED.add(spec.name())) {
                SimpleGlass.starting();
            }
            try {
                final WLPipeline pipeline = WLRenderSystem.pipeline(spec);
                if (pipeline.valid() || !SimpleGlass.stepDown("the shader did not compile")) {
                    return pipeline;
                }
            } catch (final RuntimeException broken) {
                if (!SimpleGlass.stepDown(broken)) {
                    throw broken;
                }
            }
        }
    }

    private static WLPipelineSpec spec(final boolean over) {
        return switch (SimpleGlass.level()) {
            case FULL -> over ? LIQUID_GLASS_GUI_OVER : LIQUID_GLASS_GUI;
            case SIMPLE -> over ? SIMPLE_GLASS_GUI_OVER : SIMPLE_GLASS_GUI;
            case FLAT -> over ? FLAT_GLASS_GUI_OVER : FLAT_GLASS_GUI;
        };
    }
}

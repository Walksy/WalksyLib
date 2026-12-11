package main.walksy.lib.core.render;

import main.walksy.lib.api.config.value.PixelGrid;
import main.walksy.lib.core.render.element.WLElement;
import main.walksy.lib.core.render.element.WLElementKind;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.element.WLVertexSink;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public final class PixelGridRenderer {
    private PixelGridRenderer() {
    }

    public static void render(final WLGraphics2D graphics, final PixelGrid grid, final float x, final float y, final int pixelSize, final int gapSize, final boolean blend) {
        final int width = grid.getWidth();
        final int height = grid.getHeight();
        final int step = pixelSize + gapSize;
        int count = 0;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int gy = 0; gy < height; gy++) {
            for (int gx = 0; gx < width; gx++) {
                if (grid.getColor(gx, gy) != 0) {
                    count++;
                    minX = Math.min(minX, gx);
                    minY = Math.min(minY, gy);
                    maxX = Math.max(maxX, gx);
                    maxY = Math.max(maxY, gy);
                }
            }
        }
        if (count == 0) {
            return;
        }
        final short[] cells = new short[count * 2];
        final int[] colors = new int[count];
        int index = 0;
        for (int gy = minY; gy <= maxY; gy++) {
            for (int gx = minX; gx <= maxX; gx++) {
                final int color = grid.getColor(gx, gy);
                if (color != 0) {
                    cells[index * 2] = (short) gx;
                    cells[index * 2 + 1] = (short) gy;
                    colors[index] = color;
                    index++;
                }
            }
        }
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final WLRect scissor = graphics.scissor();
        final float left = x + minX * step;
        final float top = y + minY * step;
        final float right = x + maxX * step + pixelSize;
        final float bottom = y + maxY * step + pixelSize;
        final WLRect bounds = WLRect.clipped(new WLRect((int) left, (int) top, (int) (right - left), (int) (bottom - top)).transformMaxBounds(pose), scissor);
        add(graphics, new GridQuads(blend ? WLElementKind.INVERT : WLElementKind.FLAT, pose, x, y, step, pixelSize, cells, colors, scissor, bounds));
    }

    private static void add(final WLGraphics2D graphics, final WLElement element) {
        if (WLRenderSystem.contentStratum().isTopActive()) {
            WLRenderSystem.contentStratum().addTop(element);
        } else if (WLRenderSystem.contentStratum().isPopoverActive()) {
            WLRenderSystem.contentStratum().addPopover(element);
        } else if (WLRenderSystem.contentStratum().isActive()) {
            WLRenderSystem.contentStratum().add(element);
        } else {
            graphics.context().submit(element);
        }
    }

    private record GridQuads(WLElementKind kind, Matrix3x2f pose, float x, float y, int step, int pixelSize, short[] cells, int[] colors, @Nullable WLRect scissorArea, @Nullable WLRect bounds) implements WLElement {
        @Override
        public void emit(final WLVertexSink sink) {
            for (int i = 0; i < this.colors.length; i++) {
                final float x0 = this.x + this.cells[i * 2] * this.step;
                final float y0 = this.y + this.cells[i * 2 + 1] * this.step;
                final float x1 = x0 + this.pixelSize;
                final float y1 = y0 + this.pixelSize;
                final int col = this.colors[i];
                sink.posed(this.pose, x0, y0).color(col);
                sink.posed(this.pose, x0, y1).color(col);
                sink.posed(this.pose, x1, y1).color(col);
                sink.posed(this.pose, x1, y0).color(col);
            }
        }
    }
}

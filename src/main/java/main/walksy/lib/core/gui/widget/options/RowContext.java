package main.walksy.lib.core.gui.widget.options;

import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import main.walksy.lib.core.gui.liquid.LiquidRect;
import main.walksy.lib.core.gui.modal.PopoverHost;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public record RowContext(Consumer<Option<?>> onFocusDescription, BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenPopover, BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenCenteredPopover, OpenAt onOpenPopoverAt, Runnable onClosePopover, int cardLayer, boolean oldPage, boolean sideDescriptions) {
    public static final int DEFAULT_CARD_LAYER = WalksyLibPanelScreen.PANEL_LAYER + 1;

    public RowContext(final Consumer<Option<?>> onFocusDescription, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenPopover, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenCenteredPopover, final OpenAt onOpenPopoverAt, final Runnable onClosePopover) {
        this(onFocusDescription, onOpenPopover, onOpenCenteredPopover, onOpenPopoverAt, onClosePopover, DEFAULT_CARD_LAYER);
    }

    public RowContext(final Consumer<Option<?>> onFocusDescription, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenPopover, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenCenteredPopover, final OpenAt onOpenPopoverAt, final Runnable onClosePopover, final int cardLayer) {
        this(onFocusDescription, onOpenPopover, onOpenCenteredPopover, onOpenPopoverAt, onClosePopover, cardLayer, false, false);
    }

    public interface OpenAt {
        void accept(LiquidRect anchor, float x, float y, PopoverHost.PopoverContent content);
    }
}

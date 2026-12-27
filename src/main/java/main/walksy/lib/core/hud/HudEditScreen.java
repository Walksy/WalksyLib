package main.walksy.lib.core.hud;
import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.core.gui.old.OldSurface;
import main.walksy.lib.core.render.TextQueueMark;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.element.WLElement;
import main.walksy.lib.core.render.glass.LiquidGlassUniforms;
import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.render.glass.api.GlassStyle;

import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.mods.Mod;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.gui.widget.ScrollPanel;
import main.walksy.lib.core.gui.widget.options.EmptyStateWidget;
import main.walksy.lib.core.gui.widget.options.OptionGroupHeaderWidget;
import main.walksy.lib.core.gui.widget.options.OptionWidgetFactory;
import main.walksy.lib.core.gui.widget.options.RowContext;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.gui.widget.options.types.KeybindOptionWidget;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import main.walksy.lib.core.platform.WLClient;
import main.walksy.lib.core.platform.WLInput;
import main.walksy.lib.core.render.texture.Icons;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HudEditScreen extends WLScreen {
    private static final float HINT_SIZE = 11f;
    private static final float OUTLINE_PAD = 2f;
    private static final float CLEARANCE_ROUNDING = 0.5f;
    private static final float MIN_GRAB = 14f;
    private static final float HANDLE_SIZE = 5f;
    private static final float HANDLE_GRAB = 11f;
    private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar");
    private static final Identifier HOTBAR_SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");
    private static final Identifier HOTBAR_OFFHAND = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final Identifier EXPERIENCE_BAR = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier FOOD = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier CROSSHAIR = Identifier.withDefaultNamespace("hud/crosshair");
    private static final int SLIDE_STEPS = 10;
    private static final int MAX_HISTORY = 100;
    private static final long MERGE_WINDOW_MS = 600L;
    private static final float NUDGE = 0.5f;
    private static final float NUDGE_FAST = 5f;
    private static final float CHIP_PAD_X = 8f;
    private static final float CHIP_PAD_Y = 4f;
    private static final int CHIP_BLUR = 2;
    private static final float CHIP_TINT = 0.20f;
    private static final int CHIP_TEXT_DIM = ColorUtils.withAlpha(0xFFFFFFFF, 0.85f);
    private static final int BACKDROP = ColorUtils.withAlpha(0xFF000000, 0.15f);
    private static final int BLUR_KEEPER = 0x00000000;
    private static final int PANEL_LAYER = 4;
    private static final int CARD_LAYER = PANEL_LAYER + 1;
    private static final float PANEL_MARGIN = 14f;
    private static final float PANEL_WIDTH = 236f;
    private static final float PANEL_PADDING = 12f;
    private static final float PANEL_RADIUS = 18f;
    private static final float PANEL_MAX_HEIGHT_RATIO = 0.8f;
    private static final float TITLE_GAP = 5f;
    private static final float HEADER_GAP = 10f;
    private static final float RESET_HEIGHT = 18f;
    private static final float RESET_GAP = 8f;
    private static final String RESET_LABEL = "Reset Position";
    private static final String EMPTY_TITLE = "No settings";
    private static final String EMPTY_DETAIL = "Drag it to move it, or drag its corner to resize it";
    private static final float LIST_WIDTH = 196f;
    private static final float LIST_ROW_HEIGHT = 22f;
    private static final float LIST_MAX_HEIGHT_RATIO = 0.45f;
    private static final String LIST_TITLE = "HUD Elements";
    private static final String LIST_SUBTITLE = "Hide entries on this screen to click ones under them";
    private static final String SHOW_ALL_LABEL = "Show All";
    private static final float SUBTITLE_GAP = 6f;
    private static final float GRABBER_WIDTH = 30f;
    private static final float GRABBER_HEIGHT = 4f;
    private static final float GRABBER_TOP = 6f;
    private static final float GRABBER_SPACE = 8f;
    private static final float WINDOW_GAP = 6f;
    private static final float CARD_EDGE_ROOM = 3f;
    private static final Set<String> HIDDEN = new HashSet<>();
    private static float panelPosX = Float.NaN;
    private static float panelPosY = Float.NaN;
    private static float listPosX = Float.NaN;
    private static float listPosY = Float.NaN;
    private static boolean listMinimized;
    private final float uiScale = WLScreen.uiScaleFactor();
    private final GlassStyle chipStyle = LiquidKnob.bevelKnobStyle(LiquidKnob.knobLayer())
        .blurRadius(CHIP_BLUR)
        .tint(0xFFFFFFFF, CHIP_TINT)
        .toneRange(Theme.get().toneFloor(), Theme.get().toneCeiling())
        .chroma(Theme.get().chroma())
        .innerShadow(Theme.get().innerShadow());
    private final PopoverHost popover = new PopoverHost();
    private @Nullable HudSpace dragging;
    private @Nullable HudSpace selected;
    private float grabOffsetX;
    private float grabOffsetY;
    private @Nullable HudSpace resizing;
    private float resizeLeft;
    private float resizeTop;
    private float resizeStartScale;
    private float resizeStartReach;
    private @Nullable ScrollPanel content;
    private @Nullable ResetButton resetButton;
    private String owner = "";
    private boolean panelOnRight;
    private float panelAutoX = Float.NaN;
    private float panelAutoY = Float.NaN;
    private float listAutoX = Float.NaN;
    private float listAutoY = Float.NaN;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private boolean draggingPanel;
    private float panelGrabX;
    private float panelGrabY;
    private @Nullable ScrollPanel list;
    private @Nullable ResetButton showAllButton;
    private @Nullable HudIconButton minimizeButton;
    private List<String> listSubtitle = List.of();
    private int listFullW;
    private int listX;
    private int listY;
    private int listW;
    private int listH;
    private boolean draggingList;
    private float listGrabX;
    private float listGrabY;
    private PressTarget pressTarget = PressTarget.NONE;
    private final Deque<Change> undoStack = new ArrayDeque<>();
    private final Deque<Change> redoStack = new ArrayDeque<>();
    private @Nullable HudSpace gestureSpace;
    private HudSpace.@Nullable State gestureStart;
    private long mergeDeadline;

    public HudEditScreen(final Screen parent) {
        this(parent, null);
    }

    public HudEditScreen(final Screen parent, final @Nullable HudSpace selected) {
        super(parent, "Edit HUD");
        this.selected = selected != null && selected.isBound() ? selected : null;
    }

    @Override
    protected void init() {
        super.init();
        this.content = null;
        this.resetButton = null;
        this.list = null;
        this.showAllButton = null;
        this.minimizeButton = null;
        this.buildList();
        if (this.selected != null) {
            this.buildPanel(this.selected);
        }
    }

    public static boolean hasAnything() {
        return !WalksyLib.getInstance().getHudSpaces().isEmpty();
    }

    public static boolean isOpen() {
        return WLClient.screen() instanceof HudEditScreen;
    }

    @Override
    public void removed() {
        KeybindOptionWidget.cancelCapture();
        this.popover.closeInstant();
        WalksyLib.getInstance().getHudSpaces().save();
        for (final Mod mod : WalksyLib.getInstance().getModEntryPointList().getMods()) {
            if (mod.hasConfig()) {
                mod.getConfig().saveAndNotify();
            }
        }
        super.removed();
    }

    private static boolean hidden(final HudSpace space) {
        return HIDDEN.contains(space.id());
    }

    private static boolean absent(final HudSpace space) {
        return hidden(space) || !space.visible();
    }

    private void setShown(final HudSpace space, final boolean shown) {
        if (shown) {
            HIDDEN.remove(space.id());
            return;
        }
        HIDDEN.add(space.id());
        if (this.selected == space) {
            this.select(null);
        }
    }

    private void showAll() {
        HIDDEN.clear();
    }

    private boolean anyHidden() {
        for (final HudSpace space : WalksyLib.getInstance().getHudSpaces().all()) {
            if (space.visible() && hidden(space)) {
                return true;
            }
        }
        return false;
    }

    private void buildList() {
        this.listAutoX = Float.NaN;
        this.listAutoY = Float.NaN;
        final List<HudSpace> spaces = WalksyLib.getInstance().getHudSpaces().all();
        if (spaces.isEmpty()) {
            return;
        }
        this.listFullW = Math.round(LIST_WIDTH * this.uiScale);
        this.listW = this.listFullW;
        final int pad = Math.round(PANEL_PADDING * this.uiScale);
        this.listSubtitle = Fonts.SFPRO_DISPLAY.wrap(LIST_SUBTITLE, Type.FOOTNOTE.size() * this.uiScale, this.listFullW - pad * 2f);
        final int rowH = Math.round(LIST_ROW_HEIGHT * this.uiScale);
        final ScrollPanel scroll = new ScrollPanel(0, 0, this.listFullW - pad * 2, 1);
        final int edge = this.cardEdgeRoom();
        scroll.setContentInsetTop(edge);
        scroll.setContentInsetBottom(edge);
        scroll.setScrollbarInsets(PANEL_PADDING / 2f, 0f);
        final OptionGroupHeaderWidget card = scroll.addChild(0, (x, y, w) -> new OptionGroupHeaderWidget("", x, y, w, 0, CARD_LAYER));
        for (final HudSpace space : spaces) {
            if (!space.visible()) {
                continue;
            }
            card.addRow(scroll.addChild(0, space, (x, y, w) -> new HudEntryRow(x, y, w, rowH, space, () -> !hidden(space), shown -> this.setShown(space, shown), () -> this.selected == space, () -> this.select(space))));
        }
        this.list = scroll;
        this.addRenderableWidget(scroll);
        final int buttonH = Math.round(RESET_HEIGHT * this.uiScale);
        final ResetButton showAll = new ResetButton(0, 0, ResetButton.preferredWidth(SHOW_ALL_LABEL, buttonH), buttonH, SHOW_ALL_LABEL, this::showAll);
        this.showAllButton = showAll;
        this.addRenderableWidget(showAll);
        final HudIconButton minimize = new HudIconButton(0, 0, buttonH, () -> listMinimized ? Icons.PLUS : Icons.MINUS, this::toggleListMinimized);
        this.minimizeButton = minimize;
        this.addRenderableWidget(minimize);
        this.layoutList();
    }

    private void toggleListMinimized() {
        listMinimized = !listMinimized;
        this.layoutList();
    }

    private int cardEdgeRoom() {
        return Math.round(CARD_EDGE_ROOM * this.uiScale);
    }

    private float headerTop() {
        return (PANEL_PADDING + GRABBER_SPACE) * this.uiScale;
    }

    private float listTitleRow() {
        return Math.max(Type.HEADLINE.size() * this.uiScale, Math.round(RESET_HEIGHT * this.uiScale));
    }

    private float listSubtitleTop() {
        return this.headerTop() + this.listTitleRow() + SUBTITLE_GAP * this.uiScale;
    }

    private int listHeaderHeight() {
        if (listMinimized) {
            return Math.round(this.headerTop() + this.listTitleRow() + PANEL_PADDING * this.uiScale);
        }
        return Math.round(this.listSubtitleTop() + this.listSubtitle.size() * Type.FOOTNOTE.lineHeight() * this.uiScale + HEADER_GAP * this.uiScale);
    }

    private void layoutList() {
        final ScrollPanel scroll = this.list;
        final ResetButton showAll = this.showAllButton;
        final HudIconButton minimize = this.minimizeButton;
        if (scroll == null || showAll == null || minimize == null) {
            return;
        }
        final float s = this.uiScale;
        final int pad = Math.round(PANEL_PADDING * s);
        final int gap = Math.round(RESET_GAP * s);
        final int header = this.listHeaderHeight();
        WLInput.setVisible(scroll, !listMinimized);
        WLInput.setVisible(showAll, !listMinimized);
        if (listMinimized) {
            this.listW = Math.min(this.listFullW, Math.round(pad * 2 + Fonts.SFPRO_DISPLAY_BOLD.width(LIST_TITLE, Type.HEADLINE.size() * s) + gap + minimize.getWidth()));
            this.listH = header;
        } else {
            final int edge = this.cardEdgeRoom();
            final int maxContent = Math.max(1, Math.round(this.height * LIST_MAX_HEIGHT_RATIO) - header - pad + edge);
            final int contentHeight = Math.max(1, Math.min(scroll.contentHeight() + edge, maxContent));
            if (scroll.getHeight() != contentHeight) {
                scroll.setHeight(contentHeight);
            }
            this.listW = this.listFullW;
            this.listH = header + contentHeight + pad - edge;
        }
        final int margin = Math.round(PANEL_MARGIN * this.uiScale);
        if (Float.isNaN(listPosX) && Float.isNaN(this.listAutoX)) {
            final int[] spot = this.freeSpot(margin, margin, this.listFullW, this.listH, this.panelRect());
            this.listAutoX = spot[0];
            this.listAutoY = spot[1];
        }
        final float wantedX = Float.isNaN(listPosX) ? this.listAutoX : listPosX;
        final float wantedY = Float.isNaN(listPosY) ? this.listAutoY : listPosY;
        final int[] placed = this.place(wantedX, wantedY, this.listW, this.listH, this.draggingList ? this.panelRect() : null, this.listX, this.listY);
        this.listX = placed[0];
        this.listY = placed[1];
        if (scroll.getX() != this.listX + pad || scroll.getY() != this.listY + header) {
            scroll.moveTo(this.listX + pad, this.listY + header);
        }
        final int buttonY = Math.round(this.listY + this.headerTop() + (this.listTitleRow() - minimize.getHeight()) / 2f);
        minimize.setX(this.listX + this.listW - pad - minimize.getWidth());
        minimize.setY(buttonY);
        showAll.setX(minimize.getX() - gap - showAll.getWidth());
        showAll.setY(Math.round(this.listY + this.headerTop()));
        showAll.active = this.anyHidden();
    }

    private boolean inList(final double x, final double y) {
        return this.list != null && x >= this.listX && x < this.listX + this.listW && y >= this.listY && y < this.listY + this.listH;
    }

    private boolean inListHeader(final double x, final double y) {
        return this.inList(x, y) && y < this.listY + this.listHeaderHeight() && (this.showAllButton == null || !this.showAllButton.isMouseOver(x, y)) && (this.minimizeButton == null || !this.minimizeButton.isMouseOver(x, y));
    }

    private boolean inWindow(final double x, final double y) {
        return this.inPanel(x, y) || this.inList(x, y);
    }

    private void select(final @Nullable HudSpace space) {
        if (space != null) {
            HIDDEN.remove(space.id());
        }
        if (space == this.selected) {
            return;
        }
        this.selected = space;
        this.popover.closeInstant();
        if (this.content != null) {
            this.removeWidget(this.content);
            this.content = null;
        }
        if (this.resetButton != null) {
            this.removeWidget(this.resetButton);
            this.resetButton = null;
        }
        if (space != null) {
            this.buildPanel(space);
        }
    }

    private void buildPanel(final HudSpace space) {
        final HudOptions options = HudOptions.of(space);
        this.owner = options.owner().equalsIgnoreCase(space.name()) ? "" : options.owner();
        this.panelAutoX = Float.NaN;
        this.panelAutoY = Float.NaN;
        this.panelOnRight = space.screenX() + space.width() / 2f < this.width / 2f;
        this.panelW = Math.round(PANEL_WIDTH * this.uiScale);
        final int pad = Math.round(PANEL_PADDING * this.uiScale);
        final ScrollPanel scroll = new ScrollPanel(0, 0, this.panelW - pad * 2, 1);
        scroll.setContentInsetBottom(this.cardEdgeRoom());
        scroll.setScrollbarInsets(PANEL_PADDING / 2f, 0f);
        OptionWidgetFactory.populateGroups(scroll, options.groups(), this.rowContext(), (x, y, w) -> new EmptyStateWidget(EMPTY_TITLE, EMPTY_DETAIL, x, y, w, EmptyStateWidget.preferredHeight()));
        this.content = scroll;
        this.addRenderableWidget(scroll);
        final int resetH = Math.round(RESET_HEIGHT * this.uiScale);
        final ResetButton reset = new ResetButton(0, 0, ResetButton.preferredWidth(RESET_LABEL, resetH), resetH, RESET_LABEL, () -> {
            if (this.selected != null) {
                this.tracked(this.selected, false, this.selected::reset);
            }
        });
        this.resetButton = reset;
        this.addRenderableWidget(reset);
        this.layoutPanel();
    }

    private RowContext rowContext() {
        return new RowContext(option -> { }, (anchor, content) -> this.popover.open(anchor, this.width, this.height, content), (anchor, content) -> this.popover.openCentered(anchor, this.panelX, this.panelY, this.panelW, this.panelH, this.width, this.height, content), (anchor, x, y, content) -> this.popover.openAt(anchor, x, y, this.width, this.height, content), this.popover::close, CARD_LAYER);
    }

    private int headerHeight() {
        final float s = this.uiScale;
        return Math.round(this.headerTop() + (TITLE_GAP + HEADER_GAP) * s + Type.TITLE3.size() * s + Type.SUBHEADLINE.size() * s);
    }

    private void layoutPanel() {
        final ScrollPanel scroll = this.content;
        final ResetButton reset = this.resetButton;
        if (scroll == null || reset == null || this.selected == null) {
            return;
        }
        final int pad = Math.round(PANEL_PADDING * this.uiScale);
        final int header = this.headerHeight();
        final int edge = this.cardEdgeRoom();
        final int maxContent = Math.max(1, Math.round(this.height * PANEL_MAX_HEIGHT_RATIO) - header - pad + edge);
        final int contentHeight = Math.max(1, Math.min(scroll.contentHeight() + edge, maxContent));
        if (scroll.getHeight() != contentHeight) {
            scroll.setHeight(contentHeight);
        }
        this.panelH = header + contentHeight + pad - edge;
        final int margin = Math.round(PANEL_MARGIN * this.uiScale);
        if (Float.isNaN(panelPosX) && Float.isNaN(this.panelAutoX)) {
            final int[] spot = this.freeSpot(this.panelOnRight ? this.width - margin - this.panelW : margin, margin, this.panelW, this.panelH, this.listRect());
            this.panelAutoX = spot[0];
            this.panelAutoY = spot[1];
        }
        final float wantedX = Float.isNaN(panelPosX) ? this.panelAutoX : panelPosX;
        final float wantedY = Float.isNaN(panelPosY) ? this.panelAutoY : panelPosY;
        final int[] placed = this.place(wantedX, wantedY, this.panelW, this.panelH, this.listRect(), this.draggingPanel ? this.panelX : wantedX, this.draggingPanel ? this.panelY : wantedY);
        this.panelX = placed[0];
        this.panelY = placed[1];
        if (!this.draggingPanel && !Float.isNaN(panelPosX) && (placed[0] != this.clampWindow(wantedX, this.panelW, this.width, margin) || placed[1] != this.clampWindow(wantedY, this.panelH, this.height, margin))) {
            panelPosX = placed[0];
            panelPosY = placed[1];
        }
        if (scroll.getX() != this.panelX + pad || scroll.getY() != this.panelY + header) {
            scroll.moveTo(this.panelX + pad, this.panelY + header);
        }
        reset.setX(this.panelX + this.panelW - pad - reset.getWidth());
        reset.setY(Math.round(this.panelY + this.headerTop()));
        reset.active = !this.selected.isDefault();
    }

    private int[] place(final float wantedX, final float wantedY, final int w, final int h, final @Nullable int[] other, final float fromX, final float fromY) {
        final int margin = Math.round(PANEL_MARGIN * this.uiScale);
        final int x = this.clampWindow(wantedX, w, this.width, margin);
        final int y = this.clampWindow(wantedY, h, this.height, margin);
        if (other == null || !this.windowsOverlap(x, y, w, h, other)) {
            return new int[] {x, y};
        }
        final int gap = Math.round(WINDOW_GAP * this.uiScale);
        final int[][] candidates = {
            {this.clampWindow(other[0] - gap - w, w, this.width, margin), y},
            {this.clampWindow(other[0] + other[2] + gap, w, this.width, margin), y},
            {x, this.clampWindow(other[1] - gap - h, h, this.height, margin)},
            {x, this.clampWindow(other[1] + other[3] + gap, h, this.height, margin)}
        };
        int[] best = null;
        float bestDistance = Float.MAX_VALUE;
        for (final int[] candidate : candidates) {
            if (this.windowsOverlap(candidate[0], candidate[1], w, h, other)) {
                continue;
            }
            final float distance = Math.abs(candidate[0] - fromX) + Math.abs(candidate[1] - fromY);
            if (distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best != null ? best : new int[] {x, y};
    }

    /**
     * Where a window opens when the player has not moved it: the spot nearest {@code wantedX, wantedY} that
     * covers no HUD element and not the other window. Tries the screen edges and every spot right beside an
     * element; if nothing is free it keeps the wanted spot.
     */
    private int[] freeSpot(final float wantedX, final float wantedY, final int w, final int h, final @Nullable int[] window) {
        final int margin = Math.round(PANEL_MARGIN * this.uiScale);
        final int gap = Math.round(WINDOW_GAP * this.uiScale);
        final List<int[]> taken = new ArrayList<>();
        for (final HudSpace space : WalksyLib.getInstance().getHudSpaces().all()) {
            if (!absent(space)) {
                taken.add(new int[] {(int) Math.floor(space.screenX()), (int) Math.floor(space.screenY()), (int) Math.ceil(space.width()), (int) Math.ceil(space.height())});
            }
        }
        if (window != null) {
            taken.add(window);
        }
        final List<Integer> xs = new ArrayList<>(List.of(Math.round(wantedX), margin, this.width - margin - w));
        final List<Integer> ys = new ArrayList<>(List.of(Math.round(wantedY), margin, this.height - margin - h));
        for (final int[] rect : taken) {
            xs.add(rect[0] - gap - w);
            xs.add(rect[0] + rect[2] + gap);
            ys.add(rect[1] - gap - h);
            ys.add(rect[1] + rect[3] + gap);
        }
        final int startX = this.clampWindow(wantedX, w, this.width, margin);
        final int startY = this.clampWindow(wantedY, h, this.height, margin);
        int[] best = new int[] {startX, startY};
        float bestDistance = Float.MAX_VALUE;
        for (final int candidateX : xs) {
            for (final int candidateY : ys) {
                final int x = this.clampWindow(candidateX, w, this.width, margin);
                final int y = this.clampWindow(candidateY, h, this.height, margin);
                boolean free = true;
                for (final int[] rect : taken) {
                    if (this.windowsOverlap(x, y, w, h, rect)) {
                        free = false;
                        break;
                    }
                }
                final float distance = Math.abs(x - startX) + Math.abs(y - startY);
                if (free && distance < bestDistance) {
                    best = new int[] {x, y};
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private int clampWindow(final float wanted, final int size, final int screen, final int margin) {
        return Math.round(Math.max(margin, Math.min(Math.max(margin, screen - margin - size), wanted)));
    }

    private boolean windowsOverlap(final int x, final int y, final int w, final int h, final int[] other) {
        final int gap = Math.round(WINDOW_GAP * this.uiScale);
        return x < other[0] + other[2] + gap && other[0] < x + w + gap && y < other[1] + other[3] + gap && other[1] < y + h + gap;
    }

    private @Nullable int[] listRect() {
        return this.list == null ? null : new int[] {this.listX, this.listY, this.listW, this.listH};
    }

    private @Nullable int[] panelRect() {
        return this.panelShown() ? new int[] {this.panelX, this.panelY, this.panelW, this.panelH} : null;
    }

    private boolean panelShown() {
        return this.selected != null && this.content != null;
    }

    private boolean inPanel(final double x, final double y) {
        return this.panelShown() && x >= this.panelX && x < this.panelX + this.panelW && y >= this.panelY && y < this.panelY + this.panelH;
    }

    private boolean inPanelHeader(final double x, final double y) {
        return this.inPanel(x, y) && y < this.panelY + this.headerHeight() && (this.resetButton == null || !this.resetButton.isMouseOver(x, y));
    }

    private void extractGameHud(final WLGraphics2D graphics) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (graphics.context().hudHidden()) {
            return;
        }
        if (minecraft.player != null && minecraft.level != null) {
            graphics.context().extractHud();
            return;
        }
        this.extractReferenceHud(graphics);
    }

    private void extractReferenceHud(final WLGraphics2D graphics) {
        final int width = graphics.guiWidth();
        final int height = graphics.guiHeight();
        final int left = width / 2 - 91;
        graphics.blitSprite(HOTBAR, left, height - 22, 182, 22);
        graphics.blitSprite(HOTBAR_OFFHAND, left - 29, height - 23, 29, 24);
        graphics.blitSprite(HOTBAR_SELECTION, left - 1, height - 23, 24, 23);
        graphics.blitSprite(EXPERIENCE_BAR, left, height - 29, 182, 5);
        for (int i = 0; i < 10; i++) {
            graphics.blitSprite(HEART, left + i * 8, height - 39, 9, 9);
            graphics.blitSprite(FOOD, width / 2 + 91 - 9 - i * 8, height - 39, 9, 9);
        }
        graphics.blitSprite(CROSSHAIR, (width - 15) / 2, (height - 15) / 2, 15, 15);
    }

    @Override
    protected void extractBackground(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
        if (Minecraft.getInstance().level == null) {
            this.extractPanorama(graphics, delta);
        }
    }

    @Override
    public void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
        graphics.fill(0, 0, this.width, this.height, BACKDROP, null);
        this.extractGameHud(graphics);
        graphics.nextStratum();
        this.layoutList();
        this.layoutPanel();
        final List<HudSpace> spaces = WalksyLib.getInstance().getHudSpaces().all();
        final LiquidGlassUniforms glass = WLRenderSystem.glassUniforms();
        final int glassBefore = glass.getCount();
        glass.holdGlassPass();
        try {
            this.extractSpaces(graphics, spaces, mouseX, mouseY);
        } finally {
            glass.releaseGlassPass();
        }
        glass.lowerLayersSince(glassBefore, PANEL_LAYER - 1);
        glass.lowerEarlyTextBoundary(PANEL_LAYER - 1);
        graphics.nextStratum();
        glass.requestGlassPass(graphics);
        graphics.fill(0, 0, 1, 1, BLUR_KEEPER, null);
        this.extractList(graphics, mouseX, mouseY);
        if (this.panelShown()) {
            this.extractPanel(graphics, mouseX, mouseY);
        } else if (spaces.isEmpty()) {
            this.chipText(graphics, "No mod has registered anything to place here yet.", this.width / 2f, this.height / 2f, HINT_SIZE * this.uiScale);
        }
        this.popover.extract(graphics, mouseX, mouseY, delta);
    }

    private void extractSpaces(final WLGraphics2D graphics, final List<HudSpace> spaces, final int mouseX, final int mouseY) {
        final boolean idle = this.dragging == null && this.resizing == null && !this.draggingPanel && !this.draggingList && !this.inWindow(mouseX, mouseY) && !this.popover.isOpen();
        final HudSpace handle = idle ? this.handleAt(mouseX, mouseY) : this.resizing;
        final HudSpace pointed = idle ? (handle != null ? handle : this.at(mouseX, mouseY)) : (this.dragging != null ? this.dragging : this.resizing);
        for (final HudSpace space : spaces) {
            final float x = space.screenX();
            final float y = space.screenY();
            if (absent(space)) {
                continue;
            }
            final boolean hovered = pointed == space;
            if (hovered) {
                WLRenderSystem.cursors().request(handle == space ? Cursors.Cursor.RESIZE_DIAGONAL : Cursors.Cursor.MOVE);
            }
            this.extractBox(graphics, x, y, space.width(), space.height(), hovered || this.selected == space ? Theme.get().accent() : ColorUtils.withAlpha(0xFFFFFFFF, 0.85f));
            this.extractElement(graphics, space);
            if (hovered || this.selected == space) {
                this.extractHandle(graphics, space, handle == space);
            }
        }
        this.extractAlignmentGuides(graphics);
    }

    private void extractElement(final WLGraphics2D graphics, final HudSpace space) {
        final LiquidGlassUniforms glass = WLRenderSystem.glassUniforms();
        final int glassBefore = glass.getCount();
        final TextQueueMark text = WLRenderSystem.textMark();
        final List<WLElement> shapes = new ArrayList<>();
        WLGraphics2D.capture(shapes, () -> OldSurface.hudPreview(() -> space.render(graphics, true)));
        final boolean overGlass = glass.getCount() > glassBefore;
        for (final WLElement shape : shapes) {
            if (overGlass) {
                WLRenderSystem.contentStratum().addEarly(shape);
            } else {
                graphics.context().submit(shape);
            }
        }
        WLRenderSystem.markEarlyText(text);
    }

    private void extractPanel(final WLGraphics2D graphics, final int mouseX, final int mouseY) {
        final HudSpace space = this.selected;
        if (space == null) {
            return;
        }
        final float s = this.uiScale;
        graphics.glass()
            .dimensions(this.panelX, this.panelY, this.panelW, this.panelH)
            .cornerRadius(PANEL_RADIUS * s)
            .style(WalksyLibPanelScreen.panelStyle().layer(PANEL_LAYER).scaled(s))
            .extract();
        final boolean grabbing = this.draggingPanel || (this.dragging == null && this.resizing == null && !this.draggingList && this.inPanelHeader(mouseX, mouseY));
        WLRenderSystem.cursors().requestIf(grabbing, Cursors.Cursor.MOVE);
        final Theme theme = Theme.get();
        final float pad = PANEL_PADDING * s;
        final float left = this.panelX + pad;
        final float top = this.panelY + this.headerTop();
        final float titleSize = Type.TITLE3.size() * s;
        final float subtitleSize = Type.SUBHEADLINE.size() * s;
        final float titleRoom = (this.resetButton == null ? this.panelX + this.panelW - pad : this.resetButton.getX() - RESET_GAP * s) - left;
        final String subtitle = (this.owner.isEmpty() ? "" : this.owner + "  ·  ") + Math.round(space.scale() * 100f) + "%";
        final TextQueueMark textMark = WLRenderSystem.textMark();
        WLRenderSystem.contentStratum().begin();
        try {
            this.extractGrabber(graphics, this.panelX, this.panelY, this.panelW, grabbing);
            Fonts.SFPRO_DISPLAY_BOLD.extract(graphics, Fonts.SFPRO_DISPLAY_BOLD.truncate(space.name(), titleSize, titleRoom), left, top, titleSize, theme.label());
            Fonts.SFPRO_DISPLAY.extract(graphics, Fonts.SFPRO_DISPLAY.truncate(subtitle, subtitleSize, this.panelW - pad * 2f), left, top + titleSize + TITLE_GAP * s, subtitleSize, theme.secondaryLabel());
        } finally {
            WLRenderSystem.contentStratum().end();
            WLRenderSystem.markContentText(textMark);
        }
    }

    private void extractList(final WLGraphics2D graphics, final int mouseX, final int mouseY) {
        if (this.list == null) {
            return;
        }
        final float s = this.uiScale;
        graphics.glass()
            .dimensions(this.listX, this.listY, this.listW, this.listH)
            .cornerRadius(PANEL_RADIUS * s)
            .style(WalksyLibPanelScreen.panelStyle().layer(PANEL_LAYER).scaled(s))
            .extract();
        final boolean grabbing = this.draggingList || (this.dragging == null && this.resizing == null && !this.draggingPanel && !this.inPanel(mouseX, mouseY) && this.inListHeader(mouseX, mouseY));
        WLRenderSystem.cursors().requestIf(grabbing, Cursors.Cursor.MOVE);
        final Theme theme = Theme.get();
        final float pad = PANEL_PADDING * s;
        final float left = this.listX + pad;
        final float titleSize = Type.HEADLINE.size() * s;
        final float subtitleSize = Type.FOOTNOTE.size() * s;
        final float lineHeight = Type.FOOTNOTE.lineHeight() * s;
        final float titleCenter = this.listY + this.headerTop() + this.listTitleRow() / 2f;
        final float titleTop = Fonts.SFPRO_DISPLAY_BOLD.pixelated(titleSize) ? Fonts.SFPRO_DISPLAY_BOLD.topForPixelCenter(titleCenter, titleSize) : titleCenter - titleSize / 2f;
        final float subtitleTop = this.listY + this.listSubtitleTop();
        final AbstractWidget rightmost = listMinimized ? this.minimizeButton : this.showAllButton;
        final float titleRoom = (rightmost == null ? this.listX + this.listW - pad : rightmost.getX() - RESET_GAP * s) - left;
        final TextQueueMark textMark = WLRenderSystem.textMark();
        WLRenderSystem.contentStratum().begin();
        try {
            this.extractGrabber(graphics, this.listX, this.listY, this.listW, grabbing);
            Fonts.SFPRO_DISPLAY_BOLD.extract(graphics, Fonts.SFPRO_DISPLAY_BOLD.truncate(LIST_TITLE, titleSize, titleRoom + 1f), left, titleTop, titleSize, theme.label());
            for (int i = 0; !listMinimized && i < this.listSubtitle.size(); i++) {
                Fonts.SFPRO_DISPLAY.extract(graphics, this.listSubtitle.get(i), left, subtitleTop + i * lineHeight, subtitleSize, theme.secondaryLabel());
            }
        } finally {
            WLRenderSystem.contentStratum().end();
            WLRenderSystem.markContentText(textMark);
        }
    }

    private void extractGrabber(final WLGraphics2D graphics, final float x, final float y, final float w, final boolean active) {
        final float width = GRABBER_WIDTH * this.uiScale;
        final float height = DevicePixels.snapSizeY(GRABBER_HEIGHT * this.uiScale);
        final float x0 = DevicePixels.snapX(x + (w - width) / 2f);
        final float y0 = DevicePixels.snapY(y + GRABBER_TOP * this.uiScale);
        final int color = active ? Theme.get().secondaryLabel() : Theme.get().tertiaryLabel();
        graphics.fillRoundedGradient(x0, y0, x0 + width, y0 + height, color, color, color, color, height / 2f);
    }

    private void chipText(final WLGraphics2D graphics, final String text, final float cx, final float top, final float size) {
        final float padX = CHIP_PAD_X * this.uiScale;
        final float padY = CHIP_PAD_Y * this.uiScale;
        final float chipW = Fonts.SFPRO_DISPLAY.width(text, size) + padX * 2f;
        final float chipH = size + padY * 2f;
        final float x0 = cx - chipW / 2f;
        graphics.glass()
            .dimensions(x0, top, chipW, chipH)
            .cornerRadius(chipH / 2f)
            .style(this.chipStyle.scaled(this.uiScale))
            .extract();
        Fonts.SFPRO_DISPLAY.extract(graphics, text, x0 + padX, top + padY, size, CHIP_TEXT_DIM);
    }

    private void extractAlignmentGuides(final WLGraphics2D graphics) {
        final HudSpace space = this.dragging;
        if (space == null) {
            return;
        }
        final float line = DevicePixels.snapSizeY(WLScreen.hairlinePx());
        final int color = ColorUtils.withAlpha(Theme.get().accent(), 0.7f);
        if (space.isOnAnchorX()) {
            final float x = DevicePixels.snapX(space.anchorX() * this.width);
            graphics.fill(Math.min(x, this.width - line), 0f, Math.min(x, this.width - line) + line, this.height, color, null);
        }
        if (space.isOnAnchorY()) {
            final float y = DevicePixels.snapY(space.anchorY() * this.height);
            graphics.fill(0f, Math.min(y, this.height - line), this.width, Math.min(y, this.height - line) + line, color, null);
        }
    }

    private void extractBox(final WLGraphics2D graphics, final float x, final float y, final float w, final float h, final int edge) {
        final float pad = OUTLINE_PAD * this.uiScale;
        final float line = DevicePixels.snapSizeY(WLScreen.hairlinePx());
        final float x0 = DevicePixels.snapX(x - pad);
        final float y0 = DevicePixels.snapY(y - pad);
        final float x1 = DevicePixels.snapX(x + w + pad);
        final float y1 = DevicePixels.snapY(y + h + pad);
        graphics.fill(x0, y0, x1, y0 + line, edge, null);
        graphics.fill(x0, y1 - line, x1, y1, edge, null);
        graphics.fill(x0, y0, x0 + line, y1, edge, null);
        graphics.fill(x1 - line, y0, x1, y1, edge, null);
    }

    private void extractHandle(final WLGraphics2D graphics, final HudSpace space, final boolean active) {
        final float size = HANDLE_SIZE * this.uiScale;
        final float line = DevicePixels.snapSizeY(WLScreen.hairlinePx());
        final float x0 = DevicePixels.snapX(this.handleX(space) - size / 2f);
        final float y0 = DevicePixels.snapY(this.handleY(space) - size / 2f);
        final float x1 = x0 + DevicePixels.snapSizeX(size);
        final float y1 = y0 + DevicePixels.snapSizeY(size);
        final int accent = Theme.get().accent();
        final int edge = active ? accent : 0xFFFFFFFF;
        final int fill = active ? 0xFFFFFFFF : accent;
        final float radius = size * 0.25f;
        graphics.fillRoundedGradient(x0, y0, x1, y1, edge, edge, edge, edge, radius);
        graphics.fillRoundedGradient(x0 + line, y0 + line, x1 - line, y1 - line, fill, fill, fill, fill, Math.max(0f, radius - line));
    }

    private float handleX(final HudSpace space) {
        return space.screenX() + space.width() + OUTLINE_PAD * this.uiScale;
    }

    private float handleY(final HudSpace space) {
        return space.screenY() + space.height() + OUTLINE_PAD * this.uiScale;
    }

    private @Nullable HudSpace handleAt(final double x, final double y) {
        final List<HudSpace> spaces = WalksyLib.getInstance().getHudSpaces().all();
        final float reach = HANDLE_GRAB * this.uiScale / 2f;
        for (int i = spaces.size() - 1; i >= 0; i--) {
            final HudSpace space = spaces.get(i);
            if (!absent(space) && Math.abs(x - this.handleX(space)) <= reach && Math.abs(y - this.handleY(space)) <= reach) {
                return space;
            }
        }
        return null;
    }

    private void beginGesture(final HudSpace space) {
        this.gestureSpace = space;
        this.gestureStart = space.state();
    }

    private void endGesture() {
        final HudSpace space = this.gestureSpace;
        final HudSpace.State start = this.gestureStart;
        this.gestureSpace = null;
        this.gestureStart = null;
        if (space != null && start != null) {
            this.record(space, start, space.state(), false);
        }
    }

    private void tracked(final HudSpace space, final boolean mergeable, final Runnable change) {
        final HudSpace.State before = space.state();
        change.run();
        this.record(space, before, space.state(), mergeable);
    }

    private void nudged(final HudSpace space, final Runnable change) {
        this.tracked(space, true, () -> this.keepClear(space, change));
    }

    private void record(final HudSpace space, final HudSpace.State before, final HudSpace.State after, final boolean mergeable) {
        if (before.equals(after)) {
            return;
        }
        this.redoStack.clear();
        final long now = System.currentTimeMillis();
        final Change top = this.undoStack.peekFirst();
        if (mergeable && top != null && top.mergeable() && top.space() == space && now < this.mergeDeadline) {
            this.undoStack.pollFirst();
            this.undoStack.addFirst(new Change(space, top.before(), after, true));
        } else {
            this.undoStack.addFirst(new Change(space, before, after, mergeable));
            while (this.undoStack.size() > MAX_HISTORY) {
                this.undoStack.pollLast();
            }
        }
        this.mergeDeadline = mergeable ? now + MERGE_WINDOW_MS : 0L;
    }

    private void undo() {
        final Change change = this.undoStack.pollFirst();
        if (change == null) {
            return;
        }
        change.space().restore(change.before());
        this.redoStack.addFirst(change);
        this.mergeDeadline = 0L;
        this.select(change.space());
    }

    private void redo() {
        final Change change = this.redoStack.pollFirst();
        if (change == null) {
            return;
        }
        change.space().restore(change.after());
        this.undoStack.addFirst(change);
        this.mergeDeadline = 0L;
        this.select(change.space());
    }

    private boolean blockedAt(final HudSpace space, final float x, final float y) {
        final float clampedX = space.clampX(x);
        final float clampedY = space.clampY(y);
        for (final HudSpace other : WalksyLib.getInstance().getHudSpaces().all()) {
            if (other != space && other.visible() && !space.mayOverlap(other) && space.overlapsAt(clampedX, clampedY, other, this.clearance())) {
                return true;
            }
        }
        return false;
    }

    private float clearance() {
        return OUTLINE_PAD * this.uiScale + CLEARANCE_ROUNDING;
    }

    private boolean blocked(final HudSpace space) {
        return this.blockedAt(space, space.screenX(), space.screenY());
    }

    private void keepClear(final HudSpace space, final Runnable change) {
        final boolean wasBlocked = this.blocked(space);
        final HudSpace.State before = space.state();
        change.run();
        if (!wasBlocked && this.blocked(space)) {
            space.restore(before);
        }
    }

    private void moveClear(final HudSpace space, final float x, final float y) {
        if (!this.blockedAt(space, x, y)) {
            space.setScreenPosition(x, y);
            return;
        }
        final float fromX = space.screenX();
        final float fromY = space.screenY();
        if (this.blockedAt(space, fromX, fromY)) {
            return;
        }
        final float[][] paths = {{x, fromY}, {fromX, y}};
        float bestX = fromX;
        float bestY = fromY;
        float bestProgress = 0f;
        for (final float[] path : paths) {
            float low = 0f;
            float high = 1f;
            if (!this.blockedAt(space, path[0], path[1])) {
                low = 1f;
            } else {
                for (int i = 0; i < SLIDE_STEPS; i++) {
                    final float mid = (low + high) / 2f;
                    if (this.blockedAt(space, fromX + (path[0] - fromX) * mid, fromY + (path[1] - fromY) * mid)) {
                        high = mid;
                    } else {
                        low = mid;
                    }
                }
            }
            final float reachedX = fromX + (path[0] - fromX) * low;
            final float reachedY = fromY + (path[1] - fromY) * low;
            final float progress = Math.abs(reachedX - fromX) + Math.abs(reachedY - fromY);
            if (progress > bestProgress) {
                bestX = reachedX;
                bestY = reachedY;
                bestProgress = progress;
            }
        }
        if (bestProgress > 0f) {
            space.setScreenPosition(bestX, bestY);
        }
    }

    private @Nullable HudSpace at(final double x, final double y) {
        final List<HudSpace> spaces = WalksyLib.getInstance().getHudSpaces().all();
        final float minimum = MIN_GRAB * this.uiScale;
        for (int i = spaces.size() - 1; i >= 0; i--) {
            final HudSpace space = spaces.get(i);
            if (absent(space)) {
                continue;
            }
            final float w = Math.max(minimum, space.width());
            final float h = Math.max(minimum, space.height());
            final float left = space.screenX() - (w - space.width()) / 2f;
            final float top = space.screenY() - (h - space.height()) / 2f;
            if (x >= left && x < left + w && y >= top && y < top + h) {
                return space;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.popover.isOpen()) {
            if (this.popover.mouseClicked(event, doubleClick)) {
                this.pressTarget = PressTarget.POPOVER;
                return true;
            }
            this.pressTarget = PressTarget.NONE;
            return true;
        }
        this.pressTarget = PressTarget.NONE;
        final boolean left = event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        if (this.inPanel(event.x(), event.y())) {
            if (left && this.inPanelHeader(event.x(), event.y())) {
                this.draggingPanel = true;
                this.panelGrabX = (float) event.x() - this.panelX;
                this.panelGrabY = (float) event.y() - this.panelY;
                return true;
            }
            this.pressTarget = PressTarget.WIDGETS;
            super.mouseClicked(event, doubleClick);
            return true;
        }
        if (this.inList(event.x(), event.y())) {
            if (left && this.inListHeader(event.x(), event.y())) {
                this.draggingList = true;
                this.listGrabX = (float) event.x() - this.listX;
                this.listGrabY = (float) event.y() - this.listY;
                return true;
            }
            this.pressTarget = PressTarget.WIDGETS;
            super.mouseClicked(event, doubleClick);
            return true;
        }
        if (left) {
            final HudSpace handle = this.handleAt(event.x(), event.y());
            if (handle != null) {
                this.select(handle);
                this.beginGesture(handle);
                this.resizing = handle;
                this.resizeLeft = handle.screenX();
                this.resizeTop = handle.screenY();
                this.resizeStartScale = handle.scale();
                this.resizeStartReach = Math.max(1f, (float) (event.x() - this.resizeLeft + event.y() - this.resizeTop));
                return true;
            }
            final HudSpace hit = this.at(event.x(), event.y());
            if (hit != null) {
                this.select(hit);
                this.beginGesture(hit);
                this.dragging = hit;
                this.grabOffsetX = Math.max(0f, Math.min(hit.width(), (float) event.x() - hit.screenX()));
                this.grabOffsetY = Math.max(0f, Math.min(hit.height(), (float) event.y() - hit.screenY()));
                return true;
            }
            this.select(null);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY) {
        if (this.pressTarget == PressTarget.POPOVER) {
            return this.popover.mouseDragged(event, dragX, dragY);
        }
        if (this.draggingPanel) {
            panelPosX = (float) event.x() - this.panelGrabX;
            panelPosY = (float) event.y() - this.panelGrabY;
            this.layoutPanel();
            return true;
        }
        if (this.draggingList) {
            listPosX = (float) event.x() - this.listGrabX;
            listPosY = (float) event.y() - this.listGrabY;
            this.layoutList();
            return true;
        }
        if (this.resizing != null) {
            final float reach = (float) (event.x() - this.resizeLeft + event.y() - this.resizeTop);
            final HudSpace space = this.resizing;
            this.keepClear(space, () -> {
                space.resize(this.resizeStartScale * Math.max(0f, reach) / this.resizeStartReach);
                space.setScreenPosition(this.resizeLeft, this.resizeTop);
            });
            return true;
        }
        if (this.dragging != null) {
            this.moveClear(this.dragging, (float) event.x() - this.grabOffsetX, (float) event.y() - this.grabOffsetY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        final PressTarget target = this.pressTarget;
        this.pressTarget = PressTarget.NONE;
        if (target == PressTarget.POPOVER) {
            return this.popover.mouseReleased(event);
        }
        if (this.draggingPanel || this.draggingList || this.dragging != null || this.resizing != null) {
            if (this.draggingPanel) {
                panelPosX = this.panelX;
                panelPosY = this.panelY;
            }
            if (this.draggingList) {
                listPosX = this.listX;
                listPosY = this.listY;
            }
            this.endGesture();
            this.draggingPanel = false;
            this.draggingList = false;
            this.dragging = null;
            this.resizing = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX, final double scrollY) {
        if (this.popover.isOpen()) {
            this.popover.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
            return true;
        }
        if (this.inWindow(mouseX, mouseY)) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        final HudSpace hit = this.at(mouseX, mouseY);
        if (hit != null) {
            this.select(hit);
            this.nudged(hit, () -> hit.setScale(hit.scale() + (float) scrollY * hit.element().scaleStep()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(final KeyEvent event) {
        final KeybindOptionWidget capturing = KeybindOptionWidget.capturing();
        if (capturing != null) {
            return capturing.keyPressed(event);
        }
        if (this.popover.isOpen()) {
            return this.popover.keyPressed(event);
        }
        if (event.hasAltDown() && event.key() == InputConstants.KEY_Z) {
            if (this.dragging == null && this.resizing == null) {
                if (event.hasShiftDown()) {
                    this.redo();
                } else {
                    this.undo();
                }
            }
            return true;
        }
        if (this.selected != null) {
            final float step = event.hasShiftDown() ? NUDGE_FAST : NUDGE;
            switch (event.key()) {
                case InputConstants.KEY_LEFT -> {
                    this.nudged(this.selected, () -> this.selected.nudge(-step, 0f));
                    return true;
                }
                case InputConstants.KEY_RIGHT -> {
                    this.nudged(this.selected, () -> this.selected.nudge(step, 0f));
                    return true;
                }
                case InputConstants.KEY_UP -> {
                    this.nudged(this.selected, () -> this.selected.nudge(0f, -step));
                    return true;
                }
                case InputConstants.KEY_DOWN -> {
                    this.nudged(this.selected, () -> this.selected.nudge(0f, step));
                    return true;
                }
                default -> {
                }
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(final CharacterEvent event) {
        if (this.popover.isOpen()) {
            return this.popover.charTyped(event);
        }
        return super.charTyped(event);
    }

    private record Change(HudSpace space, HudSpace.State before, HudSpace.State after, boolean mergeable) {
    }

    private enum PressTarget {
        NONE,
        POPOVER,
        WIDGETS
    }
}

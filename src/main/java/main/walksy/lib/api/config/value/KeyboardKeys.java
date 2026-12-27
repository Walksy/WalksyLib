package main.walksy.lib.api.config.value;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The keyboard shown by {@code Options.ofKeyboard}: a 60% ANSI layout with an F-key row above it and a
 * mouse to its right. Positions and sizes are in key units (1 = one letter key). Ids are what the option
 * stores, such as {@code "Q"}, {@code "SPACE"} or {@link #MOUSE}.
 */
public final class KeyboardKeys {
    public static final String MOUSE = "MOUSE";
    public static final float WIDTH = 15f;
    public static final float HEIGHT = 6.25f;
    public static final float MOUSE_X = 15.5f;
    public static final float MOUSE_Y = 1.25f;
    public static final float MOUSE_WIDTH = 3f;
    public static final float MOUSE_HEIGHT = 5f;

    public record Key(String id, String label, float x, float y, float w, float h) {
        public float right() {
            return this.x + this.w;
        }

        public float bottom() {
            return this.y + this.h;
        }
    }

    private static final List<Key> KEYS;
    private static final Map<String, Key> BY_ID = new HashMap<>();

    static {
        final List<Key> keys = new ArrayList<>();
        final float[] functionX = {1f, 2f, 3f, 4f, 5.5f, 6.5f, 7.5f, 8.5f, 10f, 11f, 12f, 13f};
        for (int index = 0; index < functionX.length; index++) {
            keys.add(key("F" + (index + 1), "F" + (index + 1), functionX[index], 0f, 1f));
        }
        row(keys, 1.25f, 0f, "ESC:Esc", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE:Back:2");
        row(keys, 2.25f, 0f, "TAB:Tab:1.5", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\:\\:1.5");
        row(keys, 3.25f, 0f, "CAPS:Caps:1.75", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER:Enter:2.25");
        row(keys, 4.25f, 0f, "SHIFT:Shift:2.25", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "RSHIFT:Shift:2.75");
        row(keys, 5.25f, 0f, "CTRL:Ctrl:1.25", "WIN:Win:1.25", "ALT:Alt:1.25", "SPACE:Space:6.25", "RALT:Alt:1.25", "RWIN:Win:1.25", "MENU:Menu:1.25", "RCTRL:Ctrl:1.25");
        KEYS = Collections.unmodifiableList(keys);
        for (final Key key : KEYS) {
            BY_ID.put(key.id(), key);
        }
    }

    private KeyboardKeys() {
    }

    /** Every key except the mouse, in reading order. */
    public static List<Key> keys() {
        return KEYS;
    }

    public static @Nullable Key byId(final String id) {
        return BY_ID.get(id);
    }

    /** Sorts ids into keyboard order with the mouse last, dropping unknown ids and duplicates. */
    public static List<String> ordered(final Iterable<String> ids) {
        final java.util.Set<String> wanted = new java.util.HashSet<>();
        for (final String id : ids) {
            wanted.add(id);
        }
        final List<String> ordered = new ArrayList<>();
        for (final Key key : KEYS) {
            if (wanted.contains(key.id())) {
                ordered.add(key.id());
            }
        }
        if (wanted.contains(MOUSE)) {
            ordered.add(MOUSE);
        }
        return List.copyOf(ordered);
    }

    private static void row(final List<Key> keys, final float y, final float startX, final String... specs) {
        float x = startX;
        for (final String spec : specs) {
            final Key key = parse(spec, x, y);
            keys.add(key);
            x += key.w();
        }
    }

    private static Key parse(final String spec, final float x, final float y) {
        if (spec.length() > 1 && spec.indexOf(':', 1) > 0) {
            final int first = spec.indexOf(':', 1);
            final String id = spec.substring(0, first);
            final String rest = spec.substring(first + 1);
            final int second = rest.indexOf(':', 1);
            if (second < 0) {
                return key(id, rest, x, y, 1f);
            }
            return key(id, rest.substring(0, second), x, y, Float.parseFloat(rest.substring(second + 1)));
        }
        return key(spec, spec, x, y, 1f);
    }

    private static Key key(final String id, final String label, final float x, final float y, final float w) {
        return new Key(id, label, x, y, w, 1f);
    }
}

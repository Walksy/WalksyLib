package main.walksy.lib.core.render.glass;

import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.core.WalksyLib;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

final class GlassGuard {
    private static final String FILE_NAME = "glass-guard.properties";
    private static final String TRYING_KEY = "trying.key";
    private static final String TRYING_STEPS = "trying.steps";
    private static final int SETTLED_FRAMES = 30;
    private static Properties state;
    private static int framesLeft;

    private GlassGuard() {
    }

    static int steps(final String key) {
        return number(state().getProperty(key));
    }

    static void arm(final String key, final int steps) {
        final Properties current = state();
        framesLeft = SETTLED_FRAMES;
        final String value = Integer.toString(steps);
        if (key.equals(current.getProperty(TRYING_KEY)) && value.equals(current.getProperty(TRYING_STEPS))) {
            return;
        }
        current.setProperty(TRYING_KEY, key);
        current.setProperty(TRYING_STEPS, value);
        save();
    }

    static void frame() {
        if (framesLeft > 0 && --framesLeft == 0) {
            state().remove(TRYING_KEY);
            state().remove(TRYING_STEPS);
            save();
        }
    }

    static void failed(final String key, final int steps) {
        record(state(), key, steps);
        save();
    }

    private static Properties state() {
        if (state == null) {
            state = load();
            final String key = state.getProperty(TRYING_KEY);
            if (key != null) {
                final int steps = number(state.getProperty(TRYING_STEPS));
                state.remove(TRYING_KEY);
                state.remove(TRYING_STEPS);
                record(state, key, steps);
                save();
                WalksyLib.getLogger().warn("The game stopped while " + GlassLevel.of(steps) + " glass was starting, using something simpler from now on. Delete " + file() + " to try again");
            }
        }
        return state;
    }

    private static void record(final Properties target, final String key, final int steps) {
        final int next = Math.min(steps + 1, GlassLevel.EXHAUSTED);
        target.setProperty(key, Integer.toString(Math.max(next, number(target.getProperty(key)))));
    }

    private static Properties load() {
        final Properties loaded = new Properties();
        try {
            if (Files.exists(file())) {
                loaded.load(new StringReader(Files.readString(file())));
            }
        } catch (final IOException | IllegalArgumentException unreadable) {
            WalksyLib.getLogger().warn("Could not read " + file() + ": " + unreadable);
        }
        return loaded;
    }

    private static void save() {
        try {
            if (state.isEmpty()) {
                Files.deleteIfExists(file());
                return;
            }
            final StringWriter text = new StringWriter();
            state.store(text, null);
            Files.createDirectories(file().getParent());
            Files.write(file(), text.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.DSYNC);
        } catch (final IOException unwritable) {
            WalksyLib.getLogger().warn("Could not write " + file() + ": " + unwritable);
        }
    }

    private static Path file() {
        return PathUtils.ofLibraryDir("walksylib").resolveSibling(FILE_NAME);
    }

    private static int number(final String text) {
        try {
            return text == null ? 0 : Math.max(0, Integer.parseInt(text.trim()));
        } catch (final NumberFormatException damaged) {
            return 0;
        }
    }
}

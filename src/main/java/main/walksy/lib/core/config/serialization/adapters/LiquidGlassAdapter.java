package main.walksy.lib.core.config.serialization.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import main.walksy.lib.api.config.value.GlassParam;
import main.walksy.lib.api.config.value.LiquidGlass;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class LiquidGlassAdapter implements JsonSerializer<LiquidGlass>, JsonDeserializer<LiquidGlass> {
    private static final String KEY_BLUR = "blur";
    private static final String KEY_TINT = "tint";
    private static final String KEY_TINT_STRENGTH = "tintStrength";
    private static final String KEY_REFRACTION = "refraction";
    private static final String KEY_SHADOW = "shadow";
    private static final String KEY_INNER_SHADOW = "innerShadow";
    private static final String KEY_SHADOWS = "shadows";
    private static final String KEY_CORNER_RADIUS = "cornerRadius";
    private static final String KEY_LENS_WIDTH = "lensWidth";
    private static final String KEY_FRINGE = "fringe";
    private static final String KEY_ADVANCED = "advanced";
    private static final String THEME = "theme";

    @Override
    public JsonElement serialize(final LiquidGlass src, final Type typeOfSrc, final JsonSerializationContext context) {
        final JsonObject object = new JsonObject();
        object.addProperty(KEY_BLUR, src.blur());
        object.addProperty(KEY_TINT, src.followsTheme() ? THEME : String.format(Locale.ROOT, "#%06X", src.tint()));
        object.addProperty(KEY_TINT_STRENGTH, src.tintStrength());
        object.addProperty(KEY_REFRACTION, src.refraction());
        object.addProperty(KEY_SHADOW, src.shadow());
        object.addProperty(KEY_INNER_SHADOW, src.innerShadow());
        object.addProperty(KEY_SHADOWS, src.shadows());
        object.addProperty(KEY_CORNER_RADIUS, src.cornerRadius());
        object.addProperty(KEY_LENS_WIDTH, src.lensWidth());
        object.addProperty(KEY_FRINGE, src.fringe());
        if (!src.advanced().isEmpty()) {
            final JsonObject advanced = new JsonObject();
            src.advanced().forEach((param, value) -> {
                if (param.isColor()) {
                    advanced.addProperty(param.id(), String.format(Locale.ROOT, "#%06X", (int) (float) value & 0xFFFFFF));
                } else {
                    advanced.addProperty(param.id(), value);
                }
            });
            object.add(KEY_ADVANCED, advanced);
        }
        return object;
    }

    @Override
    public LiquidGlass deserialize(final JsonElement json, final Type typeOfT, final JsonDeserializationContext context) throws JsonParseException {
        if (!json.isJsonObject()) {
            throw new JsonParseException("Liquid glass must be an object");
        }
        final JsonObject object = json.getAsJsonObject();
        final LiquidGlass fallback = LiquidGlass.POPOVER;
        return new LiquidGlass(
            intOf(object, KEY_BLUR, fallback.blur()),
            tintOf(object, fallback.tint()),
            intOf(object, KEY_TINT_STRENGTH, fallback.tintStrength()),
            intOf(object, KEY_REFRACTION, fallback.refraction()),
            intOf(object, KEY_SHADOW, fallback.shadow()),
            intOf(object, KEY_INNER_SHADOW, fallback.innerShadow()),
            booleanOf(object, KEY_SHADOWS, fallback.shadows()),
            intOf(object, KEY_CORNER_RADIUS, fallback.cornerRadius()),
            floatOf(object, KEY_LENS_WIDTH, fallback.lensWidth()),
            floatOf(object, KEY_FRINGE, fallback.fringe()),
            advancedOf(object));
    }

    private static Map<GlassParam, Float> advancedOf(final JsonObject object) {
        final JsonElement element = object.get(KEY_ADVANCED);
        if (element == null || !element.isJsonObject()) {
            return Map.of();
        }
        final Map<GlassParam, Float> advanced = new EnumMap<>(GlassParam.class);
        for (final Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            final GlassParam param = GlassParam.byId(entry.getKey());
            if (param == null || !entry.getValue().isJsonPrimitive()) {
                continue;
            }
            if (param.isColor()) {
                final int rgb = hexOf(entry.getValue().getAsString(), -1);
                if (rgb >= 0) {
                    advanced.put(param, (float) rgb);
                }
            } else if (entry.getValue().getAsJsonPrimitive().isNumber()) {
                advanced.put(param, entry.getValue().getAsFloat());
            }
        }
        return advanced;
    }

    private static int hexOf(final String text, final int fallback) {
        final String trimmed = text.trim();
        final String hex = trimmed.startsWith("#") ? trimmed.substring(1) : trimmed;
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }

    private static int intOf(final JsonObject object, final String key, final int fallback) {
        final JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? Math.round(element.getAsFloat()) : fallback;
    }

    private static boolean booleanOf(final JsonObject object, final String key, final boolean fallback) {
        final JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean() ? element.getAsBoolean() : fallback;
    }

    private static float floatOf(final JsonObject object, final String key, final float fallback) {
        final JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? element.getAsFloat() : fallback;
    }

    private static int tintOf(final JsonObject object, final int fallback) {
        final JsonElement element = object.get(KEY_TINT);
        if (element == null || !element.isJsonPrimitive()) {
            return fallback;
        }
        if (element.getAsJsonPrimitive().isNumber()) {
            return element.getAsInt();
        }
        final String text = element.getAsString().trim();
        if (THEME.equalsIgnoreCase(text)) {
            return LiquidGlass.THEME_TINT;
        }
        final String hex = text.startsWith("#") ? text.substring(1) : text;
        try {
            return Integer.parseInt(hex, 16);
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }
}

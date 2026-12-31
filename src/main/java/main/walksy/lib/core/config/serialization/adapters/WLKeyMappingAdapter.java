package main.walksy.lib.core.config.serialization.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.api.config.value.WLKeyMapping;

import java.lang.reflect.Type;

public final class WLKeyMappingAdapter implements JsonSerializer<WLKeyMapping>, JsonDeserializer<WLKeyMapping> {
    @Override
    public JsonElement serialize(final WLKeyMapping src, final Type typeOfSrc, final JsonSerializationContext context) {
        if (src.unsupportedKey() != null) {
            return src.unsupportedKey().deepCopy();
        }
        final InputConstants.Key key = src.currentKey();
        final JsonObject object = new JsonObject();
        object.addProperty("type", key.getType().name());
        object.addProperty("value", key.getValue());
        return object;
    }

    @Override
    public WLKeyMapping deserialize(final JsonElement json, final Type typeOfT, final JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = json.getAsJsonObject();
        final InputConstants.Key key = SavedKeys.resolve(object.get("type").getAsString(), object.get("value").getAsInt());
        return key == null ? WLKeyMapping.unsupported(object.deepCopy()) : WLKeyMapping.detached(key);
    }
}

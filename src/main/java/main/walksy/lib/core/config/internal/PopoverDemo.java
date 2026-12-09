package main.walksy.lib.core.config.internal;

import main.walksy.lib.core.gui.liquid.MorphProfile;
import main.walksy.lib.core.render.texture.Icons;

import java.util.List;

public record PopoverDemo(MorphProfile profile, float pressSwell, float pressWhite, float pressStiffness, float pressDamping, boolean openOnPress, List<Item> items) {
    public record Item(String label, Icons.Icon icon, boolean destructive) {
    }

    public static List<Item> music() {
        return List.of(new Item("History", Icons.CHANGELOG, false), new Item("Recognise Music", Icons.PULSE, false));
    }

    public static List<Item> screenshot() {
        return List.of(new Item("Save to Photos", Icons.PLUS, false), new Item("Copy and Delete", Icons.COPY, true), new Item("Delete Screenshot", Icons.TRASH, true));
    }
}

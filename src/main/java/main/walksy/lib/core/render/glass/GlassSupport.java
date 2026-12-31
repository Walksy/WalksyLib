package main.walksy.lib.core.render.glass;

import java.util.Locale;
import java.util.regex.Pattern;

final class GlassSupport {
    private static final Pattern TRUSTED = Pattern.compile(String.join("|",
        "\\brtx\\b",
        "\\bgtx ?(?:9\\d\\d|1[06]\\d\\d)",
        "\\bgt ?10[13]0\\b",
        "\\bmx ?\\d{3}\\b",
        "\\bquadro [pt]\\d",
        "\\btitan (?:xp|v)\\b",
        "radeon rx (?:[45]\\d\\d|[5-9]\\d{3}|vega)",
        "radeon (?:rx )?vega",
        "radeon graphics",
        "radeon [678]\\d0m\\b",
        "radeon pro (?:w?[4-7]\\d{3}|[45]\\d\\d|vega)",
        "intel arc",
        "iris (?:xe|plus)",
        "intel uhd graphics",
        "intel hd graphics [56]\\d\\d\\b",
        "intel graphics\\b",
        "\\bapple m\\d"));
    private static final Pattern KEPLER = Pattern.compile("\\b(?:gt ?[67]\\d\\d|gtx ?6\\d\\d|gtx ?7[678]\\d)m?\\b");

    private GlassSupport() {
    }

    static GlassLevel startingLevel(final String gpu, final String os, final boolean openGl) {
        final String name = gpu.toLowerCase(Locale.ROOT).replaceAll("\\((?:tm|r|c)\\)", "").replaceAll("\\s+", " ");
        final boolean oldMac = os.toLowerCase(Locale.ROOT).contains("mac") && name.contains("intel");
        if (oldMac || !openGl && KEPLER.matcher(name).find()) {
            return GlassLevel.FLAT;
        }
        return TRUSTED.matcher(name).find() ? GlassLevel.FULL : GlassLevel.SIMPLE;
    }
}

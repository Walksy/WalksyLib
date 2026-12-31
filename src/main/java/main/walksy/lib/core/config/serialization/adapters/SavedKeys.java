package main.walksy.lib.core.config.serialization.adapters;

import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class SavedKeys {
    private static final String NAME_PREFIX = "key.keyboard.";
    private static final String GLFW_TYPE = "KEYSYM";
    private static final String SDL_TYPE = "KEYBOARD";
    private static final String GLFW_AND_SDL_CODES = """
        unknown=-1/0 space=32/44 apostrophe=39/52 comma=44/54 minus=45/45 period=46/55 slash=47/56 0=48/39 1=49/30 2=50/31 3=51/32 4=52/33 5=53/34 6=54/35
        7=55/36 8=56/37 9=57/38 semicolon=59/51 equal=61/46 a=65/4 b=66/5 c=67/6 d=68/7 e=69/8 f=70/9 g=71/10 h=72/11 i=73/12 j=74/13 k=75/14 l=76/15 m=77/16
        n=78/17 o=79/18 p=80/19 q=81/20 r=82/21 s=83/22 t=84/23 u=85/24 v=86/25 w=87/26 x=88/27 y=89/28 z=90/29 left.bracket=91/47 backslash=92/49
        right.bracket=93/48 grave.accent=96/53 world.1=161/100 world.2=162/50 escape=256/41 enter=257/40 tab=258/43 backspace=259/42 insert=260/73
        delete=261/76 right=262/79 left=263/80 down=264/81 up=265/82 page.up=266/75 page.down=267/78 home=268/74 end=269/77 caps.lock=280/57
        scroll.lock=281/71 num.lock=282/83 print.screen=283/70 pause=284/72 f1=290/58 f2=291/59 f3=292/60 f4=293/61 f5=294/62 f6=295/63 f7=296/64 f8=297/65
        f9=298/66 f10=299/67 f11=300/68 f12=301/69 f13=302/104 f14=303/105 f15=304/106 f16=305/107 f17=306/108 f18=307/109 f19=308/110 f20=309/111 f21=310/112
        f22=311/113 f23=312/114 f24=313/115 keypad.0=320/98 keypad.1=321/89 keypad.2=322/90 keypad.3=323/91 keypad.4=324/92 keypad.5=325/93 keypad.6=326/94
        keypad.7=327/95 keypad.8=328/96 keypad.9=329/97 keypad.decimal=330/220 keypad.divide=331/84 keypad.multiply=332/85 keypad.subtract=333/86
        keypad.add=334/87 keypad.enter=335/88 keypad.equal=336/103 left.shift=340/225 left.control=341/224 left.alt=342/226 left.win=343/227
        right.shift=344/229 right.control=345/228 right.alt=346/230 right.win=347/231 menu=348/118
        """;
    private static final Map<Integer, String> GLFW_NAMES = new HashMap<>();
    private static final Map<Integer, String> SDL_NAMES = new HashMap<>();

    static {
        for (final String entry : GLFW_AND_SDL_CODES.trim().split("\\s+")) {
            final int equals = entry.indexOf('=');
            final int slash = entry.indexOf('/', equals);
            final String name = NAME_PREFIX + entry.substring(0, equals);
            GLFW_NAMES.put(Integer.parseInt(entry.substring(equals + 1, slash)), name);
            SDL_NAMES.put(Integer.parseInt(entry.substring(slash + 1)), name);
        }
    }

    private SavedKeys() {
    }

    public static InputConstants.@Nullable Key resolve(final String type, final int code) {
        for (final InputConstants.Type supported : InputConstants.Type.values()) {
            if (supported.name().equals(type)) {
                return supported.getOrCreate(code);
            }
        }
        final String name = nameOf(type, code);
        return name == null ? null : InputConstants.getKey(name);
    }

    private static @Nullable String nameOf(final String type, final int code) {
        return switch (type) {
            case GLFW_TYPE -> GLFW_NAMES.get(code);
            case SDL_TYPE -> SDL_NAMES.get(code);
            default -> null;
        };
    }
}

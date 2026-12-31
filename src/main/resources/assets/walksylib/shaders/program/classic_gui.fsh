#version 150
#ifdef WALKSYLIB_VULKANMOD
#define WL_FRAG_COORD(height) vec2(gl_FragCoord.x, (height) - gl_FragCoord.y)
#define WL_UV(uv) vec2((uv).x, 1.0 - (uv).y)
#else
#define WL_FRAG_COORD(height) gl_FragCoord.xy
#define WL_UV(uv) (uv)
#endif
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
uniform sampler2D Sampler5;

uniform sampler2D Sampler6;

uniform sampler2D Sampler7;

uniform sampler2D Sampler8;

uniform sampler2D Sampler9;

uniform sampler2D Sampler10;

uniform sampler2D Sampler11;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform CustomUniforms {
    float Time;
    vec4 Mouse;
    float ScreenWantsBlur;
    vec3 RIM_LIGHT_VEC;
    vec4 RIM_LIGHT_COLOR;
    float EPS_PIX;
    float DebugStep;
    float Pixelated;
    float PixelGridSize;
    float HoverScalePx;
    float FocusScalePx;
    float FocusBorderWidthPx;
    float FocusBorderIntensity;
    float FocusBorderSpeed;

    float PopoverContentBoundary;

    float ActiveSlot;

    float CompositeTextStart;
    float CompositeContentStart;
    float CompositePopoverStart;
    float CompositeTextEnd;
    float CompositeContentEnd;
    float CompositePopoverEnd;

    float TextInCapture;
    float ContentInCapture;
    float PopoverInCapture;

    float BlendOut;
    float TextLive;
    float LitFromBlur;
    vec4 FastRect;
    vec4 FastRectCross;
    vec4 InlineBlur;
};

#define MAX_WIDGETS 64
#define WL_WIDGETINFO_ARRAYS LayerRanges[24]; vec4 Rects[MAX_WIDGETS]; vec4 Rads[MAX_WIDGETS]; vec4 Tints[MAX_WIDGETS]; vec4 Optics0[MAX_WIDGETS]; vec4 Optics1[MAX_WIDGETS]; vec4 Optics2[MAX_WIDGETS]; vec4 Smoothings[MAX_WIDGETS]; vec4 ScissorRects[MAX_WIDGETS]; vec4 Shadow0[MAX_WIDGETS]; vec4 ShadowColor[MAX_WIDGETS]; vec4 Extra0[MAX_WIDGETS]; vec4 Extra1[MAX_WIDGETS]; vec4 Extra2[MAX_WIDGETS]; vec4 Extra3[MAX_WIDGETS]; vec4 Extra4[MAX_WIDGETS]; vec4 Extra5[MAX_WIDGETS]; vec4 TextTint[MAX_WIDGETS]; }; struct WidgetInfoVulkanModSize { vec4 arrays
layout(std140) uniform WidgetInfo {
    float Count;
    vec4 WL_WIDGETINFO_ARRAYS;
    mat4 pad0; mat4 pad1; mat4 pad2; mat4 pad3; mat4 pad4; mat4 pad5; mat4 pad6; mat4 pad7;
    mat4 pad8; mat4 pad9; mat4 pad10; mat4 pad11; mat4 pad12; mat4 pad13; mat4 pad14; mat4 pad15;
    mat4 pad16; mat4 pad17; mat4 pad18; mat4 pad19; mat4 pad20; mat4 pad21; mat4 pad22; mat4 pad23;
    mat4 pad24; mat4 pad25; mat4 pad26; mat4 pad27; mat4 pad28; mat4 pad29; mat4 pad30; mat4 pad31;
    mat4 pad32; mat4 pad33; mat4 pad34; mat4 pad35; mat4 pad36; mat4 pad37; mat4 pad38; mat4 pad39;
    mat4 pad40; mat4 pad41; mat4 pad42; mat4 pad43; mat4 pad44; mat4 pad45; mat4 pad46; mat4 pad47;
    mat4 pad48; mat4 pad49; mat4 pad50; mat4 pad51; mat4 pad52; mat4 pad53; mat4 pad54; mat4 pad55;
    mat4 pad56; mat4 pad57; mat4 pad58; mat4 pad59; mat4 pad60; mat4 pad61; mat4 pad62; mat4 pad63;
    mat4 pad64; mat4 pad65; mat4 pad66; mat4 pad67; mat4 pad68; mat4 pad69; mat4 pad70; mat4 pad71;
    mat4 pad72; mat4 pad73; mat4 pad74; mat4 pad75; mat4 pad76; mat4 pad77; mat4 pad78; mat4 pad79;
    mat4 pad80; mat4 pad81; mat4 pad82; mat4 pad83; mat4 pad84; mat4 pad85; mat4 pad86; mat4 pad87;
    mat4 pad88; mat4 pad89; mat4 pad90; mat4 pad91; mat4 pad92; mat4 pad93; mat4 pad94; mat4 pad95;
    mat4 pad96; mat4 pad97; mat4 pad98; mat4 pad99; mat4 pad100; mat4 pad101; mat4 pad102; mat4 pad103;
    mat4 pad104; mat4 pad105; mat4 pad106; mat4 pad107; mat4 pad108; mat4 pad109; mat4 pad110; mat4 pad111;
    mat4 pad112; mat4 pad113; mat4 pad114; mat4 pad115; mat4 pad116; mat4 pad117; mat4 pad118; mat4 pad119;
    mat4 pad120; mat4 pad121; mat4 pad122; mat4 pad123; mat4 pad124; mat4 pad125; mat4 pad126; mat4 pad127;
    mat4 pad128; mat4 pad129; mat4 pad130; mat4 pad131; mat4 pad132; mat4 pad133; mat4 pad134; mat4 pad135;
    mat4 pad136; mat4 pad137; mat4 pad138; mat4 pad139; mat4 pad140; mat4 pad141; mat4 pad142; mat4 pad143;
    mat4 pad144; mat4 pad145; mat4 pad146; mat4 pad147; mat4 pad148; mat4 pad149; mat4 pad150; mat4 pad151;
    mat4 pad152; mat4 pad153; mat4 pad154; mat4 pad155; mat4 pad156; mat4 pad157; mat4 pad158; mat4 pad159;
    mat4 pad160; mat4 pad161; mat4 pad162; mat4 pad163; mat4 pad164; mat4 pad165; mat4 pad166; mat4 pad167;
    mat4 pad168; mat4 pad169; mat4 pad170; mat4 pad171; mat4 pad172; mat4 pad173; mat4 pad174; mat4 pad175;
    mat4 pad176; mat4 pad177; mat4 pad178; mat4 pad179; mat4 pad180; mat4 pad181; mat4 pad182; mat4 pad183;
    mat4 pad184; mat4 pad185; mat4 pad186; mat4 pad187; mat4 pad188; mat4 pad189; mat4 pad190; mat4 pad191;
    mat4 pad192; mat4 pad193; mat4 pad194; mat4 pad195; mat4 pad196; mat4 pad197; mat4 pad198; mat4 pad199;
    mat4 pad200; mat4 pad201; mat4 pad202; mat4 pad203; mat4 pad204; mat4 pad205; mat4 pad206; mat4 pad207;
    mat4 pad208; mat4 pad209; mat4 pad210; mat4 pad211; mat4 pad212; mat4 pad213; mat4 pad214; mat4 pad215;
    mat4 pad216; mat4 pad217; mat4 pad218; mat4 pad219; mat4 pad220; mat4 pad221; mat4 pad222; mat4 pad223;
    mat4 pad224; mat4 pad225; mat4 pad226; mat4 pad227; mat4 pad228; mat4 pad229; mat4 pad230; mat4 pad231;
    mat4 pad232; mat4 pad233; mat4 pad234; mat4 pad235; mat4 pad236; mat4 pad237; mat4 pad238; mat4 pad239;
    mat4 pad240; mat4 pad241; mat4 pad242; mat4 pad243; mat4 pad244; mat4 pad245; mat4 pad246; mat4 pad247;
    mat4 pad248; mat4 pad249; mat4 pad250; mat4 pad251; mat4 pad252; mat4 pad253; mat4 pad254; mat4 pad255;
    mat4 pad256; mat4 pad257; mat4 pad258; mat4 pad259; mat4 pad260;
    mat4 padT0; mat4 padT1; mat4 padT2; mat4 padT3; mat4 padT4; mat4 padT5; mat4 padT6; mat4 padT7;
    mat4 padT8; mat4 padT9; mat4 padT10; mat4 padT11; mat4 padT12; mat4 padT13; mat4 padT14; mat4 padT15;
    vec4 pad261; vec4 pad262; vec4 pad263;
};

layout(std140) uniform BgConfig {
    float ShadowExpand;
    float ShadowFactor;
    vec2 ShadowOffset;
};

out vec4 fragColor;

vec4 wlSample(sampler2D s, vec2 uv) {
    return texture(s, WL_UV(uv));
}

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

float tentCdf(float x) {
    float c = clamp(x, -1.0, 1.0);
    return c < 0.0 ? 0.5 * (c + 1.0) * (c + 1.0) : 1.0 - 0.5 * (1.0 - c) * (1.0 - c);
}

float edgeCoverage(float dPx) {
    return tentCdf(-dPx);
}

float bandCoverage(float dPx, float halfWidth) {
    return tentCdf(halfWidth - dPx) - tentCdf(-halfWidth - dPx);
}

float softFloor(float x, float lo, float knee) {
    float d = x - lo;
    return lo + 0.5 * (d + sqrt(d * d + knee * knee));
}

float softCeil(float x, float hi, float knee) {
    float d = hi - x;
    return hi - 0.5 * (d + sqrt(d * d + knee * knee));
}

const float FROST_BLUR_END = 0.7;
const float FROST_CONTENT_END = 0.6;
const float FROST_CLEAN_START = 0.35;
const float FROST_CLEAN_GAP_PX = 1.5;
const float CLIPPED_SHADOW_FADE_MIN_PX = 6.0;

float gFrostRamp = 1.0;
bool gFrosting = false;
float gFrostClean = 0.0;
float gFrostCleanV = 0.0;

bool ramping() { return gFrosting; }

float contentSurvival() { return 1.0 - smoothstep(0.0, FROST_CONTENT_END, gFrostRamp); }

vec4 inlineBlur(vec2 uv) {
    float w0 = InlineBlur.x;
    float w1 = InlineBlur.y;
    vec4 c = wlSample(Sampler0, uv) * (w0 * w0);
    if (w1 > 0.0) {
        vec2 o = InlineBlur.z / OutSize;
        c += (wlSample(Sampler0, uv + vec2(o.x, 0.0)) + wlSample(Sampler0, uv - vec2(o.x, 0.0)) + wlSample(Sampler0, uv + vec2(0.0, o.y)) + wlSample(Sampler0, uv - vec2(0.0, o.y))) * (w0 * w1);
        c += (wlSample(Sampler0, uv + o) + wlSample(Sampler0, uv - o) + wlSample(Sampler0, uv + vec2(o.x, -o.y)) + wlSample(Sampler0, uv + vec2(-o.x, o.y))) * (w1 * w1);
    }
    return c;
}

vec4 sampleBlur(int idx, vec2 uv) {
    if (idx < 0) return wlSample(Sampler0, uv);
    vec4 b;
    if (idx <= 0) b = InlineBlur.w > 0.5 ? inlineBlur(uv) : wlSample(Sampler2, uv);
    else if (idx == 1) b = wlSample(Sampler3, uv);
    else if (idx == 2) b = wlSample(Sampler4, uv);
    else b = wlSample(Sampler5, uv);

    if (ramping()) {
        b = mix(wlSample(Sampler0, uv), b, gFrostRamp);
        if (gFrostClean > 0.0) b = mix(b, wlSample(Sampler0, vec2(uv.x, gFrostCleanV)), gFrostClean);
    }
    return b;
}

const int EARLY_TEXT_LAYER = 20;

const float BLUR_FALLOFF_BIAS = 8.0;

const int SLOT_HAS_SHADOW = 2;

const int CONTENT_LAYER = 15;

vec4 sampleBackdrop(int idx, vec2 uv, bool overText, bool overContent, bool overPopoverContent) {
    vec4 c = sampleBlur(idx, uv);

    if (overText) {
        vec4 t = wlSample(Sampler11, uv);
        if (ramping()) {
            t = mix(wlSample(Sampler6, uv), t, gFrostRamp);

            t *= contentSurvival();
        }
        c.rgb = c.rgb * (1.0 - t.a) + t.rgb;
    }

    if (overContent) {
        vec4 rc = wlSample(Sampler8, uv);
        if (ramping()) {
            rc = mix(wlSample(Sampler7, uv), rc, gFrostRamp);

            rc *= contentSurvival();
        }
        c.rgb = c.rgb * (1.0 - rc.a) + rc.rgb;
    }

    if (overPopoverContent) {
        vec4 pc = wlSample(Sampler10, uv);
        if (ramping()) {
            pc = mix(wlSample(Sampler9, uv), pc, gFrostRamp);

            pc *= contentSurvival();
        }
        c.rgb = c.rgb * (1.0 - pc.a) + pc.rgb;
    }
    return c;
}

ivec2 tileRange(vec2 coord, int own, int tiles, int start, int count) {
    int e = 23;
    for (int t = 0; t < 8; t++) {
        if (t >= tiles) break;
        if (e == own) e--;
        int er = e;
        e--;
        if (e == own) e--;
        int eg = e;
        e--;
        vec4 r = LayerRanges[er];
        if (coord.x >= r.x && coord.y >= r.y && coord.x <= r.z && coord.y <= r.w) {
            return ivec2(int(LayerRanges[eg].x + 0.5), int(LayerRanges[eg].y + 0.5));
        }
    }
    return ivec2(start, count);
}

float widgetDistance(int wi, vec2 at) {
    vec4 rc = Rects[wi];
    vec2 edge = abs(at - (rc.xy + 0.5 * rc.zw)) - 0.5 * rc.zw;
    float outside = max(edge.x, edge.y);
    return outside > 0.0 ? length(max(edge, 0.0)) : outside;
}

vec3 toned(vec3 color, vec4 tone, float chroma) {
    if (tone.w <= tone.z && abs(chroma - 1.0) <= 0.001) return color;
    float luma = dot(color, LUMA);
    float mapped = luma;
    if (tone.w > tone.z) {
        float knee = max(0.02, (tone.w - tone.z) * 0.22);
        mapped = softCeil(softFloor(luma, tone.z, knee), tone.w, knee);
    }
    return clamp(vec3(mapped) + (color - vec3(luma)) * chroma, 0.0, 1.0);
}

void main() {
    vec2 inSize = InSize;
    if (inSize.x <= 0.0 || inSize.y <= 0.0) inSize = vec2(textureSize(Sampler0, 0));
    vec2 coord = WL_FRAG_COORD(OutSize.y > 0.0 ? OutSize.y : inSize.y);
    vec2 uv = coord / inSize;

    int l = int(ActiveSlot + 0.5);
    vec4 layerRange = LayerRanges[l];
    int slotFlags = int(layerRange.w + 0.5);

    if ((coord.x >= FastRect.x && coord.y >= FastRect.y && coord.x <= FastRect.z && coord.y <= FastRect.w) || (coord.x >= FastRectCross.x && coord.y >= FastRectCross.y && coord.x <= FastRectCross.z && coord.y <= FastRectCross.w)) {
        int fi = int(layerRange.x + 0.5) + ((slotFlags >> 8) & 63);
        vec4 tint = Tints[fi];
        vec3 flatColor = mix(sampleBlur(int(floor(Extra0[fi].x + 0.5)), uv).rgb, tint.rgb, tint.a * 0.8);
        fragColor = vec4(toned(flatColor, Extra4[fi], Smoothings[fi].z), 1.0);
        return;
    }

    bool blendOut = BlendOut > 0.5;
    vec3 color = blendOut ? vec3(0.0) : (ScreenWantsBlur > 0.5 ? wlSample(Sampler1, uv) : wlSample(Sampler0, uv)).rgb;
    float transmit = 1.0;

    if (CompositeTextStart > 0.5) {
        vec4 text = wlSample(Sampler6, uv);
        color = color * (1.0 - text.a) + text.rgb;
        transmit *= 1.0 - text.a;
    }
    if (CompositeContentStart > 0.5) {
        vec4 content = wlSample(Sampler7, uv);
        color = color * (1.0 - content.a) + content.rgb;
        transmit *= 1.0 - content.a;
    }
    if (CompositePopoverStart > 0.5) {
        vec4 popover = wlSample(Sampler9, uv);
        color = color * (1.0 - popover.a) + popover.rgb;
        transmit *= 1.0 - popover.a;
    }

    ivec2 range = tileRange(coord, l, (slotFlags >> 4) & 15, int(layerRange.x + 0.5), int(layerRange.y + 0.5));
    int start = range.x;
    int count = min(range.y, int(Count + 0.5) - start);
    float nearest = 1e6;
    int index = -1;

    for (int i = 0; i < MAX_WIDGETS; i++) {
        if (i >= count) break;
        int wi = start + i;
        vec4 sc = ScissorRects[wi];
        if (coord.x < sc.x || coord.y < sc.y || coord.x > sc.z || coord.y > sc.w) continue;
        float d = widgetDistance(wi, coord);
        if (index < 0 || d <= nearest) {
            nearest = d;
            index = wi;
        }
    }

    bool inBody = index >= 0 && nearest < 1.0;
    bool covered = inBody && nearest <= -0.5 && Smoothings[index].w >= 1.0;

    if (!covered && (slotFlags & SLOT_HAS_SHADOW) != 0) {
        for (int i = 0; i < MAX_WIDGETS; i++) {
            if (i >= count) break;
            int wi = start + i;
            vec4 shadow = Shadow0[wi];
            float opacity = clamp(Smoothings[wi].w, 0.0, 1.0);
            if (ShadowColor[wi].a <= 0.0 || opacity <= 0.0 || shadow.x >= 0.0) continue;

            vec4 sc = ScissorRects[wi];
            vec4 rc = Rects[wi];
            float falloff = max(shadow.z, 0.0);
            bool bodyClipped = rc.x < sc.x - 0.5 || rc.y < sc.y - 0.5 || rc.x + rc.z > sc.z + 0.5 || rc.y + rc.w > sc.w + 0.5;
            float bleed = bodyClipped ? 0.0 : falloff * 3.0 + abs(shadow.w);
            if (coord.x < sc.x - bleed || coord.y < sc.y - bleed || coord.x > sc.z + bleed || coord.y > sc.w + bleed) continue;

            float width = max(-shadow.x, 1e-4);
            float amount;
            if (Extra3[wi].z < -0.0001) {
                vec2 edge = abs(coord - (rc.xy + 0.5 * rc.zw)) - 0.5 * rc.zw;
                amount = clamp(width - max(edge.x, edge.y) + 0.5, 0.0, 1.0);
            } else {
                amount = bandCoverage(abs(widgetDistance(wi, coord)), width);
            }
            if (falloff > 0.0) {
                float away = abs(widgetDistance(wi, coord + vec2(0.0, shadow.w)));
                amount = max(amount, exp(-away / falloff) * 0.6 * shadow.y);
            }
            float clipFade = max(falloff * 2.0, CLIPPED_SHADOW_FADE_MIN_PX);
            float nearClip = 1.0 - smoothstep(0.0, clipFade, sc.w - (rc.y + rc.w));
            if (nearClip > 0.0 && sc.w < inSize.y - 0.5) {
                amount *= mix(1.0, smoothstep(0.0, clipFade, sc.w - coord.y), nearClip);
            }
            float alpha = clamp(ShadowColor[wi].a * amount, 0.0, 1.0) * opacity;
            color = mix(color, ShadowColor[wi].rgb, alpha);
            transmit *= 1.0 - alpha;
        }
    }

    if (inBody) {
        vec4 rc = Rects[index];
        vec4 tint = Tints[index];
        float edgeCode = Extra3[index].z;
        float blurCode = Extra0[index].x;

        if (blurCode >= BLUR_FALLOFF_BIAS - 0.5) {
            blurCode -= BLUR_FALLOFF_BIAS;
            float down = clamp((coord.y - rc.y) / max(rc.w, 1.0), 0.0, 1.0);
            gFrosting = true;
            gFrostRamp = smoothstep(0.0, FROST_BLUR_END, down);
            gFrostClean = smoothstep(FROST_CLEAN_START, 1.0, down);
            gFrostCleanV = (rc.y + rc.w + FROST_CLEAN_GAP_PX) / inSize.y;
        }

        bool overText = layerRange.z > float(EARLY_TEXT_LAYER) + 0.5 && TextInCapture < 0.5;
        bool overContent = layerRange.z > float(CONTENT_LAYER) + 0.5 && ContentInCapture < 0.5;
        bool overPopover = layerRange.z > PopoverContentBoundary + 0.5 && PopoverInCapture < 0.5;
        vec3 behind = sampleBackdrop(int(floor(blurCode + 0.5)), uv, overText, overContent, overPopover).rgb;
        vec3 body = toned(mix(behind, tint.rgb, tint.a * 0.8), Extra4[index], Smoothings[index].z);

        if (nearest >= 0.0) {
            float headroom = clamp(1.0 - dot(body, LUMA), 0.0, 1.0);
            body = mix(body, mix(behind, tint.rgb, tint.a * 0.5), 0.25 * headroom);
        }
        if (edgeCode < -0.0001) {
            body = mix(body, vec3(1.0), fract(-edgeCode) * clamp(floor(-edgeCode) + nearest + 0.5, 0.0, 1.0));
        }

        float alpha = edgeCoverage(nearest) * clamp(Smoothings[index].w, 0.0, 1.0);
        color = clamp(mix(color, body, alpha), 0.0, 1.0);
        transmit *= 1.0 - alpha;
    }

    if (CompositeTextEnd > 0.5) {
        vec4 text = wlSample(Sampler6, uv);
        color = color * (1.0 - text.a) + text.rgb;
        transmit *= 1.0 - text.a;
    }
    if (CompositeContentEnd > 0.5) {
        vec4 content = wlSample(Sampler7, uv);
        color = color * (1.0 - content.a) + content.rgb;
        transmit *= 1.0 - content.a;
    }
    if (CompositePopoverEnd > 0.5) {
        vec4 popover = wlSample(Sampler9, uv);
        color = color * (1.0 - popover.a) + popover.rgb;
        transmit *= 1.0 - popover.a;
    }

    fragColor = vec4(color, blendOut ? 1.0 - transmit : 1.0);
}

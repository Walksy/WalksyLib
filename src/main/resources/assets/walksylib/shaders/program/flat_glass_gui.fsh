#version 150
#ifdef WALKSYLIB_VULKANMOD
#define WL_FRAG_COORD(height) vec2(gl_FragCoord.x, (height) - gl_FragCoord.y)
#define WL_UV(uv) vec2((uv).x, 1.0 - (uv).y)
#else
#define WL_FRAG_COORD(height) gl_FragCoord.xy
#define WL_UV(uv) (uv)
#endif
uniform sampler2D Sampler0;

uniform sampler2D Sampler6;

uniform sampler2D Sampler7;

uniform sampler2D Sampler9;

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
#define WL_WIDGETINFO_ARRAYS LayerRanges[24]; vec4 Rects[MAX_WIDGETS]; vec4 Rads[MAX_WIDGETS]; vec4 Tints[MAX_WIDGETS]; vec4 Optics0[MAX_WIDGETS]; vec4 Optics1[MAX_WIDGETS]; vec4 Optics2[MAX_WIDGETS]; vec4 Smoothings[MAX_WIDGETS]; vec4 ScissorRects[MAX_WIDGETS]; vec4 Shadow0[MAX_WIDGETS]; vec4 ShadowColor[MAX_WIDGETS]; vec4 Extra0[MAX_WIDGETS]; vec4 Extra1[MAX_WIDGETS]; vec4 Extra2[MAX_WIDGETS]; vec4 Extra3[MAX_WIDGETS]; vec4 Extra4[MAX_WIDGETS]; }; struct WidgetInfoVulkanModSize { vec4 arrays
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
const float FLAT_TINT = 0.35;
const float HOVER_GLOW = 0.10;

float coverage(float dPx) {
    float c = clamp(-dPx, -1.0, 1.0);
    return c < 0.0 ? 0.5 * (c + 1.0) * (c + 1.0) : 1.0 - 0.5 * (1.0 - c) * (1.0 - c);
}

float boxDistance(vec2 p, vec4 rect, float radius) {
    vec2 halfSize = 0.5 * rect.zw;
    float r = min(radius, min(halfSize.x, halfSize.y));
    vec2 q = abs(p - rect.xy - halfSize) - halfSize + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

void main() {
    vec2 size = InSize;
    if (size.x <= 0.0 || size.y <= 0.0) size = vec2(textureSize(Sampler0, 0));
    vec2 coord = WL_FRAG_COORD(OutSize.y > 0.0 ? OutSize.y : size.y);
    vec2 uv = coord / size;

    bool blendOut = BlendOut > 0.5;
    vec3 color = vec3(0.0);
    if (!blendOut) color = wlSample(Sampler0, uv).rgb;
    float transmit = 1.0;

    vec4 text = CompositeTextStart > 0.5 || CompositeTextEnd > 0.5 ? wlSample(Sampler6, uv) : vec4(0.0);
    vec4 content = CompositeContentStart > 0.5 || CompositeContentEnd > 0.5 ? wlSample(Sampler7, uv) : vec4(0.0);
    vec4 popover = CompositePopoverStart > 0.5 || CompositePopoverEnd > 0.5 ? wlSample(Sampler9, uv) : vec4(0.0);

    if (CompositeTextStart > 0.5) {
        color = color * (1.0 - text.a) + text.rgb;
        transmit *= 1.0 - text.a;
    }
    if (CompositeContentStart > 0.5) {
        color = color * (1.0 - content.a) + content.rgb;
        transmit *= 1.0 - content.a;
    }
    if (CompositePopoverStart > 0.5) {
        color = color * (1.0 - popover.a) + popover.rgb;
        transmit *= 1.0 - popover.a;
    }

    vec4 range = LayerRanges[int(ActiveSlot + 0.5)];
    int start = int(range.x + 0.5);
    int count = min(int(range.y + 0.5), int(Count + 0.5) - start);
    float nearest = 1e6;
    int index = -1;

    for (int i = 0; i < MAX_WIDGETS; i++) {
        if (i >= count) break;
        int w = start + i;
        vec4 rect = Rects[w];
        vec4 clip = ScissorRects[w];
        vec4 fade = Extra0[w];
        vec4 surface = Smoothings[w];
        vec4 shadow = Shadow0[w];
        vec4 shadowColor = ShadowColor[w];
        float radius = Rads[w].x;
        float grow = HoverScalePx * fade.y + FocusScalePx * fade.z;
        float d = boxDistance(coord, rect, radius) - grow;

        bool inside = coord.x >= clip.x && coord.y >= clip.y && coord.x <= clip.z && coord.y <= clip.w;
        if (!inside) continue;

        if (shadow.x < 0.0) {
            float line = coverage(abs(d) + shadow.x);
            if (Extra3[w].z < -0.0001) {
                vec2 edge = abs(coord - rect.xy - 0.5 * rect.zw) - 0.5 * rect.zw;
                line = clamp(0.5 - shadow.x - max(edge.x, edge.y), 0.0, 1.0);
            }
            float amount = line * clamp(shadowColor.a * surface.w, 0.0, 1.0);
            color = mix(color, shadowColor.rgb, amount);
            transmit *= 1.0 - amount;
        }

        if (d < nearest) {
            nearest = d;
            index = w;
        }
    }

    if (index >= 0 && nearest < 1.0) {
        vec4 tint = Tints[index];
        vec4 fade = Extra0[index];
        vec4 surface = Smoothings[index];
        vec4 tone = Extra4[index];
        float edgeCode = Extra3[index].z;

        vec3 body = mix(wlSample(Sampler0, uv).rgb, tint.rgb, max(tint.a, FLAT_TINT));
        float luma = dot(body, LUMA);
        float toned = tone.w > tone.z ? clamp(luma, tone.z, tone.w) : luma;
        body = clamp(vec3(toned) + (body - vec3(luma)) * surface.z, 0.0, 1.0);
        body += (vec3(1.0) - body) * (HOVER_GLOW * clamp(fade.y, 0.0, 1.0));

        if (edgeCode < -0.0001) {
            body = mix(body, vec3(1.0), fract(-edgeCode) * clamp(floor(-edgeCode) + nearest + 0.5, 0.0, 1.0));
        }

        float alpha = coverage(nearest) * clamp(surface.w, 0.0, 1.0);
        color = mix(color, body, alpha);
        transmit *= 1.0 - alpha;
    }

    if (CompositeTextEnd > 0.5) {
        color = color * (1.0 - text.a) + text.rgb;
        transmit *= 1.0 - text.a;
    }
    if (CompositeContentEnd > 0.5) {
        color = color * (1.0 - content.a) + content.rgb;
        transmit *= 1.0 - content.a;
    }
    if (CompositePopoverEnd > 0.5) {
        color = color * (1.0 - popover.a) + popover.rgb;
        transmit *= 1.0 - popover.a;
    }

    fragColor = vec4(color, blendOut ? 1.0 - transmit : 1.0);
}

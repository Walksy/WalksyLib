#version 150

in vec2 vLocal;
in vec4 vColor;

out vec4 fragColor;

float edgeCoverage(float dPx) {
    float c = clamp(-dPx, -1.0, 1.0);
    return c < 0.0 ? 0.5 * (c + 1.0) * (c + 1.0) : 1.0 - 0.5 * (1.0 - c) * (1.0 - c);
}

void main() {
    float dist = length(vLocal) - 1.0;
    float aa = max(fwidth(dist), 1e-6);
    float coverage = edgeCoverage(dist / aa);
    fragColor = vec4(vColor.rgb, vColor.a * coverage);
}

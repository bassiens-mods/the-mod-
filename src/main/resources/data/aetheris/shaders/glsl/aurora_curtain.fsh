#version 330 core
in vec2 vUv;
out vec4 fragColor;

uniform float uTime;
uniform vec2 uResolution;
uniform float uIntensity;
uniform float uBands;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

void main() {
    vec2 uv = vUv;
    float aspect = uResolution.x / max(uResolution.y, 1.0);
    float t = uTime * 0.08;
    vec3 col = vec3(0.0);

    for (int i = 0; i < 4; i++) {
        float fi = float(i);
        if (fi >= uBands) break;
        float wave = sin(uv.x * (5.0 + fi * 2.1) + t + fi * 1.7) * 0.06;
        float curtain = smoothstep(0.22, 0.0, abs(uv.y - 0.55 - wave - fi * 0.05));
        float striation = 0.55 + 0.45 * noise(vec2(uv.x * aspect * 18.0 + t * 2.0, fi * 7.0));
        float vertical = pow(clamp(1.0 - uv.y, 0.0, 1.0), 0.65);
        vec3 hue = mix(vec3(0.12, 0.95, 0.55), vec3(0.35, 0.35, 1.0), fi / 3.0);
        col += hue * curtain * striation * vertical * 0.32;
    }

    float alpha = clamp(length(col) * uIntensity, 0.0, 0.75);
    fragColor = vec4(col * uIntensity, alpha);
}

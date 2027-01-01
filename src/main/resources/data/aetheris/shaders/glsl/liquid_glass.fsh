#version 330 core
in vec2 vUv;
out vec4 fragColor;

uniform vec2 uResolution;
uniform vec3 uTint;
uniform float uOpacity;
uniform float uBlur;

float hash21(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 px = vUv * uResolution;
    float frost = hash21(floor(px / max(uBlur, 1.0)));
    float sheen = smoothstep(0.0, 1.0, vUv.x + vUv.y) * 0.12;
    vec3 col = uTint + vec3(sheen + frost * 0.03);
    float alpha = clamp(uOpacity + frost * 0.04, 0.15, 0.95);
    fragColor = vec4(col, alpha);
}

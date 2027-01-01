#version 330 core
in vec2 vUv;
out vec4 fragColor;

uniform vec3 uTint;
uniform float uIntensity;
uniform float uWidth;

void main() {
    vec2 p = vUv * 2.0 - 1.0;
    float edge = smoothstep(1.0 - uWidth, 1.0, length(p));
    float cel = step(0.42, edge);
    vec3 rim = uTint * cel * uIntensity;
    fragColor = vec4(rim, edge * uIntensity);
}

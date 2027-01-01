#version 330 core
in vec2 vUv;
out vec4 fragColor;

uniform float uTime;
uniform float uPulseHz;
uniform float uHighVis;
uniform vec3 uTint;

void main() {
    float pulse = 0.5 + 0.5 * sin(uTime * uPulseHz * 6.2831853);
    float vignette = 1.0 - smoothstep(0.25, 0.95, length(vUv * 2.0 - 1.0));
    vec3 highVis = vec3(1.0, 0.85, 0.05);
    vec3 col = mix(uTint, highVis, clamp(uHighVis, 0.0, 1.0));
    float energy = (0.55 + 0.45 * pulse) * vignette;
    fragColor = vec4(col * energy, energy);
}

#version 330 core
in vec2 vUv;
out vec4 fragColor;

uniform float uLength;
uniform float uLayers;
uniform vec3 uTint;

float hash21(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

void main() {
    vec2 cell = floor(vUv * vec2(96.0, 64.0));
    float strand = hash21(cell);
    float layer = clamp(uLayers / 8.0, 0.0, 1.0);
    float mask = step(strand, (1.0 - layer) * (0.35 + uLength));
    float tipFade = 1.0 - smoothstep(0.6, 1.0, vUv.y);
    fragColor = vec4(uTint * (0.75 + 0.25 * strand), mask * tipFade);
}

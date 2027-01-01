#version 330 core

#define NUM_OCTAVES 8

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 skyColor;
uniform vec3 auroraColor1;
uniform vec3 auroraColor2;
uniform vec3 fogColor;

out vec4 fragColor;

float random(vec2 pos) {
    return fract(sin(dot(pos.xy, vec2(12.9898, 78.233))) * 43758.5453123);
}

float noise(vec2 pos) {
    vec2 i = floor(pos);
    vec2 f = fract(pos);
    float a = random(i + vec2(0.0, 0.0));
    float b = random(i + vec2(1.0, 0.0));
    float c = random(i + vec2(0.0, 1.0));
    float d = random(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

float fbm(vec2 pos) {
    float v = 0.0;
    float a = 0.5;
    vec2 shift = vec2(100.0);
    mat2 rot = mat2(cos(0.5), sin(0.5), -sin(0.5), cos(0.5));
    for (int i = 0; i < NUM_OCTAVES; i++) {
        v += a * noise(pos);
        pos = rot * pos * 2.0 + shift;
        a *= 0.5;
    }
    return v;
}

vec3 viewDir() {
    vec2 ndc = (gl_FragCoord.xy / resolution) * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    return normalize((InvView * vec4(viewDir, 0.0)).xyz);
}

void main(void) {
    vec3 dir = viewDir();
    float elev = dir.y;
    float up = clamp(elev * 0.5 + 0.5, 0.0, 1.0);

    vec3 col = mix(skyColor, skyColor * 0.25, up);

    float ae = abs(elev);
    float t = time * speed * 0.2;
    float aurora = 0.0;
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float wave = fbm(vec2(dir.x, dir.z) * 2.2 + vec2(fi * 3.7 + t, fi));
        float y = 0.08 + 0.16 * fi + 0.12 * wave;
        float d = abs(ae - y);
        aurora += smoothstep(0.14, 0.0, d) * (0.45 + 0.55 * wave);
    }

    vec3 auroraCol = mix(auroraColor1, auroraColor2, up);
    col += auroraCol * aurora * 0.6;

    float fogAmount = exp(-abs(elev) * 3.5);
    col = mix(col, fogColor, fogAmount);

    fragColor = vec4(col, 1.0);
}

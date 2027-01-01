#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 voidColor;
uniform vec3 nebulaColor1;
uniform vec3 nebulaColor2;
uniform vec3 starColor;
uniform vec3 fogColor;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p *= 2.05;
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

float stars(vec3 dir) {
    vec2 sp = dir.xz / (abs(dir.y) + 0.35) * 48.0;
    vec2 cell = floor(sp);
    float n = hash(cell);
    float twinkle = 0.65 + 0.35 * sin(time * speed * (2.0 + n * 4.0) + n * 20.0);
    float d = length(fract(sp) - 0.5);
    float s = smoothstep(0.03, 0.0, d) * step(0.92, n);
    return s * twinkle;
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float up = clamp(elev * 0.5 + 0.5, 0.0, 1.0);

    vec3 col = mix(voidColor * 1.35, voidColor * 0.35, up);

    float t = time * speed * 0.08;
    vec2 p = dir.xz / max(abs(dir.y) * 0.55 + 0.45, 0.2) * 1.6;
    float band = fbm(p * 1.4 + vec2(t, -t * 0.6));
    float ribbon = fbm(p * 2.2 + vec2(-t * 0.4, t * 0.7));
    float milky = smoothstep(0.35, 0.85, band) * (0.35 + 0.65 * ribbon);
    milky *= smoothstep(-0.2, 0.35, elev) * smoothstep(1.1, 0.2, elev);

    col += mix(nebulaColor1, nebulaColor2, ribbon) * milky * 0.85;
    col += nebulaColor2 * pow(max(ribbon * band, 0.0), 2.5) * 0.45;

    float star = stars(dir);
    col += starColor * star * (0.7 + 0.8 * up);

    float fogAmount = exp(-abs(elev) * 3.2);
    col = mix(col, fogColor, fogAmount * 0.75);

    fragColor = vec4(col, 1.0);
}

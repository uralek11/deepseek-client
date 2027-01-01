#version 330 core

uniform float time;
uniform float speed;
uniform float sunAngle;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 zenithColor;
uniform vec3 horizonColor;
uniform vec3 emberColor;
uniform vec3 fogColor;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p *= 2.1;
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

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float up = clamp(elev * 0.5 + 0.5, 0.0, 1.0);
    float h = clamp(1.0 - abs(elev) * 1.7, 0.0, 1.0);

    vec3 col = mix(horizonColor, zenithColor, pow(up, 1.2));

    float t = time * speed * 0.07;
    vec2 p = dir.xz / max(abs(elev) + 0.18, 0.1) * 1.7;
    float smoke = fbm(p + vec2(t, -t * 0.5));
    smoke = smoothstep(0.4, 0.9, smoke) * h;
    col = mix(col, emberColor, smoke * 0.55);

    // Blood moon / ember disc near sun direction
    vec3 sunDir = normalize(vec3(sin(sunAngle), cos(sunAngle), 0.1));
    float sd = max(dot(dir, sunDir), 0.0);
    float disc = smoothstep(0.9988, 0.9997, sd);
    float bloom = pow(sd, 32.0) * 0.55 + pow(sd, 8.0) * 0.25;
    col += emberColor * disc * 1.4;
    col += horizonColor * bloom;

    col += emberColor * pow(h, 2.5) * 0.35;

    float fogAmount = exp(-abs(elev) * 2.5);
    col = mix(col, fogColor, fogAmount * 0.7);

    fragColor = vec4(col, 1.0);
}

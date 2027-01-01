#version 330 core

uniform float time;
uniform float speed;
uniform float sunAngle;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 zenithColor;
uniform vec3 horizonColor;
uniform vec3 sunColor;
uniform vec3 glowColor;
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
        p = p * 2.1 + vec2(17.0, 9.0);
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
    float h = clamp(1.0 - abs(elev) * 1.8, 0.0, 1.0);
    float up = clamp(elev * 0.55 + 0.55, 0.0, 1.0);

    vec3 col = mix(horizonColor, zenithColor, pow(up, 1.35));

    // Soft cloud bands near horizon
    float t = time * speed * 0.05;
    vec2 cp = vec2(dir.x, dir.z) / max(abs(elev) + 0.15, 0.08) * 1.8;
    float clouds = fbm(cp + vec2(t, -t * 0.3));
    clouds = smoothstep(0.45, 0.8, clouds) * h;
    col = mix(col, mix(horizonColor, glowColor, 0.55), clouds * 0.55);

    // Sun disc + bloom
    vec3 sunDir = normalize(vec3(sin(sunAngle), cos(sunAngle), 0.15));
    float sd = max(dot(dir, sunDir), 0.0);
    float disc = smoothstep(0.9994, 0.99985, sd);
    float bloom = pow(sd, 180.0) * 0.9 + pow(sd, 16.0) * 0.35 + pow(sd, 4.0) * 0.12;
    col += sunColor * disc * 1.6;
    col += glowColor * bloom * (0.55 + 0.45 * h);

    // Warm horizon wash
    col += glowColor * pow(h, 2.2) * 0.28;

    float fogAmount = exp(-abs(elev) * 2.8);
    col = mix(col, fogColor, fogAmount * 0.65);

    fragColor = vec4(col, 1.0);
}

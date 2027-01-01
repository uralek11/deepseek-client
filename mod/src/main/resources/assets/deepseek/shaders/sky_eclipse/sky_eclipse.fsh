#version 330 core

uniform float time;
uniform float speed;
uniform float sunAngle;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 skyColor;
uniform vec3 horizonColor;
uniform vec3 coronaColor;
uniform vec3 fogColor;

out vec4 fragColor;

float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

vec3 viewDir() {
    vec2 ndc = gl_FragCoord.xy / resolution * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    return normalize((InvView * vec4(viewDir, 0.0)).xyz);
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float horizon = exp(-abs(elev) * 3.4);
    float upper = clamp(elev * 0.55 + 0.5, 0.0, 1.0);
    vec3 col = mix(horizonColor * 0.92, skyColor * 0.48, pow(upper, 0.72));
    col += horizonColor * horizon * 0.34;

    float orbit = sunAngle * 0.18 + time * speed * 0.018;
    vec3 eclipseDir = normalize(vec3(sin(orbit) * 0.28 + 0.22, 0.58, -0.78));
    float angle = acos(clamp(dot(dir, eclipseDir), -1.0, 1.0));
    float radius = 0.105;
    float ringDist = abs(angle - radius);

    float raysNoise = noise(vec2(atan(dir.z, dir.x) * 18.0, time * speed * 0.12));
    float tightCorona = exp(-ringDist * 95.0);
    float wideCorona = exp(-max(angle - radius, 0.0) * (18.0 + raysNoise * 9.0));
    wideCorona *= smoothstep(radius + 0.29, radius, angle);
    col += coronaColor * (tightCorona * 1.75 + wideCorona * (0.25 + raysNoise * 0.35));

    float disc = 1.0 - smoothstep(radius - 0.003, radius + 0.003, angle);
    col = mix(col, vec3(0.0002, 0.0001, 0.0003), disc);
    float diamond = pow(max(dot(dir, eclipseDir), 0.0), 620.0);
    col += coronaColor * diamond * 0.35 * (0.55 + 0.45 * sin(time * 1.7));

    vec2 starUv = vec2(atan(dir.z, dir.x), asin(clamp(dir.y, -1.0, 1.0))) * vec2(48.0, 72.0);
    vec2 cell = floor(starUv);
    float starSeed = hash(cell);
    float star = smoothstep(0.038, 0.0, length(fract(starUv) - 0.5)) * step(0.975, starSeed);
    col += coronaColor * star * (1.0 - horizon) * 0.55;

    col = mix(col, fogColor, horizon * 0.48);
    fragColor = vec4(col, 1.0);
}

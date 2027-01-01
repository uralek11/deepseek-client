#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 voidColor;
uniform vec3 diskColor;
uniform vec3 glowColor;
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

float stars(vec2 uv, float scale) {
    vec2 p = uv * scale;
    vec2 id = floor(p);
    vec2 f = fract(p) - 0.5;
    float seed = hash(id);
    return smoothstep(0.10, 0.0, length(f)) * step(0.955, seed);
}

void main() {
    vec3 dir = viewDir();
    vec3 holeDir = normalize(vec3(0.28, 0.52, -0.81));
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), holeDir));
    vec3 up = normalize(cross(holeDir, right));
    float holeFacing = dot(dir, holeDir);
    float holeVisibility = smoothstep(0.0, 0.04, holeFacing);
    float forward = max(abs(holeFacing), 0.05);
    vec2 q = vec2(dot(dir, right), dot(dir, up)) / forward;
    float r = length(q);

    vec3 col = voidColor * (0.42 + 0.42 * max(dir.y, 0.0));

    // Star field bends around the gravity well instead of disappearing abruptly.
    float bend = 0.030 / max(r, 0.045);
    vec2 bentUv = q * (1.0 + bend) + vec2(atan(dir.z, dir.x), dir.y) * 0.32;
    float star = stars(bentUv + 0.13, 105.0) + stars(bentUv - 0.37, 181.0) * 0.6;
    col += glowColor * star * smoothstep(0.10, 0.18, r) * 0.75 * holeVisibility;

    // Photon ring and broad gravitational halo.
    float photonRing = exp(-abs(r - 0.153) * 110.0) * holeVisibility;
    float lensHalo = exp(-abs(r - 0.19) * 23.0) * 0.32 * holeVisibility;
    col += glowColor * (photonRing * 1.45 + lensHalo);

    // Tilted rotating accretion disk, with hotter material close to the horizon.
    float tiltY = q.y + q.x * 0.22;
    vec2 diskUv = vec2(q.x, tiltY * 4.6);
    float diskRadius = length(diskUv);
    float diskBand = smoothstep(0.54, 0.17, diskRadius) * smoothstep(0.135, 0.19, diskRadius) * holeVisibility;
    float angle = atan(diskUv.y, diskUv.x);
    float flow = noise(vec2(angle * 5.0 - time * speed * 1.7, diskRadius * 44.0));
    float strands = 0.42 + 0.58 * smoothstep(0.25, 0.8, flow);
    float heat = 1.0 - smoothstep(0.18, 0.48, diskRadius);
    float front = smoothstep(-0.025, 0.035, tiltY);
    vec3 diskLight = mix(diskColor, glowColor, heat * 0.82);
    col += diskLight * diskBand * strands * mix(0.55, 1.35, front);

    // Light from the far side is lensed over and under the black hole.
    float farArc = exp(-abs(r - 0.205) * 82.0) * smoothstep(0.20, 0.0, abs(q.y)) * holeVisibility;
    col += diskColor * farArc * (0.55 + 0.45 * flow);

    float shadow = (1.0 - smoothstep(0.118, 0.126, r)) * holeVisibility;
    col = mix(col, vec3(0.0), shadow);
    col += glowColor * photonRing * (1.0 - shadow) * 0.7;

    float horizon = exp(-abs(dir.y) * 4.0);
    col = mix(col, fogColor, horizon * 0.38);
    fragColor = vec4(col, 1.0);
}

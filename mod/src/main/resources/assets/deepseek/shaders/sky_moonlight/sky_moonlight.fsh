#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 skyColor;
uniform vec3 moonColor;
uniform vec3 silverColor;
uniform vec3 fogColor;

out vec4 fragColor;

float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

float fbm(vec2 p) {
    float value = 0.0, amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += noise(p) * amplitude;
        p = p * 2.11 + vec2(7.4, 3.2);
        amplitude *= 0.5;
    }
    return value;
}

vec3 viewDir() {
    vec2 ndc = gl_FragCoord.xy / resolution * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    return normalize((InvView * vec4(viewDir, 0.0)).xyz);
}

float shootingStar(vec2 uv, float seed) {
    float clock = time * speed + seed * 17.0;
    float period = 9.5 + seed * 4.5;
    float cycle = floor(clock / period);
    float local = mod(clock, period);
    float random = hash(vec2(cycle, seed));
    float duration = 0.72 + random * 0.16;
    float progress = clamp(local / duration, 0.0, 1.0);

    float visible = step(local, duration);
    visible *= smoothstep(0.0, 0.08, progress);
    visible *= 1.0 - smoothstep(0.78, 1.0, progress);

    vec2 start = vec2(0.12 + random * 0.62,
                      0.79 + hash(vec2(seed, cycle + 4.0)) * 0.13);
    vec2 velocity = vec2(0.105, -0.072) * mix(0.88, 1.12, random);
    vec2 head = start + velocity * progress;
    vec2 tailDirection = normalize(-velocity);
    float trailLength = mix(0.030, 0.043, hash(vec2(seed + 2.0, cycle)));

    vec2 relative = uv - head;
    float along = dot(relative, tailDirection);
    float across = abs(relative.x * tailDirection.y - relative.y * tailDirection.x);
    float insideTrail = step(0.0, along) * step(along, trailLength);
    float taper = pow(clamp(1.0 - along / trailLength, 0.0, 1.0), 1.55);

    float core = 1.0 - smoothstep(0.00018, 0.00115, across);
    float glow = (1.0 - smoothstep(0.00045, 0.0038, across)) * 0.20;
    return (core + glow) * insideTrail * taper * visible;
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float horizon = exp(-abs(elev) * 3.25);
    float upAmount = clamp(elev * 0.5 + 0.5, 0.0, 1.0);
    vec3 col = skyColor * mix(1.25, 0.42, upAmount);

    vec2 sphereUv = vec2(atan(dir.z, dir.x) / 6.2831853 + 0.5,
                         asin(clamp(dir.y, -1.0, 1.0)) / 3.1415926 + 0.5);
    vec2 starUv = sphereUv * vec2(430.0, 250.0);
    vec2 starCell = floor(starUv);
    float starSeed = hash(starCell);
    float star = smoothstep(0.075, 0.0, length(fract(starUv) - 0.5)) * step(0.955, starSeed);
    star *= 0.72 + 0.28 * sin(time * (0.8 + starSeed * 2.0) + starSeed * 19.0);
    col += moonColor * star * (1.0 - horizon * 0.8);

    vec3 moonDir = normalize(vec3(-0.34, 0.50, -0.80));
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), moonDir));
    vec3 moonUp = normalize(cross(moonDir, right));
    float moonFacing = dot(dir, moonDir);
    float moonAngle = acos(clamp(moonFacing, -1.0, 1.0));
    float forward = max(abs(moonFacing), 0.05);
    vec2 mq = vec2(dot(dir, right), dot(dir, moonUp)) / forward;
    float moon = 1.0 - smoothstep(0.142, 0.148, moonAngle);
    float craterNoise = fbm(mq * 29.0 + 4.2);
    float craters = smoothstep(0.44, 0.68, craterNoise) * moon;
    vec3 moonSurface = moonColor * (0.92 - craters * 0.25 + mq.y * 0.18);
    col = mix(col, moonSurface, moon);
    float moonGlow = exp(-max(moonAngle - 0.145, 0.0) * 19.0) * (1.0 - moon);
    col += silverColor * moonGlow * 0.62;

    float t = time * speed * 0.025;
    vec2 cloudUv = dir.xz / (abs(elev) * 0.42 + 0.20) * 1.45;
    float clouds = smoothstep(0.48, 0.78, fbm(cloudUv + vec2(t, -t * 0.4)));
    clouds *= horizon * 0.78 + smoothstep(-0.1, 0.45, elev) * 0.18;
    col = mix(col, silverColor * 0.52 + skyColor * 0.45, clouds * 0.34);
    col += silverColor * clouds * moonGlow * 0.35;

    float meteor = shootingStar(sphereUv, 0.17) + shootingStar(sphereUv, 0.73);
    col += moonColor * meteor * 0.90 + silverColor * meteor * 0.24;

    col = mix(col, fogColor, horizon * 0.58);
    col += silverColor * horizon * 0.065;
    fragColor = vec4(col, 1.0);
}

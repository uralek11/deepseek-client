#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 darkColor;
uniform vec3 cloudColor;
uniform vec3 flashColor;
uniform vec3 fogColor;

out vec4 fragColor;

float hash(float n) {
    return fract(sin(n) * 43758.5453);
}

float hash2(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float a = hash2(i);
    float b = hash2(i + vec2(1.0, 0.0));
    float c = hash2(i + vec2(0.0, 1.0));
    float d = hash2(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p = p * 2.15 + vec2(13.0, 7.0);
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

// Distance to a jagged lightning polyline from top (y=1) to bottom (y=-0.2)
float boltDistance(vec2 uv, float seed, float branchScale) {
    // March downward in segments, zigzagging in x
    float best = 1e5;
    float x = seed * 2.0 - 1.0;
    float y = 0.85;
    const int SEG = 10;
    for (int i = 0; i < SEG; i++) {
        float fi = float(i);
        float ny = y - (1.05 / float(SEG));
        float nx = x + (hash(seed * 17.3 + fi * 3.1) - 0.5) * 0.55 * branchScale;
        // Main segment
        vec2 a = vec2(x, y);
        vec2 b = vec2(nx, ny);
        vec2 pa = uv - a;
        vec2 ba = b - a;
        float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-5), 0.0, 1.0);
        best = min(best, length(pa - ba * h));

        // Side branch every few segments
        if (i == 2 || i == 5 || i == 7) {
            float bx = nx + (hash(seed * 9.1 + fi) - 0.5) * 0.7;
            float by = ny - 0.18 - hash(seed + fi) * 0.12;
            vec2 ba2 = vec2(bx, by) - b;
            float h2 = clamp(dot(uv - b, ba2) / max(dot(ba2, ba2), 1e-5), 0.0, 1.0);
            best = min(best, length(uv - b - ba2 * h2));
        }

        x = nx;
        y = ny;
    }
    return best;
}

float strikeEnvelope(float tLocal) {
    // Sharp attack, short hold, quick decay — visible flash window
    float attack = smoothstep(0.0, 0.02, tLocal);
    float hold = 1.0 - smoothstep(0.08, 0.22, tLocal);
    float flicker = 0.7 + 0.3 * step(0.5, fract(sin(tLocal * 90.0) * 43758.5));
    return attack * hold * flicker;
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float up = clamp(elev * 0.5 + 0.5, 0.0, 1.0);

    vec3 col = mix(darkColor * 1.4, darkColor * 0.35, pow(up, 0.8));

    float t = time * speed * 0.12;
    vec2 p = dir.xz / max(abs(elev) * 0.45 + 0.25, 0.12) * 2.2;
    float c1 = fbm(p + vec2(t, -t * 0.4));
    float c2 = fbm(p * 1.6 + vec2(-t * 0.55, t * 0.3));
    float clouds = smoothstep(0.35, 0.85, c1 * 0.65 + c2 * 0.55);
    clouds *= smoothstep(-0.35, 0.25, elev) * smoothstep(1.05, 0.15, elev);

    col = mix(col, cloudColor, clouds * 0.85);
    col += cloudColor * pow(clouds, 3.0) * 0.25;

    // Use a unique world-space azimuth. Projecting only dir.x/dir.y folds
    // +Z and -Z onto each other and creates a second lightning strike on the
    // opposite side of the sky.
    vec2 skyUv = vec2(atan(dir.x, -dir.z) / 3.14159265, dir.y);

    float totalBolt = 0.0;
    float totalGlow = 0.0;
    float skyFlash = 0.0;

    // Several independent strike timers
    for (int s = 0; s < 3; s++) {
        float si = float(s);
        float period = 2.4 + si * 0.85;
        float phase = hash(si * 13.7) * period;
        float localT = mod(time * speed + phase, period);
        float env = strikeEnvelope(localT);
        if (env <= 0.001) continue;

        float seed = hash(floor((time * speed + phase) / period) * 19.3 + si * 7.1);
        float d = boltDistance(skyUv, seed, 1.0 + si * 0.15);

        // Thick bright core + wide glow
        float core = smoothstep(0.028, 0.0, d);
        float glow = smoothstep(0.14, 0.0, d);
        float soft = smoothstep(0.28, 0.0, d);

        // Only draw bolts in the upper/mid sky
        float mask = smoothstep(-0.35, 0.05, elev) * smoothstep(1.05, 0.2, elev);

        totalBolt += core * env * mask;
        totalGlow += (glow * 0.85 + soft * 0.35) * env * mask;
        skyFlash = max(skyFlash, env * (0.35 + 0.25 * hash(seed * 3.0)));
    }

    // Screen-wide cloud illumination on strike
    col += flashColor * skyFlash * (0.18 + clouds * 0.45);
    col += flashColor * totalGlow * 1.35;
    col += vec3(1.0) * totalBolt * 1.8;
    col += flashColor * totalBolt * 0.9;

    float fogAmount = exp(-abs(elev) * 2.6);
    col = mix(col, fogColor, fogAmount * 0.7);

    fragColor = vec4(col, 1.0);
}

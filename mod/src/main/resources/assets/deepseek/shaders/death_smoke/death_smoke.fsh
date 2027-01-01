#version 330 core

uniform sampler2D Sampler0;
uniform vec4 smokeColor;
uniform vec2 resolution;
// x: dissolve progress, y: global alpha, z: entity color strength, w: smoke amount
uniform vec4 params;
uniform float time;

in vec2 texCoord;
out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 345.45));
    p += dot(p, p + 34.345);
    return fract(p.x * p.y);
}

float valueNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x),
               mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float sum = 0.0;
    float amp = 0.55;
    for (int i = 0; i < 4; i++) {
        sum += amp * valueNoise(p);
        p = p * 2.03 + vec2(17.1, 9.2);
        amp *= 0.5;
    }
    return sum;
}

vec4 pull(vec2 uv, vec2 offset) {
    return texture(Sampler0, uv + offset);
}

void main() {
    vec2 uv = texCoord;
    vec2 px = 1.0 / max(resolution, vec2(1.0));
    float progress = clamp(params.x, 0.0, 1.0);
    float smoke = max(params.w, 0.0);

    vec2 noiseUv = uv * vec2(6.0, 10.0);
    float coarse = fbm(noiseUv + vec2(time * 0.09, -time * 0.13));
    float fine = fbm(noiseUv * 2.8 + vec2(-time * 0.17, time * 0.08));
    float turbulence = coarse * 0.72 + fine * 0.28;

    vec4 baseTex = texture(Sampler0, uv);
    float burst = smoothstep(0.0, 0.16, progress);
    float spreadPx = smoke * (5.0 + 62.0 * progress);
    float liftPx = smoke * progress * (16.0 + 42.0 * progress);
    vec2 wind = vec2((coarse - 0.5) * spreadPx * 0.7, liftPx) * px;

    vec2 o0 = wind + vec2(0.0, 0.0) * px;
    vec2 o1 = wind + vec2(spreadPx * 0.86, spreadPx * 0.16) * px;
    vec2 o2 = wind + vec2(-spreadPx * 0.78, spreadPx * 0.10) * px;
    vec2 o3 = wind + vec2(spreadPx * 0.34, spreadPx * 0.72) * px;
    vec2 o4 = wind + vec2(-spreadPx * 0.25, spreadPx * 1.08) * px;
    vec2 o5 = wind + vec2((fine - 0.5) * spreadPx * 1.9, spreadPx * 1.42) * px;

    vec4 s0 = pull(uv, o0);
    vec4 s1 = pull(uv, o1);
    vec4 s2 = pull(uv, o2);
    vec4 s3 = pull(uv, o3);
    vec4 s4 = pull(uv, o4);
    vec4 s5 = pull(uv, o5);

    float softSource = s0.a * 0.34 + s1.a * 0.18 + s2.a * 0.18
            + s3.a * 0.14 + s4.a * 0.10 + s5.a * 0.06;
    vec3 sourceColor = (s0.rgb * s0.a * 0.34 + s1.rgb * s1.a * 0.18
            + s2.rgb * s2.a * 0.18 + s3.rgb * s3.a * 0.14
            + s4.rgb * s4.a * 0.10 + s5.rgb * s5.a * 0.06)
            / max(softSource, 0.001);

    float clump = smoothstep(0.23, 0.86, fbm(uv * vec2(15.0, 21.0)
            + vec2(time * 0.18, -time * 0.21)) + turbulence * 0.42);
    float roundness = smoothstep(0.01, 0.28, softSource)
            * (0.58 + 0.42 * clump);
    float body = baseTex.a * (1.0 - smoothstep(0.04, 0.30, progress));
    float smokeCloud = roundness * burst * (1.0 - smoothstep(0.78, 1.0, progress));

    float raggedCut = smoothstep(progress * 0.62 - 0.10, progress * 0.62 + 0.30, turbulence);
    smokeCloud *= mix(0.74, 1.12, raggedCut);

    float mask = max(body, smokeCloud);
    if (mask < 0.002) discard;

    vec3 entityColor = mix(baseTex.rgb, sourceColor, clamp(smokeCloud / max(mask, 0.001), 0.0, 1.0));
    float luminance = dot(entityColor, vec3(0.299, 0.587, 0.114));
    vec3 visibleEntityColor = mix(vec3(luminance), entityColor, clamp(params.z, 0.0, 1.0));
    float soot = clamp(progress * 0.88 + turbulence * 0.18 + smokeCloud * 0.28, 0.0, 0.92);
    vec3 finalColor = mix(visibleEntityColor, smokeColor.rgb, soot);
    finalColor *= mix(1.10, 0.72, progress);

    float fade = 1.0 - smoothstep(0.70, 1.0, progress);
    float alpha = mask * smokeColor.a * params.y * fade * mix(0.95, 0.62, progress);
    fragColor = vec4(finalColor, alpha);
}

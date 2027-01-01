#version 330 core

// data1 = (resolution.x, resolution.y, start.x, start.y)
// data2 = (size.x, size.y, alpha, glowRadius)
uniform vec4 data1;
uniform vec4 data2;
uniform vec4 round;
uniform vec4 color;
uniform vec4 glowColor;
uniform sampler2D Sampler0;
uniform float cacheSource; // -1 = live scene; 0/1 = cached panel basis

in vec2 texCoord;
out vec4 fragColor;

float signedDistanceField(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;

    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 resolution = data1.xy;
    vec2 size = data2.xy;
    float alpha = data2.z;
    float glowRadius = data2.w;

    vec2 rectHalf = size * 0.5;
    float gr = max(glowRadius, 0.0);
    vec2 quadSize = size + vec2(gr * 2.0);
    vec2 local = texCoord * quadSize - vec2(gr);
    float sdf = signedDistanceField(rectHalf - local, rectHalf - 1.0, round);

    vec2 blurredPos = gl_FragCoord.xy / resolution;
    vec3 blurred = cacheSource < 0.0 ? texture(Sampler0, blurredPos).rgb : vec3(cacheSource);
    vec3 fillColor = mix(blurred, color.rgb, color.a);
    vec3 haloColor = mix(blurred, glowColor.rgb, glowColor.a);

    float fillMask = 1.0 - smoothstep(0.0, 1.0, sdf);
    float glowMask = step(0.001, gr);
    float outside = step(0.0, sdf);
    float glow = 1.0 - smoothstep(0.0, gr, max(sdf, 0.0));
    float glowA = glow * glowColor.a * alpha * glowMask * outside;
    float fillA = fillMask * alpha;

    vec3 finalColor = mix(haloColor, fillColor, fillMask);
    float finalAlpha = max(fillA, glowA);

    fragColor = vec4(finalColor, finalAlpha);
}

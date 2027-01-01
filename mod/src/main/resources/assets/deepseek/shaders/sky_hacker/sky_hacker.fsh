#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 backgroundColor;
uniform vec3 codeColor;
uniform vec3 maskColor;
uniform vec3 fogColor;
uniform sampler2D HackerTexture;
uniform sampler2D HackerMask;

out vec4 fragColor;

const float PI = 3.14159265359;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

vec3 viewDir() {
    vec2 ndc = gl_FragCoord.xy / resolution * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    return normalize((InvView * vec4(viewDir, 0.0)).xyz);
}

float ellipseMask(vec2 p, vec2 center, vec2 radius, float softness) {
    float d = length((p - center) / radius);
    return 1.0 - smoothstep(1.0 - softness, 1.0 + softness, d);
}

float sdBox(vec2 p, vec2 halfSize) {
    vec2 d = abs(p) - halfSize;
    return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0);
}

float boxMask(vec2 p, vec2 center, vec2 halfSize, float softness) {
    return 1.0 - smoothstep(-softness, softness, sdBox(p - center, halfSize));
}

float segmentMask(vec2 p, vec2 a, vec2 b, float width) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 0.00001), 0.0, 1.0);
    return 1.0 - smoothstep(width * 0.65, width, length(pa - ba * h));
}

float glyph(vec2 f, float seed) {
    vec2 p = f - 0.5;
    float horizontal = 0.0;
    horizontal = max(horizontal, segmentMask(p, vec2(-0.25, 0.30), vec2(0.25, 0.30), 0.065) * step(0.48, fract(seed * 3.17)));
    horizontal = max(horizontal, segmentMask(p, vec2(-0.24, 0.00), vec2(0.24, 0.00), 0.065) * step(0.48, fract(seed * 5.31)));
    horizontal = max(horizontal, segmentMask(p, vec2(-0.25,-0.30), vec2(0.25,-0.30), 0.065) * step(0.48, fract(seed * 7.73)));
    float vertical = 0.0;
    vertical = max(vertical, segmentMask(p, vec2(-0.25, 0.27), vec2(-0.25, 0.03), 0.06) * step(0.5, fract(seed * 11.1)));
    vertical = max(vertical, segmentMask(p, vec2( 0.25, 0.27), vec2( 0.25, 0.03), 0.06) * step(0.5, fract(seed * 13.9)));
    vertical = max(vertical, segmentMask(p, vec2(-0.25,-0.03), vec2(-0.25,-0.27), 0.06) * step(0.5, fract(seed * 17.3)));
    vertical = max(vertical, segmentMask(p, vec2( 0.25,-0.03), vec2( 0.25,-0.27), 0.06) * step(0.5, fract(seed * 19.7)));
    return max(horizontal, vertical);
}

float codeRain(vec2 uv) {
    float column = floor(uv.x * 92.0);
    float columnSeed = hash(vec2(column, 4.2));
    float fall = time * speed * (0.18 + columnSeed * 0.30);
    vec2 grid = vec2(uv.x * 92.0, (uv.y + fall) * 58.0);
    vec2 id = floor(grid);
    vec2 f = fract(grid);
    float seed = hash(id + columnSeed * 31.0);
    float symbol = glyph(f, seed);
    float sparseColumn = step(0.22, columnSeed);
    float pulse = 0.28 + 0.72 * pow(hash(vec2(column, floor(id.y * 0.11))), 2.2);
    float head = pow(max(0.0, sin((id.y - time * speed * 14.0 - columnSeed * 80.0) * 0.105)), 18.0);
    return symbol * sparseColumn * (pulse * 0.72 + head * 1.4);
}

float extractedAlpha(vec3 pixel) {
    float maximum = max(pixel.r, max(pixel.g, pixel.b));
    float minimum = min(pixel.r, min(pixel.g, pixel.b));
    float chroma = maximum - minimum;
    float luminance = dot(pixel, vec3(0.2126, 0.7152, 0.0722));
    float neutralBackdrop = (1.0 - smoothstep(0.025, 0.095, chroma)) * smoothstep(0.72, 0.88, luminance);
    return 1.0 - neutralBackdrop;
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float horizon = exp(-abs(elev) * 3.4);
    vec3 col = backgroundColor * mix(1.35, 0.34, clamp(elev * 0.5 + 0.5, 0.0, 1.0));

    vec2 sphereUv = vec2(atan(dir.z, dir.x) / (2.0 * PI) + 0.5,
                         asin(clamp(dir.y, -1.0, 1.0)) / PI + 0.5);
    float glitchSeed = hash(vec2(floor(time * speed * 2.2), floor(sphereUv.y * 42.0)));
    float glitchBand = step(0.965, glitchSeed);
    sphereUv.x += (glitchSeed - 0.5) * 0.035 * glitchBand;
    float code = codeRain(sphereUv);
    float fineCode = codeRain(sphereUv * vec2(1.37, 0.86) + vec2(0.19, time * speed * 0.015));
    col += codeColor * (code * 0.78 + fineCode * 0.22);

    // The cutout from the reference image is anchored in world space.
    vec3 figureDir = normalize(vec3(0.0, 0.14, -1.0));
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), figureDir));
    vec3 up = normalize(cross(figureDir, right));
    float figureFacing = dot(dir, figureDir);
    float figureVisibility = smoothstep(0.0, 0.04, figureFacing);
    float forward = max(abs(figureFacing), 0.05);
    vec2 p = vec2(dot(dir, right), dot(dir, up)) / forward;
    vec2 figureUv = vec2(p.x / 2.55 + 0.5, (0.76 - p.y) / 1.46);
    float localGlitch = step(0.955, hash(vec2(floor(time * speed * 3.1), floor(figureUv.y * 31.0))));
    figureUv.x += (hash(vec2(floor(time * 4.7), figureUv.y)) - 0.5) * 0.052 * localGlitch;
    float inside = step(0.0, figureUv.x) * step(figureUv.x, 1.0) * step(0.0, figureUv.y) * step(figureUv.y, 1.0) * figureVisibility;

    vec2 safeUv = clamp(figureUv, 0.0, 1.0);
    vec3 subject = texture(HackerTexture, safeUv).rgb;
    vec3 maskPixel = texture(HackerMask, safeUv).rgb;
    float subjectAlpha = extractedAlpha(maskPixel) * inside;
    vec2 texel = vec2(1.0 / 1659.0, 1.0 / 948.0) * 4.0;
    float nearby = 0.0;
    nearby = max(nearby, extractedAlpha(texture(HackerMask, clamp(figureUv + vec2(texel.x, 0.0), 0.0, 1.0)).rgb));
    nearby = max(nearby, extractedAlpha(texture(HackerMask, clamp(figureUv - vec2(texel.x, 0.0), 0.0, 1.0)).rgb));
    nearby = max(nearby, extractedAlpha(texture(HackerMask, clamp(figureUv + vec2(0.0, texel.y), 0.0, 1.0)).rgb));
    nearby = max(nearby, extractedAlpha(texture(HackerMask, clamp(figureUv - vec2(0.0, texel.y), 0.0, 1.0)).rgb));
    float edgeGlow = max(nearby - subjectAlpha, 0.0) * inside;
    col += codeColor * edgeGlow * (0.52 + 0.18 * sin(time * 3.2));

    float subjectLight = dot(subject, vec3(0.2126, 0.7152, 0.0722));
    // Keep the entire figure inside the green hacker palette instead of leaking
    // the original photographic RGB colors into the sky.
    subject = mix(backgroundColor * 1.8, maskColor, smoothstep(0.04, 0.96, subjectLight));
    subject += codeColor * fineCode * 0.075;
    col = mix(col, subject, subjectAlpha);

    // Digital interference cuts through the photographic figure and the whole sky.
    float dataOverlay = (code * 0.18 + fineCode * 0.10) * subjectAlpha;
    col += codeColor * dataOverlay;
    float scanline = 0.5 + 0.5 * sin(sphereUv.y * resolution.y * 1.35 + time * speed * 9.0);
    col *= 0.965 + scanline * 0.035;
    col += codeColor * (glitchBand * 0.07 + localGlitch * subjectAlpha * 0.11);

    col = mix(col, fogColor, horizon * 0.42);
    fragColor = vec4(col, 1.0);
}

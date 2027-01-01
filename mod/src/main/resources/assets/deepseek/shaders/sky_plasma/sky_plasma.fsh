#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 color1;
uniform vec3 color2;
uniform vec3 color3;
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
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    mat2 rot = mat2(0.8, -0.6, 0.6, 0.8);
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p = rot * p * 2.05;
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

    float t = time * speed * 0.25;
    vec2 p = normalize(dir.xz + 1e-4) * (1.2 + up * 0.8);
    p += vec2(dir.y * 1.5, -dir.y);

    vec2 q = vec2(fbm(p + t), fbm(p + vec2(1.7, 9.2) - t * 0.7));
    vec2 r = vec2(
        fbm(p + 1.5 * q + vec2(1.7, 9.2) + 0.15 * t),
        fbm(p + 1.5 * q + vec2(8.3, 2.8) + 0.12 * t)
    );
    float f = fbm(p + r);

    vec3 col = mix(color1, color2, clamp(length(q), 0.0, 1.0));
    col = mix(col, color3, clamp(r.x, 0.0, 1.0));
    col = col * (0.35 + 1.1 * f * f) + color3 * pow(f, 4.0) * 0.55;

    // Bright plasma arcs
    float arc = abs(sin((dir.x + dir.z) * 8.0 + f * 6.0 + t * 2.0));
    col += mix(color2, color3, up) * pow(1.0 - arc, 8.0) * 0.35;

    float fogAmount = exp(-abs(elev) * 3.2);
    col = mix(col, fogColor, fogAmount * 0.6);

    fragColor = vec4(col, 1.0);
}

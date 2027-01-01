#version 330 core

uniform float time;
uniform float speed;
uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform vec3 voidColor;
uniform vec3 gridColor;
uniform vec3 glowColor;
uniform vec3 fogColor;

out vec4 fragColor;

vec3 viewDir() {
    vec2 ndc = (gl_FragCoord.xy / resolution) * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    return normalize((InvView * vec4(viewDir, 0.0)).xyz);
}

float gridLine(float v, float width) {
    float g = abs(fract(v) - 0.5);
    return smoothstep(width, 0.0, g);
}

void main() {
    vec3 dir = viewDir();
    float elev = dir.y;
    float up = clamp(elev * 0.5 + 0.5, 0.0, 1.0);

    vec3 col = mix(voidColor * 1.5, voidColor * 0.25, pow(up, 1.1));

    // Perspective grid on lower hemisphere / horizon plane
    float plane = max(-elev, 0.02);
    vec2 uv = dir.xz / plane;
    float t = time * speed * 0.35;
    uv.y += t;

    float fade = smoothstep(0.05, -0.55, elev);
    float gx = gridLine(uv.x * 0.35, 0.035);
    float gz = gridLine(uv.y * 0.35, 0.035);
    float grid = max(gx, gz) * fade;
    float perspective = exp(-length(uv) * 0.08);
    col += gridColor * grid * perspective * 1.1;

    // Neon horizon glow
    float horizon = exp(-abs(elev) * 14.0);
    col += glowColor * horizon * 0.95;
    col += glowColor * pow(horizon, 0.45) * 0.25;

    // Soft scanlines in sky dome
    float scan = 0.5 + 0.5 * sin((dir.y * 40.0 + t * 2.0) * 3.14159);
    col += gridColor * scan * 0.03 * (1.0 - fade);

    float fogAmount = exp(-abs(elev) * 3.0);
    col = mix(col, fogColor, fogAmount * 0.55);

    fragColor = vec4(col, 1.0);
}

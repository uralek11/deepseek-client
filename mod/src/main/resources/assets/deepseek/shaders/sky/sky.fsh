#version 330 core

uniform vec2 resolution;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform float sunAngle;
uniform vec3 topColor;
uniform vec3 bottomColor;
uniform vec3 sunColor;
uniform vec3 fogColor;
uniform float sunEnabled;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 ndc = (gl_FragCoord.xy / resolution) * 2.0 - 1.0;
    vec4 viewPos = InvProj * vec4(ndc, 1.0, 1.0);
    vec3 viewDir = normalize(viewPos.xyz / viewPos.w);
    vec3 dir = normalize((InvView * vec4(viewDir, 0.0)).xyz);

    vec3 sunDir = normalize(vec3(-sin(sunAngle), cos(sunAngle), 0.0));
    float night = clamp(-sunDir.y * 1.5 + 0.3, 0.0, 1.0);

    float h = clamp(dir.y * 0.5 + 0.5, 0.0, 1.0);
    vec3 col = mix(bottomColor, topColor, pow(h, 0.55));

    col *= mix(1.0, 0.12, night);

    if (sunEnabled > 0.5) {
        float sd = max(dot(dir, sunDir), 0.0);
        float glow = pow(sd, 8.0) * 0.5 + pow(sd, 256.0) * 1.5;
        float sunUp = clamp(sunDir.y * 4.0 + 0.5, 0.0, 1.0);
        col += sunColor * glow * sunUp;

        float horizon = smoothstep(0.28, 0.0, abs(dir.y));
        float twilight = clamp(1.0 - abs(sunDir.y) * 3.0, 0.0, 1.0);
        float toward = max(dot(normalize(vec3(dir.x, 0.0, dir.z) + 1e-4),
                                normalize(vec3(sunDir.x, 0.0, sunDir.z) + 1e-4)), 0.0);
        col += sunColor * horizon * twilight * toward * 0.35;
    }

    float fogAmount = exp(-abs(dir.y) * 3.5);
    col = mix(col, fogColor, fogAmount);

    fragColor = vec4(col, 1.0);
}

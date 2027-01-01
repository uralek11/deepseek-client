#version 330 core

// Soft, fog-lit rain. Keep the drops translucent instead of multiplying them
// down to near-black, which made bright skies look dirty.

uniform sampler2D Sampler0;
uniform vec3 fogColor;
uniform float visibility;
uniform float rainShadow;
uniform float wetness;

in vec2 texCoord;
in float fade;
in float alongColumn;
in vec3 viewPos;
out vec4 fragColor;

float saturate(float x) {
    return clamp(x, 0.0, 1.0);
}

void main() {
    if (alongColumn < 0.10) discard;

    vec3 dx = dFdx(viewPos);
    vec3 dy = dFdy(viewPos);
    float span = length(dx) + length(dy);
    if (span > 0.55) discard;

    vec4 tex = texture(Sampler0, texCoord);
    if (tex.a < 0.1) discard;

    float foot = smoothstep(0.10, 0.22, alongColumn);
    float rainMask = tex.a * fade * foot;
    float distanceToCamera = length(viewPos);
    float distanceFade = 1.0 - smoothstep(10.0, 52.0, distanceToCamera);
    float lightFactor = mix(1.12, 0.72, saturate(rainShadow));
    vec3 neutralRain = vec3(0.68, 0.76, 0.86);
    vec3 ambientRain = fogColor * 0.62 + vec3(0.24, 0.28, 0.34);
    vec3 rainColor = mix(neutralRain, ambientRain, 0.58) * lightFactor;
    float textureLight = max(max(tex.r, tex.g), tex.b);
    float centerHighlight = pow(saturate(1.0 - abs(texCoord.x * 2.0 - 1.0)), 3.0);
    float alpha = saturate(rainMask * wetness * visibility * mix(0.14, 0.30, distanceFade));
    if (alpha < 0.004) discard;
    vec3 color = rainColor * mix(0.76, 1.08, textureLight);
    color += vec3(0.10, 0.13, 0.17) * centerHighlight * distanceFade;
    fragColor = vec4(color, alpha);
}

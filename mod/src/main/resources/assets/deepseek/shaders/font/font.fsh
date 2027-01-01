#version 330 core

uniform sampler2D Sampler0;

uniform int   UseFade;
uniform float FadeMaxX;
uniform float FadeWidth;

in vec4 vertColor;
in vec2 texCoord;

out vec4 fragColor;

float median(float r, float g, float b) {
    return max(min(r, g), min(max(r, g), b));
}

void main() {
    vec4 sampleTex = texture(Sampler0, texCoord);
    float msdf = median(sampleTex.r, sampleTex.g, sampleTex.b);

    vec2 unitRange = vec2(10.0) / vec2(textureSize(Sampler0, 0));
    vec2 screenTexSize = vec2(1.0) / fwidth(texCoord);
    float screenPxRange = max(0.5 * dot(unitRange, screenTexSize), 1.0);

    float fillAlpha = clamp(screenPxRange * (msdf - 0.5) + 0.5, 0.0, 1.0);

    float outAlpha = vertColor.a * fillAlpha;
    if (UseFade == 1) {
        outAlpha *= clamp(smoothstep(0.5, 1.0, 1.0 - (gl_FragCoord.x - FadeMaxX) / FadeWidth), 0.0, 1.0);
    }

    fragColor = vec4(vertColor.rgb, outAlpha);
}

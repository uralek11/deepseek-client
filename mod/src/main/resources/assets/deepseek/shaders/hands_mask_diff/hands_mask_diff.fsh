#version 330 core

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform float clipEnabled;
uniform vec4 clipRect;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    float depthBefore = texture(Sampler2, uv).r;
    float depthAfter = texture(Sampler3, uv).r;
    vec3 colorBefore = texture(Sampler0, uv).rgb;
    vec3 colorAfter = texture(Sampler1, uv).rgb;

    // 26.2 can use either regular or reversed depth depending on the active
    // backend. Detect any depth change instead of assuming its direction, and
    // include color difference for cosmetic/translucent item models that do
    // not necessarily write a useful depth value.
    float depthMask = step(0.00001, abs(depthAfter - depthBefore));
    float colorMask = step(0.002, length(colorAfter - colorBefore));
    float full = max(depthMask, colorMask);
    if (clipEnabled > 0.5) {
        vec2 hover = clipRect.xy;
        vec2 other = clipRect.zw;
        full *= step(length(uv - hover), length(uv - other) + 0.0001);
    }
    vec3 itemColor = colorAfter * full;
    fragColor = vec4(itemColor, full);
}

#version 330 core

uniform sampler2D Sampler0;
uniform vec2 texelSize;
uniform vec4 color;
uniform float intensity;
uniform float saturation;
uniform float clipEnabled;
uniform vec4 clipRect;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 center = texture(Sampler0, texCoord);
    if (center.a != 0.0) discard;

    float alpha = 0.0;
    vec3 rgb = vec3(0.0);
    float colorWeight = 0.0;
    for (float x = -1.0; x <= 1.0; x++) {
        for (float y = -1.0; y <= 1.0; y++) {
            vec4 curColor = texture(Sampler0, texCoord + vec2(texelSize.x * x, texelSize.y * y));
            if (curColor.a != 0.0) {
                float weight = max(0.0, 2.0 - sqrt(x * x + y * y));
                alpha += weight;
                rgb += curColor.rgb * weight;
                colorWeight += weight * curColor.a;
            }
        }
    }
    if (alpha <= 0.0) discard;

    vec3 itemColor = color.rgb;
    if (colorWeight > 0.001) {
        itemColor = rgb / colorWeight;
        float maxChannel = max(itemColor.r, max(itemColor.g, itemColor.b));
        if (maxChannel > 0.001) {
            itemColor /= maxChannel;
        }
        float luminance = dot(itemColor, vec3(0.299, 0.587, 0.114));
        itemColor = clamp(mix(vec3(luminance), itemColor, saturation), 0.0, 1.0);
    }

    float keep = 1.0;
    if (clipEnabled > 0.5) {
        vec2 hover = clipRect.xy;
        vec2 other = clipRect.zw;
        keep = smoothstep(-0.01, 0.02, length(texCoord - other) - length(texCoord - hover));
    }

    fragColor = vec4(itemColor, color.a * intensity * alpha * keep);
}

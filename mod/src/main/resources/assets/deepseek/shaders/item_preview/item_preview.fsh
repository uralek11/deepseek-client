#version 330 core

uniform sampler2D Sampler0;
uniform vec4 uvRect;
uniform vec4 color;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 texSize = vec2(textureSize(Sampler0, 0));
    vec2 pixel = mix(uvRect.xy, uvRect.zw, texCoord) * texSize;
    vec2 seam = floor(pixel + 0.5);
    pixel = seam + clamp((pixel - seam) / max(fwidth(pixel), vec2(0.0001)), -0.5, 0.5);
    // Filtering must never reach a neighbouring item's slot, even when scaled.
    vec2 low = min(uvRect.xy, uvRect.zw) * texSize + 0.5;
    vec2 high = max(uvRect.xy, uvRect.zw) * texSize - 0.5;
    fragColor = texture(Sampler0, clamp(pixel, low, high) / texSize) * color;
}

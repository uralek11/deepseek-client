#version 330 core

uniform vec4 color;
uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 texSize = vec2(textureSize(Sampler0, 0));
    vec2 pixel = texCoord * texSize;

    vec2 seam = floor(pixel + 0.5);
    pixel = seam + clamp((pixel - seam) / fwidth(pixel), -0.5, 0.5);

    vec4 tex = texture(Sampler0, pixel / texSize);
    fragColor = vec4(tex.rgb * color.rgb, tex.a * color.a);
}

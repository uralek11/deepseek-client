#version 330 core

uniform sampler2D Sampler0;
uniform vec2 texelSize;
uniform vec2 direction;
uniform vec4 color;
uniform float radius;
uniform float weights[32];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 off = direction * texelSize;

    float innerAlpha = texture(Sampler0, texCoord).a * weights[0];

    for (float r = 1.0; r <= radius; r++) {
        int i = int(r);
        float w = weights[i];
        innerAlpha += texture(Sampler0, texCoord + off * r).a * w;
        innerAlpha += texture(Sampler0, texCoord - off * r).a * w;
    }

    fragColor = vec4(color.rgb, color.a * innerAlpha);
}

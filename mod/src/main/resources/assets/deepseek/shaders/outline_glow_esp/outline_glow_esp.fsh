#version 330 core

uniform sampler2D Sampler0;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;
uniform vec3 color;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 off = direction * texelSize;

    float centerAlpha = texture(Sampler0, texCoord).a;
    float innerAlpha = centerAlpha;

    for (float r = 1.0; r <= radius; r++) {
        innerAlpha += texture(Sampler0, texCoord + off * r).a;
        innerAlpha += texture(Sampler0, texCoord - off * r).a;
    }

    fragColor = vec4(color, innerAlpha) * step(0.0, -centerAlpha);
}

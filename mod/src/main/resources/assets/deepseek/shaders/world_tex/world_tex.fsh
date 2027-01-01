#version 330 core

uniform sampler2D Sampler0;

in vec2 texCoord;
in vec4 vColor;

out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord) * vColor;
}

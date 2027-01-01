#version 330 core

uniform sampler2D Sampler0;
uniform vec4 rgba;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord) * rgba;
}

#version 330 core

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    float mask = texture(Sampler1, uv).a;
    if (mask <= 0.5) {
        discard;
    }
    vec4 scene = texture(Sampler0, uv);
    fragColor = vec4(scene.rgb, 1.0);
}

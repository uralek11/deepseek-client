#version 330 core

uniform sampler2D Sampler0;
uniform vec2 texelSize;
uniform vec4 color;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 center = texture(Sampler0, texCoord);

    if (center.a != 0.0) discard;

    float alpha = 0.0;

    for (float x = -1.0; x <= 1.0; x++) {
        for (float y = -1.0; y <= 1.0; y++) {
            vec4 curColor = texture(Sampler0, texCoord + vec2(texelSize.x * x, texelSize.y * y));
            if (curColor.a != 0.0) {
                alpha += max(0.0, 2.0 - sqrt(x * x + y * y));
            }
        }
    }

    fragColor = vec4(color.rgb, color.a * alpha);
}

#version 330 core

uniform float offset;
uniform vec2 resolution;
uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    vec2 halfpixel = resolution * offset;

    vec3 sum = texture(Sampler0, uv).rgb * 4.0;

    sum += texture(Sampler0, uv - halfpixel).rgb;
    sum += texture(Sampler0, uv + halfpixel).rgb;
    sum += texture(Sampler0, uv + vec2(halfpixel.x, -halfpixel.y)).rgb;
    sum += texture(Sampler0, uv + vec2(-halfpixel.x, halfpixel.y)).rgb;

    fragColor = vec4(sum / 8.0, 1.0);
}

#version 330 core

uniform float offset;
uniform vec2 resolution;
uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    vec2 halfpixel = resolution * offset;

    vec3 sum = vec3(0.0);
    sum += texture(Sampler0, uv + vec2(-halfpixel.x * 2.0, 0.0)).rgb;
    sum += texture(Sampler0, uv + vec2(-halfpixel.x,  halfpixel.y)).rgb * 2.0;
    sum += texture(Sampler0, uv + vec2(0.0,            halfpixel.y * 2.0)).rgb;
    sum += texture(Sampler0, uv + vec2( halfpixel.x,   halfpixel.y)).rgb * 2.0;
    sum += texture(Sampler0, uv + vec2( halfpixel.x * 2.0, 0.0)).rgb;
    sum += texture(Sampler0, uv + vec2( halfpixel.x,  -halfpixel.y)).rgb * 2.0;
    sum += texture(Sampler0, uv + vec2(0.0,           -halfpixel.y * 2.0)).rgb;
    sum += texture(Sampler0, uv + vec2(-halfpixel.x,  -halfpixel.y)).rgb * 2.0;

    fragColor = vec4(sum / 12.0, 1.0);
}

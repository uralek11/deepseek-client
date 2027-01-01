#version 330 core

uniform sampler2D Sampler0;
uniform vec4 colorA;
uniform vec4 colorB;
uniform vec4 params;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord);
    if (tex.a == 0.0) discard;

    float textureMix = clamp(params.x, 0.0, 1.0);
    float scale = max(params.z, 0.0001);
    float t = fract(texCoord.y * scale + params.y);
    float wave = 0.5 - 0.5 * cos(t * 6.2831853);

    vec4 col = mix(colorA, colorB, wave);
    vec3 mixed = mix(col.rgb, tex.rgb * col.rgb, textureMix);
    fragColor = vec4(mixed, col.a * tex.a);
}

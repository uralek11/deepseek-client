#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform vec4 color;
uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

float sdRoundedBox(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;
    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 size = sizeData.xy;
    vec4 tex = texture(Sampler0, texCoord);
    vec2 pos = texCoord * size - size * 0.5;
    float dist = sdRoundedBox(pos, size * 0.5 - radius.x - 1.0, radius);
    float alphaMask = 1.0 - smoothstep(0.0, 1.0, dist);

    fragColor = vec4(tex.rgb * color.rgb, tex.a * alphaMask * color.a);
}

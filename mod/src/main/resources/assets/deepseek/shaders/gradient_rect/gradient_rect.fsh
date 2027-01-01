#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform vec4 color0;
uniform vec4 color1;
uniform vec4 color2;
uniform vec4 color3;
uniform float alpha;

in vec2 texCoord;

out vec4 fragColor;

float signedDistanceField(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;

    vec2 q = abs(p) - b + r.x;

    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

vec3 createGradient(vec2 pos) {
    return mix(mix(color0.rgb, color1.rgb, pos.x), mix(color2.rgb, color3.rgb, pos.x), pos.y);
}

void main() {
    vec2 size = sizeData.xy;
    vec2 halfSize = size * 0.5;
    float sdf = signedDistanceField(halfSize - texCoord * size, halfSize - 1.0, radius);
    fragColor = vec4(createGradient(texCoord), (1.0 - smoothstep(0.0, 1.0, sdf)) * alpha);
}

#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform float alpha;

in vec2 texCoord;

out vec4 fragColor;

vec3 hsvToRgb(float h, float s, float v) {
    float c = v * s;
    float x = c * (1.0 - abs(mod(h * 6.0, 2.0) - 1.0));
    float m = v - c;

    vec3 rgb;
    if (h < 1.0/6.0) rgb = vec3(c, x, 0.0);
    else if (h < 2.0/6.0) rgb = vec3(x, c, 0.0);
    else if (h < 3.0/6.0) rgb = vec3(0.0, c, x);
    else if (h < 4.0/6.0) rgb = vec3(0.0, x, c);
    else if (h < 5.0/6.0) rgb = vec3(x, 0.0, c);
    else rgb = vec3(c, 0.0, x);

    return rgb + m;
}

float signedDistanceField(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;

    vec2 q = abs(p) - b + r.x;

    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 size = sizeData.xy;
    vec2 halfSize = size * 0.5;
    float sdf = signedDistanceField(halfSize - texCoord * size, halfSize - 1.0, radius);

    float hue = texCoord.x;
    vec3 color = hsvToRgb(hue, 1.0, 1.0);

    fragColor = vec4(color, (1.0 - smoothstep(0.0, 1.0, sdf)) * alpha);
}

#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform vec4 params;
uniform vec4 color1;
uniform vec4 color2;
uniform vec4 color3;
uniform vec4 color4;

in vec2 texCoord;
out vec4 fragColor;

float sdfRoundedRect(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;

    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 size = sizeData.xy;
    float borderSz = params.x;
    float alpha = params.y;

    vec3 color = mix(
        mix(color1.rgb, color2.rgb, texCoord.y),
        mix(color3.rgb, color4.rgb, texCoord.y),
        texCoord.x
    );

    vec2 pos = (texCoord - 0.5) * size;
    vec2 halfSize = size * 0.5;

    vec4 r = radius;
    float maxR = min(halfSize.x, halfSize.y);
    r = min(r, vec4(maxR));

    float outerDist = sdfRoundedRect(pos, halfSize, r);

    vec2 innerHalf = max(halfSize - borderSz, vec2(0.0));
    vec4 innerR = max(r - borderSz, vec4(0.0));
    float innerMaxR = min(innerHalf.x, innerHalf.y);
    innerR = min(innerR, vec4(innerMaxR));

    float innerDist = sdfRoundedRect(pos, innerHalf, innerR);

    float ba = smoothstep(0.0, 1.0, -outerDist) - smoothstep(0.0, 1.0, -innerDist);
    ba = clamp(ba, 0.0, 1.0);

    fragColor = vec4(color, ba * alpha);
}

#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform vec4 baseColor;
uniform vec4 topColor;
uniform vec4 params;

in vec2 texCoord;
out vec4 fragColor;

float signedDistanceField(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;

    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 size = sizeData.xy;
    vec2 rectHalf = size * 0.5;
    float localY = texCoord.y * size.y;
    float topHeight = params.x;
    float topBlend = clamp(params.y, 0.0, 1.0);

    float shapeAlpha = 1.0 - smoothstep(
        0.0,
        1.0,
        signedDistanceField(rectHalf - (texCoord * size), rectHalf - 1.0, radius)
    );

    float topMask = step(localY, topHeight);
    float blend = topMask * topBlend;
    vec3 rgb = mix(baseColor.rgb, topColor.rgb, blend);
    float alpha = mix(baseColor.a, topColor.a, blend);

    fragColor = vec4(rgb, alpha * shapeAlpha);
}

#version 330 core

uniform vec4 sizeData;
uniform vec4 radius;
uniform vec4 maxColor;
uniform float alpha;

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
    vec2 halfSize = size * 0.5;
    float sdf = signedDistanceField(halfSize - texCoord * size, halfSize - 1.0, radius);

    float checkerSize = min(size.x, size.y) * 0.5;
    vec2 pixelPos = texCoord * size;
    vec2 checker = floor(pixelPos / checkerSize);
    float checkerPattern = mod(checker.x + checker.y, 2.0);

    vec3 checkerColor1 = vec3(0.8, 0.8, 0.8);
    vec3 checkerColor2 = vec3(0.6, 0.6, 0.6);
    vec3 checkerBg = mix(checkerColor2, checkerColor1, checkerPattern);

    float alphaGradient = texCoord.x;
    vec3 colorWithAlpha = mix(checkerBg, maxColor.rgb, maxColor.a * alphaGradient);
    vec3 finalColor = mix(colorWithAlpha, maxColor.rgb, alphaGradient);

    fragColor = vec4(finalColor, (1.0 - smoothstep(0.0, 1.0, sdf)) * alpha);
}

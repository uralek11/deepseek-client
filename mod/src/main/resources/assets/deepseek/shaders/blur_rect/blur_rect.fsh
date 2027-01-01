#version 330 core

// data1 = (resolution.x, resolution.y, start.x, start.y)
// data2 = (size.x, size.y, _, alpha)
// round = corner radii (tl, tr, br, bl)
// color = overlay color (rgb + blend alpha)
uniform vec4 data1;
uniform vec4 data2;
uniform vec4 round;
uniform vec4 color;
uniform sampler2D Sampler0;
uniform float cacheSource;

in vec2 texCoord;
out vec4 fragColor;

float signedDistanceField(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x  = (p.y > 0.0) ? r.x  : r.y;

    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 resolution = data1.xy;
    vec2 size       = data2.xy;
    float alpha     = data2.w;

    vec2 pos        = gl_FragCoord.xy;
    vec2 blurredPos = pos / resolution;
    vec3 source     = cacheSource < 0.0 ? texture(Sampler0, blurredPos).rgb : vec3(cacheSource);
    vec3 blurred    = mix(source, color.rgb, color.a);

    vec2 rectHalf = size * 0.5;
    float rr = 1.0 - smoothstep(0.0, 1.0,
        signedDistanceField(rectHalf - (texCoord * size), rectHalf - 1.0, round));

    fragColor = vec4(blurred, rr * alpha);
}

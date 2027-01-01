#version 330 core

// A ring (donut) with a clockwise progress sweep starting at the top (12 o'clock).
// data1 = (size.x, size.y, innerRadiusPx, outerRadiusPx)  box is square, side = size
// data2 = (progress[0..1], alpha, _, _)
uniform vec4 data1;
uniform vec4 data2;
uniform vec4 bgColor;
uniform vec4 fillColor;

in vec2 texCoord;
out vec4 fragColor;

const float PI     = 3.14159265359;
const float TWO_PI = 6.28318530718;

void main() {
    vec2 size  = data1.xy;
    float inner = data1.z;
    float outer = data1.w;
    float progress = clamp(data2.x, 0.0, 1.0);
    float alpha = data2.y;

    vec2 local = texCoord * size - size * 0.5;
    float dist = length(local);

    float aa = 1.0;
    float ring = smoothstep(inner - aa, inner + aa, dist)
               * (1.0 - smoothstep(outer - aa, outer + aa, dist));
    if (ring <= 0.0) discard;

    float ang = atan(local.y, local.x) + PI * 0.5;
    if (ang < 0.0) ang += TWO_PI;

    // Anti-aliased sweep boundary: measure the angular gap in on-screen pixels
    // (arc length = angle * radius) instead of raw angle, so the edge stays
    // crisp regardless of ring size instead of stair-stepping.
    // At progress == 1 the sweep boundary coincides exactly with the atan2 seam
    // (top of the ring), which would otherwise always show a faint AA notch there
    // even for a "complete" ring - so force a solid fill with no boundary at all.
    float progressAngle = progress * TWO_PI;
    float archPx = (ang - progressAngle) * max(dist, 1.0);
    float filled = progress >= 0.999 ? 1.0 : (1.0 - smoothstep(-aa, aa, archPx));

    vec3 rgb = mix(bgColor.rgb, fillColor.rgb, filled);
    float colAlpha = mix(bgColor.a, fillColor.a, filled);

    fragColor = vec4(rgb, ring * alpha * colAlpha);
}

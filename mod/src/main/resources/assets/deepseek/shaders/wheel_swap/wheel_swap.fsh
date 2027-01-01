#version 330 core

// Radial swap wheel: a ring (donut) split into N equal sectors with a small gap.
// Solid fill; each sector can be tinted independently; edges get an inner border.

// data1 = (size.x, size.y, innerRadiusPx, outerRadiusPx)   box is square, side = size
// data2 = (gapPx, borderPx, globalAlpha, _)
uniform vec4 data1;
uniform vec4 data2;
uniform vec4 fillColor;    // rgb = fill
uniform vec4 borderColor;  // rgb = border
uniform float sectorCount;
uniform vec4 tints[8];

in vec2 texCoord;
out vec4 fragColor;

const float PI       = 3.14159265359;
const float TWO_PI   = 6.28318530718;

void main() {
    vec2 size   = data1.xy;
    float inner = data1.z;
    float outer = data1.w;
    float gap   = data2.x;
    float bord  = max(data2.y, 0.5);
    float alpha = data2.z;
    float segments = clamp(sectorCount, 1.0, 8.0);

    vec2 local = texCoord * size - size * 0.5;
    float dist = length(local);

    float aa = 1.0;

    // Annulus (ring band) coverage.
    float ring = smoothstep(inner - aa, inner + aa, dist)
               * (1.0 - smoothstep(outer - aa, outer + aa, dist));

    // Angle, rotated so a sector boundary lands at the top.
    float ang = atan(local.y, local.x) + PI * 0.5;
    if (ang < 0.0) ang += TWO_PI;

    float stepA  = TWO_PI / segments;
    float localA = mod(ang, stepA);
    float index  = min(floor(ang / stepA), segments - 1.0);
    // Arc-length distance to the nearest radial divider (in px).
    float radialDist = min(localA, stepA - localA) * max(dist, 1.0);

    float halfGap = gap * 0.5;
    float sector  = smoothstep(halfGap - aa, halfGap + aa, radialDist);

    float cover = ring * sector;
    if (cover <= 0.0) discard;

    // Per-sector tint (fully driven from the Java side).
    int tintIndex = int(index);
    vec4 tint = tints[tintIndex];
    vec3 fill = mix(fillColor.rgb, tint.rgb, clamp(tint.a, 0.0, 1.0));

    // Distance to the nearest edge -> inner border band.
    float edgeDist = min(min(abs(dist - inner), abs(dist - outer)),
                         abs(radialDist - halfGap));
    float border = 1.0 - smoothstep(bord - aa, bord + aa, edgeDist);

    vec3 rgb = mix(fill, borderColor.rgb, clamp(border, 0.0, 1.0));
    fragColor = vec4(rgb, cover * alpha);
}

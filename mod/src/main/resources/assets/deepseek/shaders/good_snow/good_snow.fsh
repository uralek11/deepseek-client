#version 330 core

uniform vec3 fogColor;
uniform float visibility;

in vec2 texCoord;
in float flakeType;
in float brightness;
in float fade;
in vec3 viewPos;
out vec4 fragColor;

float saturate(float value) {
    return clamp(value, 0.0, 1.0);
}

float aggregateShape(vec2 p) {
    float radius = length(p);
    float angle = atan(p.y, p.x);
    float irregularEdge = 0.78 + 0.10 * sin(angle * 5.0 + flakeType * 19.0)
                              + 0.06 * sin(angle * 8.0 - flakeType * 31.0);
    return 1.0 - smoothstep(irregularEdge - 0.16, irregularEdge, radius);
}

float dendriteShape(vec2 p) {
    float radius = length(p);
    float angle = atan(p.y, p.x);
    float arms = pow(abs(cos(angle * 3.0)), 18.0);
    float branches = pow(abs(cos(angle * 6.0 + radius * 18.0)), 24.0);
    float core = 1.0 - smoothstep(0.12, 0.34, radius);
    float armMask = (arms * 0.82 + branches * 0.22) * (1.0 - smoothstep(0.18, 0.94, radius));
    return saturate(core + armMask);
}

float grainShape(vec2 p) {
    float radius = length(p * vec2(0.92, 1.08));
    return 1.0 - smoothstep(0.52, 0.86, radius);
}

void main() {
    vec2 p = texCoord * 2.0 - 1.0;
    float shape = flakeType < 0.50
            ? aggregateShape(p)
            : flakeType < 0.78
            ? dendriteShape(p)
            : grainShape(p);

    float edgeWidth = max(fwidth(shape) * 1.35, 0.025);
    shape = smoothstep(0.08 - edgeWidth, 0.20 + edgeWidth, shape);
    if (shape <= 0.003) discard;

    float distanceToCamera = length(viewPos);
    float nearFade = smoothstep(0.9, 2.4, distanceToCamera);
    float fogFactor = smoothstep(22.0, 72.0, distanceToCamera);
    float alpha = shape * fade * visibility * nearFade;
    alpha *= mix(0.74, 0.28, fogFactor);
    alpha = min(alpha, 0.72);
    if (alpha < 0.004) discard;

    vec3 snowWhite = vec3(0.88, 0.93, 0.98) * brightness;
    vec3 color = mix(snowWhite, fogColor, fogFactor * 0.72);
    float centerLight = 1.0 - smoothstep(0.0, 0.72, length(p));
    color += vec3(0.08, 0.10, 0.13) * centerLight * (1.0 - fogFactor);
    fragColor = vec4(color, alpha);
}

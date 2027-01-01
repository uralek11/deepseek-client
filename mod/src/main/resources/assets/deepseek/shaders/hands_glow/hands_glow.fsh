#version 330 core

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec3 color;
uniform vec3 color2;
uniform float exposure;
uniform float autoColor;
uniform float saturation;

in vec2 texCoord;
out vec4 fragColor;

vec3 extractItemColor(vec4 bloom) {
    vec3 c = bloom.rgb / max(bloom.a, 0.001);
    float m = max(c.r, max(c.g, c.b));
    if (m > 0.001) {
        c = mix(c, c / m, 0.55);
    }
    float l = dot(c, vec3(0.299, 0.587, 0.114));
    return clamp(mix(vec3(l), c, saturation), 0.0, 1.0);
}

void main() {
    vec2 uv = texCoord;
    vec4 bloom = texture(Sampler0, uv);
    vec4 mask = texture(Sampler1, uv);
    float outer = bloom.a * smoothstep(0.05, 0.95, 1.0 - mask.a);
    vec3 grad = autoColor > 0.5
            ? extractItemColor(bloom)
            : mix(color, color2, uv.y);
    float intensity = 1.0 - exp(-outer * exposure);
    intensity = pow(clamp(intensity, 0.0, 1.0), autoColor > 0.5 ? 1.12 : 1.0);
    if (intensity <= 0.0) discard;
    fragColor = vec4(grad, intensity);
}

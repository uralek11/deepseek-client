#version 330 core

uniform sampler2D Sampler0;
uniform float aspect;
uniform int count;
uniform vec4 ripples[8];
uniform vec4 params[8];
uniform vec4 color0;
uniform vec4 color1;
uniform vec4 color2;
uniform vec4 color3;

in vec2 texCoord;
out vec4 fragColor;

vec3 cornerGradient(vec2 uv) {
    vec3 top = mix(color0.rgb, color1.rgb, uv.x);
    vec3 bottom = mix(color3.rgb, color2.rgb, uv.x);
    return mix(bottom, top, uv.y);
}

void main() {
    vec2 uv = texCoord;
    vec2 offset = vec2(0.0);
    float crest = 0.0;
    float tintMask = 0.0;

    for (int i = 0; i < 8; i++) {
        if (i >= count) break;
        vec4 ripple = ripples[i];
        vec4 rippleParams = params[i];
        vec2 point = (uv - ripple.xy) * vec2(aspect, 1.0);
        float distanceToCenter = length(point);
        if (distanceToCenter < 0.00001) continue;

        float eased = 1.0 - (1.0 - ripple.z) * (1.0 - ripple.z);
        float front = ripple.w * eased;
        float waveWidth = max(ripple.w * 0.28, 0.00001);
        float distanceToWave = distanceToCenter - front;
        float envelope = exp(-(distanceToWave * distanceToWave) / (2.0 * waveWidth * waveWidth));
        float fade = (1.0 - ripple.z) * (1.0 - ripple.z);
        float wave = sin(distanceToWave / waveWidth * 6.2831853) * envelope * fade;

        offset += normalize(point) * wave * ripple.w * 0.12 * rippleParams.x;
        crest += max(wave, 0.0);
        tintMask += envelope * fade * rippleParams.y;
    }

    vec2 sampleUv = clamp(uv + offset / vec2(aspect, 1.0), 0.001, 0.999);
    vec4 base = texture(Sampler0, sampleUv);
    float tint = clamp(tintMask, 0.0, 1.0);
    vec3 rgb = mix(base.rgb, cornerGradient(uv), tint * 0.9);
    rgb += vec3(crest * 0.08);
    fragColor = vec4(clamp(rgb, 0.0, 1.0), base.a);
}

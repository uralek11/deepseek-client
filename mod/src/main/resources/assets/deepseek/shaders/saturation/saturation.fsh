#version 330 core

uniform sampler2D Sampler0;
uniform float saturation;
uniform float contrast;
uniform float brightness;
uniform vec3 tintColor;
uniform float tintStrength;
uniform vec3 vegetationColor;
uniform float vegetationStrength;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 src = texture(Sampler0, texCoord);
    vec3 col = src.rgb;

    // Brightness (multiplicative).
    col *= brightness;

    // Saturation around perceptual luma (Rec. 709).
    float luma = dot(col, vec3(0.2126, 0.7152, 0.0722));
    col = mix(vec3(luma), col, saturation);

    // Contrast around mid-grey.
    col = (col - 0.5) * contrast + 0.5;

    // Some resource packs bake green directly into leaf textures and omit the
    // vanilla tint index. Remap green-dominant world pixels after terrain render
    // so those leaves still follow the active biome palette.
    float greenDominance = col.g - max(col.r, col.b);
    float vegetationMask = smoothstep(0.005, 0.085, greenDominance)
                         * smoothstep(0.02, 0.18, col.g);
    float vegetationLuma = dot(col, vec3(0.2126, 0.7152, 0.0722));
    float targetLuma = max(dot(vegetationColor, vec3(0.2126, 0.7152, 0.0722)), 0.15);
    float shade = clamp(vegetationLuma / targetLuma, 0.42, 1.35);
    vec3 remappedVegetation = clamp(vegetationColor * shade, 0.0, 1.0);
    col = mix(col, remappedVegetation, vegetationMask * clamp(vegetationStrength, 0.0, 1.0));

    // Soft ambient grading used by Ambience biome palettes.
    col = mix(col, col * tintColor, clamp(tintStrength, 0.0, 1.0));

    fragColor = vec4(clamp(col, 0.0, 1.0), src.a);
}

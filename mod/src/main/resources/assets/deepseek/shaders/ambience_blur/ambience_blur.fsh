#version 330 core

uniform sampler2D Sampler0; // kawase-blurred scene
uniform sampler2D Sampler1; // scene depth
uniform float blurSky;
uniform float blurFog;
uniform float fogStart;
uniform float fogEnd;
uniform float nearPlane;
uniform float farPlane;
uniform mat4 InvProj;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    float depth = texture(Sampler1, texCoord).r;
    float mask = 0.0;

    if (depth <= 0.000001) {
        // Reversed-Z depth buffer untouched -> sky pixel.
        mask = blurSky;
    } else if (blurFog > 0.5) {
        vec4 clip = vec4(texCoord * 2.0 - 1.0, depth, 1.0);
        vec4 view = InvProj * clip;
        float viewDistance = length(view.xyz / view.w);
        mask = smoothstep(fogStart, max(fogEnd, fogStart + 1.0), viewDistance);
    }

    if (mask <= 0.001) discard;
    fragColor = vec4(texture(Sampler0, texCoord).rgb, mask);
}

#version 330 core
uniform sampler2D Sampler0;
uniform sampler2D WhiteLayer;
uniform sampler2D BlurLayer;
uniform vec2 resolution;
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec2 uv = vec2(texCoord.x, 1.0 - texCoord.y);
    vec4 base = texture(Sampler0, uv);
    vec3 white = texture(WhiteLayer, uv).rgb;
    vec3 blurred = texture(BlurLayer, gl_FragCoord.xy / resolution).rgb;
    // Both basis textures are premultiplied. Keep that representation when
    // compositing to avoid dark seams around text, panel edges and glow.
    fragColor = vec4(base.rgb + max(white - base.rgb, vec3(0.0)) * blurred, base.a);
}

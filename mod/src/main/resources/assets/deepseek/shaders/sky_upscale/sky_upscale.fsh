#version 330 core

uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    // The sky render target is intentionally half resolution. A normal
    // filtered lookup avoids the atlas seam snapping used by draw_image,
    // which otherwise turns procedural clouds into visible rectangles.
    fragColor = texture(Sampler0, texCoord);
}

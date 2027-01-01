#version 330 core

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

uniform mat4 ProjMat;
uniform mat4 ModelViewMat;

out vec2 texCoord;
out float fade;
out float alongColumn;
out vec3 viewPos;

void main() {
    vec4 vp = ModelViewMat * vec4(Position, 1.0);
    texCoord = UV0;
    fade = Color.a;
    alongColumn = Color.r;
    viewPos = vp.xyz;
    gl_Position = ProjMat * vp;
}

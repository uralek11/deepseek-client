#version 330 core

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

uniform mat4 ProjMat;
uniform mat4 ModelViewMat;

out vec2 texCoord;
out vec4 vColor;

void main() {
    texCoord = UV0;
    vColor = Color;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}

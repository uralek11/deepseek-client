#version 330 core

layout(location = 0) in vec3 Position;

uniform mat4 ProjMat;
uniform mat4 ModelViewMat;

out vec2 texCoord;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = gl_Position.xy * 0.5 + 0.5;
}

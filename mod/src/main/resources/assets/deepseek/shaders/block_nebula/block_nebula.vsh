#version 330 core

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;

uniform mat4 ProjMat;
uniform mat4 ModelViewMat;

out vec2 vUV;

void main() {
    vUV = UV0;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}

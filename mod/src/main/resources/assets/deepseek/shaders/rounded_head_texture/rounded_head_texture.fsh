#version 330 core

uniform vec4 sizeData;
uniform vec4 params;
uniform vec4 uvRect;
uniform sampler2D Sampler0;

in vec2 texCoord;
out vec4 fragColor;

float sdf(vec2 p, vec2 b, float r) {
    return length(max(abs(p) - b, 0.0)) - r;
}

void main() {
    vec2 size = sizeData.xy;
    float radius = params.x;
    float hurt = params.y;
    float alpha = params.z;

    vec2 pixel = texCoord * size;
    vec2 centre = size * 0.5;
    float roundMask = 1.0 - smoothstep(0.0, 1.0, sdf(centre - pixel, centre - radius - 1.0, radius));

    vec4 baseSkin = texture(Sampler0, vec2(
        mix(uvRect.x, uvRect.z, texCoord.x),
        mix(uvRect.y, uvRect.w, texCoord.y)
    ));

    vec3 finalColor = baseSkin.rgb;
    float finalAlpha = baseSkin.a;

    finalColor = mix(finalColor, vec3(1.0, 0.0, 0.0), hurt);
    finalAlpha = finalAlpha * roundMask * alpha;

    fragColor = vec4(finalColor, finalAlpha);
}

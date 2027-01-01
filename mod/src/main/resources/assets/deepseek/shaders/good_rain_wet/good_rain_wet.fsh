#version 330 core

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform mat4 InvProj;
uniform mat4 InvView;
uniform mat4 WorldView;
uniform mat4 WorldProj;
uniform vec3 cameraPosition;
uniform vec3 fogColor;
uniform vec2 resolution;
uniform float time;
uniform float wetness;
uniform float visibility;

in vec2 texCoord;
out vec4 fragColor;

float saturate(float value) {
    return clamp(value, 0.0, 1.0);
}

float hash12(vec2 point) {
    vec3 p = fract(vec3(point.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

float valueNoise(vec2 point) {
    vec2 cell = floor(point);
    vec2 local = fract(point);
    local = local * local * (3.0 - 2.0 * local);
    float a = hash12(cell);
    float b = hash12(cell + vec2(1.0, 0.0));
    float c = hash12(cell + vec2(0.0, 1.0));
    float d = hash12(cell + vec2(1.0, 1.0));
    return mix(mix(a, b, local.x), mix(c, d, local.x), local.y);
}

float wetNoise(vec2 point) {
    float value = valueNoise(point) * 0.58;
    value += valueNoise(point * 2.07 + 17.3) * 0.29;
    value += valueNoise(point * 4.11 - 9.7) * 0.13;
    return value;
}

vec2 rainWaveGradient(vec2 point, float animationTime) {
    float waveA = point.x * 4.7 + point.y * 1.3 + animationTime * 2.0;
    float waveB = point.x * -1.9 + point.y * 5.1 - animationTime * 1.7;
    float waveC = (point.x + point.y) * 3.2 + animationTime * 1.15;
    return vec2(
        cos(waveA) * 4.7 - cos(waveB) * 1.9 + cos(waveC) * 3.2,
        cos(waveA) * 1.3 + cos(waveB) * 5.1 + cos(waveC) * 3.2
    ) * 0.22;
}

vec3 viewPosition(vec2 uv, float depth) {
    // 26.2 uses zero-to-one clip depth with reversed Z.
    vec4 clip = vec4(uv * 2.0 - 1.0, depth, 1.0);
    vec4 view = InvProj * clip;
    return view.xyz / view.w;
}

vec2 screenPosition(vec3 viewPos) {
    vec4 clip = WorldProj * vec4(viewPos, 1.0);
    return clip.xy / clip.w * 0.5 + 0.5;
}

vec3 reconstructedNormal(vec3 viewPos, vec3 viewDir) {
    vec3 dx = dFdx(viewPos);
    vec3 dy = dFdy(viewPos);
    vec3 normal = normalize(cross(dx, dy));
    return dot(normal, -viewDir) < 0.0 ? -normal : normal;
}

vec3 skyReflection(vec3 worldRay) {
    float horizon = pow(saturate(worldRay.y * 0.5 + 0.5), 0.65);
    vec3 horizonColor = fogColor * 0.72 + vec3(0.025, 0.035, 0.050);
    vec3 zenithColor = fogColor * 0.30 + vec3(0.105, 0.135, 0.180);
    return mix(horizonColor, zenithColor, horizon);
}

vec4 traceReflection(vec3 origin, vec3 direction) {
    if (direction.z >= -0.015) {
        return vec4(0.0);
    }

    float travel = 0.12;
    float previousTravel = travel;
    float previousDifference = -1.0;
    bool hasPreviousSample = false;
    vec2 hitUv = vec2(-1.0);
    float hitTravel = 0.0;
    float hitAccuracy = 0.0;

    for (int stepIndex = 0; stepIndex < 48; stepIndex++) {
        vec3 rayPosition = origin + direction * travel;
        vec2 uv = screenPosition(rayPosition);
        if (uv.x <= 0.002 || uv.y <= 0.002 || uv.x >= 0.998 || uv.y >= 0.998) {
            break;
        }

        float sampleDepth = texture(Sampler1, uv).r;
        if (sampleDepth > 0.000001) {
            vec3 scenePosition = viewPosition(uv, sampleDepth);
            float difference = scenePosition.z - rayPosition.z;
            if (travel > 0.28 && hasPreviousSample
                    && previousDifference <= 0.0 && difference > 0.0) {
                float low = previousTravel;
                float high = travel;
                vec2 refinedUv = uv;
                float refinedDifference = difference;

                for (int refinement = 0; refinement < 6; refinement++) {
                    float middle = (low + high) * 0.5;
                    vec3 middlePosition = origin + direction * middle;
                    vec2 middleUv = screenPosition(middlePosition);
                    float middleDepth = texture(Sampler1, middleUv).r;

                    if (middleDepth <= 0.000001) {
                        low = middle;
                        continue;
                    }

                    vec3 middleScene = viewPosition(middleUv, middleDepth);
                    float middleDifference = middleScene.z - middlePosition.z;
                    if (middleDifference > 0.0) {
                        high = middle;
                        refinedUv = middleUv;
                        refinedDifference = middleDifference;
                    } else {
                        low = middle;
                    }
                }

                float thickness = 0.10 + high * 0.018;
                if (refinedDifference < thickness) {
                    hitUv = refinedUv;
                    hitTravel = high;
                    hitAccuracy = 1.0 - refinedDifference / thickness;
                    break;
                }
            }

            previousDifference = difference;
            hasPreviousSample = true;
        } else {
            previousDifference = -1.0;
            hasPreviousSample = true;
        }

        previousTravel = travel;
        travel += 0.055 + travel * 0.075;
    }

    if (hitUv.x < 0.0) {
        return vec4(0.0);
    }

    vec2 pixel = 1.0 / max(resolution, vec2(1.0));
    vec3 reflected = texture(Sampler0, hitUv).rgb * 0.40;
    reflected += texture(Sampler0, hitUv + vec2(pixel.x, 0.0) * 2.0).rgb * 0.15;
    reflected += texture(Sampler0, hitUv - vec2(pixel.x, 0.0) * 2.0).rgb * 0.15;
    reflected += texture(Sampler0, hitUv + vec2(0.0, pixel.y) * 2.0).rgb * 0.15;
    reflected += texture(Sampler0, hitUv - vec2(0.0, pixel.y) * 2.0).rgb * 0.15;

    vec2 edge = smoothstep(vec2(0.0), vec2(0.08), hitUv)
              * smoothstep(vec2(0.0), vec2(0.08), vec2(1.0) - hitUv);
    float distanceConfidence = 1.0 - smoothstep(18.0, 58.0, hitTravel);
    float directionConfidence = smoothstep(0.02, 0.20, -direction.z);
    float confidence = edge.x * edge.y * distanceConfidence * directionConfidence;
    confidence *= mix(0.65, 1.0, hitAccuracy) * 0.90;
    return vec4(reflected, confidence);
}

void main() {
    vec4 source = texture(Sampler0, texCoord);
    float depth = texture(Sampler1, texCoord).r;
    if (depth <= 0.000001 || wetness <= 0.001 || visibility <= 0.001) {
        fragColor = source;
        return;
    }

    vec3 viewPos = viewPosition(texCoord, depth);
    vec3 viewDir = normalize(viewPos);
    vec3 geometricNormal = reconstructedNormal(viewPos, viewDir);
    vec3 worldNormal = normalize(mat3(InvView) * geometricNormal);

    float upward = smoothstep(0.42, 0.86, worldNormal.y);
    float edgeSafety = smoothstep(0.02, 0.16, abs(dot(geometricNormal, -viewDir)));
    float distanceFade = 1.0 - smoothstep(72.0, 150.0, length(viewPos));
    float wet = saturate(wetness * visibility) * upward * edgeSafety * distanceFade;
    if (wet <= 0.002) {
        fragColor = source;
        return;
    }

    vec3 worldPos = cameraPosition + mat3(InvView) * viewPos;
    float broadWetness = wetNoise(worldPos.xz * 0.34);
    float fineWetness = valueNoise(worldPos.xz * 1.8 + 31.0);
    float waterFilm = smoothstep(0.22, 0.78, broadWetness * 0.78 + fineWetness * 0.22);
    wet *= mix(0.62, 1.0, waterFilm);

    float waterLike = smoothstep(0.015, 0.15, source.b - source.r)
                    * smoothstep(-0.035, 0.10, source.b - source.g)
                    * upward;
    vec3 filmNormal = normalize(mix(worldNormal, vec3(0.0, 1.0, 0.0), wet * 0.56));
    vec2 waveGradient = rainWaveGradient(worldPos.xz, time);
    float waveStrength = wet * mix(0.005, 0.017, waterLike);
    vec3 wetWorldNormal = normalize(filmNormal + vec3(-waveGradient.x * waveStrength, 0.0, -waveGradient.y * waveStrength));
    vec3 wetViewNormal = normalize(mat3(WorldView) * wetWorldNormal);

    vec3 reflectedView = normalize(reflect(viewDir, wetViewNormal));
    vec3 reflectedWorld = normalize(mat3(InvView) * reflectedView);
    vec4 screenReflection = traceReflection(viewPos + wetViewNormal * 0.035, reflectedView);
    vec3 reflection = mix(skyReflection(reflectedWorld), screenReflection.rgb, screenReflection.a);

    float nDotV = saturate(dot(wetViewNormal, -viewDir));
    float fresnel = 0.035 + 0.965 * pow(1.0 - nDotV, 5.0);
    float reflectionStrength = wet * mix(0.20, 0.66, fresnel) * mix(1.0, 1.28, waterLike);

    vec3 darkened = source.rgb * (1.0 - wet * mix(0.18, 0.25, waterLike));
    darkened *= mix(vec3(1.0), fogColor * 0.32 + vec3(0.67), wet * 0.08);
    vec3 color = mix(darkened, reflection, reflectionStrength);
    color = mix(color, reflection, waterLike * wet * 0.12);
    vec3 deepWaterTint = fogColor * 0.28 + vec3(0.035, 0.065, 0.105);
    color = mix(color, deepWaterTint, waterLike * wet * 0.055);

    fragColor = vec4(color, source.a);
}

#version 150

uniform vec4 color1;
uniform vec4 color2;
uniform vec4 color3;
uniform vec4 color4;

uniform vec2 uSize;
uniform vec2 uLocation;
uniform float radius;
uniform float glowSize;
uniform float glowAlpha;
uniform float blendStrength;

out vec4 fragColor;

float roundedRectangle(vec2 point, vec2 size, float cornerRadius) {
    vec2 q = abs(point) - size + cornerRadius;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - cornerRadius;
}

vec3 createGradient(vec2 pos, vec3 c1, vec3 c2, vec3 c3, vec3 c4) {
    vec3 horizTop = mix(c1, c2, pos.x);
    vec3 horizBottom = mix(c3, c4, pos.x);
    return mix(horizTop, horizBottom, pos.y);
}

float noise(vec2 coord) {
    return fract(sin(dot(coord, vec2(12.9898, 78.233))) * 43758.5453) * 0.005;
}

void main() {
    vec2 normalizedPos = (gl_FragCoord.xy - uLocation) / uSize;
    vec2 center = gl_FragCoord.xy - uLocation - (uSize / 2.0);

    float distance = roundedRectangle(center, uSize / 2.0, radius);

    // Main shape and glow calculations
    float shape = smoothstep(1.0, -1.0, distance);
    float outerGlow = smoothstep(glowSize, -2.0, abs(distance));

    vec3 gradientColor = createGradient(
    normalizedPos,
    color1.rgb,
    color2.rgb,
    color3.rgb,
    color4.rgb
    );

    vec3 finalColor = gradientColor + noise(normalizedPos);

    // Inner glow/shadow effect
    float innerGlow = 1.0 - smoothstep(-radius * 0.5, radius * 0.25, distance);
    finalColor = mix(
    finalColor,
    finalColor * blendStrength,
    innerGlow
    );

    // Combine shape and glow
    float alpha = shape;
    if (distance > 0.0) {
        alpha = outerGlow * glowAlpha * 0.5; // Outer glow
    }

    fragColor = vec4(finalColor, alpha * glowAlpha);
}
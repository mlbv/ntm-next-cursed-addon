#version 330
uniform sampler2D InSampler;
layout(std140) uniform TomPostParameters { vec4 Color; vec4 Uv; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    fragColor = texture(InSampler, vec2(texCoord.x, 1. - texCoord.y) * Uv.xy + Uv.zw) * Color;
}

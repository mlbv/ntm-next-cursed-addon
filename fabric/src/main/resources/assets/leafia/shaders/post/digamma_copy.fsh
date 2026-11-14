#version 330
uniform sampler2D InSampler;
layout(std140) uniform DigammaPostParameters { vec4 Values; vec4 Uv; };
in vec2 texCoord;
out vec4 fragColor;
void main() { fragColor=texture(InSampler,texCoord); }

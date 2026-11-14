#version 330
uniform sampler2D InSampler;
layout(std140) uniform PWRFrameRect { vec4 Rect; vec4 Mip; };
in vec2 texCoord;
out vec4 fragColor;
void main() { fragColor=textureLod(InSampler,Rect.xy+texCoord*Rect.zw,Mip.x); }

#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(std140) uniform PWRFrameRect { vec4 Rect; vec4 Mip; };
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() { fragColor=textureLod(InSampler,Rect.xy+texCoord*Rect.zw,Mip.x); }

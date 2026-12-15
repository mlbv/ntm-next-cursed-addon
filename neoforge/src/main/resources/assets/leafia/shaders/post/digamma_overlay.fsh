#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(std140) uniform DigammaPostParameters { vec4 Values; vec4 Uv; };
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
    vec4 sampleColor=Values.y>0.5?vec4(1.):texture(InSampler,vec2(texCoord.x,1.-texCoord.y)*Uv.xy+vec2(0.,Uv.z));
    fragColor=sampleColor*vec4(1.,1.,1.,Values.x);
}

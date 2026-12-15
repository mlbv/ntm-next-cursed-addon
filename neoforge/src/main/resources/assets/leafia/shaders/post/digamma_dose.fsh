#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(std140) uniform DigammaPostParameters { vec4 Values; vec4 Uv; };
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
    vec4 diffuseColor=texture(InSampler,texCoord);
    float avg=(diffuseColor.r+diffuseColor.g+diffuseColor.b)/3.;
    float red=240./255.;
    vec4 desatColor=vec4(avg,avg*red,avg*red,diffuseColor.a);
    vec4 mixColor=mix(diffuseColor,desatColor,Values.x*0.95);
    fragColor=vec4(clamp((Values.x+1.)*(mixColor.rgb-0.5)+0.5,0.,1.),mixColor.a);
}

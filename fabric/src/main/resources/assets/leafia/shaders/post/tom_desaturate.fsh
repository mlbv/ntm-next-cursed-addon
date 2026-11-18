#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(std140) uniform TomPostParameters { vec4 Color; vec4 Uv; };
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
    vec4 diffuse = texture(InSampler, texCoord);
    float average = (diffuse.r + diffuse.g + diffuse.b) / 3.;
    fragColor = mix(diffuse, vec4(average, average, average, diffuse.a), Color.x);
}

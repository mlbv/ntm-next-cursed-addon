#version 330
uniform sampler2D InSampler;
layout(std140) uniform TomPostParameters { vec4 Color; vec4 Uv; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec4 diffuse = texture(InSampler, texCoord);
    float average = (diffuse.r + diffuse.g + diffuse.b) / 3.;
    fragColor = mix(diffuse, vec4(average, average, average, diffuse.a), Color.x);
}

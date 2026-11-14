#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
in vec3 Position;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
uniform sampler2D Sampler2;
out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec2 texCoord0;
out vec4 lightMapColor;
flat out float heatOpacity;
void main() {
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);
    sphericalVertexDistance=fog_spherical_distance(Position);
    cylindricalVertexDistance=fog_cylindrical_distance(Position);
    texCoord0=UV0;
    lightMapColor=sample_lightmap(Sampler2,UV2);
    heatOpacity=uintBitsToFloat((uint(UV1.x)&65535u)|((uint(UV1.y)&65535u)<<16u));
}

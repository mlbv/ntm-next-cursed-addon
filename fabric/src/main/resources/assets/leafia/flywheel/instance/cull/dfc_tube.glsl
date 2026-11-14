#include "flywheel:util/matrix.glsl"
void flw_transformBoundingSphere(in FlwInstance i, inout vec3 center, inout float radius) {
    center=vec3(0.0,0.0,-i.parameters.x*0.5);
    radius=abs(i.parameters.x)*0.5+max(abs(i.parameters.y),abs(i.parameters.z));
    transformBoundingSphere(i.pose, center, radius);
}

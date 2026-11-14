#include "flywheel:util/matrix.glsl"
void flw_transformBoundingSphere(in FlwInstance i, inout vec3 center, inout float radius) {
    center = (i.pointA + i.pointB) * 0.5;
    radius = length(i.pointB - i.pointA) * 0.5 + abs(i.thickness) * 1.415 + 1.0;
    transformBoundingSphere(i.pose, center, radius);
}

void flw_instanceVertex(in FlwInstance i) {
    flw_vertexPos = i.pose * flw_vertexPos;
    flw_vertexNormal = normalize(transpose(inverse(mat3(i.pose))) * flw_vertexNormal);
    flw_vertexColor *= i.color;
}

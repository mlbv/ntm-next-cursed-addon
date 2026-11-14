void flw_instanceVertex(in FlwInstance i) {
    float ratio = flw_vertexPos.z;
    float radius = mix(i.parameters.y, i.parameters.z, sqrt(ratio));
    flw_vertexPos = i.pose * vec4(flw_vertexPos.xy * radius, -i.parameters.x * ratio, 1.0);
    flw_vertexTexCoord.y += i.parameters.w;
}

void flw_instanceVertex(in FlwInstance i) {
    flw_vertexPos = i.pose * flw_vertexPos;
    flw_vertexColor.rgb *= mix(vec3(1.0), i.color.rgb, flw_vertexTexCoord.x);
    flw_vertexTexCoord = vec2(0.0);
}

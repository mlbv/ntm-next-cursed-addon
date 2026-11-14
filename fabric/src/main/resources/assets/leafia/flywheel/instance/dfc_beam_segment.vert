void flw_instanceVertex(in FlwInstance i) {
    vec3 point = mix(i.pointA, i.pointB, flw_vertexPos.y);
    point.xz += flw_vertexPos.xz * (i.thickness / flw_vertexTexCoord.y);
    flw_vertexPos = i.pose * vec4(point, 1.0);
    flw_vertexColor.rgb *= floor(mix(round(i.innerColor.rgb * 255.0), round(i.outerColor.rgb * 255.0), flw_vertexTexCoord.x)) / 255.0;
    flw_vertexColor.a *= i.outerColor.a;
    flw_vertexTexCoord = vec2(0.0);
}

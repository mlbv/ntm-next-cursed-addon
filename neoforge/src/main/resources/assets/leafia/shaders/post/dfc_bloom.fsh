#version 330

uniform sampler2D InSampler;
layout(std140) uniform DfcPostParameters { vec4 Values; };

in vec2 texCoord;
out vec4 fragColor;

#define Intensity Values.x
const float Exponent = 0.2;
const float Brightness = 12.5;

void main(){
    vec4 diffuseColor = texture(InSampler, texCoord);
    vec2 center = vec2(0.5,0.5);
    vec3 outCol = vec3(diffuseColor.rgb);
    int SampleCount = int(128.*Exponent);
    if (Intensity > 0.) {
        float SampleCountF = float(SampleCount);
        for (int i = 1; i <= SampleCount; i++) {
            float iF = float(i);
            vec2 pos = (texCoord-center)*pow(iF/SampleCountF,Exponent)+center;
            vec4 col = texture(InSampler,vec2(clamp(pos.x,0.,1.),clamp(pos.y,0.,1.)));
            outCol = outCol + vec3(col.rgb)*Intensity;
        }
        outCol = outCol/(SampleCountF*Intensity+1.)*((Brightness-1.)*Intensity+1.);
    }
    fragColor = vec4(outCol,diffuseColor.a);
}

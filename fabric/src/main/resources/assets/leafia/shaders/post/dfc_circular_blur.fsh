#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(std140) uniform DfcPostParameters { vec4 Values; };

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

#define InSize Values.zw
#define Size Values.y

void main(){
	float ratio = InSize.y/InSize.x;
    vec4 diffuseColor = texture(InSampler, texCoord);

	float Increment = max(Size/10.,0.0001); // anti-freeze
	vec3 mixColor = vec3(0.0,0.0,0.0);
	float laid = 0.;
	for (float d = 0.; d <= Size; d+=Increment) {
		int divisions = int(floor(3.+Size*64.));//int(floor(pow(d*2.,0.75)*(128.*pow(Size,0.9))))+1;
		for (int i = 0; i < divisions; i++) {
			float theta = 6.28318*(float(i)/float(divisions));
			vec2 surroundingCoord = texCoord+vec2(cos(theta)*d*ratio,sin(theta)*d);
			if (surroundingCoord.x < 0.) continue;
			if (surroundingCoord.x > 1.) continue;
			if (surroundingCoord.y < 0.) continue;
			if (surroundingCoord.y > 1.) continue;
			vec4 surroundingColor = texture(InSampler,surroundingCoord);
			laid++;
			mixColor += vec3(surroundingColor.rgb);
		}
	}

    fragColor = vec4(mixColor.r/laid,mixColor.g/laid,mixColor.b/laid,diffuseColor.a);
}

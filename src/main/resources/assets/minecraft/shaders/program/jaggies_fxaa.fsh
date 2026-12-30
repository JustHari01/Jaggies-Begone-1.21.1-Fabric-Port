#version 150
uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
in vec2 texCoord;
out vec4 fragColor;

vec3 sampleAt(vec2 delta) {
    return texture(DiffuseSampler, clamp(texCoord + delta / OutSize, 0.5 / OutSize, 1.0 - 0.5 / OutSize)).rgb;
}
float luma(vec3 c) { return dot(c,vec3(0.299,0.587,0.114)); }

void main() {
    vec3 center = sampleAt(vec2(0));
    float m = luma(center);
    float a = luma(sampleAt(vec2(-1,-1)));
    float b = luma(sampleAt(vec2( 1,-1)));
    float c = luma(sampleAt(vec2(-1, 1)));
    float d = luma(sampleAt(vec2( 1, 1)));
    float lo = min(m,min(min(a,b),min(c,d)));
    float hi = max(m,max(max(a,b),max(c,d)));
    if (hi-lo < max(0.04,hi*0.125)) {
        fragColor = vec4(center,1.0);
        return;
    }
    vec2 tangent = vec2(c+d-a-b, a+c-b-d);
    float norm = max(abs(tangent.x),abs(tangent.y));
    tangent /= max(norm,0.001);
    vec3 nearPair = (sampleAt(tangent*0.5)+sampleAt(-tangent*0.5))*0.5;
    vec3 smoothEdge = (nearPair*2.0+sampleAt(tangent*1.5)+sampleAt(-tangent*1.5))*0.25;
    float y = luma(smoothEdge);
    fragColor = vec4((y < lo || y > hi) ? nearPair : smoothEdge,1.0);
}

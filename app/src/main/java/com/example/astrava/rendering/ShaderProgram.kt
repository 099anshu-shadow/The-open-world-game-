package com.example.astrava.rendering

import android.opengl.GLES30
import android.util.Log

class ShaderProgram(vertexSrc: String, fragmentSrc: String) {
    val id: Int

    init {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSrc)
        val program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vs)
        GLES30.glAttachShader(program, fs)
        GLES30.glLinkProgram(program)
        val linkStatus = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(program)
            GLES30.glDeleteProgram(program)
            throw RuntimeException("Shader link error: $log")
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        id = program
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            Log.e("ShaderProgram", "Compile failed: $log")
            GLES30.glDeleteShader(shader)
            throw RuntimeException("Shader compile error: $log")
        }
        return shader
    }

    fun uniform(name: String): Int = GLES30.glGetUniformLocation(id, name)

    fun release() {
        GLES30.glDeleteProgram(id)
    }

    companion object {
        const val SHADOW_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPos;
uniform mat4 uLightMVP;
void main() {
    gl_Position = uLightMVP * vec4(aPos, 1.0);
}
"""

        const val SHADOW_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
void main() {
    // Depth-only pass
}
"""

        const val CEL_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec3 aColor;

uniform mat4 uMVP;
uniform mat4 uModel;
uniform mat4 uLightVP;
uniform mat3 uNormalMat;
uniform float uWindTime;
uniform float uWindStrength;

out vec3 vNormal;
out vec3 vColor;
out vec3 vWorldPos;
out vec4 vShadowCoord;
out float vLocalY;

void main() {
    vec3 pos = aPos;
    if (uWindStrength > 0.001) {
        float hMask = clamp((pos.y + 0.1) * 0.75, 0.0, 1.4);
        float sway = sin(uWindTime * 2.1 + pos.x * 1.7 + uModel[3][0] * 0.35 + uModel[3][2] * 0.25);
        pos.x += sway * uWindStrength * hMask;
        pos.z += cos(uWindTime * 1.7 + pos.z * 1.4 + uModel[3][2] * 0.3) * uWindStrength * 0.45 * hMask;
    }
    vec4 wp = uModel * vec4(pos, 1.0);
    vWorldPos = wp.xyz;
    vShadowCoord = uLightVP * wp;
    vNormal = normalize(uNormalMat * aNormal);
    vColor = aColor;
    vLocalY = aPos.y;
    gl_Position = uMVP * vec4(pos, 1.0);
}
"""

        const val CEL_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
in vec3 vNormal;
in vec3 vColor;
in vec3 vWorldPos;
in vec4 vShadowCoord;
in float vLocalY;

uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform float uAmbient;
uniform vec3 uTint;
uniform vec3 uEmissive;
uniform float uHitFlash;
uniform float uSpecular;
uniform vec3 uCamPos;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform float uAlpha;
uniform float uShadowEnabled;
uniform float uShadowTexelSize;
uniform sampler2D uShadowMap;

out vec4 fragColor;

float computeShadow(vec3 n, vec3 l) {
    if (uShadowEnabled < 0.5) return 1.0;
    vec3 proj = vShadowCoord.xyz / max(vShadowCoord.w, 0.0001);
    proj = proj * 0.5 + 0.5;
    if (proj.x < 0.02 || proj.x > 0.98 || proj.y < 0.02 || proj.y > 0.98 || proj.z > 0.995) {
        return 1.0;
    }
    float bias = max(0.0038 * (1.0 - max(dot(n, l), 0.0)), 0.0018);
    float sum = 0.0;
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            float d = texture(uShadowMap, proj.xy + vec2(float(x), float(y)) * uShadowTexelSize).r;
            sum += (proj.z - bias > d) ? 0.54 : 1.0;
        }
    }
    return sum / 9.0;
}

void main() {
    vec3 n = normalize(vNormal);
    vec3 l = normalize(uSunDir);
    float shadow = computeShadow(n, l);
    float ndl = dot(n, l) * 0.5 + 0.5;

    // Smooth multi-band anime cel shading ramp
    float band1 = smoothstep(0.40, 0.46, ndl) * shadow;
    float band2 = smoothstep(0.68, 0.75, ndl) * shadow;
    float cel = 0.42 + band1 * 0.32 + band2 * 0.26;

    // Warm sunlit highlight & cool blue-violet anime shadow shift
    vec3 shadowTint = vec3(0.70, 0.76, 0.98);
    vec3 shadeColor = mix(shadowTint, uSunColor, band1);

    vec3 v = normalize(uCamPos - vWorldPos);
    vec3 h = normalize(l + v);
    float spec = pow(max(dot(n, h), 0.0), 32.0);
    float animeSpec = smoothstep(0.32, 0.42, spec) * uSpecular * 0.52 * shadow;

    float fresnel = pow(1.0 - max(dot(n, v), 0.0), 2.8);
    float rim = smoothstep(0.38, 0.78, fresnel) * 0.34;
    float hemi = clamp(n.y * 0.5 + 0.5, 0.0, 1.0);
    vec3 ambientFill = mix(shadowTint * 0.65, vec3(1.02, 1.00, 0.96), hemi) * uAmbient;

    // Lightweight procedural surface micro-detail (breaks up flat vertex color bands without bitmap bloat)
    float nFlat = sin(vWorldPos.x * 2.1 + cos(vWorldPos.z * 1.9)) * cos(vWorldPos.z * 2.4 - sin(vWorldPos.x * 1.7));
    float nFine = sin(vWorldPos.x * 7.3 + vWorldPos.y * 5.2) * cos(vWorldPos.z * 6.8 - vWorldPos.y * 4.1);
    float micro = 1.0 + (nFlat * 0.045 + nFine * 0.025) * mix(0.45, 1.0, hemi);
    vec3 base = vColor * uTint * micro;
    vec3 lit = base * (ambientFill + (1.0 - uAmbient * 0.46) * cel * shadeColor)
        + animeSpec * uSunColor
        + rim * mix(uFogColor, uSunColor, 0.65)
        + uEmissive;
    lit = mix(lit, vec3(1.0, 0.97, 0.92), uHitFlash);

    float dist = length(uCamPos - vWorldPos);
    float fogFactor = clamp(1.0 - exp(-uFogDensity * dist * dist * 0.052), 0.0, 0.86);
    vec3 finalRgb = mix(lit, uFogColor, fogFactor);
    fragColor = vec4(finalRgb, uAlpha);
}
"""

        const val WATER_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec3 aColor;

uniform mat4 uMVP;
uniform mat4 uModel;
uniform float uTime;
uniform float uIsWaterfall;

out vec3 vWorldPos;
out vec2 vUv;
out float vWave;

void main() {
    vec3 pos = aPos;
    float wave = 0.0;
    if (uIsWaterfall < 0.5) {
        wave = sin(pos.x * 1.45 + uTime * 2.2) * 0.06
             + cos(pos.z * 1.15 - uTime * 1.85) * 0.05
             + sin((pos.x + pos.z) * 0.9 + uTime * 1.4) * 0.03;
        pos.y += wave;
    }
    vec4 wp = uModel * vec4(pos, 1.0);
    vWorldPos = wp.xyz;
    vUv = vec2(aPos.x, aPos.z + aPos.y);
    vWave = wave;
    gl_Position = uMVP * vec4(pos, 1.0);
}
"""

        const val WATER_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
in vec3 vWorldPos;
in vec2 vUv;
in float vWave;

uniform float uTime;
uniform float uIsWaterfall;
uniform vec3 uShallowColor;
uniform vec3 uDeepColor;
uniform vec3 uSkyTint;
uniform vec3 uCamPos;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform float uAlpha;

out vec4 fragColor;

void main() {
    vec3 v = normalize(uCamPos - vWorldPos);
    float fresnel = pow(1.0 - max(v.y, 0.0), 3.0);

    vec3 col;
    float alpha = uAlpha;
    if (uIsWaterfall > 0.5) {
        float flow = vUv.y * 2.1 + uTime * 3.8;
        float streak1 = sin(vUv.x * 5.2 + sin(flow) * 0.5) * 0.5 + 0.5;
        float streak2 = sin(vUv.x * 9.0 - uTime * 1.2 + flow * 0.85) * 0.5 + 0.5;
        float foam = smoothstep(0.62, 0.92, streak1 * 0.65 + streak2 * 0.35);
        col = mix(uDeepColor, uShallowColor, 0.45 + 0.35 * streak1);
        col = mix(col, vec3(0.95, 0.99, 1.0), foam * 0.72);
        alpha = clamp(0.65 + foam * 0.28, 0.0, 0.94);
    } else {
        float r1 = sin(vWorldPos.x * 1.8 + uTime * 2.3 + cos(vWorldPos.z * 1.2));
        float r2 = cos(vWorldPos.z * 2.1 - uTime * 1.9 + sin(vWorldPos.x * 1.4));
        float ripple = (r1 + r2) * 0.25 + 0.5;
        float crest = smoothstep(0.74, 0.93, ripple + vWave * 2.4);
        // Subtle sunlit specular sparkle on water crests
        float glint = pow(max(sin(vWorldPos.x * 3.4 + uTime * 2.8) * cos(vWorldPos.z * 3.1 - uTime * 2.2), 0.0), 10.0);
        // Soft shoreline depth fade near river channel edges
        float shoreBand = smoothstep(0.0, 6.5, abs(vWorldPos.x) * 0.42);
        col = mix(uShallowColor, uDeepColor, clamp(shoreBand * 0.72, 0.0, 1.0));
        col = mix(col, uSkyTint, clamp(fresnel * 0.55, 0.0, 0.65));
        col = mix(col, vec3(0.96, 0.99, 1.0), clamp(crest * 0.65 + glint * 0.48, 0.0, 0.9));
        alpha = clamp(mix(uAlpha * 0.72, uAlpha, shoreBand), 0.42, 0.92);
    }

    float dist = length(uCamPos - vWorldPos);
    float fogFactor = clamp(1.0 - exp(-uFogDensity * dist * dist * 0.048), 0.0, 0.85);
    col = mix(col, uFogColor, fogFactor);
    fragColor = vec4(col, alpha);
}
"""

        const val GLOW_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPos;
uniform mat4 uMVP;
void main() {
    gl_Position = uMVP * vec4(aPos, 1.0);
}
"""

        const val GLOW_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
uniform vec4 uColor;
out vec4 fragColor;
void main() {
    fragColor = uColor;
}
"""

        const val SKY_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec2 aPos;
out vec2 vUv;
void main() {
    vUv = aPos * 0.5 + 0.5;
    gl_Position = vec4(aPos, 0.999, 1.0);
}
"""

        const val SKY_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
in vec2 vUv;
uniform vec3 uZenith;
uniform vec3 uHorizon;
uniform float uBrightness;
uniform float uTime;
uniform float uStarAmount;
uniform float uCloudAmount;
out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float cloudNoise(vec2 uv) {
    float n = sin(uv.x * 2.1 + cos(uv.y * 1.4)) * 0.5;
    n += sin(uv.x * 4.7 - uv.y * 2.3) * 0.25;
    n += cos(uv.x * 8.3 + uv.y * 5.1) * 0.125;
    return n * 0.5 + 0.5;
}

void main() {
    float t = smoothstep(0.16, 0.94, vUv.y);
    vec3 sky = mix(uHorizon, uZenith, t) * uBrightness;

    float halo = exp(-pow(abs(vUv.y - 0.34) * 4.2, 2.0)) * 0.20;
    sky += vec3(halo * 1.12, halo * 0.96, halo * 0.82) * clamp(uBrightness, 0.45, 1.15);

    vec2 sunPos = vec2(0.72, 0.68);
    float dSun = length((vUv - sunPos) * vec2(1.4, 1.0));
    float sunGlow = exp(-dSun * 6.5) * 0.36 * uBrightness;
    float sunDisc = smoothstep(0.055, 0.036, dSun) * smoothstep(0.4, 0.9, uBrightness);
    sky += vec3(1.0, 0.94, 0.78) * (sunGlow + sunDisc * 0.85);

    if (uCloudAmount > 0.05 && vUv.y > 0.28) {
        vec2 cuv1 = vec2(vUv.x * 2.8 + uTime * 0.012, (vUv.y - 0.28) * 5.2);
        vec2 cuv2 = vec2(vUv.x * 4.4 + uTime * 0.020, (vUv.y - 0.35) * 6.6);
        float c1 = smoothstep(0.54, 0.78, cloudNoise(cuv1));
        float c2 = smoothstep(0.60, 0.84, cloudNoise(cuv2));
        float cMask = clamp(c1 * 0.65 + c2 * 0.45, 0.0, 1.0) * smoothstep(0.28, 0.44, vUv.y) * smoothstep(1.0, 0.78, vUv.y);
        vec3 cloudCol = mix(uHorizon * 1.08, vec3(1.0, 0.98, 0.95), 0.65) * clamp(uBrightness * 1.15, 0.35, 1.05);
        sky = mix(sky, cloudCol, cMask * uCloudAmount * 0.58);
    }

    if (uStarAmount > 0.05 && vUv.y > 0.35) {
        vec2 grid = floor(vUv * vec2(90.0, 56.0));
        float h = hash21(grid);
        if (h > 0.986) {
            float twinkle = 0.55 + 0.45 * sin(uTime * 3.0 + h * 80.0);
            sky += vec3(0.88, 0.92, 1.0) * twinkle * uStarAmount * smoothstep(0.35, 0.7, vUv.y) * 0.95;
        }
    }

    fragColor = vec4(sky, 1.0);
}
"""

        const val POST_FX_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec2 aPos;
out vec2 vUv;
void main() {
    vUv = aPos * 0.5 + 0.5;
    gl_Position = vec4(aPos, 0.0, 1.0);
}
"""

        /**
         * Single-pass mobile-friendly bloom + anime color grading + subtle vignette.
         */
        const val POST_FX_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
in vec2 vUv;
uniform sampler2D uSceneTex;
uniform vec2 uTexelSize;
uniform float uBloomStrength;
out vec4 fragColor;

vec3 brightPass(vec3 c) {
    float lum = dot(c, vec3(0.299, 0.587, 0.114));
    float w = smoothstep(0.72, 1.08, lum);
    return c * w;
}

void main() {
    vec3 base = texture(uSceneTex, vUv).rgb;
    vec3 bloom = vec3(0.0);
    if (uBloomStrength > 0.01) {
        vec2 off = uTexelSize * 3.0;
        bloom += brightPass(texture(uSceneTex, vUv + vec2(off.x, 0.0)).rgb);
        bloom += brightPass(texture(uSceneTex, vUv - vec2(off.x, 0.0)).rgb);
        bloom += brightPass(texture(uSceneTex, vUv + vec2(0.0, off.y)).rgb);
        bloom += brightPass(texture(uSceneTex, vUv - vec2(0.0, off.y)).rgb);
        bloom += brightPass(texture(uSceneTex, vUv + off).rgb);
        bloom += brightPass(texture(uSceneTex, vUv - off).rgb);
        bloom *= (uBloomStrength / 6.0);
    }

    vec3 col = base + bloom;
    // Gentle anime contrast/saturation polish & soft edge vignette
    float luma = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(vec3(luma), col, 1.08);
    col = col / (col * 0.16 + 0.88);
    vec2 centered = vUv - 0.5;
    float vig = 1.0 - dot(centered, centered) * 0.28;
    fragColor = vec4(clamp(col * vig, 0.0, 1.0), 1.0);
}
"""
    }
}

package com.example.astrava.rendering

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.PropType
import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.models.WeatherType
import com.example.astrava.game.engine.GameEngine
import com.example.astrava.game.engine.RenderFrame
import com.example.astrava.game.engine.RenderVfx
import com.example.astrava.game.engine.VfxKind
import com.example.astrava.game.world.WorldManager
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

class AstravaRenderer(
    private val engine: GameEngine,
    private val worldSampler: WorldManager = WorldManager(),
    private val onGlError: (String) -> Unit
) : GLSurfaceView.Renderer {

    private var celShader: ShaderProgram? = null
    private var waterShader: ShaderProgram? = null
    private var glowShader: ShaderProgram? = null
    private var skyShader: ShaderProgram? = null
    private var shadowShader: ShaderProgram? = null
    private var postFxShader: ShaderProgram? = null

    private lateinit var boxMesh: MeshData
    private lateinit var cylMesh: MeshData
    private lateinit var coneMesh: MeshData
    private lateinit var crystalMesh: MeshData
    private lateinit var hexShardMesh: MeshData
    private lateinit var frostSpikeMesh: MeshData
    private lateinit var lightningMesh: MeshData
    private lateinit var cloudBankMesh: MeshData
    private lateinit var ringMesh: MeshData
    private lateinit var slashMesh: MeshData
    private lateinit var domeMesh: MeshData
    private lateinit var sphereMesh: MeshData
    private lateinit var limbMesh: MeshData
    private lateinit var bladeMesh: MeshData
    private lateinit var bowMesh: MeshData
    private lateinit var wingMesh: MeshData
    private lateinit var mountainRingMesh: MeshData
    private lateinit var waterPlaneMesh: MeshData
    private lateinit var waterfallMesh: MeshData
    private lateinit var grassMesh: MeshData
    private lateinit var flowerMesh: MeshData
    private lateinit var characterRigs: CharacterRigRenderer

    // Dedicated GPU quad VAO/VBO for Sky and Post-FX passes
    private var quadVao = 0
    private var quadVbo = 0

    // Shadow-map depth FBO
    private var shadowFbo = 0
    private var shadowTex = 0
    private var shadowSize = 0
    private var shadowReady = false

    // Offscreen post-FX FBO (Bloom + Anime grading)
    private var postFbo = 0
    private var postColorTex = 0
    private var postDepthRbo = 0
    private var postWidth = 0
    private var postHeight = 0
    private var postReady = false
    private var surfaceWidth = 0
    private var surfaceHeight = 0

    // Region streaming mesh cache
    private var cachedRegionId: RegionId? = null
    private var terrainMesh: MeshData? = null
    private var cachedSegments = -1

    // Pre-allocated matrices & frustum planes (6 planes * 4 floats)
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val lightProjMatrix = FloatArray(16)
    private val lightViewMatrix = FloatArray(16)
    private val lightVpMatrix = FloatArray(16)
    private val lightMvpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val normalMat = FloatArray(9)
    private val frustumPlanes = FloatArray(24)

    // Pre-allocated zero-churn particle pool
    private val maxParticles = 160
    private val pSeed = FloatArray(maxParticles) { it * 17.31f }
    private val pRadius = FloatArray(maxParticles) { 10f + (it % 7) * 2.8f }
    private val pSpeed = FloatArray(maxParticles) { 0.6f + (it % 5) * 0.28f }
    private val pHeightOffset = FloatArray(maxParticles) { (it * 3.7f) % 14f }
    private val pScale = FloatArray(maxParticles) { 0.08f + (it % 4) * 0.032f }

    // Frame telemetry counters
    private var frameDrawCalls = 0
    private var frameCulled = 0
    private var inShadowPass = false

    // Staged warm-up prevents first-frame stalls (>1000ms) during SurfaceSyncGroup startup sync
    private var warmupStage = 0
    private var worldMeshesReady = false
    private var worldShadersReady = false

    // Shadow shader uniform
    private var shLightMVP = 0

    // Cel shader uniforms
    private var uMVP = 0; private var uModel = 0; private var uLightVP = 0; private var uNormalMat = 0
    private var uSunDir = 0; private var uSunColor = 0; private var uAmbient = 0
    private var uTint = 0; private var uEmissive = 0; private var uHitFlash = 0
    private var uSpecular = 0; private var uWindTime = 0; private var uWindStrength = 0
    private var uCamPos = 0; private var uFogColor = 0; private var uFogDensity = 0; private var uAlpha = 0
    private var uShadowEnabled = 0; private var uShadowTexelSize = 0; private var uShadowMap = 0

    // Water shader uniforms
    private var wMVP = 0; private var wModel = 0; private var wTime = 0; private var wIsWaterfall = 0
    private var wShallow = 0; private var wDeep = 0; private var wSkyTint = 0
    private var wCamPos = 0; private var wFogColor = 0; private var wFogDensity = 0; private var wAlpha = 0

    // Glow, Sky & PostFX uniforms
    private var gMVP = 0; private var gColor = 0
    private var sZenith = 0; private var sHorizon = 0; private var sBrightness = 0
    private var sTime = 0; private var sStarAmount = 0; private var sCloudAmount = 0
    private var pfSceneTex = 0; private var pfTexelSize = 0; private var pfBloomStrength = 0

    private var lastFrameNs = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        try {
            GLES30.glEnable(GLES30.GL_DEPTH_TEST)
            GLES30.glDepthFunc(GLES30.GL_LEQUAL)
            GLES30.glDisable(GLES30.GL_CULL_FACE)
            GLES30.glEnable(GLES30.GL_BLEND)
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
            // Match AstravaObsidian (#0E1324) so the instant first clear swap has zero flash
            GLES30.glClearColor(0.055f, 0.075f, 0.141f, 1.0f)

            // Defer all shader compilation and GPU allocations to staged onDrawFrame ticks
            // so EGL context + first swap complete in a few milliseconds without stalling SurfaceSyncGroup.
            worldShadersReady = false
            worldMeshesReady = false
            warmupStage = 0
            cachedRegionId = null
            terrainMesh = null
            cachedSegments = -1
            shadowReady = false
            shadowSize = 0
            postReady = false
            postWidth = 0
            postHeight = 0
            lastFrameNs = System.nanoTime()
        } catch (t: Throwable) {
            onGlError(t.message ?: "OpenGL ES 3.0 initialization failed.")
        }
    }

    private fun initSkyResources() {
        skyShader = ShaderProgram(ShaderProgram.SKY_VERTEX_SHADER, ShaderProgram.SKY_FRAGMENT_SHADER)
        skyShader?.let {
            sZenith = it.uniform("uZenith"); sHorizon = it.uniform("uHorizon"); sBrightness = it.uniform("uBrightness")
            sTime = it.uniform("uTime"); sStarAmount = it.uniform("uStarAmount"); sCloudAmount = it.uniform("uCloudAmount")
        }
        createQuadVao()
    }

    private fun initCoreWorldShaders() {
        celShader = ShaderProgram(ShaderProgram.CEL_VERTEX_SHADER, ShaderProgram.CEL_FRAGMENT_SHADER)
        glowShader = ShaderProgram(ShaderProgram.GLOW_VERTEX_SHADER, ShaderProgram.GLOW_FRAGMENT_SHADER)

        celShader?.let {
            uMVP = it.uniform("uMVP"); uModel = it.uniform("uModel"); uLightVP = it.uniform("uLightVP")
            uNormalMat = it.uniform("uNormalMat")
            uSunDir = it.uniform("uSunDir"); uSunColor = it.uniform("uSunColor"); uAmbient = it.uniform("uAmbient")
            uTint = it.uniform("uTint"); uEmissive = it.uniform("uEmissive"); uHitFlash = it.uniform("uHitFlash")
            uSpecular = it.uniform("uSpecular"); uWindTime = it.uniform("uWindTime"); uWindStrength = it.uniform("uWindStrength")
            uCamPos = it.uniform("uCamPos"); uFogColor = it.uniform("uFogColor"); uFogDensity = it.uniform("uFogDensity")
            uAlpha = it.uniform("uAlpha")
            uShadowEnabled = it.uniform("uShadowEnabled")
            uShadowTexelSize = it.uniform("uShadowTexelSize")
            uShadowMap = it.uniform("uShadowMap")
        }
        glowShader?.let { gMVP = it.uniform("uMVP"); gColor = it.uniform("uColor") }
    }

    private fun initFxWorldShaders() {
        waterShader = ShaderProgram(ShaderProgram.WATER_VERTEX_SHADER, ShaderProgram.WATER_FRAGMENT_SHADER)
        shadowShader = ShaderProgram(ShaderProgram.SHADOW_VERTEX_SHADER, ShaderProgram.SHADOW_FRAGMENT_SHADER)
        postFxShader = ShaderProgram(ShaderProgram.POST_FX_VERTEX_SHADER, ShaderProgram.POST_FX_FRAGMENT_SHADER)

        shadowShader?.let { shLightMVP = it.uniform("uLightMVP") }
        waterShader?.let {
            wMVP = it.uniform("uMVP"); wModel = it.uniform("uModel"); wTime = it.uniform("uTime")
            wIsWaterfall = it.uniform("uIsWaterfall"); wShallow = it.uniform("uShallowColor"); wDeep = it.uniform("uDeepColor")
            wSkyTint = it.uniform("uSkyTint"); wCamPos = it.uniform("uCamPos"); wFogColor = it.uniform("uFogColor")
            wFogDensity = it.uniform("uFogDensity"); wAlpha = it.uniform("uAlpha")
        }
        postFxShader?.let {
            pfSceneTex = it.uniform("uSceneTex")
            pfTexelSize = it.uniform("uTexelSize")
            pfBloomStrength = it.uniform("uBloomStrength")
        }
        worldShadersReady = true
    }

    private fun initWorldMeshes() {
        boxMesh = MeshBuilder.unitBox()
        cylMesh = MeshBuilder.cylinder(12, 1f)
        coneMesh = MeshBuilder.cone(12)
        crystalMesh = MeshBuilder.octaCrystal()
        hexShardMesh = MeshBuilder.hexShard()
        frostSpikeMesh = MeshBuilder.frostSpike()
        lightningMesh = MeshBuilder.lightningBolt()
        cloudBankMesh = MeshBuilder.cloudBank()
        ringMesh = MeshBuilder.ring(32, 0.78f, 1.0f)
        slashMesh = MeshBuilder.slashArc(18)
        domeMesh = MeshBuilder.dome(10, 20)
        sphereMesh = MeshBuilder.sphere(9, 14)
        limbMesh = MeshBuilder.taperedLimb(0.52f, 0.36f, 10)
        bladeMesh = MeshBuilder.curvedBlade()
        bowMesh = MeshBuilder.recurveBow()
        wingMesh = MeshBuilder.dragonWing()
        mountainRingMesh = MeshBuilder.distantMountainRing(74f, 44, 16f)
        waterPlaneMesh = MeshBuilder.waterPlane(45f, 18)
        waterfallMesh = MeshBuilder.waterfallRibbon(3.8f, 9.5f, 8)
        grassMesh = MeshBuilder.grassTuftCluster()
        flowerMesh = MeshBuilder.flowerPatch()

        characterRigs = CharacterRigRenderer(
            boxMesh, cylMesh, coneMesh, crystalMesh, ringMesh,
            sphereMesh, limbMesh, bladeMesh, bowMesh, wingMesh
        ) { mesh, mat, tr, tg, tb, er, eg, eb, spec ->
            System.arraycopy(mat, 0, modelMatrix, 0, 16)
            if (inShadowPass) {
                drawShadowMesh(mesh)
            } else {
                GLES30.glUniform1f(uSpecular, spec)
                drawCelMesh(mesh, tr, tg, tb, er, eg, eb)
            }
        }
        worldMeshesReady = true
    }

    private fun createQuadVao() {
        val verts = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, -1f, 1f, 1f, -1f, 1f)
        val buf = ByteBuffer.allocateDirect(verts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buf.put(verts).position(0)
        val vaos = IntArray(1)
        val vbos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(1, vbos, 0)
        quadVao = vaos[0]
        quadVbo = vbos[0]
        GLES30.glBindVertexArray(quadVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, quadVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verts.size * 4, buf, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, 0)
        GLES30.glBindVertexArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun ensureShadowFbo(desiredSize: Int) {
        if (desiredSize <= 0) {
            if (shadowReady) releaseShadowFbo()
            return
        }
        if (shadowReady && shadowSize == desiredSize) return
        releaseShadowFbo()

        val formats = intArrayOf(GLES30.GL_DEPTH_COMPONENT24, GLES30.GL_DEPTH_COMPONENT16)
        for (internalFormat in formats) {
            val fbos = IntArray(1)
            val texs = IntArray(1)
            GLES30.glGenFramebuffers(1, fbos, 0)
            GLES30.glGenTextures(1, texs, 0)
            val fbo = fbos[0]
            val tex = texs[0]

            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
            GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D, 0, internalFormat,
                desiredSize, desiredSize, 0,
                GLES30.GL_DEPTH_COMPONENT,
                if (internalFormat == GLES30.GL_DEPTH_COMPONENT24) GLES30.GL_UNSIGNED_INT else GLES30.GL_UNSIGNED_SHORT,
                null
            )
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_NEAREST)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_NEAREST)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
            GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_DEPTH_ATTACHMENT, GLES30.GL_TEXTURE_2D, tex, 0)
            val drawBuf = intArrayOf(GLES30.GL_NONE)
            GLES30.glDrawBuffers(1, drawBuf, 0)
            GLES30.glReadBuffer(GLES30.GL_NONE)

            val complete = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) == GLES30.GL_FRAMEBUFFER_COMPLETE
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)

            if (complete) {
                shadowFbo = fbo
                shadowTex = tex
                shadowSize = desiredSize
                shadowReady = true
                return
            } else {
                GLES30.glDeleteFramebuffers(1, fbos, 0)
                GLES30.glDeleteTextures(1, texs, 0)
            }
        }
        shadowReady = false
    }

    private fun releaseShadowFbo() {
        if (shadowFbo != 0) {
            GLES30.glDeleteFramebuffers(1, intArrayOf(shadowFbo), 0)
            shadowFbo = 0
        }
        if (shadowTex != 0) {
            GLES30.glDeleteTextures(1, intArrayOf(shadowTex), 0)
            shadowTex = 0
        }
        shadowSize = 0
        shadowReady = false
    }

    private fun ensurePostFbo(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        if (postReady && postWidth == w && postHeight == h) return
        releasePostFbo()

        val fbos = IntArray(1)
        val texs = IntArray(1)
        val rbos = IntArray(1)
        GLES30.glGenFramebuffers(1, fbos, 0)
        GLES30.glGenTextures(1, texs, 0)
        GLES30.glGenRenderbuffers(1, rbos, 0)

        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texs[0])
        GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA8, w, h, 0, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, null)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

        GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, rbos[0])
        GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_DEPTH_COMPONENT16, w, h)

        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbos[0])
        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, texs[0], 0)
        GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_DEPTH_ATTACHMENT, GLES30.GL_RENDERBUFFER, rbos[0])

        val complete = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) == GLES30.GL_FRAMEBUFFER_COMPLETE
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
        GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, 0)

        if (complete) {
            postFbo = fbos[0]
            postColorTex = texs[0]
            postDepthRbo = rbos[0]
            postWidth = w
            postHeight = h
            postReady = true
        } else {
            GLES30.glDeleteFramebuffers(1, fbos, 0)
            GLES30.glDeleteTextures(1, texs, 0)
            GLES30.glDeleteRenderbuffers(1, rbos, 0)
            postReady = false
        }
    }

    private fun releasePostFbo() {
        if (postFbo != 0) {
            GLES30.glDeleteFramebuffers(1, intArrayOf(postFbo), 0)
            postFbo = 0
        }
        if (postColorTex != 0) {
            GLES30.glDeleteTextures(1, intArrayOf(postColorTex), 0)
            postColorTex = 0
        }
        if (postDepthRbo != 0) {
            GLES30.glDeleteRenderbuffers(1, intArrayOf(postDepthRbo), 0)
            postDepthRbo = 0
        }
        postWidth = 0
        postHeight = 0
        postReady = false
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        surfaceWidth = width
        surfaceHeight = height
        GLES30.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.toFloat()
        engine.setViewportAspect(aspect)
        val refAspect = 16f / 9f
        val vFov = if (aspect >= refAspect) 52f else (52f * (refAspect / aspect)).coerceAtMost(66f)
        Matrix.perspectiveM(projMatrix, 0, vFov, aspect, 0.5f, 220f)
    }

    private fun drawSkyPass(sky: ShaderProgram, frame: RenderFrame, region: RegionDef) {
        GLES30.glDepthMask(false)
        GLES30.glUseProgram(sky.id)
        val p = region.palette
        val isNightBiome = region.id == RegionId.SHADOW_FOREST || region.id == RegionId.CAMP_SANCTUARY
        val starAmount = when {
            isNightBiome -> 0.92f
            frame.lighting.timeLabel == "Twilight" -> 0.85f
            frame.lighting.timeLabel == "Dusk" -> 0.35f
            else -> 0.0f
        }
        val cloudAmount = when (region.id) {
            RegionId.SKY_KINGDOM -> 1.0f
            RegionId.SHADOW_FOREST -> 0.35f
            RegionId.DESERT_REALM -> 0.45f
            else -> 0.85f
        }
        GLES30.glUniform3f(sZenith, p.skyZenith.first, p.skyZenith.second, p.skyZenith.third)
        GLES30.glUniform3f(sHorizon, p.skyHorizon.first, p.skyHorizon.second, p.skyHorizon.third)
        GLES30.glUniform1f(sBrightness, frame.lighting.skyBrightness)
        GLES30.glUniform1f(sTime, frame.globalTime)
        GLES30.glUniform1f(sStarAmount, starAmount)
        GLES30.glUniform1f(sCloudAmount, cloudAmount)
        drawQuad()
        GLES30.glDepthMask(true)
    }

    override fun onDrawFrame(gl: GL10?) {
        val cpuStartNs = System.nanoTime()
        val dt = ((cpuStartNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = cpuStartNs

        frameDrawCalls = 0
        frameCulled = 0

        engine.step(dt)
        val frame = engine.latestRenderFrame
        val region = frame.region

        // Progressive warm-up so Frame 1 swaps an instant obsidian clear (<2ms)
        // and each shader/mesh group compiles on its own frame without stalling SurfaceSyncGroup.
        if (warmupStage < 5) {
            try {
                when (warmupStage) {
                    0 -> {
                        // Frame 1: Pure obsidian clear only -> immediate EGL swap
                        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
                        GLES30.glViewport(0, 0, surfaceWidth.coerceAtLeast(1), surfaceHeight.coerceAtLeast(1))
                        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
                        warmupStage = 1
                        val cpuMs = (System.nanoTime() - cpuStartNs) / 1_000_000f
                        engine.reportRenderStats(0, 0, 0, cpuMs)
                        return
                    }
                    1 -> {
                        // Frame 2: Compile sky shader + fullscreen quad VAO
                        if (skyShader == null) initSkyResources()
                        warmupStage = 2
                    }
                    2 -> {
                        // Frame 3: Compile core cel + glow shaders
                        if (celShader == null || glowShader == null) initCoreWorldShaders()
                        warmupStage = 3
                    }
                    3 -> {
                        // Frame 4: Compile water, shadow, and post-FX shaders
                        if (!worldShadersReady) initFxWorldShaders()
                        warmupStage = 4
                    }
                    4 -> {
                        // Frame 5: Build reusable 3D meshes & character rig renderer
                        if (!worldMeshesReady) initWorldMeshes()
                        warmupStage = 5
                    }
                }
            } catch (t: Throwable) {
                onGlError(t.message ?: "OpenGL ES 3.0 warm-up failed.")
                return
            }
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
            GLES30.glViewport(0, 0, surfaceWidth.coerceAtLeast(1), surfaceHeight.coerceAtLeast(1))
            GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
            skyShader?.let { drawSkyPass(it, frame, region) }
            val cpuMs = (System.nanoTime() - cpuStartNs) / 1_000_000f
            engine.reportRenderStats(frameDrawCalls, 0, 0, cpuMs)
            return
        }

        val sky = skyShader ?: return
        val cel = celShader ?: return
        val water = waterShader ?: return
        val glow = glowShader ?: return
        val shShader = shadowShader
        val pfShader = postFxShader
        if (!worldMeshesReady) return

        val desiredSegs = when {
            frame.particleScale < 0.6f -> 22
            frame.particleScale < 0.85f -> 30
            else -> 38
        }
        if (cachedRegionId != region.id || terrainMesh == null || cachedSegments != desiredSegs) {
            terrainMesh?.release()
            terrainMesh = MeshBuilder.terrainForRegion(region, worldSampler, desiredSegs)
            cachedRegionId = region.id
            cachedSegments = desiredSegs
        }

        // Stage 6+ enables directional shadow map FBO (avoids piling FBO creation onto terrain frame)
        val allowShadows = warmupStage >= 6
        val desiredShadow = if (allowShadows) frame.quality.shadowMapSize else 0
        if (allowShadows) ensureShadowFbo(desiredShadow)
        val useShadows = allowShadows && shadowReady && shShader != null && desiredShadow > 0

        if (useShadows) {
            val anchorX = if (frame.isMenuVista) frame.lookX else frame.playerX
            val anchorY = if (frame.isMenuVista) frame.lookY else frame.playerY
            val anchorZ = if (frame.isMenuVista) frame.lookZ else frame.playerZ
            val sx = frame.lighting.sunX
            val sy = frame.lighting.sunY.coerceAtLeast(0.32f)
            val sz = frame.lighting.sunZ
            val slen = sqrt(sx * sx + sy * sy + sz * sz).coerceAtLeast(0.001f)
            val nx = sx / slen; val ny = sy / slen; val nz = sz / slen

            Matrix.orthoM(lightProjMatrix, 0, -28f, 28f, -28f, 28f, 4f, 92f)
            Matrix.setLookAtM(
                lightViewMatrix, 0,
                anchorX + nx * 38f, anchorY + ny * 38f, anchorZ + nz * 38f,
                anchorX, anchorY, anchorZ,
                0f, 1f, 0f
            )
            Matrix.multiplyMM(lightVpMatrix, 0, lightProjMatrix, 0, lightViewMatrix, 0)
            // Snap shadow-map origin to texel grid to prevent edge shimmer while moving
            val halfRes = shadowSize * 0.5f
            val texX = lightVpMatrix[12] * halfRes
            val texY = lightVpMatrix[13] * halfRes
            lightProjMatrix[12] += (round(texX) - texX) / halfRes
            lightProjMatrix[13] += (round(texY) - texY) / halfRes
            Matrix.multiplyMM(lightVpMatrix, 0, lightProjMatrix, 0, lightViewMatrix, 0)

            inShadowPass = true
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, shadowFbo)
            GLES30.glViewport(0, 0, shadowSize, shadowSize)
            GLES30.glClear(GLES30.GL_DEPTH_BUFFER_BIT)
            GLES30.glEnable(GLES30.GL_POLYGON_OFFSET_FILL)
            GLES30.glPolygonOffset(2.5f, 4.0f)
            GLES30.glUseProgram(shShader.id)

            terrainMesh?.let {
                Matrix.setIdentityM(modelMatrix, 0)
                drawShadowMesh(it)
            }

            for (prop in region.props) {
                if (prop.type == PropType.GRASS_CLUSTER || prop.type == PropType.FLOWER_PATCH) continue
                val dx = prop.x - anchorX; val dz = prop.z - anchorZ
                if (dx * dx + dz * dz > 34f * 34f) continue
                val baseY = worldSampler.sampleHeight(region.id, prop.x, prop.z) + prop.yOffset
                drawPropShadow(prop.type, prop.x, baseY, prop.z, prop.scale, prop.rotationDeg)
            }

            // Player & enemies cast real directional shadows
            characterRigs.drawHeroOrNpc(
                x = frame.playerX, y = frame.playerY, z = frame.playerZ, yawDeg = frame.playerYawDeg,
                primary = frame.playerPrimaryColor, accent = frame.playerAccentColor,
                hair = frame.playerHairColor,
                moveSpeed = frame.playerMoveSpeedNorm, attackAnim = frame.playerAttackAnim,
                comboStep = frame.playerComboStep, airborne = frame.playerAirborne,
                dodging = frame.playerDodging, animTime = frame.globalTime,
                characterArchetype = if (frame.playerHeroId == "sera") 1 else 0,
                hitStagger = frame.playerHitStagger,
                equippedWeaponId = frame.playerEquippedWeaponId,
                specialWeaponId = frame.playerSpecialWeaponId
            )
            for (e in frame.enemies) {
                characterRigs.drawEnemy(e)
            }

            GLES30.glDisable(GLES30.GL_POLYGON_OFFSET_FILL)
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
            inShadowPass = false
        }

        // Stage 7+ enables offscreen bloom + anime grading FBO (0.75x on Balanced tier, 1.0x on High)
        val wantPostFx = warmupStage >= 7 && frame.quality.enableBloom && pfShader != null && surfaceWidth > 0 && surfaceHeight > 0
        if (wantPostFx) {
            val fboScale = if (frame.quality.shadowMapSize == 512) 0.75f else 1.0f
            val targetW = (surfaceWidth * fboScale).toInt().coerceAtLeast(1)
            val targetH = (surfaceHeight * fboScale).toInt().coerceAtLeast(1)
            ensurePostFbo(targetW, targetH)
        }
        val usePostFx = wantPostFx && postReady

        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, if (usePostFx) postFbo else 0)
        GLES30.glViewport(
            0, 0,
            (if (usePostFx) postWidth else surfaceWidth).coerceAtLeast(1),
            (if (usePostFx) postHeight else surfaceHeight).coerceAtLeast(1)
        )
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val p = region.palette
        // 1. Procedural Anime Sky
        drawSkyPass(sky, frame, region)

        // 2. Camera View-Projection Matrix + Frustum Planes
        Matrix.setLookAtM(
            viewMatrix, 0,
            frame.eyeX, frame.eyeY, frame.eyeZ,
            frame.lookX, frame.lookY, frame.lookZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        extractFrustumPlanes(vpMatrix)

        // 3. Cel-Shaded World Pass (with 3x3 PCF directional shadows)
        GLES30.glUseProgram(cel.id)
        GLES30.glUniform3f(uSunDir, frame.lighting.sunX, frame.lighting.sunY, frame.lighting.sunZ)
        GLES30.glUniform3f(uSunColor, p.sunColor.first, p.sunColor.second, p.sunColor.third)
        GLES30.glUniform1f(uAmbient, p.ambientLight)
        GLES30.glUniform3f(uCamPos, frame.eyeX, frame.eyeY, frame.eyeZ)
        GLES30.glUniform3f(uFogColor, p.fogColor.first, p.fogColor.second, p.fogColor.third)
        GLES30.glUniform1f(uFogDensity, p.fogDensity)
        GLES30.glUniform1f(uHitFlash, 0f)
        GLES30.glUniform1f(uAlpha, 1f)
        GLES30.glUniform1f(uSpecular, 0.12f)
        GLES30.glUniform1f(uWindTime, frame.globalTime)
        GLES30.glUniform1f(uWindStrength, 0f)
        GLES30.glUniformMatrix4fv(uLightVP, 1, false, lightVpMatrix, 0)
        GLES30.glUniform1f(uShadowEnabled, if (useShadows) 1f else 0f)
        GLES30.glUniform1f(uShadowTexelSize, if (useShadows) 1f / shadowSize.toFloat() else 0.001f)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, if (useShadows) shadowTex else 0)
        GLES30.glUniform1i(uShadowMap, 1)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)

        // Terrain
        terrainMesh?.let {
            Matrix.setIdentityM(modelMatrix, 0)
            drawCelMesh(it, 1f, 1f, 1f)
        }

        // Distant Mountain Ring framing all non-sky biomes
        if (region.id != RegionId.SKY_KINGDOM) {
            Matrix.setIdentityM(modelMatrix, 0)
            val mScale = if (region.id == RegionId.CAMP_SANCTUARY) 0.72f else 1.0f
            Matrix.scaleM(modelMatrix, 0, mScale, mScale, mScale)
            val mr = p.terrainHigh.first * 0.72f + p.fogColor.first * 0.28f
            val mg = p.terrainHigh.second * 0.72f + p.fogColor.second * 0.28f
            val mb = p.terrainHigh.third * 0.72f + p.fogColor.third * 0.28f
            drawCelMesh(mountainRingMesh, mr, mg, mb)
        } else {
            // Billowing Cloud Ocean beneath Sky Kingdom floating islands
            for (i in 0 until 12) {
                val a = i * 0.523f + frame.globalTime * 0.03f
                val cx = cos(a) * (44f + (i % 3) * 14f)
                val cz = sin(a) * (44f + (i % 3) * 14f)
                setModel(cx, -7.8f + sin(a * 2f) * 1.4f, cz, a * 57f, 11f, 5.2f, 11f)
                drawCelMesh(cloudBankMesh, 0.92f, 0.95f, 1.0f, 0.10f, 0.12f, 0.22f)
            }
        }

        // Layered drifting 3D cloud bands overhead across open biomes
        if (region.id != RegionId.SHADOW_FOREST) {
            val cloudCount = if (region.id == RegionId.SKY_KINGDOM) 10 else 6
            val cloudHeight = if (region.id == RegionId.SKY_KINGDOM) 22f else 28f
            for (i in 0 until cloudCount) {
                val a = (i.toFloat() / cloudCount) * 2f * PI.toFloat() + frame.globalTime * 0.018f
                val r = 56f + (i % 3) * 12f
                val cx = cos(a) * r
                val cz = sin(a) * r
                val cy = cloudHeight + (i % 2) * 5.5f + sin(a * 2f) * 1.2f
                if (!isSphereInFrustum(cx, cy, cz, 14f)) continue
                setModel(cx, cy, cz, -a * 57.3f + 90f, 7.5f + (i % 3) * 1.8f, 3.8f, 6.2f)
                drawCelMesh(cloudBankMesh, 0.98f, 0.97f, 0.96f, 0.16f, 0.18f, 0.24f)
            }
        }

        // Environment Props with frustum culling + distance culling for small foliage
        val maxPropDistSq = if (frame.particleScale < 0.6f) 46f * 46f else 68f * 68f
        for (prop in region.props) {
            val dx = prop.x - frame.eyeX; val dz = prop.z - frame.eyeZ
            val isSmallDetail = prop.type == PropType.GRASS_CLUSTER || prop.type == PropType.FLOWER_PATCH
            if (isSmallDetail && (dx * dx + dz * dz) > maxPropDistSq) {
                frameCulled++
                continue
            }
            val baseY = worldSampler.sampleHeight(region.id, prop.x, prop.z) + prop.yOffset
            val cullRadius = propCullRadius(prop.type) * prop.scale
            if (!isSphereInFrustum(prop.x, baseY + cullRadius * 0.4f, prop.z, cullRadius)) {
                frameCulled++
                continue
            }
            drawProp(prop.type, prop.x, baseY, prop.z, prop.scale, prop.rotationDeg, frame.globalTime, region)
        }
        GLES30.glUniform1f(uWindStrength, 0f)

        // Sculpted NPCs (Lily, Aurelia)
        for (npc in frame.npcs) {
            val archetype = if (npc.isCompanion) 2 else 3
            characterRigs.drawHeroOrNpc(
                x = npc.x, y = npc.y, z = npc.z, yawDeg = npc.yawDeg,
                primary = npc.primaryColor, accent = npc.accentColor,
                hair = if (npc.isCompanion) Triple(0.36f, 0.22f, 0.14f) else Triple(0.86f, 0.88f, 0.96f),
                moveSpeed = 0f, attackAnim = 0f, comboStep = 0, airborne = false, dodging = false,
                animTime = npc.animTime, characterArchetype = archetype
            )
        }

        // Following Lily Companion
        if (frame.showLilyCompanion && region.id != RegionId.CAMP_SANCTUARY) {
            characterRigs.drawHeroOrNpc(
                x = frame.lilyX, y = frame.lilyY, z = frame.lilyZ, yawDeg = frame.lilyYawDeg,
                primary = Triple(0.22f, 0.45f, 0.28f), accent = Triple(0.95f, 0.85f, 0.62f),
                hair = Triple(0.36f, 0.22f, 0.14f),
                moveSpeed = frame.playerMoveSpeedNorm * 0.72f, attackAnim = 0f, comboStep = 0,
                airborne = false, dodging = false, animTime = frame.globalTime, characterArchetype = 2
            )
        }

        // Sculpted Player Hero (with equipped weapon visual swaps & hit stagger)
        characterRigs.drawHeroOrNpc(
            x = frame.playerX, y = frame.playerY, z = frame.playerZ, yawDeg = frame.playerYawDeg,
            primary = frame.playerPrimaryColor, accent = frame.playerAccentColor,
            hair = frame.playerHairColor,
            moveSpeed = frame.playerMoveSpeedNorm, attackAnim = frame.playerAttackAnim,
            comboStep = frame.playerComboStep, airborne = frame.playerAirborne,
            dodging = frame.playerDodging, animTime = frame.globalTime,
            characterArchetype = if (frame.playerHeroId == "sera") 1 else 0,
            hitStagger = frame.playerHitStagger,
            equippedWeaponId = frame.playerEquippedWeaponId,
            specialWeaponId = frame.playerSpecialWeaponId,
            stridePhaseOverride = frame.playerStridePhase,
            landingSquash = frame.playerLandingSquash,
            isSprinting = frame.playerSprinting,
            turnLean = frame.playerTurnLean,
            clothSwayOverride = frame.playerClothSway,
            animStateName = frame.playerAnimStateName
        )

        // Collectible Shards
        GLES30.glUniform1f(uSpecular, 0.95f)
        for (s in frame.shards) {
            if (!isSphereInFrustum(s.x, s.y, s.z, 1.8f)) {
                frameCulled++
                continue
            }
            setModel(s.x, s.y, s.z, frame.globalTime * 75f, 0.78f, 1.02f, 0.78f)
            drawCelMesh(crystalMesh, s.r, s.g, s.b, s.r * 0.7f, s.g * 0.7f, s.b * 0.7f)
        }

        // Sculpted Enemies & Bosses
        for (e in frame.enemies) {
            if (!isSphereInFrustum(e.x, e.y + e.kind.height * 0.5f, e.z, e.kind.radius * 2.5f + 2f)) {
                frameCulled++
                continue
            }
            GLES30.glUniform1f(uHitFlash, e.hitFlash)
            characterRigs.drawEnemy(e)
        }
        GLES30.glUniform1f(uHitFlash, 0f)

        // 4. Stylized Animated Water & Waterfalls Pass
        if (region.id != RegionId.SKY_KINGDOM) {
            GLES30.glUseProgram(water.id)
            GLES30.glUniform1f(wTime, frame.globalTime)
            GLES30.glUniform3f(wCamPos, frame.eyeX, frame.eyeY, frame.eyeZ)
            GLES30.glUniform3f(wFogColor, p.fogColor.first, p.fogColor.second, p.fogColor.third)
            GLES30.glUniform1f(wFogDensity, p.fogDensity)
            GLES30.glUniform3f(wSkyTint, p.skyHorizon.first, p.skyHorizon.second, p.skyHorizon.third)

            val (sh, dp, al) = when (region.id) {
                RegionId.FROST_KINGDOM -> Triple(Triple(0.56f, 0.88f, 1.0f), Triple(0.22f, 0.50f, 0.78f), 0.84f)
                RegionId.DESERT_REALM -> Triple(Triple(0.26f, 0.78f, 0.82f), Triple(0.10f, 0.42f, 0.58f), 0.80f)
                RegionId.SHADOW_FOREST -> Triple(Triple(0.46f, 0.30f, 0.78f), Triple(0.16f, 0.08f, 0.34f), 0.82f)
                else -> Triple(Triple(0.26f, 0.76f, 0.94f), Triple(0.08f, 0.38f, 0.68f), 0.76f)
            }
            GLES30.glUniform3f(wShallow, sh.first, sh.second, sh.third)
            GLES30.glUniform3f(wDeep, dp.first, dp.second, dp.third)
            GLES30.glUniform1f(wAlpha, al)
            GLES30.glUniform1f(wIsWaterfall, 0f)
            setModel(0f, frame.waterLevel, 0f, 0f, 1f, 1f, 1f)
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES30.glUniformMatrix4fv(wMVP, 1, false, mvpMatrix, 0)
            GLES30.glUniformMatrix4fv(wModel, 1, false, modelMatrix, 0)
            waterPlaneMesh.drawColored()
            frameDrawCalls++

            GLES30.glUniform1f(wIsWaterfall, 1f)
            for (prop in region.props) {
                if (prop.type == PropType.WATERFALL_CLIFF) {
                    val baseY = worldSampler.sampleHeight(region.id, prop.x, prop.z) + prop.yOffset
                    setModel(prop.x, baseY + 0.4f, prop.z + 1.2f * prop.scale, prop.rotationDeg, prop.scale, prop.scale, prop.scale)
                    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                    GLES30.glUniformMatrix4fv(wMVP, 1, false, mvpMatrix, 0)
                    GLES30.glUniformMatrix4fv(wModel, 1, false, modelMatrix, 0)
                    waterfallMesh.drawColored()
                    frameDrawCalls++
                }
            }
        }

        // 5. Luminous Additive Glow Pass (Ground Shadows, Magic Circles, Portals, 8-Element VFX, Weather)
        GLES30.glUseProgram(glow.id)
        GLES30.glDepthMask(false)

        drawGlowRing(frame.playerX, frame.playerY + 0.05f, frame.playerZ, 0f, 0.85f, 0.02f, 0.04f, 0.08f, 0.34f, ringMesh)
        for (e in frame.enemies) {
            val gy = worldSampler.sampleHeight(region.id, e.x, e.z) + 0.05f
            drawGlowRing(e.x, gy, e.z, 0f, e.kind.radius * 1.18f, 0.02f, 0.03f, 0.08f, 0.34f, ringMesh)
            if (e.telegraphProgress > 0f) {
                val ty = worldSampler.sampleHeight(region.id, e.telegraphX, e.telegraphZ) + 0.09f
                drawGlowRing(e.telegraphX, ty, e.telegraphZ, 0f, e.telegraphRadius, 1.0f, 0.24f, 0.34f, 0.72f, ringMesh)
                drawGlowRing(e.telegraphX, ty + 0.02f, e.telegraphZ, 0f, e.telegraphRadius * e.telegraphProgress, 1.0f, 0.42f, 0.18f, 0.48f, ringMesh)
            }
        }

        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE)

        for (prop in region.props) {
            val baseY = worldSampler.sampleHeight(region.id, prop.x, prop.z) + prop.yOffset
            when (prop.type) {
                PropType.SCRIPT_OBELISK, PropType.SKY_SANCTUARY -> {
                    val gy = baseY + 0.12f
                    val c = p.accentGlow
                    drawGlowRing(prop.x, gy, prop.z, frame.globalTime * 28f, 3.2f * prop.scale, c.first, c.second, c.third, 0.48f, ringMesh)
                    drawGlowRing(prop.x, gy + 0.04f, prop.z, -frame.globalTime * 42f, 2.2f * prop.scale, 1f, 0.95f, 0.80f, 0.34f, ringMesh)
                }
                PropType.CELESTIAL_ARCH -> {
                    val pulse = 0.88f + sin(frame.globalTime * 1.6f) * 0.12f
                    setModel(prop.x, baseY + 6.4f * prop.scale, prop.z, prop.rotationDeg, 4.42f * prop.scale, 1f, 4.42f * prop.scale)
                    Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
                    drawGlowMesh(ringMesh, 0.60f, 0.92f, 1.0f, 0.66f * pulse)
                    setModel(prop.x, baseY + 6.4f * prop.scale, prop.z, prop.rotationDeg, 3.65f * prop.scale, 1f, 3.65f * prop.scale)
                    Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
                    Matrix.rotateM(modelMatrix, 0, frame.globalTime * 16f, 0f, 1f, 0f)
                    drawGlowMesh(ringMesh, 0.96f, 0.99f, 1.0f, 0.44f * pulse)
                    drawGlowRing(prop.x, baseY + 0.16f, prop.z, frame.globalTime * 14f, 5.4f * prop.scale, 0.54f, 0.88f, 1.0f, 0.34f * pulse, ringMesh)
                }
                PropType.FOUNTAIN_SHRINE -> {
                    val phase1 = (frame.globalTime * 0.55f) % 1.0f
                    val phase2 = (frame.globalTime * 0.55f + 0.5f) % 1.0f
                    val r1 = (0.85f + phase1 * 1.38f) * prop.scale
                    val r2 = (0.85f + phase2 * 1.38f) * prop.scale
                    drawGlowRing(prop.x, baseY + 1.00f * prop.scale, prop.z, frame.globalTime * 20f, r1, 0.56f, 0.94f, 1.0f, (1f - phase1) * 0.56f, ringMesh)
                    drawGlowRing(prop.x, baseY + 1.02f * prop.scale, prop.z, -frame.globalTime * 16f, r2, 0.92f, 0.99f, 1.0f, (1f - phase2) * 0.48f, ringMesh)
                }
                PropType.WATERFALL_CLIFF -> {
                    val mistPulse = 0.86f + sin(frame.globalTime * 2.2f + prop.x) * 0.14f
                    val mz = prop.z + 1.2f * prop.scale
                    drawGlowRing(prop.x, baseY + 0.38f, mz, frame.globalTime * 12f, 3.5f * prop.scale * mistPulse, 0.76f, 0.94f, 1.0f, 0.34f, ringMesh)
                    drawGlowRing(prop.x, baseY + 0.68f, mz, -frame.globalTime * 18f, 2.3f * prop.scale * mistPulse, 0.94f, 0.99f, 1.0f, 0.28f, ringMesh)
                }
                else -> Unit
            }
        }
        for (e in frame.enemies) {
            if (e.kind.isBoss) {
                val el = e.kind.element
                drawGlowRing(e.x, e.y + 0.14f, e.z, frame.globalTime * 35f, e.kind.radius * 1.8f, el.r, el.g, el.b, 0.42f, ringMesh)
            }
            if (e.appliedElement != null) {
                val el = e.appliedElement
                drawGlowRing(e.x, e.y + 0.22f, e.z, frame.globalTime * 130f, e.kind.radius * 1.45f, el.r, el.g, el.b, 0.78f, ringMesh)
            }
        }

        for (portal in region.portals) {
            val py = worldSampler.sampleHeight(region.id, portal.x, portal.z) + 2.2f
            val c = portal.color
            setModel(portal.x, py, portal.z, frame.globalTime * 45f, 2.25f, 2.25f, 2.25f)
            Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
            drawGlowMesh(ringMesh, c.first, c.second, c.third, 0.82f)
            setModel(portal.x, py, portal.z, -frame.globalTime * 68f, 1.58f, 1.58f, 1.58f)
            Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
            drawGlowMesh(ringMesh, 1f, 1f, 1f, 0.62f)
            drawGlowRing(portal.x, py - 2.05f, portal.z, frame.globalTime * 40f, 2.5f, c.first, c.second, c.third, 0.46f, ringMesh)
        }

        if (frame.playerShieldActive) {
            setModel(frame.playerX, frame.playerY + 0.05f, frame.playerZ, frame.globalTime * 22f, 2.28f, 2.28f, 2.28f)
            drawGlowMesh(domeMesh, 0.36f, 0.88f, 1.0f, 0.28f)
            drawGlowRing(frame.playerX, frame.playerY + 0.14f, frame.playerZ, frame.globalTime * 65f, 2.25f, 0.62f, 0.96f, 1.0f, 0.72f, ringMesh)
        }

        for (vfx in frame.vfxList) {
            drawVfx(vfx, frame.globalTime, frame.reducedVfxIntensity)
        }

        // World-space small enemy health bars
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        for (e in frame.enemies) {
            if (!e.kind.isBoss && e.hpRatio < 0.999f) {
                val hy = e.y + e.kind.height + 0.58f
                setModel(e.x, hy, e.z, 180f, 1.4f, 0.12f, 0.08f)
                drawGlowMesh(boxMesh, 0.08f, 0.10f, 0.16f, 0.82f)
                setModel(e.x, hy, e.z + 0.02f, 0f, 1.32f * e.hpRatio, 0.09f, 0.08f)
                drawGlowMesh(boxMesh, 1.0f, 0.35f, 0.38f, 0.95f)
            }
        }

        // Zero-churn pooled weather particles
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE)
        val activeParticles = drawWeatherParticles(frame, region)

        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDepthMask(true)

        // 6. Single-pass Post-FX Bloom + Anime Grading Composite
        if (usePostFx && pfShader != null) {
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
            GLES30.glViewport(0, 0, surfaceWidth, surfaceHeight)
            GLES30.glDisable(GLES30.GL_DEPTH_TEST)
            GLES30.glUseProgram(pfShader.id)
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, postColorTex)
            GLES30.glUniform1i(pfSceneTex, 0)
            GLES30.glUniform2f(pfTexelSize, 1f / postWidth.coerceAtLeast(1), 1f / postHeight.coerceAtLeast(1))
            val bloomStrength = if (frame.reducedVfxIntensity) 0.14f else 0.34f
            GLES30.glUniform1f(pfBloomStrength, bloomStrength)
            drawQuad()
            frameDrawCalls++
            GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        }

        if (warmupStage < 7) warmupStage++

        val cpuMs = (System.nanoTime() - cpuStartNs) / 1_000_000f
        engine.reportRenderStats(frameDrawCalls, frameCulled, activeParticles + frame.vfxList.size, cpuMs)
    }

    private fun drawQuad() {
        GLES30.glBindVertexArray(quadVao)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 6)
        GLES30.glBindVertexArray(0)
        frameDrawCalls++
    }

    private fun extractFrustumPlanes(m: FloatArray) {
        // Gribb-Hartmann column-major matrix plane extraction
        // Left
        setPlane(0, m[3] + m[0], m[7] + m[4], m[11] + m[8], m[15] + m[12])
        // Right
        setPlane(1, m[3] - m[0], m[7] - m[4], m[11] - m[8], m[15] - m[12])
        // Bottom
        setPlane(2, m[3] + m[1], m[7] + m[5], m[11] + m[9], m[15] + m[13])
        // Top
        setPlane(3, m[3] - m[1], m[7] - m[5], m[11] - m[9], m[15] - m[13])
        // Near
        setPlane(4, m[3] + m[2], m[7] + m[6], m[11] + m[10], m[15] + m[14])
        // Far
        setPlane(5, m[3] - m[2], m[7] - m[6], m[11] - m[10], m[15] - m[14])
    }

    private fun setPlane(idx: Int, a: Float, b: Float, c: Float, d: Float) {
        val len = sqrt(a * a + b * b + c * c).coerceAtLeast(1e-5f)
        val base = idx * 4
        frustumPlanes[base] = a / len
        frustumPlanes[base + 1] = b / len
        frustumPlanes[base + 2] = c / len
        frustumPlanes[base + 3] = d / len
    }

    private fun isSphereInFrustum(x: Float, y: Float, z: Float, radius: Float): Boolean {
        for (i in 0 until 6) {
            val base = i * 4
            val dist = frustumPlanes[base] * x + frustumPlanes[base + 1] * y + frustumPlanes[base + 2] * z + frustumPlanes[base + 3]
            if (dist < -radius) return false
        }
        return true
    }

    private fun propCullRadius(type: PropType): Float = when (type) {
        PropType.GRASS_CLUSTER, PropType.FLOWER_PATCH -> 1.8f
        PropType.PATH_STONE -> 2.4f
        PropType.CELESTIAL_ARCH -> 13f
        PropType.ICE_PALACE, PropType.ANCIENT_TEMPLE, PropType.WATERFALL_CLIFF, PropType.BRIDGE_TOWER -> 11f
        PropType.STONE_BRIDGE, PropType.SKY_BRIDGE, PropType.FLOATING_ISLAND, PropType.SKY_SANCTUARY -> 9.5f
        PropType.COTTAGE, PropType.DESERT_DOME, PropType.RUIN_ARCH -> 6.5f
        PropType.TREE_OAK, PropType.TREE_PINE, PropType.TREE_SHADOW, PropType.FOUNTAIN_SHRINE -> 5.8f
        else -> 4.2f
    }

    private fun drawShadowMesh(mesh: MeshData) {
        Matrix.multiplyMM(lightMvpMatrix, 0, lightVpMatrix, 0, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(shLightMVP, 1, false, lightMvpMatrix, 0)
        mesh.drawPosOnly()
        frameDrawCalls++
    }

    private fun drawPropShadow(type: PropType, x: Float, y: Float, z: Float, scale: Float, rotDeg: Float) {
        when (type) {
            PropType.TREE_OAK -> {
                setModel(x, y + 1.85f * scale, z, rotDeg, 0.62f * scale, 3.7f * scale, 0.62f * scale)
                drawShadowMesh(limbMesh)
                setModel(x, y + 4.2f * scale, z, rotDeg, 3.1f * scale, 2.35f * scale, 3.0f * scale)
                drawShadowMesh(sphereMesh)
            }
            PropType.TREE_PINE -> {
                setModel(x, y + 1.6f * scale, z, rotDeg, 0.48f * scale, 3.2f * scale, 0.48f * scale)
                drawShadowMesh(limbMesh)
                setModel(x, y + 4.2f * scale, z, rotDeg, 2.6f * scale, 4.6f * scale, 2.6f * scale)
                drawShadowMesh(coneMesh)
            }
            PropType.TREE_SHADOW -> {
                setModel(x, y + 2.4f * scale, z, rotDeg, 0.92f * scale, 4.8f * scale, 0.92f * scale)
                drawShadowMesh(limbMesh)
                setModel(x, y + 5.5f * scale, z, rotDeg, 4.0f * scale, 2.6f * scale, 3.6f * scale)
                drawShadowMesh(sphereMesh)
            }
            PropType.COTTAGE -> {
                setModel(x, y + 2.1f * scale, z, rotDeg, 5.2f * scale, 4.2f * scale, 4.6f * scale)
                drawShadowMesh(boxMesh)
                setModel(x, y + 5.5f * scale, z, rotDeg + 45f, 6.8f * scale, 3.3f * scale, 6.8f * scale)
                drawShadowMesh(coneMesh)
            }
            PropType.PILLAR -> {
                setModel(x, y + 2.8f * scale, z, rotDeg, 1.25f * scale, 5.6f * scale, 1.25f * scale)
                drawShadowMesh(cylMesh)
            }
            PropType.RUIN_ARCH -> {
                setModel(x - 2.2f * scale, y + 2.6f * scale, z, rotDeg, 1.0f * scale, 5.2f * scale, 1.0f * scale)
                drawShadowMesh(boxMesh)
                setModel(x + 2.2f * scale, y + 2.6f * scale, z, rotDeg, 1.0f * scale, 5.2f * scale, 1.0f * scale)
                drawShadowMesh(boxMesh)
                setModel(x, y + 5.4f * scale, z, rotDeg, 5.8f * scale, 0.95f * scale, 1.3f * scale)
                drawShadowMesh(boxMesh)
            }
            PropType.SCRIPT_OBELISK -> {
                setModel(x, y + 2.2f * scale, z, rotDeg, 1.3f * scale, 4.4f * scale, 1.3f * scale)
                drawShadowMesh(cylMesh)
            }
            PropType.BRIDGE_TOWER -> {
                setModel(x, y + 4.5f * scale, z, rotDeg, 4.2f * scale, 9.0f * scale, 4.2f * scale)
                drawShadowMesh(boxMesh)
            }
            PropType.ICE_PALACE -> {
                setModel(x, y + 4.2f * scale, z, rotDeg, 6.2f * scale, 8.4f * scale, 4.8f * scale)
                drawShadowMesh(boxMesh)
            }
            PropType.DESERT_DOME -> {
                setModel(x, y + 1.8f * scale, z, rotDeg, 5.2f * scale, 3.6f * scale, 5.2f * scale)
                drawShadowMesh(boxMesh)
            }
            PropType.BOULDER -> {
                setModel(x, y + 0.65f * scale, z, rotDeg, 2.2f * scale, 1.45f * scale, 1.9f * scale)
                drawShadowMesh(sphereMesh)
            }
            PropType.CELESTIAL_ARCH -> {
                val rad = Math.toRadians(rotDeg.toDouble())
                val ox = cos(rad).toFloat() * 4.4f * scale
                val oz = -sin(rad).toFloat() * 4.4f * scale
                setModel(x - ox, y + 3.2f * scale, z - oz, rotDeg, 1.55f * scale, 6.4f * scale, 1.55f * scale)
                drawShadowMesh(boxMesh)
                setModel(x + ox, y + 3.2f * scale, z + oz, rotDeg, 1.55f * scale, 6.4f * scale, 1.55f * scale)
                drawShadowMesh(boxMesh)
                setModel(x, y + 6.4f * scale, z, rotDeg, 4.95f * scale, 1.0f, 4.95f * scale)
                Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
                drawShadowMesh(ringMesh)
            }
            PropType.FOUNTAIN_SHRINE -> {
                setModel(x, y + 0.52f * scale, z, rotDeg, 5.8f * scale, 1.05f * scale, 5.8f * scale)
                drawShadowMesh(cylMesh)
                setModel(x, y + 1.8f * scale, z, rotDeg, 1.1f * scale, 2.2f * scale, 1.1f * scale)
                drawShadowMesh(cylMesh)
            }
            else -> Unit
        }
    }

    private fun drawProp(type: PropType, x: Float, y: Float, z: Float, scale: Float, rotDeg: Float, time: Float, region: RegionDef) {
        GLES30.glUniform1f(uWindStrength, 0f)
        GLES30.glUniform1f(uSpecular, 0.18f)
        when (type) {
            PropType.TREE_OAK -> {
                setModel(x, y + 1.85f * scale, z, rotDeg, 0.62f * scale, 3.7f * scale, 0.62f * scale)
                drawCelMesh(limbMesh, 0.38f, 0.25f, 0.16f)
                GLES30.glUniform1f(uWindStrength, 0.08f)
                setModel(x, y + 4.2f * scale, z, rotDeg, 3.1f * scale, 2.35f * scale, 3.0f * scale)
                drawCelMesh(sphereMesh, 0.20f, 0.58f, 0.28f)
                setModel(x + 0.95f * scale, y + 3.65f * scale, z + 0.55f * scale, rotDeg, 2.1f * scale, 1.75f * scale, 2.0f * scale)
                drawCelMesh(sphereMesh, 0.28f, 0.68f, 0.30f)
                setModel(x - 0.85f * scale, y + 3.85f * scale, z - 0.45f * scale, rotDeg, 1.9f * scale, 1.6f * scale, 1.9f * scale)
                drawCelMesh(sphereMesh, 0.18f, 0.52f, 0.26f)
            }
            PropType.TREE_PINE -> {
                val isSnow = region.id == RegionId.FROST_KINGDOM
                setModel(x, y + 1.6f * scale, z, rotDeg, 0.48f * scale, 3.2f * scale, 0.48f * scale)
                drawCelMesh(limbMesh, 0.32f, 0.22f, 0.16f)
                GLES30.glUniform1f(uWindStrength, 0.05f)
                for (i in 0..3) {
                    val w = (2.8f - i * 0.52f) * scale
                    setModel(x, y + (2.9f + i * 1.25f) * scale, z, rotDeg, w, 1.85f * scale, w)
                    val g = if (isSnow && i >= 2) Triple(0.84f, 0.92f, 0.98f)
                    else if (isSnow) Triple(0.26f, 0.48f, 0.56f)
                    else Triple(0.14f + i * 0.03f, 0.44f + i * 0.04f, 0.26f)
                    drawCelMesh(coneMesh, g.first, g.second, g.third)
                }
            }
            PropType.TREE_SHADOW -> {
                setModel(x, y + 2.4f * scale, z, rotDeg, 0.92f * scale, 4.8f * scale, 0.92f * scale)
                drawCelMesh(limbMesh, 0.18f, 0.11f, 0.26f)
                GLES30.glUniform1f(uWindStrength, 0.09f)
                setModel(x, y + 5.5f * scale, z, rotDeg + time * 3f, 4.1f * scale, 2.7f * scale, 3.8f * scale)
                drawCelMesh(sphereMesh, 0.46f, 0.16f, 0.78f, 0.26f, 0.08f, 0.46f)
                setModel(x + 1.2f * scale, y + 4.9f * scale, z - 0.6f * scale, rotDeg, 2.4f * scale, 1.8f * scale, 2.4f * scale)
                drawCelMesh(crystalMesh, 0.62f, 0.22f, 0.95f, 0.36f, 0.12f, 0.62f)
            }
            PropType.FLOWER_PATCH -> {
                GLES30.glUniform1f(uWindStrength, 0.06f)
                setModel(x, y + 0.02f, z, rotDeg, scale, scale, scale)
                drawCelMesh(flowerMesh, 1f, 1f, 1f, 0.08f, 0.08f, 0.06f)
            }
            PropType.GRASS_CLUSTER -> {
                GLES30.glUniform1f(uWindStrength, 0.12f)
                setModel(x, y + 0.02f, z, rotDeg, scale, scale, scale)
                val g = region.palette.terrainMid
                drawCelMesh(grassMesh, g.first * 0.95f, g.second * 1.15f, g.third * 0.85f)
            }
            PropType.STONE_BRIDGE -> {
                setModel(x, y + 0.65f * scale, z, rotDeg, 10.5f * scale, 0.75f * scale, 3.8f * scale)
                drawCelMesh(boxMesh, 0.68f, 0.68f, 0.72f)
                for (side in intArrayOf(-1, 1)) {
                    setModel(x, y + 1.32f * scale, z + side * 1.75f * scale, rotDeg, 10.2f * scale, 0.68f * scale, 0.36f * scale)
                    drawCelMesh(boxMesh, 0.58f, 0.58f, 0.64f)
                }
            }
            PropType.WATERFALL_CLIFF -> {
                setModel(x, y + 4.5f * scale, z, rotDeg, 7.6f * scale, 9.8f * scale, 4.6f * scale)
                drawCelMesh(crystalMesh, 0.42f, 0.48f, 0.52f)
                setModel(x - 2.2f * scale, y + 3.2f * scale, z + 0.4f * scale, rotDeg + 22f, 4.8f * scale, 7.2f * scale, 3.8f * scale)
                drawCelMesh(crystalMesh, 0.36f, 0.42f, 0.48f)
            }
            PropType.ICE_PALACE -> {
                GLES30.glUniform1f(uSpecular, 0.95f)
                setModel(x, y + 4.2f * scale, z, rotDeg, 6.2f * scale, 8.4f * scale, 4.8f * scale)
                drawCelMesh(boxMesh, 0.72f, 0.88f, 0.98f, 0.14f, 0.24f, 0.36f)
                setModel(x, y + 10.2f * scale, z, rotDeg, 3.2f * scale, 5.2f * scale, 3.2f * scale)
                drawCelMesh(coneMesh, 0.56f, 0.86f, 1.0f, 0.22f, 0.42f, 0.62f)
                for (side in intArrayOf(-1, 1)) {
                    setModel(x + side * 4.2f * scale, y + 3.4f * scale, z + 0.8f * scale, rotDeg, 2.2f * scale, 6.8f * scale, 2.2f * scale)
                    drawCelMesh(cylMesh, 0.76f, 0.92f, 1.0f, 0.12f, 0.22f, 0.34f)
                    setModel(x + side * 4.2f * scale, y + 8.0f * scale, z + 0.8f * scale, rotDeg, 2.6f * scale, 3.2f * scale, 2.6f * scale)
                    drawCelMesh(coneMesh, 0.48f, 0.84f, 1.0f, 0.20f, 0.40f, 0.60f)
                }
            }
            PropType.DESERT_DOME -> {
                setModel(x, y + 1.8f * scale, z, rotDeg, 5.2f * scale, 3.6f * scale, 5.2f * scale)
                drawCelMesh(boxMesh, 0.88f, 0.72f, 0.46f)
                setModel(x, y + 3.55f * scale, z, rotDeg, 2.6f * scale, 2.4f * scale, 2.6f * scale)
                drawCelMesh(domeMesh, 0.96f, 0.78f, 0.38f, 0.12f, 0.08f, 0.02f)
            }
            PropType.ANCIENT_TEMPLE -> {
                setModel(x, y + 0.6f * scale, z, rotDeg, 10.5f * scale, 1.2f * scale, 6.5f * scale)
                drawCelMesh(boxMesh, 0.68f, 0.66f, 0.62f)
                for (pxOff in floatArrayOf(-4f, -1.6f, 1.6f, 4f)) {
                    setModel(x + pxOff * scale, y + 3.4f * scale, z - 1.8f * scale, rotDeg, 0.95f * scale, 5.2f * scale, 0.95f * scale)
                    drawCelMesh(cylMesh, 0.78f, 0.76f, 0.72f)
                }
                setModel(x, y + 6.2f * scale, z - 1.8f * scale, rotDeg, 10.2f * scale, 1.1f * scale, 2.2f * scale)
                drawCelMesh(boxMesh, 0.74f, 0.72f, 0.68f)
            }
            PropType.SKY_BRIDGE -> {
                GLES30.glUniform1f(uSpecular, 0.85f)
                setModel(x, y + 1.4f * scale, z, rotDeg, 11f * scale, 0.45f * scale, 2.8f * scale)
                drawCelMesh(boxMesh, 0.86f, 0.90f, 1.0f, 0.16f, 0.28f, 0.56f)
            }
            PropType.SKY_SANCTUARY -> {
                GLES30.glUniform1f(uSpecular, 0.88f)
                setModel(x, y + 3.6f * scale, z, rotDeg, 5.4f * scale, 7.2f * scale, 5.4f * scale)
                drawCelMesh(cylMesh, 0.88f, 0.92f, 1.0f, 0.12f, 0.18f, 0.36f)
                setModel(x, y + 8.6f * scale, z, rotDeg, 4.4f * scale, 4.4f * scale, 4.4f * scale)
                drawCelMesh(coneMesh, 0.48f, 0.70f, 1.0f, 0.28f, 0.42f, 0.82f)
            }
            PropType.FORGE_ANVIL -> {
                setModel(x, y + 0.55f * scale, z, rotDeg, 1.4f * scale, 0.95f * scale, 0.9f * scale)
                drawCelMesh(boxMesh, 0.26f, 0.26f, 0.30f)
                setModel(x + 1.1f * scale, y + 0.5f * scale, z, rotDeg, 0.8f * scale, 0.8f * scale, 0.8f * scale)
                drawCelMesh(cylMesh, 1.0f, 0.46f, 0.16f, 0.95f, 0.42f, 0.12f)
            }
            PropType.GARDEN_PLOT -> {
                setModel(x, y + 0.20f * scale, z, rotDeg, 3.8f * scale, 0.38f * scale, 2.4f * scale)
                drawCelMesh(boxMesh, 0.36f, 0.24f, 0.14f)
                GLES30.glUniform1f(uWindStrength, 0.08f)
                setModel(x - 0.8f * scale, y + 0.42f * scale, z, rotDeg, 1.0f * scale, 1.0f * scale, 1.0f * scale)
                drawCelMesh(grassMesh, 0.32f, 0.78f, 0.34f)
                setModel(x + 0.8f * scale, y + 0.42f * scale, z, rotDeg, 1.0f * scale, 1.0f * scale, 1.0f * scale)
                drawCelMesh(flowerMesh, 1f, 1f, 1f)
            }
            PropType.FISHING_PIER -> {
                setModel(x, y + 0.45f * scale, z, rotDeg, 4.6f * scale, 0.28f * scale, 2.1f * scale)
                drawCelMesh(boxMesh, 0.46f, 0.32f, 0.20f)
                setModel(x + 1.8f * scale, y + 0.9f * scale, z, rotDeg, 0.22f * scale, 1.4f * scale, 0.22f * scale)
                drawCelMesh(cylMesh, 0.38f, 0.26f, 0.16f)
            }
            PropType.LOOM_STATION -> {
                setModel(x, y + 0.95f * scale, z, rotDeg, 2.0f * scale, 1.9f * scale, 0.9f * scale)
                drawCelMesh(boxMesh, 0.48f, 0.32f, 0.22f)
                setModel(x, y + 0.95f * scale, z + 0.06f * scale, rotDeg, 1.4f * scale, 1.35f * scale, 0.15f * scale)
                drawCelMesh(boxMesh, 0.68f, 0.42f, 0.98f, 0.22f, 0.10f, 0.38f)
            }
            PropType.ORE_CART -> {
                setModel(x, y + 0.65f * scale, z, rotDeg, 1.8f * scale, 0.95f * scale, 1.3f * scale)
                drawCelMesh(boxMesh, 0.34f, 0.36f, 0.42f)
                setModel(x, y + 1.15f * scale, z, rotDeg + 20f, 0.95f * scale, 0.72f * scale, 0.95f * scale)
                drawCelMesh(crystalMesh, 0.56f, 0.88f, 1.0f, 0.30f, 0.56f, 0.78f)
            }
            PropType.GLOW_MUSHROOM -> {
                setModel(x, y + 0.72f * scale, z, rotDeg, 0.34f * scale, 1.45f * scale, 0.34f * scale)
                drawCelMesh(limbMesh, 0.82f, 0.78f, 0.94f, 0.16f, 0.12f, 0.28f)
                setModel(x, y + 1.35f * scale, z, rotDeg, 0.95f * scale, 0.65f * scale, 0.95f * scale)
                drawCelMesh(domeMesh, 0.74f, 0.34f, 1.0f, 0.58f, 0.22f, 0.88f)
            }
            PropType.CRYSTAL_SPIRE -> {
                GLES30.glUniform1f(uSpecular, 0.96f)
                val c = region.palette.accentGlow
                setModel(x, y + 2.2f * scale, z, rotDeg, 1.35f * scale, 4.8f * scale, 1.35f * scale)
                drawCelMesh(crystalMesh, c.first, c.second, c.third, c.first * 0.35f, c.second * 0.35f, c.third * 0.35f)
            }
            PropType.PILLAR -> {
                setModel(x, y + 2.8f * scale, z, rotDeg, 1.25f * scale, 5.6f * scale, 1.25f * scale)
                drawCelMesh(cylMesh, 0.68f, 0.68f, 0.74f)
                setModel(x, y + 5.7f * scale, z, rotDeg, 1.7f * scale, 0.5f * scale, 1.7f * scale)
                drawCelMesh(boxMesh, 0.76f, 0.74f, 0.78f)
            }
            PropType.RUIN_ARCH -> {
                setModel(x - 2.2f * scale, y + 2.6f * scale, z, rotDeg, 1.0f * scale, 5.2f * scale, 1.0f * scale)
                drawCelMesh(boxMesh, 0.62f, 0.64f, 0.70f)
                setModel(x + 2.2f * scale, y + 2.6f * scale, z, rotDeg, 1.0f * scale, 5.2f * scale, 1.0f * scale)
                drawCelMesh(boxMesh, 0.62f, 0.64f, 0.70f)
                setModel(x, y + 5.4f * scale, z, rotDeg, 5.8f * scale, 0.95f * scale, 1.3f * scale)
                drawCelMesh(boxMesh, 0.68f, 0.70f, 0.76f)
            }
            PropType.BRIDGE_TOWER -> {
                setModel(x, y + 4.5f * scale, z, rotDeg, 4.2f * scale, 9.0f * scale, 4.2f * scale)
                drawCelMesh(boxMesh, 0.44f, 0.46f, 0.54f)
                setModel(x, y + 9.8f * scale, z, rotDeg + 45f, 5.8f * scale, 2.8f * scale, 5.8f * scale)
                drawCelMesh(coneMesh, 0.62f, 0.22f, 0.24f)
            }
            PropType.FLOATING_ISLAND -> {
                val bob = sin(time * 0.9f + x * 0.2f) * 0.85f
                setModel(x, y + bob, z, rotDeg, 6.2f * scale, 2.2f * scale, 6.2f * scale)
                drawCelMesh(cylMesh, 0.56f, 0.62f, 0.70f)
                setModel(x, y + bob - 2.6f * scale, z, rotDeg, 5.4f * scale, 4.4f * scale, 5.4f * scale)
                Matrix.rotateM(modelMatrix, 0, 180f, 1f, 0f, 0f)
                drawCelMesh(coneMesh, 0.38f, 0.42f, 0.54f)
                setModel(x, y + bob + 2.8f * scale, z, rotDeg, 1.2f * scale, 3.6f * scale, 1.2f * scale)
                drawCelMesh(boxMesh, 0.82f, 0.86f, 0.95f)
            }
            PropType.COTTAGE -> {
                setModel(x, y + 2.1f * scale, z, rotDeg, 5.2f * scale, 4.2f * scale, 4.6f * scale)
                drawCelMesh(boxMesh, 0.86f, 0.80f, 0.72f)
                setModel(x, y + 0.55f * scale, z, rotDeg, 5.4f * scale, 1.1f * scale, 4.8f * scale)
                drawCelMesh(boxMesh, 0.46f, 0.44f, 0.48f)
                setModel(x, y + 5.5f * scale, z, rotDeg + 45f, 6.8f * scale, 3.3f * scale, 6.8f * scale)
                drawCelMesh(coneMesh, 0.38f, 0.24f, 0.20f)
                setModel(x + 1.4f * scale, y + 6.2f * scale, z - 0.8f * scale, rotDeg, 0.75f * scale, 2.2f * scale, 0.75f * scale)
                drawCelMesh(boxMesh, 0.42f, 0.40f, 0.42f)
                val fx = sin(Math.toRadians(rotDeg.toDouble())).toFloat()
                val fz = cos(Math.toRadians(rotDeg.toDouble())).toFloat()
                setModel(x + fx * 2.38f * scale, y + 2.2f * scale, z + fz * 2.38f * scale, rotDeg, 1.35f * scale, 1.15f * scale, 0.16f)
                drawCelMesh(boxMesh, 1.0f, 0.82f, 0.38f, 0.95f, 0.65f, 0.18f)
            }
            PropType.CAMPFIRE -> {
                setModel(x, y + 0.28f * scale, z, rotDeg, 1.65f * scale, 0.45f * scale, 1.65f * scale)
                drawCelMesh(cylMesh, 0.36f, 0.26f, 0.20f)
                val flicker = 0.85f + sin(time * 12f) * 0.18f
                setModel(x, y + 1.08f * scale * flicker, z, time * 80f, 1.1f * scale, 1.9f * scale * flicker, 1.1f * scale)
                drawCelMesh(coneMesh, 1.0f, 0.58f, 0.16f, 1.0f, 0.52f, 0.12f)
            }
            PropType.CRAFT_TABLE -> {
                setModel(x, y + 0.7f * scale, z, rotDeg, 2.4f * scale, 1.4f * scale, 1.4f * scale)
                drawCelMesh(boxMesh, 0.48f, 0.32f, 0.20f)
                setModel(x, y + 1.55f * scale, z, time * 60f, 0.55f * scale, 0.65f * scale, 0.55f * scale)
                drawCelMesh(crystalMesh, 0.36f, 0.88f, 1.0f, 0.35f, 0.85f, 1.0f)
            }
            PropType.TENT -> {
                setModel(x, y + 1.5f * scale, z, rotDeg, 3.2f * scale, 3.0f * scale, 3.2f * scale)
                drawCelMesh(coneMesh, 0.76f, 0.34f, 0.28f)
            }
            PropType.BANNER -> {
                setModel(x, y + 2.6f * scale, z, rotDeg, 0.2f * scale, 5.2f * scale, 0.2f * scale)
                drawCelMesh(cylMesh, 0.42f, 0.32f, 0.20f)
                setModel(x + 0.5f * scale, y + 3.8f * scale, z, rotDeg + sin(time * 3f) * 8f, 1.1f * scale, 2.0f * scale, 0.1f)
                drawCelMesh(boxMesh, 0.22f, 0.38f, 0.72f, 0.06f, 0.12f, 0.24f)
            }
            PropType.BOULDER -> {
                setModel(x, y + 0.65f * scale, z, rotDeg, 2.2f * scale, 1.45f * scale, 1.9f * scale)
                drawCelMesh(sphereMesh, 0.50f, 0.50f, 0.54f)
            }
            PropType.WIND_VORTEX -> {
                for (i in 0..4) {
                    val h = (1.0f + i * 1.65f) * scale
                    val r = (1.5f + i * 0.78f) * scale
                    setModel(x, y + h, z, time * (120f + i * 25f), r, 0.28f * scale, r)
                    drawCelMesh(ringMesh, 0.34f, 0.96f, 0.68f, 0.34f, 0.92f, 0.64f)
                }
            }
            PropType.SAND_VORTEX -> {
                for (i in 0..4) {
                    val h = (1.0f + i * 1.75f) * scale
                    val r = (1.6f + i * 0.85f) * scale
                    setModel(x, y + h, z, time * (110f + i * 30f), r, 0.32f * scale, r)
                    drawCelMesh(ringMesh, 0.98f, 0.78f, 0.32f, 0.88f, 0.68f, 0.24f)
                }
            }
            PropType.FROST_NOVA -> {
                GLES30.glUniform1f(uSpecular, 0.98f)
                for (i in 0..6) {
                    val a = i * 51.4f
                    setModel(x + cos(Math.toRadians(a.toDouble())).toFloat() * 1.7f, y + 1.8f * scale, z + sin(Math.toRadians(a.toDouble())).toFloat() * 1.7f, a, 1.05f * scale, 4.4f * scale, 1.05f * scale)
                    Matrix.rotateM(modelMatrix, 0, 22f, 1f, 0f, 0f)
                    drawCelMesh(frostSpikeMesh, 0.52f, 0.88f, 1.0f, 0.28f, 0.65f, 0.85f)
                }
            }
            PropType.SCRIPT_OBELISK -> {
                GLES30.glUniform1f(uSpecular, 0.95f)
                val c = region.palette.accentGlow
                setModel(x, y + 2.2f * scale, z, rotDeg, 1.3f * scale, 4.4f * scale, 1.3f * scale)
                drawCelMesh(cylMesh, 0.26f, 0.28f, 0.42f)
                setModel(x, y + 5.8f * scale + sin(time * 2f) * 0.35f, z, time * 55f, 1.35f * scale, 1.95f * scale, 1.35f * scale)
                drawCelMesh(crystalMesh, c.first, c.second, c.third, c.first * 0.88f, c.second * 0.88f, c.third * 0.88f)
            }
            PropType.LANTERN_POST -> {
                setModel(x, y + 1.8f * scale, z, rotDeg, 0.22f * scale, 3.6f * scale, 0.22f * scale)
                drawCelMesh(cylMesh, 0.32f, 0.26f, 0.22f)
                setModel(x, y + 3.6f * scale, z, rotDeg, 0.55f * scale, 0.65f * scale, 0.55f * scale)
                drawCelMesh(boxMesh, 1.0f, 0.85f, 0.45f, 0.92f, 0.70f, 0.22f)
            }
            PropType.SHRUB_GLOW -> {
                val c = region.palette.accentGlow
                setModel(x, y + 0.45f * scale, z, rotDeg, 0.95f * scale, 0.75f * scale, 0.95f * scale)
                drawCelMesh(sphereMesh, c.first, c.second, c.third, c.first * 0.35f, c.second * 0.35f, c.third * 0.35f)
            }
            PropType.CELESTIAL_ARCH -> {
                val rad = Math.toRadians(rotDeg.toDouble())
                val ox = cos(rad).toFloat() * 4.4f * scale
                val oz = -sin(rad).toFloat() * 4.4f * scale
                // Stepped stone foundation plinth
                setModel(x, y + 0.35f * scale, z, rotDeg, 11.4f * scale, 0.7f * scale, 3.4f * scale)
                drawCelMesh(boxMesh, 0.60f, 0.66f, 0.74f)
                // Twin carved monolith pillars with gold caps
                for (side in floatArrayOf(-1f, 1f)) {
                    val px = x + ox * side
                    val pz = z + oz * side
                    setModel(px, y + 3.2f * scale, pz, rotDeg, 1.65f * scale, 6.2f * scale, 1.65f * scale)
                    drawCelMesh(cylMesh, 0.68f, 0.74f, 0.82f)
                    setModel(px, y + 6.35f * scale, pz, rotDeg, 2.15f * scale, 0.55f * scale, 2.15f * scale)
                    drawCelMesh(boxMesh, 0.88f, 0.76f, 0.46f, 0.14f, 0.10f, 0.03f)
                    setModel(px, y + 7.4f * scale, pz, rotDeg, 0.68f * scale, 1.6f * scale, 0.68f * scale)
                    drawCelMesh(coneMesh, 0.58f, 0.86f, 0.98f, 0.20f, 0.42f, 0.62f)
                }
                // Luminous vertical celestial ring gate
                GLES30.glUniform1f(uSpecular, 0.96f)
                setModel(x, y + 6.4f * scale, z, rotDeg, 4.95f * scale, 1.0f, 4.95f * scale)
                Matrix.rotateM(modelMatrix, 0, 90f, 1f, 0f, 0f)
                drawCelMesh(ringMesh, 0.82f, 0.90f, 0.98f, 0.22f, 0.44f, 0.68f)
                // Crown floating rune crystal
                val bob = sin(time * 1.8f) * 0.28f * scale
                setModel(x, y + 12.0f * scale + bob, z, time * 42f, 0.92f * scale, 1.65f * scale, 0.92f * scale)
                drawCelMesh(crystalMesh, 0.68f, 0.95f, 1.0f, 0.42f, 0.82f, 1.0f)
            }
            PropType.FOUNTAIN_SHRINE -> {
                // Outer carved stone basin (radius 2.9) & inner water pool (radius 2.425)
                setModel(x, y + 0.45f * scale, z, rotDeg, 5.8f * scale, 0.90f * scale, 5.8f * scale)
                drawCelMesh(cylMesh, 0.74f, 0.74f, 0.78f)
                GLES30.glUniform1f(uSpecular, 0.95f)
                setModel(x, y + 0.90f * scale, z, rotDeg, 4.85f * scale, 0.12f * scale, 4.85f * scale)
                drawCelMesh(cylMesh, 0.22f, 0.78f, 0.96f, 0.14f, 0.48f, 0.70f)
                // Flush stone coping rim (outerR 2.95, innerR 2.30)
                GLES30.glUniform1f(uSpecular, 0.22f)
                setModel(x, y + 0.97f * scale, z, rotDeg, 2.95f * scale, 1.0f, 2.95f * scale)
                drawCelMesh(ringMesh, 0.86f, 0.82f, 0.74f)
                // Central pedestal & aqua spire crystal
                setModel(x, y + 1.55f * scale, z, rotDeg, 1.15f * scale, 1.65f * scale, 1.15f * scale)
                drawCelMesh(cylMesh, 0.78f, 0.80f, 0.84f)
                setModel(x, y + 2.35f * scale, z, rotDeg, 1.95f * scale, 0.32f * scale, 1.95f * scale)
                drawCelMesh(cylMesh, 0.66f, 0.76f, 0.86f)
                val spireBob = sin(time * 2.4f) * 0.14f * scale
                setModel(x, y + 3.15f * scale + spireBob, z, time * 52f, 0.68f * scale, 1.35f * scale, 0.68f * scale)
                drawCelMesh(crystalMesh, 0.56f, 0.94f, 1.0f, 0.34f, 0.78f, 0.98f)
            }
            PropType.PATH_STONE -> {
                setModel(x, y + 0.03f * scale, z, rotDeg, 2.25f * scale, 0.14f * scale, 1.55f * scale)
                drawCelMesh(boxMesh, 0.76f, 0.73f, 0.66f)
                setModel(x + 0.42f * scale, y + 0.05f * scale, z + 0.22f * scale, rotDeg + 18f, 1.05f * scale, 0.12f * scale, 0.88f * scale)
                drawCelMesh(boxMesh, 0.70f, 0.68f, 0.62f)
            }
        }
    }

    /**
     * Distinct 8-element silhouettes with 4-phase alpha/scale progression:
     * anticipation (0..0.18) -> action burst (0.18..0.52) -> impact peak (0.52..0.72) -> dissipation (0.72..1.0).
     */
    private fun drawVfx(vfx: RenderVfx, globalTime: Float, reduced: Boolean) {
        val p = vfx.progress.coerceIn(0f, 1f)
        val alphaCurve = when {
            p < 0.14f -> p / 0.14f
            p < 0.52f -> 1.0f
            else -> (1f - (p - 0.52f) / 0.48f).coerceIn(0f, 1f)
        } * (if (reduced) 0.55f else 1.0f)
        val grow = 0.52f + sin(p * PI.toFloat() * 0.75f) * 0.92f
        val r = vfx.r; val g = vfx.g; val b = vfx.b

        // Element-specific layered silhouette accents across all 8 canonical elements
        when (vfx.element) {
            ElementType.CRYO -> {
                val spikes = if (reduced) 4 else 6
                for (i in 0 until spikes) {
                    val a = i * (360f / spikes) + vfx.yawDeg
                    val rad = Math.toRadians(a.toDouble())
                    val dist = vfx.radius * 0.44f * grow
                    setModel(vfx.x + sin(rad).toFloat() * dist, vfx.y, vfx.z + cos(rad).toFloat() * dist, a, 0.58f * grow, 1.15f * grow, 0.58f * grow)
                    Matrix.rotateM(modelMatrix, 0, 26f, 1f, 0f, 0f)
                    drawGlowMesh(frostSpikeMesh, 0.52f, 0.90f, 1.0f, alphaCurve * 0.85f)
                }
                drawGlowRing(vfx.x, vfx.y + 0.12f, vfx.z, -globalTime * 110f, vfx.radius * grow * 0.92f, 0.72f, 0.96f, 1.0f, alphaCurve * 0.65f, ringMesh)
            }
            ElementType.ELECTRO -> {
                val bolts = if (reduced) 2 else 4
                for (i in 0 until bolts) {
                    val a = i * (360f / bolts) + globalTime * 210f
                    setModel(vfx.x, vfx.y, vfx.z, a, 1.15f * grow, vfx.radius * 0.62f, 1.15f * grow)
                    drawGlowMesh(lightningMesh, 0.72f, 0.52f, 1.0f, alphaCurve * 0.95f)
                }
                drawGlowRing(vfx.x, vfx.y + 0.25f, vfx.z, globalTime * 180f, vfx.radius * grow * 0.85f, 0.56f, 0.90f, 1.0f, alphaCurve * 0.72f, ringMesh)
            }
            ElementType.GEO -> {
                val shards = if (reduced) 3 else 5
                for (i in 0 until shards) {
                    val a = i * (360f / shards) + 22f
                    val rad = Math.toRadians(a.toDouble())
                    val dist = vfx.radius * 0.48f * grow
                    setModel(vfx.x + sin(rad).toFloat() * dist, vfx.y + 0.48f * grow, vfx.z + cos(rad).toFloat() * dist, a, 0.58f, 1.28f * grow, 0.58f)
                    drawGlowMesh(hexShardMesh, 0.96f, 0.76f, 0.34f, alphaCurve * 0.86f)
                }
                drawGlowRing(vfx.x, vfx.y + 0.14f, vfx.z, globalTime * 75f, vfx.radius * grow * 1.05f, 1.0f, 0.82f, 0.38f, alphaCurve * 0.70f, ringMesh)
            }
            ElementType.PYRO -> {
                setModel(vfx.x, vfx.y + 0.45f, vfx.z, globalTime * 165f, vfx.radius * 0.58f * grow, 2.25f * grow, vfx.radius * 0.58f * grow)
                drawGlowMesh(coneMesh, 1.0f, 0.44f, 0.14f, alphaCurve * 0.78f)
                drawGlowRing(vfx.x, vfx.y + 0.65f, vfx.z, -globalTime * 220f, vfx.radius * grow * 0.82f, 1.0f, 0.74f, 0.24f, alphaCurve * 0.72f, slashMesh)
            }
            ElementType.ANEMO -> {
                drawGlowRing(vfx.x, vfx.y + 0.55f, vfx.z, globalTime * 230f, vfx.radius * grow * 1.12f, 0.38f, 0.98f, 0.72f, alphaCurve * 0.72f, slashMesh)
                drawGlowRing(vfx.x, vfx.y + 1.25f, vfx.z, -globalTime * 190f, vfx.radius * grow * 0.78f, 0.72f, 1.0f, 0.82f, alphaCurve * 0.58f, ringMesh)
            }
            ElementType.HYDRO -> {
                drawGlowRing(vfx.x, vfx.y + 0.35f, vfx.z, globalTime * 175f, vfx.radius * grow * 1.05f, 0.28f, 0.76f, 1.0f, alphaCurve * 0.78f, slashMesh)
                drawGlowRing(vfx.x, vfx.y + 0.15f, vfx.z, -globalTime * 130f, vfx.radius * grow * 0.92f, 0.68f, 0.94f, 1.0f, alphaCurve * 0.55f, ringMesh)
            }
            ElementType.SOLAR -> {
                drawGlowRing(vfx.x, vfx.y + 0.22f, vfx.z, globalTime * 105f, vfx.radius * grow * 1.08f, 1.0f, 0.90f, 0.42f, alphaCurve * 0.80f, ringMesh)
                setModel(vfx.x, vfx.y + 1.4f * grow, vfx.z, -globalTime * 140f, 0.42f * grow, 0.62f * grow, 0.42f * grow)
                drawGlowMesh(crystalMesh, 1.0f, 0.94f, 0.62f, alphaCurve * 0.76f)
            }
            ElementType.VOID -> {
                drawGlowRing(vfx.x, vfx.y + 0.28f, vfx.z, -globalTime * 145f, vfx.radius * grow * 1.02f, 0.78f, 0.30f, 1.0f, alphaCurve * 0.82f, ringMesh)
                setModel(vfx.x, vfx.y + 0.95f, vfx.z, globalTime * 135f, vfx.radius * 0.34f * grow, 1.35f * grow, vfx.radius * 0.34f * grow)
                drawGlowMesh(coneMesh, 0.58f, 0.18f, 0.92f, alphaCurve * 0.64f)
            }
        }

        when (vfx.kind) {
            VfxKind.SLASH_ARC -> {
                setModel(vfx.x, vfx.y, vfx.z, vfx.yawDeg, vfx.radius * grow, 1f, vfx.radius * grow)
                drawGlowMesh(slashMesh, r, g, b, alphaCurve * 0.95f)
                setModel(vfx.x, vfx.y + 0.14f, vfx.z, vfx.yawDeg + 16f, vfx.radius * grow * 0.82f, 1f, vfx.radius * grow * 0.82f)
                drawGlowMesh(slashMesh, 1f, 1f, 1f, alphaCurve * 0.62f)
            }
            VfxKind.ARROW_BEAM -> {
                setModel(vfx.x, vfx.y, vfx.z, vfx.yawDeg, 0.46f * (1.1f - p * 0.5f), 0.46f, vfx.radius)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.5f)
                drawGlowMesh(boxMesh, r, g, b, alphaCurve * 0.95f)
                setModel(vfx.x, vfx.y, vfx.z, vfx.yawDeg, 0.18f, 0.18f, vfx.radius * 0.95f)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.5f)
                drawGlowMesh(boxMesh, 1f, 1f, 1f, alphaCurve * 0.85f)
            }
            VfxKind.AEGIS_DOME -> {
                setModel(vfx.x, vfx.y, vfx.z, globalTime * 45f, vfx.radius * grow, vfx.radius * grow, vfx.radius * grow)
                drawGlowMesh(domeMesh, r, g, b, alphaCurve * 0.52f)
            }
            VfxKind.SOLAR_PILLAR -> {
                setModel(vfx.x, vfx.y + 6.5f, vfx.z, globalTime * 80f, vfx.radius * 0.65f, 15f, vfx.radius * 0.65f)
                drawGlowMesh(cylMesh, r, g, b, alphaCurve * 0.72f)
                drawGlowRing(vfx.x, vfx.y + 0.15f, vfx.z, globalTime * 90f, vfx.radius * grow, r, g, b, alphaCurve * 0.95f, ringMesh)
                drawGlowRing(vfx.x, vfx.y + 0.42f, vfx.z, -globalTime * 120f, vfx.radius * grow * 0.72f, 1f, 0.96f, 0.72f, alphaCurve * 0.75f, ringMesh)
            }
            VfxKind.CONVERGENCE_RING, VfxKind.HEAL_RING, VfxKind.DASH_RING, VfxKind.BOSS_SLAM -> {
                drawGlowRing(vfx.x, vfx.y + 0.16f, vfx.z, globalTime * 120f, vfx.radius * grow, r, g, b, alphaCurve * 0.90f, ringMesh)
                drawGlowRing(vfx.x, vfx.y + 0.65f, vfx.z, -globalTime * 95f, vfx.radius * grow * 0.74f, 1f, 1f, 1f, alphaCurve * 0.62f, ringMesh)
            }
            VfxKind.VOID_SIGIL -> {
                setModel(vfx.x, vfx.y + 0.5f, vfx.z, globalTime * 90f, vfx.radius * grow, 0.25f, vfx.radius * grow)
                drawGlowMesh(ringMesh, r, g, b, alphaCurve * 0.95f)
                setModel(vfx.x, vfx.y + 1.8f, vfx.z, -globalTime * 110f, vfx.radius * 0.68f * grow, vfx.radius * 0.68f, vfx.radius * 0.68f)
                drawGlowMesh(crystalMesh, r, g, b, alphaCurve * 0.72f)
            }
            VfxKind.HIT_BURST -> {
                setModel(vfx.x, vfx.y, vfx.z, globalTime * 160f, vfx.radius * grow, vfx.radius * grow, vfx.radius * grow)
                drawGlowMesh(crystalMesh, r, g, b, alphaCurve * 0.88f)
                drawGlowRing(vfx.x, vfx.y, vfx.z, -globalTime * 140f, vfx.radius * grow * 1.15f, 1f, 1f, 1f, alphaCurve * 0.55f, ringMesh)
            }
        }
    }

    private fun drawWeatherParticles(frame: RenderFrame, region: RegionDef): Int {
        val count = (72 * frame.particleScale).toInt().coerceIn(14, maxParticles)
        val r: Float; val g: Float; val b: Float; val a: Float
        when (region.weather) {
            WeatherType.SNOW -> { r = 0.94f; g = 0.98f; b = 1.0f; a = 0.78f }
            WeatherType.SANDSTORM -> { r = 0.98f; g = 0.80f; b = 0.42f; a = 0.52f }
            WeatherType.SPORES -> { r = 0.84f; g = 0.46f; b = 1.0f; a = 0.72f }
            WeatherType.STORM -> { r = 0.58f; g = 0.88f; b = 1.0f; a = 0.68f }
            WeatherType.BREEZE -> { r = 0.66f; g = 1.0f; b = 0.78f; a = 0.58f }
            WeatherType.CLEAR -> { r = 1.0f; g = 0.84f; b = 0.44f; a = 0.62f }
        }
        val t = frame.globalTime
        val anchorX = if (frame.isMenuVista) frame.lookX else frame.playerX
        val anchorZ = if (frame.isMenuVista) frame.lookZ else frame.playerZ
        val fallSpeed = if (region.weather == WeatherType.SNOW) 2.2f else 0.75f
        for (i in 0 until count) {
            val seed = pSeed[i]
            val rad = pRadius[i]
            val px = anchorX + sin(seed + t * 0.32f * pSpeed[i]) * rad
            val pz = anchorZ + cos(seed * 1.3f + t * 0.25f * pSpeed[i]) * rad
            val py = frame.playerY + 1.0f + ((14f - (t * fallSpeed * pSpeed[i] + pHeightOffset[i]) % 14f))
            val sc = pScale[i]
            setModel(px, py, pz, t * 72f + seed, sc, sc, sc)
            drawGlowMesh(crystalMesh, r, g, b, a)
        }
        return count
    }

    private fun setModel(x: Float, y: Float, z: Float, yawDeg: Float, sx: Float, sy: Float, sz: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
    }

    private fun drawCelMesh(
        mesh: MeshData,
        tr: Float, tg: Float, tb: Float,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        normalMat[0] = modelMatrix[0]; normalMat[1] = modelMatrix[1]; normalMat[2] = modelMatrix[2]
        normalMat[3] = modelMatrix[4]; normalMat[4] = modelMatrix[5]; normalMat[5] = modelMatrix[6]
        normalMat[6] = modelMatrix[8]; normalMat[7] = modelMatrix[9]; normalMat[8] = modelMatrix[10]

        GLES30.glUniformMatrix4fv(uMVP, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix3fv(uNormalMat, 1, false, normalMat, 0)
        GLES30.glUniform3f(uTint, tr, tg, tb)
        GLES30.glUniform3f(uEmissive, er, eg, eb)
        mesh.drawColored()
        frameDrawCalls++
    }

    private fun drawGlowMesh(mesh: MeshData, r: Float, g: Float, b: Float, a: Float) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(gMVP, 1, false, mvpMatrix, 0)
        GLES30.glUniform4f(gColor, r, g, b, a)
        mesh.drawPosOnly()
        frameDrawCalls++
    }

    private fun drawGlowRing(
        x: Float, y: Float, z: Float, yawDeg: Float, radius: Float,
        r: Float, g: Float, b: Float, a: Float, mesh: MeshData
    ) {
        setModel(x, y, z, yawDeg, radius, 1f, radius)
        drawGlowMesh(mesh, r, g, b, a)
    }

    fun release() {
        celShader?.release(); celShader = null
        waterShader?.release(); waterShader = null
        glowShader?.release(); glowShader = null
        skyShader?.release(); skyShader = null
        shadowShader?.release(); shadowShader = null
        postFxShader?.release(); postFxShader = null
        worldShadersReady = false
        if (worldMeshesReady && ::boxMesh.isInitialized) {
            boxMesh.release(); cylMesh.release(); coneMesh.release(); crystalMesh.release()
            hexShardMesh.release(); frostSpikeMesh.release(); lightningMesh.release(); cloudBankMesh.release()
            ringMesh.release(); slashMesh.release(); domeMesh.release(); sphereMesh.release()
            limbMesh.release(); bladeMesh.release(); bowMesh.release(); wingMesh.release()
            mountainRingMesh.release(); waterPlaneMesh.release(); waterfallMesh.release()
            grassMesh.release(); flowerMesh.release()
        }
        worldMeshesReady = false
        warmupStage = 0
        terrainMesh?.release(); terrainMesh = null
        if (quadVao != 0) { GLES30.glDeleteVertexArrays(1, intArrayOf(quadVao), 0); quadVao = 0 }
        if (quadVbo != 0) { GLES30.glDeleteBuffers(1, intArrayOf(quadVbo), 0); quadVbo = 0 }
        releaseShadowFbo()
        releasePostFbo()
    }
}

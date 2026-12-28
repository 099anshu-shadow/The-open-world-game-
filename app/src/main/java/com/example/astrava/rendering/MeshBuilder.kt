package com.example.astrava.rendering

import android.opengl.GLES30
import com.example.astrava.data.models.RegionDef
import com.example.astrava.game.world.WorldManager
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * GPU-backed mesh using lazily initialized VAO + VBO to eliminate per-draw CPU uploads.
 * Keeps vertices only until first GL upload, then releases cleanly via [release].
 */
class MeshData(vertices: FloatArray, val vertexCount: Int, val strideFloats: Int = 9) {
    private val cpuData: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    private var vaoId: Int = 0
    private var vboId: Int = 0
    private var uploaded: Boolean = false

    private fun ensureUploaded() {
        if (uploaded) return
        val vaos = IntArray(1)
        val vbos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(1, vbos, 0)
        vaoId = vaos[0]
        vboId = vbos[0]

        val strideBytes = strideFloats * 4
        cpuData.position(0)
        GLES30.glBindVertexArray(vaoId)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            cpuData.capacity() * 4,
            cpuData,
            GLES30.GL_STATIC_DRAW
        )

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, strideBytes, 0)
        if (strideFloats >= 6) {
            GLES30.glEnableVertexAttribArray(1)
            GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, strideBytes, 12)
        }
        if (strideFloats >= 9) {
            GLES30.glEnableVertexAttribArray(2)
            GLES30.glVertexAttribPointer(2, 3, GLES30.GL_FLOAT, false, strideBytes, 24)
        }
        GLES30.glBindVertexArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        uploaded = true
    }

    fun drawColored(mode: Int = GLES30.GL_TRIANGLES) {
        ensureUploaded()
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawArrays(mode, 0, vertexCount)
        GLES30.glBindVertexArray(0)
    }

    fun drawPosOnly(mode: Int = GLES30.GL_TRIANGLES) {
        ensureUploaded()
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawArrays(mode, 0, vertexCount)
        GLES30.glBindVertexArray(0)
    }

    fun release() {
        if (!uploaded) return
        val vaos = intArrayOf(vaoId)
        val vbos = intArrayOf(vboId)
        GLES30.glDeleteVertexArrays(1, vaos, 0)
        GLES30.glDeleteBuffers(1, vbos, 0)
        vaoId = 0
        vboId = 0
        uploaded = false
    }
}

object MeshBuilder {
    private fun pushVert(out: MutableList<Float>, x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, r: Float, g: Float, b: Float) {
        out.add(x); out.add(y); out.add(z)
        out.add(nx); out.add(ny); out.add(nz)
        out.add(r); out.add(g); out.add(b)
    }

    private fun pushTri(
        out: MutableList<Float>,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        r: Float, g: Float, b: Float
    ) {
        val ux = x2 - x1; val uy = y2 - y1; val uz = z2 - z1
        val vx = x3 - x1; val vy = y3 - y1; val vz = z3 - z1
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
        nx /= len; ny /= len; nz /= len
        pushVert(out, x1, y1, z1, nx, ny, nz, r, g, b)
        pushVert(out, x2, y2, z2, nx, ny, nz, r, g, b)
        pushVert(out, x3, y3, z3, nx, ny, nz, r, g, b)
    }

    private fun pushQuad(
        out: MutableList<Float>,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float,
        r: Float, g: Float, b: Float
    ) {
        pushTri(out, x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b)
        pushTri(out, x1, y1, z1, x3, y3, z3, x4, y4, z4, r, g, b)
    }

    fun unitBox(): MeshData {
        val out = mutableListOf<Float>()
        val s = 0.5f
        pushQuad(out, -s, -s, s, s, -s, s, s, s, s, -s, s, s, 1f, 1f, 1f)
        pushQuad(out, s, -s, -s, -s, -s, -s, -s, s, -s, s, s, -s, 1f, 1f, 1f)
        pushQuad(out, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, 1f, 1f, 1f)
        pushQuad(out, s, -s, s, s, -s, -s, s, s, -s, s, s, s, 1f, 1f, 1f)
        pushQuad(out, -s, s, s, s, s, s, s, s, -s, -s, s, -s, 1f, 1f, 1f)
        pushQuad(out, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, 1f, 1f, 1f)
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun cylinder(segments: Int = 12, topScale: Float = 1f): MeshData {
        val out = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val bx0 = c0 * 0.5f; val bz0 = s0 * 0.5f
            val bx1 = c1 * 0.5f; val bz1 = s1 * 0.5f
            val tx0 = bx0 * topScale; val tz0 = bz0 * topScale
            val tx1 = bx1 * topScale; val tz1 = bz1 * topScale
            pushQuad(out, bx0, -0.5f, bz0, bx1, -0.5f, bz1, tx1, 0.5f, tz1, tx0, 0.5f, tz0, 1f, 1f, 1f)
            if (topScale > 0.02f) {
                pushTri(out, 0f, 0.5f, 0f, tx1, 0.5f, tz1, tx0, 0.5f, tz0, 1f, 1f, 1f)
            }
            pushTri(out, 0f, -0.5f, 0f, bx0, -0.5f, bz0, bx1, -0.5f, bz1, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun cone(segments: Int = 10): MeshData = cylinder(segments, 0.0f)

    /** Hexagonal stone shard for GEO elemental VFX. */
    fun hexShard(): MeshData = cylinder(6, 0.35f)

    /** Sharp tapered ice spike for CRYO elemental VFX. */
    fun frostSpike(): MeshData {
        val out = mutableListOf<Float>()
        val segs = 5
        for (i in 0 until segs) {
            val a0 = (i.toFloat() / segs) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segs) * 2f * PI.toFloat()
            val bx0 = cos(a0) * 0.24f; val bz0 = sin(a0) * 0.24f
            val bx1 = cos(a1) * 0.24f; val bz1 = sin(a1) * 0.24f
            val mx0 = cos(a0) * 0.14f; val mz0 = sin(a0) * 0.14f
            val mx1 = cos(a1) * 0.14f; val mz1 = sin(a1) * 0.14f
            pushQuad(out, bx0, 0f, bz0, bx1, 0f, bz1, mx1, 0.65f, mz1, mx0, 0.65f, mz0, 1f, 1f, 1f)
            pushTri(out, mx0, 0.65f, mz0, mx1, 0.65f, mz1, 0f, 1.55f, 0f, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    /** Jagged lightning ribbon for ELECTRO elemental VFX. */
    fun lightningBolt(): MeshData {
        val out = mutableListOf<Float>()
        val pts = arrayOf(
            Pair(0f, 0f), Pair(0.18f, 0.45f), Pair(-0.14f, 0.90f),
            Pair(0.22f, 1.45f), Pair(-0.10f, 1.95f), Pair(0.04f, 2.55f)
        )
        for (i in 0 until pts.size - 1) {
            val (x0, y0) = pts[i]
            val (x1, y1) = pts[i + 1]
            val w = 0.08f * (1f - i * 0.10f)
            pushQuad(out, x0 - w, y0, 0f, x0 + w, y0, 0f, x1 + w, y1, 0f, x1 - w, y1, 0f, 1f, 1f, 1f)
            pushQuad(out, x0, y0, -w, x0, y0, w, x1, y1, w, x1, y1, -w, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    /** Soft sculpted 3D cloud band mesh hovering above the horizon. */
    fun cloudBank(): MeshData {
        val out = mutableListOf<Float>()
        val puffs = arrayOf(
            Triple(0f, 0f, 1.0f),
            Triple(-1.35f, -0.22f, 0.72f),
            Triple(1.38f, -0.18f, 0.76f),
            Triple(-0.62f, 0.25f, 0.78f),
            Triple(0.68f, 0.22f, 0.80f)
        )
        for ((ox, oy, s) in puffs) {
            val segs = 8
            for (i in 0 until segs) {
                val a0 = (i.toFloat() / segs) * 2f * PI.toFloat()
                val a1 = ((i + 1).toFloat() / segs) * 2f * PI.toFloat()
                val x0 = ox + cos(a0) * 1.15f * s; val z0 = sin(a0) * 0.72f * s
                val x1 = ox + cos(a1) * 1.15f * s; val z1 = sin(a1) * 0.72f * s
                pushTri(out, ox, oy + 0.55f * s, 0f, x1, oy - 0.15f * s, z1, x0, oy - 0.15f * s, z0, 1f, 1f, 1f)
                pushTri(out, ox, oy - 0.30f * s, 0f, x0, oy - 0.15f * s, z0, x1, oy - 0.15f * s, z1, 0.88f, 0.92f, 0.98f)
            }
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun octaCrystal(): MeshData {
        val out = mutableListOf<Float>()
        val pts = arrayOf(
            floatArrayOf(0f, 0.85f, 0f),
            floatArrayOf(0.45f, 0f, 0f),
            floatArrayOf(0f, 0f, 0.45f),
            floatArrayOf(-0.45f, 0f, 0f),
            floatArrayOf(0f, 0f, -0.45f),
            floatArrayOf(0f, -0.85f, 0f)
        )
        for (i in 0 until 4) {
            val a = pts[1 + i]
            val b = pts[1 + (i + 1) % 4]
            pushTri(out, pts[0][0], pts[0][1], pts[0][2], b[0], b[1], b[2], a[0], a[1], a[2], 1f, 1f, 1f)
            pushTri(out, pts[5][0], pts[5][1], pts[5][2], a[0], a[1], a[2], b[0], b[1], b[2], 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun ring(segments: Int = 28, innerR: Float = 0.78f, outerR: Float = 1.0f): MeshData {
        val out = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            pushQuad(
                out,
                c0 * innerR, 0f, s0 * innerR,
                c0 * outerR, 0f, s0 * outerR,
                c1 * outerR, 0f, s1 * outerR,
                c1 * innerR, 0f, s1 * innerR,
                1f, 1f, 1f
            )
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun slashArc(segments: Int = 14): MeshData {
        val out = mutableListOf<Float>()
        for (i in 0 until segments) {
            val t0 = i.toFloat() / segments
            val t1 = (i + 1).toFloat() / segments
            val a0 = -1.2f + t0 * 2.4f
            val a1 = -1.2f + t1 * 2.4f
            val rIn0 = 0.45f + sin(t0 * PI).toFloat() * 0.1f
            val rOut0 = 0.95f + sin(t0 * PI).toFloat() * 0.25f
            val rIn1 = 0.45f + sin(t1 * PI).toFloat() * 0.1f
            val rOut1 = 0.95f + sin(t1 * PI).toFloat() * 0.25f
            pushQuad(
                out,
                sin(a0) * rIn0, 0f, cos(a0) * rIn0,
                sin(a0) * rOut0, 0.08f, cos(a0) * rOut0,
                sin(a1) * rOut1, 0.08f, cos(a1) * rOut1,
                sin(a1) * rIn1, 0f, cos(a1) * rIn1,
                1f, 1f, 1f
            )
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun dome(rings: Int = 8, segs: Int = 16): MeshData {
        val out = mutableListOf<Float>()
        for (r in 0 until rings) {
            val p0 = (r.toFloat() / rings) * (PI.toFloat() * 0.5f)
            val p1 = ((r + 1).toFloat() / rings) * (PI.toFloat() * 0.5f)
            val y0 = sin(p0); val rad0 = cos(p0)
            val y1 = sin(p1); val rad1 = cos(p1)
            for (s in 0 until segs) {
                val a0 = (s.toFloat() / segs) * 2f * PI.toFloat()
                val a1 = ((s + 1).toFloat() / segs) * 2f * PI.toFloat()
                val x00 = cos(a0) * rad0; val z00 = sin(a0) * rad0
                val x01 = cos(a1) * rad0; val z01 = sin(a1) * rad0
                val x10 = cos(a0) * rad1; val z10 = sin(a0) * rad1
                val x11 = cos(a1) * rad1; val z11 = sin(a1) * rad1
                pushQuad(out, x00, y0, z00, x01, y0, z01, x11, y1, z11, x10, y1, z10, 1f, 1f, 1f)
            }
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun sphere(rings: Int = 8, segs: Int = 12): MeshData {
        val out = mutableListOf<Float>()
        for (r in 0 until rings) {
            val p0 = -PI.toFloat() * 0.5f + (r.toFloat() / rings) * PI.toFloat()
            val p1 = -PI.toFloat() * 0.5f + ((r + 1).toFloat() / rings) * PI.toFloat()
            val y0 = sin(p0) * 0.5f; val rad0 = cos(p0) * 0.5f
            val y1 = sin(p1) * 0.5f; val rad1 = cos(p1) * 0.5f
            for (s in 0 until segs) {
                val a0 = (s.toFloat() / segs) * 2f * PI.toFloat()
                val a1 = ((s + 1).toFloat() / segs) * 2f * PI.toFloat()
                val x00 = cos(a0) * rad0; val z00 = sin(a0) * rad0
                val x01 = cos(a1) * rad0; val z01 = sin(a1) * rad0
                val x10 = cos(a0) * rad1; val z10 = sin(a0) * rad1
                val x11 = cos(a1) * rad1; val z11 = sin(a1) * rad1
                pushSmoothQuad(out, x00, y0, z00, x01, y0, z01, x11, y1, z11, x10, y1, z10)
            }
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    private fun pushSmoothQuad(
        out: MutableList<Float>,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float
    ) {
        fun emit(x: Float, y: Float, z: Float) {
            val l = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-5f)
            pushVert(out, x, y, z, x / l, y / l, z / l, 1f, 1f, 1f)
        }
        emit(x1, y1, z1); emit(x2, y2, z2); emit(x3, y3, z3)
        emit(x1, y1, z1); emit(x3, y3, z3); emit(x4, y4, z4)
    }

    fun taperedLimb(topR: Float = 0.5f, botR: Float = 0.34f, segs: Int = 10): MeshData {
        val out = mutableListOf<Float>()
        for (i in 0 until segs) {
            val a0 = (i.toFloat() / segs) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segs) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            pushQuad(
                out,
                c0 * botR, -0.5f, s0 * botR,
                c1 * botR, -0.5f, s1 * botR,
                c1 * topR, 0.5f, s1 * topR,
                c0 * topR, 0.5f, s0 * topR,
                1f, 1f, 1f
            )
            pushTri(out, 0f, 0.5f, 0f, c1 * topR, 0.5f, s1 * topR, c0 * topR, 0.5f, s0 * topR, 1f, 1f, 1f)
            pushTri(out, 0f, -0.5f, 0f, c0 * botR, -0.5f, s0 * botR, c1 * botR, -0.5f, s1 * botR, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun curvedBlade(): MeshData {
        val out = mutableListOf<Float>()
        val segs = 6
        for (i in 0 until segs) {
            val t0 = i.toFloat() / segs
            val t1 = (i + 1).toFloat() / segs
            val y0 = t0 * 1.35f; val y1 = t1 * 1.35f
            val w0 = (1f - t0 * 0.85f) * 0.085f; val w1 = (1f - t1 * 0.85f) * 0.085f
            val c0 = t0 * t0 * 0.14f; val c1 = t1 * t1 * 0.14f
            val thick = 0.024f * (1f - t0 * 0.5f)
            pushQuad(out, -thick, y0, c0 - w0, thick, y0, c0 + w0 * 0.1f, thick, y1, c1 + w1 * 0.1f, -thick, y1, c1 - w1, 1f, 1f, 1f)
            pushQuad(out, thick, y0, c0 + w0 * 0.1f, -thick, y0, c0 + w0, -thick, y1, c1 + w1, thick, y1, c1 + w1 * 0.1f, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun recurveBow(): MeshData {
        val out = mutableListOf<Float>()
        val segs = 12
        for (i in 0 until segs) {
            val t0 = (i.toFloat() / segs) * 2f - 1f
            val t1 = ((i + 1).toFloat() / segs) * 2f - 1f
            val y0 = t0 * 0.72f; val y1 = t1 * 0.72f
            val z0 = -t0 * t0 * 0.34f + sin(kotlin.math.abs(t0) * PI.toFloat()) * 0.12f
            val z1 = -t1 * t1 * 0.34f + sin(kotlin.math.abs(t1) * PI.toFloat()) * 0.12f
            val w = 0.036f
            pushQuad(out, -w, y0, z0, w, y0, z0, w, y1, z1, -w, y1, z1, 1f, 1f, 1f)
            pushQuad(out, w, y0, z0, -w, y0, z0 - 0.04f, -w, y1, z1 - 0.04f, w, y1, z1, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun dragonWing(): MeshData {
        val out = mutableListOf<Float>()
        pushTri(out, 0f, 0f, 0f, 0.9f, 0.55f, -0.15f, 0.45f, -0.25f, -0.1f, 1f, 1f, 1f)
        pushTri(out, 0.9f, 0.55f, -0.15f, 1.85f, 0.35f, -0.35f, 0.95f, -0.45f, -0.22f, 1f, 1f, 1f)
        pushTri(out, 0.45f, -0.25f, -0.1f, 0.9f, 0.55f, -0.15f, 0.95f, -0.45f, -0.22f, 1f, 1f, 1f)
        pushTri(out, 1.85f, 0.35f, -0.35f, 1.4f, -0.3f, -0.3f, 0.95f, -0.45f, -0.22f, 1f, 1f, 1f)
        pushTri(out, 0.45f, -0.25f, -0.1f, 0.9f, 0.55f, -0.15f, 0f, 0f, 0f, 0.85f, 0.85f, 0.92f)
        pushTri(out, 0.95f, -0.45f, -0.22f, 1.85f, 0.35f, -0.35f, 0.9f, 0.55f, -0.15f, 0.85f, 0.85f, 0.92f)
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun distantMountainRing(radius: Float = 72f, segments: Int = 44, baseHeight: Float = 14f): MeshData {
        val out = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val aMid = (a0 + a1) * 0.5f
            val peakH = baseHeight * (0.62f + 0.55f * (sin(i * 1.7f) * 0.5f + 0.5f) + 0.25f * cos(i * 3.1f))
            val rIn = radius - 10f
            val rOut = radius + 6f
            val p0x = cos(a0) * rIn; val p0z = sin(a0) * rIn
            val p1x = cos(a1) * rIn; val p1z = sin(a1) * rIn
            val peakX = cos(aMid) * rOut; val peakZ = sin(aMid) * rOut
            val baseC = 0.72f; val topC = 1.0f
            pushTri(out, p0x, -2.5f, p0z, p1x, -2.5f, p1z, peakX, peakH, peakZ, baseC, baseC * 1.02f, topC)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun waterPlane(halfSize: Float = 46f, segs: Int = 18): MeshData {
        val out = mutableListOf<Float>()
        val step = (halfSize * 2f) / segs
        for (iz in 0 until segs) {
            val z0 = -halfSize + iz * step; val z1 = z0 + step
            for (ix in 0 until segs) {
                val x0 = -halfSize + ix * step; val x1 = x0 + step
                pushQuad(out, x0, 0f, z0, x0, 0f, z1, x1, 0f, z1, x1, 0f, z0, 1f, 1f, 1f)
            }
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun waterfallRibbon(width: Float = 3.2f, height: Float = 8.5f, segs: Int = 8): MeshData {
        val out = mutableListOf<Float>()
        val hw = width * 0.5f
        for (i in 0 until segs) {
            val t0 = i.toFloat() / segs; val t1 = (i + 1).toFloat() / segs
            val y0 = height * (1f - t0); val y1 = height * (1f - t1)
            val z0 = t0 * t0 * 1.4f; val z1 = t1 * t1 * 1.4f
            pushQuad(out, -hw, y0, z0, -hw, y1, z1, hw, y1, z1, hw, y0, z0, 1f, 1f, 1f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun grassTuftCluster(): MeshData {
        val out = mutableListOf<Float>()
        val offsets = arrayOf(
            Triple(0f, 0f, 0f),
            Triple(0.32f, 0.14f, 45f),
            Triple(-0.28f, 0.22f, -35f),
            Triple(0.18f, -0.32f, 80f),
            Triple(-0.22f, -0.24f, 130f)
        )
        for ((ox, oz, deg) in offsets) {
            val a = deg * PI.toFloat() / 180f
            val dx = cos(a) * 0.16f; val dz = sin(a) * 0.16f
            val h = 0.48f + kotlin.math.abs(ox) * 0.45f
            pushTri(out, ox - dx, 0f, oz - dz, ox + dx, 0f, oz + dz, ox + dz * 0.35f, h, oz - dx * 0.35f, 0.85f, 1.0f, 0.82f)
            pushTri(out, ox + dx, 0f, oz + dz, ox - dx, 0f, oz - dz, ox - dz * 0.35f, h * 0.92f, oz + dx * 0.35f, 0.78f, 0.96f, 0.76f)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun flowerPatch(): MeshData {
        val out = mutableListOf<Float>()
        val pts = arrayOf(
            Triple(0f, 0f, Triple(1.0f, 0.92f, 0.52f)),
            Triple(0.45f, 0.28f, Triple(0.98f, 0.65f, 0.78f)),
            Triple(-0.42f, 0.32f, Triple(0.75f, 0.88f, 1.0f)),
            Triple(0.28f, -0.42f, Triple(1.0f, 1.0f, 0.95f)),
            Triple(-0.35f, -0.32f, Triple(0.98f, 0.82f, 0.48f))
        )
        for ((ox, oz, c) in pts) {
            pushTri(out, ox - 0.12f, 0.18f, oz, ox + 0.12f, 0.18f, oz, ox, 0.22f, oz + 0.16f, c.first, c.second, c.third)
            pushTri(out, ox + 0.12f, 0.18f, oz, ox - 0.12f, 0.18f, oz, ox, 0.22f, oz - 0.16f, c.first, c.second, c.third)
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun terrainForRegion(region: RegionDef, world: WorldManager, segments: Int): MeshData {
        val out = mutableListOf<Float>()
        val size = region.halfSize * 2f
        val step = size / segments
        val start = -region.halfSize
        val pal = region.palette

        fun colorFor(x: Float, z: Float, y: Float): Triple<Float, Float, Float> {
            val normH = ((y + 1.6f) / 6.8f).coerceIn(0f, 1f)
            val dist = sqrt(x * x + z * z)
            val isPath = dist < 6.8f || (kotlin.math.abs(x) < 2.8f && z < 16f && z > -32f)
            val base = when {
                normH < 0.38f -> lerpColor(pal.terrainLow, pal.terrainMid, normH / 0.38f)
                else -> lerpColor(pal.terrainMid, pal.terrainHigh, ((normH - 0.38f) / 0.62f).coerceIn(0f, 1f))
            }
            val varTint = (sin(x * 0.21f) * cos(z * 0.19f) * 0.055f)
            val varied = Triple(
                (base.first + varTint).coerceIn(0f, 1f),
                (base.second + varTint * 1.1f).coerceIn(0f, 1f),
                (base.third - varTint * 0.5f).coerceIn(0f, 1f)
            )
            return when {
                y < -0.15f && region.id.id != "sky-kingdom" ->
                    lerpColor(varied, Triple(0.58f, 0.55f, 0.44f), 0.55f)
                isPath && region.id.id == "green-valley" ->
                    lerpColor(varied, Triple(0.76f, 0.70f, 0.54f), 0.52f)
                isPath && region.id.id == "camp-sanctuary" ->
                    lerpColor(varied, Triple(0.58f, 0.48f, 0.35f), 0.58f)
                else -> varied
            }
        }

        for (iz in 0 until segments) {
            val z0 = start + iz * step
            val z1 = z0 + step
            for (ix in 0 until segments) {
                val x0 = start + ix * step
                val x1 = x0 + step
                val y00 = world.sampleHeight(region.id, x0, z0)
                val y10 = world.sampleHeight(region.id, x1, z0)
                val y01 = world.sampleHeight(region.id, x0, z1)
                val y11 = world.sampleHeight(region.id, x1, z1)
                val c = colorFor((x0 + x1) * 0.5f, (z0 + z1) * 0.5f, (y00 + y11) * 0.5f)
                pushTri(out, x0, y00, z0, x0, y01, z1, x1, y11, z1, c.first, c.second, c.third)
                pushTri(out, x0, y00, z0, x1, y11, z1, x1, y10, z0, c.first * 0.96f, c.second * 0.96f, c.third * 0.96f)
            }
        }
        return MeshData(out.toFloatArray(), out.size / 9)
    }

    fun skyQuadBuffer(): FloatBuffer {
        val verts = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, -1f, 1f, 1f, -1f, 1f)
        return ByteBuffer.allocateDirect(verts.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(verts); position(0) }
    }

    private fun lerpColor(
        a: Triple<Float, Float, Float>,
        b: Triple<Float, Float, Float>,
        t: Float
    ): Triple<Float, Float, Float> = Triple(
        a.first + (b.first - a.first) * t,
        a.second + (b.second - a.second) * t,
        a.third + (b.third - a.third) * t
    )
}

package com.example

import com.example.domain.ArtifactParser
import com.example.domain.MessageSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtifactParserTest {

    @Test
    fun parsesCompletedGameArtifactWithProse() {
        val raw = """
            Ini game Space Shooter untukmu:
            <artifact title="Neon Space" type="game">
            <!DOCTYPE html>
            <html><body><canvas id="c"></canvas></body></html>
            </artifact>
            Geser layar untuk bergerak!
        """.trimIndent()

        val segments = ArtifactParser.parseSegments(raw, isStreaming = false)
        assertEquals(3, segments.size)
        assertTrue(segments[0] is MessageSegment.TextSegment)
        val artifact = segments[1] as MessageSegment.ArtifactSegment
        assertEquals("Neon Space", artifact.title)
        assertEquals("game", artifact.type)
        assertTrue(artifact.htmlCode.contains("<canvas"))
        assertTrue(segments[2] is MessageSegment.TextSegment)
    }

    @Test
    fun parsesStreamingInProgressArtifact() {
        val partial = """
            Sedang dibuat:
            <artifact title="Galaksi Partikel" type="animation">
            <!DOCTYPE html>
            <html>
            <canvas></canvas>
        """.trimIndent()

        val segments = ArtifactParser.parseSegments(partial, isStreaming = true)
        assertEquals(2, segments.size)
        val building = segments[1] as MessageSegment.BuildingArtifactSegment
        assertEquals("Galaksi Partikel", building.title)
        assertEquals("animation", building.type)
        assertTrue(building.lineCount >= 3)
    }

    @Test
    fun extractsCompletedArtifactsFromHtmlFenceFallback() {
        val raw = """
            Berikut animasinya:
            ```html
            <!DOCTYPE html>
            <html><body><canvas></canvas><script>requestAnimationFrame(()=>{});</script></body></html>
            ```
        """.trimIndent()

        val artifacts = ArtifactParser.extractCompletedArtifacts(raw)
        assertEquals(1, artifacts.size)
        assertEquals("animation", artifacts[0].type)
    }

    @Test
    fun parsesDiagramAndAndroidArtifacts() {
        val raw = """
            <artifact title="Mind Map" type="diagram">
            <!DOCTYPE html><html><body><svg></svg></body></html>
            </artifact>
            <artifact title="App Kasir" type="android">
            <!DOCTYPE html><html><body><div>Material 3</div></body></html>
            </artifact>
        """.trimIndent()

        val artifacts = ArtifactParser.extractCompletedArtifacts(raw)
        assertEquals(2, artifacts.size)
        assertEquals("diagram", artifacts[0].type)
        assertEquals("Mind Map", artifacts[0].title)
        assertEquals("android", artifacts[1].type)
        assertEquals("App Kasir", artifacts[1].title)
    }
}

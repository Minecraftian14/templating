import `in`.mcxiv.template.template
import kotlin.test.Test
import kotlin.test.assertContentEquals

class Examples {

    @Test
    fun `test example`() {
        val template = template {
            constant(
                """
                #ifdef GL_ES
                #extension GL_OES_standard_derivatives : enable
                precision mediump float;
                #endif
                """.trimIndent()
            )
            collection("uniforms")
            composition("main") {
                constant("void main() {")
                value("body")
                constant("}")
            }
        }
        val rendering = template.toString(
            mapOf(
                "uniforms" to listOf("uniform vec2 resolution;", "uniform float time;"),
                "main.body" to "gl_FragColor = vec4(1.0, 0.0, 0.0, 1.0);"
            )
        )
        assertContentEquals(
            """
            #ifdef GL_ES
            #extension GL_OES_standard_derivatives : enable
            precision mediump float;
            #endif
            uniform vec2 resolution;
            uniform float time;
            void main() {
            gl_FragColor = vec4(1.0, 0.0, 0.0, 1.0);
            }
        """.trimIndent().lines(), rendering.lines()
        )
    }
}
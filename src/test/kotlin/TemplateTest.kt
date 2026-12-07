import `in`.mcxiv.template.Template
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class TemplateTest {

    val values = mapOf(
        "singular" to "Kotlin",
        "multiple" to listOf("Kotlin", "Java", mapOf("Gradle" to "Groovy")),
        "nested" to mapOf("key" to "value"),
        "singular.prefix" to "Language:",
        "composed.singular" to "Java",
    )

    @Test
    fun `test constant template`() {
        val template = Template.Constant("Hello, World!")
        val rendering = template.toString(values)
        assertEquals("Hello, World!", rendering)
    }

    @Test
    fun `test value template`() {
        val template = Template.Value("singular")
        val rendering = template.toString(values)
        assertEquals("Kotlin", rendering)
    }

    @Test
    fun `test collection template`() {
        val template = Template.Collection("multiple")
        val rendering = template.toString(values)
        assertContentEquals(
            """
            Kotlin
            Java
            {Gradle=Groovy}
        """.trimIndent().lines(), rendering.lines()
        )
    }

    @Test
    fun `test decorated template`() {
        val template = Template.Decorated("singular", separator = " ").value()
        val rendering = template.toString(values)
        assertEquals("Language: Kotlin", rendering)
    }

    @Test
    fun `test composition template`() {
        val template = Template.Composition("__root__")
            .constant("# Title")
            .constant("## Heading")
            .decorated("singular", separator = " ") { value() }
            .constant("## Another Heading")
            .composition("composed") {
                constant("### Composed Heading")
                value("singular")
            }

        val rendering = template.toString(values)
        assertContentEquals("""
            # Title
            ## Heading
            Language: Kotlin
            ## Another Heading
            ### Composed Heading
            Java
        """.trimIndent().lines(), rendering.lines())
    }

}
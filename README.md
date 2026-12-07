# templating

A tiny Kotlin DSL for building reusable text templates.

It lets you mix fixed text with named values, lists, and nested sections, then render everything from a simple map.

## Examples

```kotlin
val template = template {
    constant("Hello,")
    value("name")
}

val text = template.toString(
    mapOf("name" to "Kotlin")
)
```

Output:

```text
Hello,
Kotlin
```

### Collections

```kotlin
val template = template {
    constant("Languages:")
    collection("items", separator=" ")
}

val text = template.toString(
    mapOf("items" to listOf("Kotlin", "Java", "Groovy"))
)
```

Output:

```text
Languages:
Kotlin Java Groovy
```

### Nested sections

```kotlin
val template = template {
    constant("# Shader")
    collection("uniforms")
    composition("main") {
        constant("void main() {")
        value("body")
        constant("}")
    }
}

val text = template.toString(
    mapOf(
    "uniforms" to listOf(
        "uniform vec2 resolution;",
        "uniform float time;"
    ),
    "main.body" to "gl_FragColor = vec4(1.0);"
    )
)
```

Output:

```text
# Shader
uniform vec2 resolution;
uniform float time;
void main() {
gl_FragColor = vec4(1.0);
}
```

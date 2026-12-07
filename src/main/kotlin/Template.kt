package `in`.mcxiv.template

import java.util.*

private fun missingName(name: String): Nothing = throw NoSuchElementException("Missing name: $name")

sealed interface Template {
    class Constant(val value: String) : Template {
        override fun toString(map: Map<String, Any>): String = Objects.toString(value)
    }

    class Value(val name: String) : Template {
        override fun toString(map: Map<String, Any>): String {
            if (name in map) return Objects.toString(map[name])
            missingName(name)
        }
    }

    class Collection(val name: String, val separator: String = System.lineSeparator()) : Template {
        override fun toString(map: Map<String, Any>): String {
            if (name in map) return (map[name] as List<*>).joinToString(separator)
            missingName(name)
        }
    }

    abstract class HigherLevel<T : HigherLevel<T>>(val name: String) : Template {

        abstract fun self(): T
        abstract fun consumer(template: Template)

        val consume: (Template) -> T = {
            consumer(it)
            self()
        }

        fun constant(value: String): T = consume(Constant(value))

        fun value(): T = consume(Value(name))

        fun collection(separator: String = System.lineSeparator()): T =
            consume(Collection(name, separator))

        fun decorated(prefix: String, suffix: String, separator: String = System.lineSeparator()): T =
            consume(Decorated(name, prefix, suffix, separator))

        fun composition(separator: String = System.lineSeparator()): T =
            consume(Composition(name, separator))
    }

    class Decorated(
        val name: String,
        prefix: String = "prefix",
        suffix: String = "suffix",
        val separator: String = System.lineSeparator()
    ) : Template {

        var template: Template? = null
        val fullPrefix = "$name.$prefix"
        val fullSuffix = "$name.$suffix"

        private fun consume(template: Template): Decorated {
            this.template = template
            return this
        }

        fun constant(value: String): Decorated =
            consume(Constant(value))

        fun value(): Decorated =
            consume(Value(name))

        fun collection(separator: String = System.lineSeparator()): Decorated =
            consume(Collection(name, separator))

        fun decorated(
            prefix: String = "prefix",
            suffix: String = "suffix",
            separator: String = System.lineSeparator(),
            decorate: Decorated.() -> Decorated,
        ): Decorated =
            consume(Decorated(name, prefix, suffix, separator).decorate())

        fun composition(
            separator: String = System.lineSeparator(),
            compose: Composition.() -> Unit
        ): Decorated =
            consume(Composition(name, separator).apply { compose() })

        override fun toString(map: Map<String, Any>): String = buildString {
            if (fullPrefix in map) append(map[fullPrefix]).append(separator)
            append((template ?: Value(name)).toString(map))
            if (fullSuffix in map) append(separator).append(map[fullSuffix])
        }
    }

    class Composition(val name: String, val separator: String = System.lineSeparator()) : Template {
        val templates = mutableListOf<Template>()

        private fun consume(template: Template): Composition {
            templates.add(template)
            return this
        }

        private fun nameIt(child: String) = if ("__root__" == name) child else "$name.$child"

        fun constant(value: String): Composition =
            consume(Constant(value))

        fun value(child: String): Composition =
            consume(Value(nameIt(child)))

        fun collection(child: String, separator: String = System.lineSeparator()): Composition =
            consume(Collection(nameIt(child), separator))

        fun decorated(
            child: String,
            prefix: String = "prefix",
            suffix: String = "suffix",
            separator: String = System.lineSeparator(),
            decorate: Decorated.() -> Decorated,
        ): Composition =
            consume(Decorated(nameIt(child), prefix, suffix, separator).decorate())

        fun composition(
            child: String,
            separator: String = System.lineSeparator(),
            compose: Composition.() -> Unit,
        ): Composition =
            consume(Composition(nameIt(child), separator).apply { compose() })

        override fun toString(map: Map<String, Any>): String = templates.joinToString(separator) { it.toString(map) }
    }

    fun toString(map: Map<String, Any>): String
}

inline fun template(
    separator: String = System.lineSeparator(),
    makeTemplate: Template.Composition.() -> Unit
): Template {
    val builder = Template.Composition("__root__", separator)
    builder.makeTemplate()
    return builder
}

/*
sealed class Node {
    class StringNode(val string: String) : Node()

    sealed class ContentNode(val name: String) : Node() {
        class ValueNode(name: String) : ContentNode(name)
        class CollectionNode(name: String) : ContentNode(name)
    }
}

fun interface Validator<N : Node> {
    fun validate(node: N)
}

class Template {
    constructor(builder: TemplateBuilder) {

    }
}

class TemplateBuilder {

    class NodeActions<N : Node> {
        val validators = mutableMapOf<String, Validator<N>>()
        fun validate(name: String, validator: Validator<N>): NodeActions<N> {
            validators[name] = validator
            return this
        }
    }

    private val sections = mutableListOf<Node>()

    private val valueValidators = NodeActions<Node.ContentNode.ValueNode>()
    private val collectionValidators = NodeActions<Node.ContentNode.CollectionNode>()

    fun section(string: String) {
        sections.add(Node.StringNode(string))
    }

    fun value(name: String): NodeActions<Node.ContentNode.ValueNode> {
        sections.add(Node.ContentNode.ValueNode(name))
        return valueValidators
    }

    fun collection(name: String): NodeActions<Node.CollectionNode> {
        sections.add(Node.CollectionNode(name))
        return collectionValidators
    }

}

fun template(makeTemplate: TemplateBuilder.() -> Unit): Template {
    val builder = TemplateBuilder()
    builder.makeTemplate()
    return Template(builder)
}
*/
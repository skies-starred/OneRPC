package foo.starred.onerpc.impl.element.base

import foo.starred.kontext.api.format.impl.string.StringFormatter
import foo.starred.onerpc.config.dsl.impl.builders.config.ConfigMainBuilder
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory

abstract class AbstractRPCElement(
    val name: String,
    val default: String,
    val help: String = "Text displayed when this element is active",
    val placeholder: String = default
) {
    val id: String = StringFormatter.camelCased(name)

    val config: ConfigMainBuilder = ConfigMainBuilder("element.$id", name, "Configure $name element", true, false, ConfigCategory.ELEMENTS)
    val text: String by config.input("Text", default, placeholder).description(help)

    open fun active(): Boolean {
        return true
    }

    open fun value(): String {
        return format(text)
    }

    open fun format(template: String): String {
        return template
    }

    protected fun expand(template: String, lookup: (String) -> String?): String {
        var index = template.indexOf('{')
        if (index == -1) return template

        val result = StringBuilder(template.length)
        var cursor = 0

        while (index != -1) {
            val end = template.indexOf('}', index + 1)
            if (end == -1) break

            val replacement = lookup(template.substring(index + 1, end))
            if (replacement == null) {
                index = template.indexOf('{', index + 1)
                continue
            }

            result.append(template, cursor, index)
            result.append(replacement)
            cursor = end + 1
            index = template.indexOf('{', cursor)
        }

        if (cursor == 0) return template

        result.append(template, cursor, template.length)
        return result.toString()
    }
}

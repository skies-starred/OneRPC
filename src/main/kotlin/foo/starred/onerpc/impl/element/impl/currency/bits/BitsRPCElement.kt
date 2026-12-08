package foo.starred.onerpc.impl.element.impl.currency.bits

import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import tech.thatgravyboat.skyblockapi.api.profile.currency.CurrencyAPI

@LoadableRPCElement(15)
object BitsRPCElement : AbstractRPCElement("Bits", "Bits: {amount}", "Placeholder: {amount}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            if (key == "amount") NumberFormatter.format(CurrencyAPI.bits, false) else null
        }
    }
}

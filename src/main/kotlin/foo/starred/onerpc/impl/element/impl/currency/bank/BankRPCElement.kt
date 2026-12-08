package foo.starred.onerpc.impl.element.impl.currency.bank

import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import tech.thatgravyboat.skyblockapi.api.profile.currency.CurrencyAPI

@LoadableRPCElement(10)
object BankRPCElement : AbstractRPCElement("Bank", "Bank: {amount}", "Placeholder: {amount}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            if (key == "amount") NumberFormatter.format(CurrencyAPI.bank, false) else null
        }
    }
}

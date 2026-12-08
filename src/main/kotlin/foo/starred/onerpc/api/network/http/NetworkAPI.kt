package foo.starred.onerpc.api.network.http

import foo.starred.kontext.api.network.WebUtils
import foo.starred.onerpc.OneRPCModInitializer

object NetworkAPI : WebUtils(OneRPCModInitializer.Data.name, OneRPCModInitializer.LOGGER)

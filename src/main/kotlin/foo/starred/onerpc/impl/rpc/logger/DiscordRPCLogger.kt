package foo.starred.onerpc.impl.rpc.logger

import foo.starred.onerpc.OneRPCModInitializer
import io.github.vyfor.kpresence.logger.ILogger

object DiscordRPCLogger : ILogger {
    override fun debug(message: String) {
        OneRPCModInitializer.LOGGER.debug(message)
    }

    override fun error(message: String) {
        OneRPCModInitializer.LOGGER.error(message)
    }

    override fun error(message: String, throwable: Throwable) {
        OneRPCModInitializer.LOGGER.error(message, throwable)
    }

    override fun info(message: String) {
        OneRPCModInitializer.LOGGER.info(message)
    }

    override fun trace(message: String) {
        OneRPCModInitializer.LOGGER.trace(message)
    }

    override fun warn(message: String) {
        OneRPCModInitializer.LOGGER.warn(message)
    }
}

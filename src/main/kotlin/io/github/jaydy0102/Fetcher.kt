package io.github.jaydy0102

import org.bukkit.Bukkit
import java.net.URI

object Fetcher : Runnable {
    override fun run() {
        fetcher()
    }

    fun fetcher() {
        val inst = Realtime.instance
        val url = inst.config.getString("url") ?: return
        val uri = URI(url)
        val response = uri.toURL().readText()
        response.split("\n").forEach {
            val player = Bukkit.getOfflinePlayer(it)
            player.isWhitelisted = true
            inst.logger.info("Added ${player.name} to whitelist.")
        }
        inst.server.reloadWhitelist()
    }
}
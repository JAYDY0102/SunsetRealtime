package io.github.jaydy0102

import org.bukkit.plugin.java.JavaPlugin
import java.time.ZoneId
import java.util.TimeZone
import io.papermc.paper.command.brigadier.BasicCommand
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.MiniMessage

class Realtime : JavaPlugin() {
    companion object {
        lateinit var instance: JavaPlugin
            private set
    }

    override fun onEnable() {
        instance = this
        logger.info("Realtime is starting...")
        saveConfig()
        server.setWhitelist(true)
        server.worlds.forEach() { world ->
            world.setGameRule(org.bukkit.GameRules.ADVANCE_TIME, false)
        }
        val zoneID = ZoneId.of(config.getString("ZoneID") ?: "Asia/Seoul")
        val timeZone = TimeZone.getTimeZone(zoneID).id
        TimeZone.setDefault(TimeZone.getTimeZone(timeZone))
        this.registerCommand("realtime", ReloadCommand())
        server.scheduler.runTaskTimer(this, Time, 0L, 20L) // 1s
        server.scheduler.runTaskTimer(this, Fetcher, 0L, 20L * 60 * 60) // 1h
    }

    override fun onDisable() {
        logger.info("Realtime is stopping...")
        saveConfig()
    }
}

class ReloadCommand : BasicCommand {
    override fun execute(source: CommandSourceStack, args: Array<String>) {
        Realtime.instance.reloadConfig()
        val message = MiniMessage.miniMessage().deserialize("<green>Config reloaded")
        source.sendSuccess(message)
    }
    override fun permission(): String = "realtime.reload"
}
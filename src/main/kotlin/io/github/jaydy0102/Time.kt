package io.github.jaydy0102

import org.shredzone.commons.suncalc.SunTimes
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object Time : Runnable {
    override fun run() {
        time()
    }

    private const val DAY = 24000L
    private const val SUNRISE = 22918L
    private const val SUNSET = 13080L

    fun time() {
        val inst = Realtime.instance
        val config = inst.config
        val zoneID = ZoneId.of(config.getString("ZoneID") ?: "Asia/Seoul")
        val lat = config.getDouble("latitude")
        val long = config.getDouble("longitude")
        val dateTime = ZonedDateTime.now(zoneID)
        val today = dateTime.toLocalDate()

        fun sunTimes(date: LocalDate): SunTimes = SunTimes.compute()
            .on(date.atStartOfDay(zoneID))
            .at(lat, long)
            .execute()

        val sun = sunTimes(today)
        val sunrise = sun.rise?: return
        val sunset = sun.set?: return
        if (sunrise >= sunset || sunrise.toLocalDate() != today || sunset.toLocalDate() != today) return
        val nextSunrise = sunTimes(today.plusDays(1)).rise?: return
        val previousSunset = sunTimes(today.minusDays(1)).set?: return
        if (previousSunset >= sunrise || sunset >= nextSunrise) return

        val tick = calculateTick(
            currentTime = dateTime.toInstant().toEpochMilli(),
            sunrise = sunrise.toInstant().toEpochMilli(),
            sunset = sunset.toInstant().toEpochMilli(),
            previousSunset = previousSunset.toInstant().toEpochMilli(),
            nextSunrise = nextSunrise.toInstant().toEpochMilli()
        )
        inst.server.worlds.forEach { world ->
            if (world.defaultClock != null && world.time != tick) {
                world.time = tick
            }
        }
    }

    fun calculateTick(
        currentTime: Long,
        sunrise: Long,
        sunset: Long,
        previousSunset: Long,
        nextSunrise: Long
    ): Long{
        val nightTicks = SUNRISE - SUNSET
        val dayTicks = DAY - nightTicks
        return when {
            currentTime < sunrise -> SUNSET + (currentTime - previousSunset) * nightTicks / (sunrise - previousSunset)
            currentTime < sunset -> (SUNRISE + (currentTime - sunrise) * dayTicks / (sunset - sunrise)) % DAY
            else -> SUNSET + (currentTime - sunset) * nightTicks / (nextSunrise - sunset)
        }
    }
}
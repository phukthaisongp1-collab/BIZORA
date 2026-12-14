package com.bizora.app.domain.time

import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

object BusinessDateProvider {

    val zoneId: ZoneId = ZoneId.of("Asia/Bangkok")

    fun today(clock: Clock = Clock.systemUTC()): LocalDate {
        return LocalDate.now(clock.withZone(zoneId))
    }
}

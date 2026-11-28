package com.real1editor.enough.data.repository

import com.real1editor.enough.data.db.TrackedAppDao
import com.real1editor.enough.data.db.TrackedAppEntity
import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTrackedAppRepository(private val dao: TrackedAppDao) : TrackedAppRepository {

    override fun observeRules(): Flow<List<TrackedAppRule>> =
        dao.observeAll().map { entities -> entities.map { it.toModel() } }

    override suspend fun getRule(packageName: String): TrackedAppRule? =
        dao.get(packageName)?.toModel()

    override suspend fun upsert(rule: TrackedAppRule) = dao.upsert(rule.toEntity())

    override suspend fun delete(packageName: String) = dao.delete(packageName)

    override suspend fun addElapsed(packageName: String, seconds: Long) =
        dao.addElapsed(packageName, seconds)

    override suspend fun resetIfNeeded(today: String) = dao.resetIfNeeded(today)

    override suspend fun setCooldown(packageName: String, unlockAtMillis: Long) =
        dao.setCooldown(packageName, unlockAtMillis)

    override suspend fun setKickOut(
        packageName: String,
        enabled: Boolean,
        unlockAtMillis: Long,
    ) = dao.setKickOut(packageName, enabled, unlockAtMillis)

    override suspend fun setWarningShown(packageName: String, shown: Boolean) =
        dao.setWarningShown(packageName, shown)

    override suspend fun setLimitNotified(packageName: String, notified: Boolean) =
        dao.setLimitNotified(packageName, notified)

    override suspend fun setLocked(packageName: String, locked: Boolean) =
        dao.setLocked(packageName, locked)

    override suspend fun clearAlerts(packageName: String) = dao.clearAlerts(packageName)

    private fun TrackedAppEntity.toModel() = TrackedAppRule(
        packageName = packageName,
        appName = appName,
        dailyLimitMinutes = dailyLimitMinutes,
        elapsedSecondsToday = elapsedSecondsToday,
        kickOutEnabled = kickOutEnabled,
        warnAtPercent = warnAtPercent,
        lastResetDate = lastResetDate,
        cooldownUnlockTimestamp = cooldownUnlockTimestamp,
        warningShown = warningShown,
        limitNotified = limitNotified,
        locked = locked,
    )

    private fun TrackedAppRule.toEntity() = TrackedAppEntity(
        packageName = packageName,
        appName = appName,
        dailyLimitMinutes = dailyLimitMinutes,
        elapsedSecondsToday = elapsedSecondsToday,
        kickOutEnabled = kickOutEnabled,
        warnAtPercent = warnAtPercent,
        lastResetDate = lastResetDate,
        cooldownUnlockTimestamp = cooldownUnlockTimestamp,
        warningShown = warningShown,
        limitNotified = limitNotified,
        locked = locked,
    )
}

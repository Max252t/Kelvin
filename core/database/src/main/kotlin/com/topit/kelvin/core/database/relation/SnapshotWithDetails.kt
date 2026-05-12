package com.topit.kelvin.core.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.topit.kelvin.core.database.entity.CachedCurrentEntity
import com.topit.kelvin.core.database.entity.CachedDailyEntity
import com.topit.kelvin.core.database.entity.CachedSnapshotEntity

data class SnapshotWithDetails(
    @Embedded val snapshot: CachedSnapshotEntity,
    @Relation(parentColumn = "coordsKey", entityColumn = "coordsKey")
    val current: CachedCurrentEntity?,
    @Relation(parentColumn = "coordsKey", entityColumn = "coordsKey")
    val daily: List<CachedDailyEntity>,
)

package com.openlattice.chronicle.study

import java.util.UUID

public data class ParticipantAlertPage(
    val participants: List<ParticipantActivity>,
    val nextOffset: Long?,
)

public data class ParticipantActivity(
    val participantId: String,
    val lastDataAt: String?,
    val lastContactAt: String?,
    val alerts: List<ParticipantAlert>,
)

public data class ParticipantAlert(
    val alertId: UUID,
    val kind: String,
    val source: String?,
    val firstSeenAt: String,
    val lastSeenAt: String,
    val lastDataAt: String?,
    val acknowledgedAt: String?,
    val details: List<ParticipantAlertDetail> = emptyList(),
)

/** Explicit scalar projection only. Preserve exact database counts beyond JavaScript's safe integer range. */
public data class ParticipantAlertDetail(
    val day: String? = null,
    val observed: String? = null,
    val threshold: String? = null,
    val since: String? = null,
    val windowSeconds: String? = null,
    val reason: String? = null,
    val total: String? = null,
    val first: String? = null,
    val last: String? = null,
    val occurrenceCount: String? = null,
)

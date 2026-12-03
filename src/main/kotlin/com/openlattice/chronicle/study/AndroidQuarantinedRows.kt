package com.openlattice.chronicle.study

import com.openlattice.chronicle.collection.AndroidCaptureHoldReason
import java.time.OffsetDateTime
import java.util.UUID

/**
 * The rows one Android device set aside for one reason, summed over the study's retained upload diagnostics: the issue
 * codes of the `quarantined` category, such as a sample the server refused as UPLOAD_ROW_REJECTED.
 */
public data class AndroidQuarantinedRows(
    val participantId: String,
    val randomDeviceId: UUID,
    val issueCode: String,
    val captureHoldReason: AndroidCaptureHoldReason? = null,
    val occurrenceCount: Long,
    val lastOccurredAt: OffsetDateTime,
)

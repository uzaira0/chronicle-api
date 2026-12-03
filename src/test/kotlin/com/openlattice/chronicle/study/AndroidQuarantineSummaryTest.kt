package com.openlattice.chronicle.study

import com.fasterxml.jackson.databind.node.ObjectNode
import com.openlattice.chronicle.AbstractJacksonSerializationTest
import com.openlattice.chronicle.collection.AndroidCaptureHoldReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.OffsetDateTime
import java.util.UUID

class AndroidQuarantineSummaryTest {
    private val mapper = AbstractJacksonSerializationTest.objectMapper()

    @Test
    fun summaryRoundTripsWithTheExpectedWirePropertiesAndOptionalHoldReason() {
        val summary = AndroidQuarantineSummary(
            entries = listOf(
                AndroidQuarantinedRows(
                    participantId = "participant-1",
                    randomDeviceId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
                    issueCode = "SAMPLE_QUARANTINED",
                    captureHoldReason = AndroidCaptureHoldReason.CAPTURE_CLOCK_DISPUTED,
                    occurrenceCount = 3_000_000_000L,
                    lastOccurredAt = OffsetDateTime.parse("2026-12-02T10:15:30-06:00"),
                ),
                AndroidQuarantinedRows(
                    participantId = "participant-2",
                    randomDeviceId = UUID.fromString("00000000-0000-0000-0000-000000000002"),
                    issueCode = "UPLOAD_ROW_REJECTED",
                    occurrenceCount = 7L,
                    lastOccurredAt = OffsetDateTime.parse("2026-12-01T09:20:30Z"),
                ),
            ),
            deviceCount = 5,
        )
        val expectedJson = mapper.readTree("""
            {
              "entries": [
                {
                  "participantId": "participant-1",
                  "randomDeviceId": "00000000-0000-0000-0000-000000000001",
                  "issueCode": "SAMPLE_QUARANTINED",
                  "captureHoldReason": "CAPTURE_CLOCK_DISPUTED",
                  "occurrenceCount": 3000000000,
                  "lastOccurredAt": "2026-12-02T10:15:30-06:00"
                },
                {
                  "participantId": "participant-2",
                  "randomDeviceId": "00000000-0000-0000-0000-000000000002",
                  "issueCode": "UPLOAD_ROW_REJECTED",
                  "captureHoldReason": null,
                  "occurrenceCount": 7,
                  "lastOccurredAt": "2026-12-01T09:20:30Z"
                }
              ],
              "deviceCount": 5
            }
        """.trimIndent())
        val json = mapper.writeValueAsString(summary)
        assertEquals(expectedJson, mapper.readTree(json))
        assertEquals(summary, mapper.readValue(json, AndroidQuarantineSummary::class.java))

        (expectedJson["entries"][1] as ObjectNode).remove("captureHoldReason")
        val withoutHoldReason = mapper.treeToValue(expectedJson, AndroidQuarantineSummary::class.java)
        assertNull(withoutHoldReason.entries[1].captureHoldReason)
        assertEquals(summary, withoutHoldReason)
    }

    @Test
    fun entryLimitIsOneHundred() {
        assertEquals(100, AndroidQuarantineSummary.MAX_ENTRIES)
    }
}

package com.openlattice.chronicle.models

import com.openlattice.chronicle.ChronicleTestUtils.JSON_MIME_TYPE
import com.openlattice.chronicle.ChronicleTestUtils.createHttpClient
import com.openlattice.chronicle.ChronicleTestUtils.createRetrofitAdapter
import com.openlattice.chronicle.ChronicleTestUtils.readBody
import com.openlattice.chronicle.android.ChronicleData
import com.openlattice.chronicle.android.AndroidSensorSample
import com.openlattice.chronicle.android.AndroidSensorType
import com.openlattice.chronicle.android.UploadReceipt
import com.openlattice.chronicle.collection.CollectionSettings
import com.openlattice.chronicle.collection.CollectionUploadEvidence
import com.openlattice.chronicle.collection.IosCollectionSource
import com.openlattice.chronicle.study.StudyApi
import com.openlattice.chronicle.util.RetrofitBuilders.mapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.UUID
import java.time.OffsetDateTime

class AndroidCoreApiContractTest {
    private val specification: String by lazy { File("chronicle.yaml").readText() }

    @Test
    fun `sensor receipts transmit capture evidence and decode all row dispositions`() {
        val study = UUID.randomUUID()
        val samples = List(3) { AndroidSensorSample(UUID.randomUUID(), AndroidSensorType.accelerometer, OffsetDateTime.now(), "UTC") }
        val expected = UploadReceipt(setOf(samples[0].id), setOf(samples[1].id, samples[2].id), 2)
        val api = createRetrofitAdapter(createHttpClient({ chain ->
            val request = chain.request()
            assertEquals("/chronicle/v4/study/$study/participant/participant/android/sensors/receipt", request.url.encodedPath)
            assertEquals("device", request.header("X-Chronicle-Random-Device-Id"))
            assertEquals("1", request.header(CollectionUploadEvidence.SETTINGS_VERSION_HEADER))
            assertEquals(mapper.writeValueAsString(samples), readBody(request.body).toString(Charsets.UTF_8))
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .header("Content-Type", JSON_MIME_TYPE)
                .body(mapper.writeValueAsString(expected).toResponseBody(JSON_MIME_TYPE.toMediaType())).build()
        })).create(StudyApi::class.java)
        val receipt = api.uploadAndroidSensorDataReceiptV4(study, "participant", "device", samples, 1)
        receipt.validateSubmitted(samples.mapTo(linkedSetOf()) { it.id })
        assertEquals(expected, receipt)
        val operation = specification.substringAfter("  /chronicle/v4/study/{studyId}/participant/{participantId}/android/sensors/receipt:")
            .substringBefore("\n  /chronicle/")
        assertTrue(operation.contains("operationId: uploadAndroidSensorDataReceiptV4"))
        assertTrue(operation.contains("#/components/parameters/collectionVersionHeader"))
        assertTrue(operation.contains("#/components/schemas/UploadReceipt"))
    }

    @Test
    fun `v4 Android uploads send the device header on the v4 wire route`() {
        val studyId = UUID.randomUUID()
        val participantId = "participant"
        val randomDeviceId = "device-instance"
        val usageData = ChronicleData(emptyList())
        val emptyBatch = mapper.writeValueAsString(emptyList<Any>())
        val uploads = listOf(
            Triple("", mapper.writeValueAsString(usageData), { api: StudyApi ->
                api.uploadAndroidUsageEventDataV4(studyId, participantId, randomDeviceId, usageData)
            }),
            Triple("/battery", emptyBatch, { api: StudyApi ->
                api.uploadBatteryTelemetryV4(studyId, participantId, randomDeviceId, emptyList())
            }),
            Triple("/interaction", emptyBatch, { api: StudyApi ->
                api.uploadInteractionEventsV4(studyId, participantId, randomDeviceId, emptyList())
            }),
        )
        val receipt = UploadReceipt(emptySet(), emptySet(), 0)
        uploads.forEach { (suffix, body, upload) ->
            // Usage and battery uploads answer with a per-row receipt; the other routes still return a count.
            val response: Any = if (suffix.isEmpty() || suffix == "/battery") receipt else 0
            val api = createRetrofitAdapter(createHttpClient({ chain ->
                val request = chain.request()
                assertEquals("POST", request.method)
                assertEquals("/chronicle/v4/study/$studyId/participant/$participantId/android$suffix", request.url.encodedPath)
                assertEquals(randomDeviceId, request.header("X-Chronicle-Random-Device-Id"))
                assertEquals(body, readBody(request.body).toString(Charsets.UTF_8))
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Content-Type", JSON_MIME_TYPE)
                    .body(mapper.writeValueAsString(response).toResponseBody(JSON_MIME_TYPE.toMediaType())).build()
            })).create(StudyApi::class.java)
            assertEquals(response, upload(api))
        }
    }

    @Test
    fun `v4 publishes the core Android upload routes`() {
        assertFalse("the receipt route is the one sensor upload",
            specification.contains("  /chronicle/v4/study/{studyId}/participant/{participantId}/android/sensors:\n"))
        listOf(
            "/chronicle/v4/study/{studyId}/participant/{participantId}/android:" to
                "uploadAndroidUsageEventDataV4",
            "/chronicle/v4/study/{studyId}/participant/{participantId}/android/sensors/receipt:" to
                "uploadAndroidSensorDataReceiptV4",
            "/chronicle/v4/study/{studyId}/participant/{participantId}/android/battery:" to
                "uploadBatteryTelemetryV4",
        ).forEach { (path, operationId) ->
            val operation = specification.substringAfter("  $path")
                .substringBefore("\n  /chronicle/")

            assertTrue(operation.contains("operationId: $operationId"))
            assertTrue(operation.contains("#/components/parameters/chronicleRandomDeviceIdHeader"))
            assertTrue(operation.contains("#/components/parameters/mobileApiKeyHeader"))
        }
    }

    @Test
    fun `participant request matches the runtime model`() {
        val participantSchema = specification.substringAfter("    Participant:")
            .substringBefore("    ParticipationStatus:")

        assertTrue(participantSchema.contains("- participantId"))
        assertTrue(participantSchema.contains("- candidate"))
        assertTrue(participantSchema.contains("- participationStatus"))
        assertTrue(participantSchema.contains("candidate:"))
        assertTrue(participantSchema.contains("participantNotes:"))
        assertTrue(participantSchema.contains("participantTags:"))
        assertFalse(participantSchema.contains("candidateId:"))
        assertFalse(participantSchema.contains("annotations:"))
    }

    @Test
    fun `each platform acknowledges its own sources`() {
        listOf("android" to "AndroidCollectionAcknowledgment", "ios" to "IosCollectionAcknowledgment").forEach { (platform, schema) ->
            val acknowledgmentSchema = specification.substringAfter("    $schema:").substringBefore("\n\n")
            val acknowledgmentOperation = specification
                .substringAfter("  /chronicle/v4/study/{studyId}/participant/{participantId}/$platform/collection-ack:")
                .substringBefore("\n  /chronicle/")
            assertTrue(acknowledgmentSchema.contains("unavailableSources:"))
            assertTrue(acknowledgmentSchema.contains("\$ref: '#/components/schemas/${schema.removeSuffix("Acknowledgment")}Source'"))
            assertTrue(acknowledgmentOperation.contains("\$ref: '#/components/schemas/$schema'"))
            assertTrue(acknowledgmentOperation.contains("#/components/parameters/mobileApiKeyHeader"))
        }
    }

    @Test
    fun `each device reads only its platform's collection projection`() {
        val studyId = UUID.randomUUID()
        val settings = CollectionSettings.defaults()
        listOf(
            Triple("android", settings.androidProjection()) { api: StudyApi -> api.getAndroidCollectionSettings(studyId) },
            Triple("ios", settings.iosProjection()) { api: StudyApi -> api.getIosCollectionSettings(studyId) },
        ).forEach { (platform, projection, read) ->
            val api = createRetrofitAdapter(createHttpClient({ chain ->
                val request = chain.request()
                assertEquals("GET", request.method)
                assertEquals("/chronicle/v3/study/$studyId/settings/collection/$platform", request.url.encodedPath)
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Content-Type", JSON_MIME_TYPE)
                    .body(mapper.writeValueAsString(projection).toResponseBody(JSON_MIME_TYPE.toMediaType())).build()
            })).create(StudyApi::class.java)
            assertEquals(projection, read(api))
            val operation = specification.substringAfter("  /chronicle/v3/study/{studyId}/settings/collection/$platform:")
                .substringBefore("\n  /chronicle/")
            assertTrue(operation.contains("\$ref: '#/components/schemas/${projection.javaClass.simpleName}'"))
        }
    }

    @Test
    fun `each iOS source uploads to its own route with capture evidence`() {
        val studyId = UUID.randomUUID()
        val receipt = UploadReceipt(emptySet(), emptySet(), 4)
        val uploads = listOf<Pair<String, (StudyApi) -> UploadReceipt>>(
            "/screen-state" to { api -> api.uploadIosScreenStateV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/motion-activity" to { api -> api.uploadIosMotionActivityV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/pedometer" to { api -> api.uploadIosPedometerV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/battery" to { api -> api.uploadIosBatteryV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/network-path" to { api -> api.uploadIosNetworkPathV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/sound-classification" to { api -> api.uploadIosSoundClassificationV4(studyId, "p", "device", emptyList(), 4, 9) },
            "/user-identification" to { api -> api.uploadIosUserIdentificationV4(studyId, "p", "device", emptyList(), 4, 9) },
        )
        val routed = IosCollectionSource.activeSources.mapNotNull { it.uploadPath }
            .filterNot { it.endsWith("/screen-time") }.map { it.substringAfterLast("/ios") }.toSet()
        assertEquals("one Retrofit method per iOS source route", routed, uploads.map { it.first }.toSet())
        uploads.forEach { (suffix, upload) ->
            val api = createRetrofitAdapter(createHttpClient({ chain ->
                val request = chain.request()
                assertEquals("/chronicle/v4/study/$studyId/participant/p/ios$suffix", request.url.encodedPath)
                assertEquals("device", request.header("X-Chronicle-Random-Device-Id"))
                assertEquals("4", request.header(CollectionUploadEvidence.SETTINGS_VERSION_HEADER))
                assertEquals("9", request.header(CollectionUploadEvidence.DECISION_SEQ_HEADER))
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Content-Type", JSON_MIME_TYPE)
                    .body(mapper.writeValueAsString(receipt).toResponseBody(JSON_MIME_TYPE.toMediaType())).build()
            })).create(StudyApi::class.java)
            assertEquals(receipt, upload(api))
        }
    }
}

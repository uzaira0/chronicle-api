package com.openlattice.chronicle.enums

import com.openlattice.chronicle.collection.CollectionSource
import com.openlattice.chronicle.study.ParticipantDataType
import com.openlattice.chronicle.study.StudyFeature
import com.openlattice.chronicle.study.StudyLifecycleStatus
import com.openlattice.chronicle.study.StudySettingType
import com.openlattice.chronicle.study.ViolationReason
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class StudyEnumsTest {

    // ===== StudyFeature (9 values) =====
    @Test fun testStudyFeatureValueCount() { assertEquals(7, StudyFeature.values().size) }
    @Test fun testStudyFeatureAppUsage() { assertEquals("APP_USAGE", StudyFeature.APP_USAGE.name) }
    @Test fun testStudyFeatureAppUsageSurvey() { assertEquals("APP_USAGE_SURVEY", StudyFeature.APP_USAGE_SURVEY.name) }
    @Test fun testStudyFeatureTimeUseDiary() { assertEquals("TIME_USE_DIARY", StudyFeature.TIME_USE_DIARY.name) }
    @Test fun testStudyFeatureArchive() { assertEquals("ARCHIVE", StudyFeature.ARCHIVE.name) }
    @Test fun testStudyFeatureChronicleSurveys() { assertEquals("CHRONICLE_SURVEYS", StudyFeature.CHRONICLE_SURVEYS.name) }
    @Test fun testStudyFeatureChronicle() { assertEquals("CHRONICLE", StudyFeature.CHRONICLE.name) }
    @Test fun testStudyFeatureChronicleDataCollection() { assertEquals("CHRONICLE_DATA_COLLECTION", StudyFeature.CHRONICLE_DATA_COLLECTION.name) }
    @Test fun testStudyFeatureOrdinalAppUsage() { assertEquals(0, StudyFeature.APP_USAGE.ordinal) }
    @Test fun testStudyFeatureOrdinalAppUsageSurvey() { assertEquals(1, StudyFeature.APP_USAGE_SURVEY.ordinal) }
    @Test fun testStudyFeatureOrdinalTimeUseDiary() { assertEquals(2, StudyFeature.TIME_USE_DIARY.ordinal) }
    @Test fun testStudyFeatureOrdinalArchive() { assertEquals(3, StudyFeature.ARCHIVE.ordinal) }
    @Test fun testStudyFeatureOrdinalChronicleSurveys() { assertEquals(4, StudyFeature.CHRONICLE_SURVEYS.ordinal) }
    @Test fun testStudyFeatureOrdinalChronicle() { assertEquals(5, StudyFeature.CHRONICLE.ordinal) }
    @Test fun testStudyFeatureOrdinalChronicleDataCollection() { assertEquals(6, StudyFeature.CHRONICLE_DATA_COLLECTION.ordinal) }
    @Test fun testStudyFeatureValueOfAppUsage() { assertEquals(StudyFeature.APP_USAGE, StudyFeature.valueOf("APP_USAGE")) }
    @Test fun testStudyFeatureValueOfInvalid() {
        try {
            StudyFeature.valueOf("INVALID"); fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) { /* expected */ }
    }

    // ===== StudyLifecycleStatus (3 values) =====
    @Test fun testStudyLifecycleStatusCount() { assertEquals(3, StudyLifecycleStatus.values().size) }
    @Test fun testStudyLifecycleStatusActive() { assertEquals("ACTIVE", StudyLifecycleStatus.ACTIVE.name) }
    @Test fun testStudyLifecycleStatusArchived() { assertEquals("ARCHIVED", StudyLifecycleStatus.ARCHIVED.name) }
    @Test fun testStudyLifecycleStatusScheduledForDeletion() {
        assertEquals("SCHEDULED_FOR_DELETION", StudyLifecycleStatus.SCHEDULED_FOR_DELETION.name)
    }
    @Test fun testStudyLifecycleStatusOrdinalActive() { assertEquals(0, StudyLifecycleStatus.ACTIVE.ordinal) }
    @Test fun testStudyLifecycleStatusOrdinalArchived() { assertEquals(1, StudyLifecycleStatus.ARCHIVED.ordinal) }
    @Test fun testStudyLifecycleStatusOrdinalScheduledForDeletion() { assertEquals(2, StudyLifecycleStatus.SCHEDULED_FOR_DELETION.ordinal) }
    @Test fun testStudyLifecycleStatusValueOfActive() { assertEquals(StudyLifecycleStatus.ACTIVE, StudyLifecycleStatus.valueOf("ACTIVE")) }
    @Test fun testStudyLifecycleStatusValueOfInvalid() {
        try {
            StudyLifecycleStatus.valueOf("INVALID"); fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) { /* expected */ }
    }

    // ===== ParticipantDataType: one export type per row-producing collection source, then the app usage survey =====
    @Test fun testParticipantDataTypeFollowsTheSourceCatalog() {
        val exporting = CollectionSource.entries.mapNotNull { it.exportType }
        assertEquals(exporting + ParticipantDataType.AppUsageSurvey, ParticipantDataType.entries)
        ParticipantDataType.entries.filter { it.sourceId != null }.forEach { type ->
            val expected = type.sourceId!!.split('_').joinToString("") { part -> part.replaceFirstChar(Char::uppercaseChar) }
            assertEquals(expected, type.name)
        }
        assertEquals(null, ParticipantDataType.AppUsageSurvey.sourceId)
    }
    @Test fun testParticipantDataTypeNames() {
        assertEquals("AndroidUsageEvents", ParticipantDataType.AndroidUsageEvents.name)
        assertEquals("AndroidUploadDiagnostics", ParticipantDataType.AndroidUploadDiagnostics.name)
        assertEquals("IosScreenTime", ParticipantDataType.IosScreenTime.name)
        assertEquals("AndroidSensorAccelerometer", ParticipantDataType.AndroidSensorAccelerometer.name)
    }
    @Test fun testParticipantDataTypeValueOfUsageEvents() {
        assertEquals(ParticipantDataType.AndroidUsageEvents, ParticipantDataType.valueOf("AndroidUsageEvents"))
    }
    @Test fun testParticipantDataTypeValueOfInvalid() {
        try {
            ParticipantDataType.valueOf("UsageEvents"); fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) { /* expected */ }
    }

    // ===== StudySettingType =====
    @Test fun testStudySettingTypeCount() { assertEquals(7, StudySettingType.entries.size) }
    @Test fun testStudySettingTypeDataCollection() { assertEquals("DataCollection", StudySettingType.DataCollection.name) }
    @Test fun testStudySettingTypeNotifications() { assertEquals("Notifications", StudySettingType.Notifications.name) }
    @Test fun testStudySettingTypeTimeUseDiary() { assertEquals("TimeUseDiary", StudySettingType.TimeUseDiary.name) }
    @Test fun testStudySettingTypeSurvey() { assertEquals("Survey", StudySettingType.Survey.name) }
    @Test fun testStudySettingTypeParticipantPolicy() {
        assertEquals("ParticipantPolicy", StudySettingType.ParticipantPolicy.name)
    }
    @Test fun testStudySettingTypeOrdinalDataCollection() { assertEquals(0, StudySettingType.DataCollection.ordinal) }
    @Test fun testStudySettingTypeOrdinalParticipantPolicy() { assertEquals(4, StudySettingType.ParticipantPolicy.ordinal) }
    @Test fun testStudySettingTypeValueOfInvalid() {
        try {
            StudySettingType.valueOf("INVALID"); fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) { /* expected */ }
    }

    // ===== ViolationReason (3 values) =====
    @Test fun testViolationReasonCount() { assertEquals(3, ViolationReason.values().size) }
    @Test fun testViolationReasonNoDataUploaded() { assertEquals("NO_DATA_UPLOADED", ViolationReason.NO_DATA_UPLOADED.name) }
    @Test fun testViolationReasonNoRecentDataUploaded() { assertEquals("NO_RECENT_DATA_UPLOADED", ViolationReason.NO_RECENT_DATA_UPLOADED.name) }
    @Test fun testViolationReasonNotEnrolled() { assertEquals("NOT_ENROLLED", ViolationReason.NOT_ENROLLED.name) }
    @Test fun testViolationReasonOrdinalNoDataUploaded() { assertEquals(0, ViolationReason.NO_DATA_UPLOADED.ordinal) }
    @Test fun testViolationReasonValueOfNotEnrolled() { assertEquals(ViolationReason.NOT_ENROLLED, ViolationReason.valueOf("NOT_ENROLLED")) }
    @Test fun testViolationReasonValueOfInvalid() {
        try {
            ViolationReason.valueOf("INVALID"); fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) { /* expected */ }
    }
}

package com.openlattice.chronicle.models

import com.openlattice.chronicle.collection.AndroidCollectionAcknowledgment
import com.openlattice.chronicle.collection.AndroidCollectionSource
import com.openlattice.chronicle.collection.AndroidFlavour
import com.openlattice.chronicle.collection.IosBuild
import com.openlattice.chronicle.collection.IosCollectionAcknowledgment
import com.openlattice.chronicle.collection.IosCollectionSource
import jakarta.validation.Validation
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.OffsetDateTime

class CollectionAcknowledgmentLengthContractTest {
    private val validator = Validation.byDefaultProvider().configure()
        .messageInterpolator(ParameterMessageInterpolator()).buildValidatorFactory().validator

    private val at = OffsetDateTime.parse("2026-06-04T12:00:00Z")

    private fun acknowledgment(version: String) = AndroidCollectionAcknowledgment(
        flavour = AndroidFlavour.open, acknowledgedSources = setOf(AndroidCollectionSource.BATTERY),
        acknowledgedAt = at, appVersion = version,
    )

    private fun iosAcknowledgment(version: String) = IosCollectionAcknowledgment(
        build = IosBuild.research, acknowledgedSources = setOf(IosCollectionSource.BATTERY),
        acknowledgedAt = at, appVersion = version,
    )

    @Test fun thePublicValidatorAndConstructorUseTheSameExistingAppVersionBudget() {
        val versions = linkedMapOf("ascii64" to "a".repeat(64), "ascii65" to "a".repeat(65),
            "astral32" to "\uD83D\uDE00".repeat(32), "astral33" to "\uD83D\uDE00".repeat(33))
        val mismatches = versions.flatMap { (name, value) ->
            val constructed = runCatching { acknowledgment(value) }.isSuccess
            val validated = validator.validateValue(AndroidCollectionAcknowledgment::class.java, "appVersion", value).isEmpty()
            val iosConstructed = runCatching { iosAcknowledgment(value) }.isSuccess
            val iosValidated = validator.validateValue(IosCollectionAcknowledgment::class.java, "appVersion", value).isEmpty()
            listOfNotNull(
                "$name: constructor=$constructed, bean=$validated".takeIf { constructed != validated },
                "$name (iOS): constructor=$iosConstructed, bean=$iosValidated".takeIf { iosConstructed != iosValidated },
                "$name: platforms differ".takeIf { constructed != iosConstructed },
            )
        }
        assertEquals(emptyList<String>(), mismatches)
    }

    @Test fun theExistingConstructorBudgetPreservesSupplementaryCharactersWithinSixtyFourUtf16Units() {
        assertTrue(runCatching { acknowledgment("a".repeat(64)) }.isSuccess)
        assertTrue(runCatching { acknowledgment("\uD83D\uDE00".repeat(32)) }.isSuccess)
        assertFalse(runCatching { acknowledgment("a".repeat(65)) }.isSuccess)
        assertFalse(runCatching { acknowledgment("\uD83D\uDE00".repeat(33)) }.isSuccess)
    }
}

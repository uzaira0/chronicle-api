package com.openlattice.chronicle.study

/** The devices of a study that set rows aside, for the alert on the study dashboard. */
public data class AndroidQuarantineSummary(
    /** One entry per device and reason, the most recently reported first, at most [MAX_ENTRIES]. */
    val entries: List<AndroidQuarantinedRows>,
    /** Devices with set-aside rows, counting those past the listed entries. */
    val deviceCount: Int,
) {
    public companion object {
        public const val MAX_ENTRIES: Int = 100
    }
}

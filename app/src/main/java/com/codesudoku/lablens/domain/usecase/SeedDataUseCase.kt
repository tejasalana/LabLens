package com.codesudoku.lablens.domain.usecase

import com.codesudoku.lablens.data.repository.LabLensRepository
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.domain.model.HealthRecord
import com.codesudoku.lablens.domain.model.Profile
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Inserts demo profiles + records + parameters on first launch (only when DB is empty).
 *
 * Profiles : Alice, Bob, Catherine
 * Records  : 3 checkups per profile — roughly Jan, Jul, and Dec of last year
 * Parameters: 8 common lab values per record with realistic fluctuating data
 */
@Singleton
class SeedDataUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    suspend operator fun invoke() {
        // Only seed once — bail if profiles already exist
        val existingProfiles = repository.getAllProfiles().first()
        if (existingProfiles.isNotEmpty()) return

        // ── helpers ──────────────────────────────────────────────────────────

        fun epochOf(year: Int, month: Int, day: Int): Long {
            val cal = Calendar.getInstance()
            cal.set(year, month - 1, day, 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        val y = Calendar.getInstance().get(Calendar.YEAR) - 1   // last year

        suspend fun insertParams(
            recordId: Long,
            params: List<Triple<String, Float, String>>,
            ranges: Map<String, Pair<Float, Float>>
        ) {
            repository.insertParameters(params.map { (name, value, unit) ->
                val range = ranges[name]
                HealthParameter(
                    recordId = recordId,
                    parameterName = name,
                    value = value,
                    unit = unit,
                    optimalMin = range?.first,
                    optimalMax = range?.second
                )
            })
        }

        // ── Reference ranges ─────────────────────────────────────────────────

        val ranges = mapOf(
            "Hemoglobin"        to Pair(13.0f, 17.0f),
            "WBC Count"         to Pair(4000f, 11000f),
            "Platelet Count"    to Pair(150000f, 400000f),
            "Blood Glucose (F)" to Pair(70f, 100f),
            "Serum Creatinine"  to Pair(0.6f, 1.2f),
            "Total Cholesterol" to Pair(0f, 200f),
            "TSH"               to Pair(0.4f, 4.0f),
            "Vitamin D"         to Pair(30f, 100f)
        )

        // ── Alice ─────────────────────────────────────────────────────────────

        val aliceId = repository.insertProfile(Profile(name = "Alice", avatarColorHex = "#E91E63"))

        val a1Id = repository.insertRecord(HealthRecord(profileId = aliceId, fileName = "alice_jan.pdf", checkupDate = epochOf(y, 1, 15)))
        insertParams(a1Id, listOf(
            Triple("Hemoglobin",          12.4f,   "g/dL"),
            Triple("WBC Count",           7200f,   "cells/uL"),
            Triple("Platelet Count",    210000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    95f,    "mg/dL"),
            Triple("Serum Creatinine",      0.9f,  "mg/dL"),
            Triple("Total Cholesterol",   195f,    "mg/dL"),
            Triple("TSH",                   3.1f,  "uIU/mL"),
            Triple("Vitamin D",            18f,    "ng/mL")   // low
        ), ranges)

        val a2Id = repository.insertRecord(HealthRecord(profileId = aliceId, fileName = "alice_jul.pdf", checkupDate = epochOf(y, 7, 10)))
        insertParams(a2Id, listOf(
            Triple("Hemoglobin",          13.1f,   "g/dL"),
            Triple("WBC Count",           6800f,   "cells/uL"),
            Triple("Platelet Count",    225000f,   "cells/uL"),
            Triple("Blood Glucose (F)",   102f,    "mg/dL"),   // slightly high
            Triple("Serum Creatinine",      0.85f, "mg/dL"),
            Triple("Total Cholesterol",   188f,    "mg/dL"),
            Triple("TSH",                   2.5f,  "uIU/mL"),
            Triple("Vitamin D",            28f,    "ng/mL")   // still slightly low
        ), ranges)

        val a3Id = repository.insertRecord(HealthRecord(profileId = aliceId, fileName = "alice_dec.pdf", checkupDate = epochOf(y, 12, 5)))
        insertParams(a3Id, listOf(
            Triple("Hemoglobin",          13.8f,   "g/dL"),
            Triple("WBC Count",           7500f,   "cells/uL"),
            Triple("Platelet Count",    240000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    88f,    "mg/dL"),
            Triple("Serum Creatinine",      0.8f,  "mg/dL"),
            Triple("Total Cholesterol",   172f,    "mg/dL"),
            Triple("TSH",                   1.8f,  "uIU/mL"),
            Triple("Vitamin D",            42f,    "ng/mL")   // normal now
        ), ranges)

        // ── Bob ───────────────────────────────────────────────────────────────

        val bobId = repository.insertProfile(Profile(name = "Bob", avatarColorHex = "#1976D2"))

        val b1Id = repository.insertRecord(HealthRecord(profileId = bobId, fileName = "bob_feb.pdf", checkupDate = epochOf(y, 2, 20)))
        insertParams(b1Id, listOf(
            Triple("Hemoglobin",          15.2f,   "g/dL"),
            Triple("WBC Count",           9100f,   "cells/uL"),
            Triple("Platelet Count",    180000f,   "cells/uL"),
            Triple("Blood Glucose (F)",   115f,    "mg/dL"),   // high — pre-diabetic
            Triple("Serum Creatinine",      1.3f,  "mg/dL"),   // slightly high
            Triple("Total Cholesterol",   220f,    "mg/dL"),   // high
            Triple("TSH",                   0.6f,  "uIU/mL"),
            Triple("Vitamin D",            55f,    "ng/mL")
        ), ranges)

        val b2Id = repository.insertRecord(HealthRecord(profileId = bobId, fileName = "bob_jun.pdf", checkupDate = epochOf(y, 6, 18)))
        insertParams(b2Id, listOf(
            Triple("Hemoglobin",          14.8f,   "g/dL"),
            Triple("WBC Count",           8200f,   "cells/uL"),
            Triple("Platelet Count",    195000f,   "cells/uL"),
            Triple("Blood Glucose (F)",   108f,    "mg/dL"),   // still slightly high
            Triple("Serum Creatinine",      1.1f,  "mg/dL"),
            Triple("Total Cholesterol",   205f,    "mg/dL"),   // still high
            Triple("TSH",                   1.2f,  "uIU/mL"),
            Triple("Vitamin D",            60f,    "ng/mL")
        ), ranges)

        val b3Id = repository.insertRecord(HealthRecord(profileId = bobId, fileName = "bob_nov.pdf", checkupDate = epochOf(y, 11, 8)))
        insertParams(b3Id, listOf(
            Triple("Hemoglobin",          15.0f,   "g/dL"),
            Triple("WBC Count",           7600f,   "cells/uL"),
            Triple("Platelet Count",    210000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    98f,    "mg/dL"),   // back to normal
            Triple("Serum Creatinine",      1.0f,  "mg/dL"),
            Triple("Total Cholesterol",   192f,    "mg/dL"),   // improving
            Triple("TSH",                   1.5f,  "uIU/mL"),
            Triple("Vitamin D",            65f,    "ng/mL")
        ), ranges)

        // ── Catherine ─────────────────────────────────────────────────────────

        val catId = repository.insertProfile(Profile(name = "Catherine", avatarColorHex = "#388E3C"))

        val c1Id = repository.insertRecord(HealthRecord(profileId = catId, fileName = "catherine_mar.pdf", checkupDate = epochOf(y, 3, 5)))
        insertParams(c1Id, listOf(
            Triple("Hemoglobin",          11.2f,   "g/dL"),   // low — anaemia
            Triple("WBC Count",          12500f,   "cells/uL"), // high
            Triple("Platelet Count",    320000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    82f,    "mg/dL"),
            Triple("Serum Creatinine",      0.7f,  "mg/dL"),
            Triple("Total Cholesterol",   178f,    "mg/dL"),
            Triple("TSH",                   5.8f,  "uIU/mL"),  // high — hypothyroid
            Triple("Vitamin D",            12f,    "ng/mL")   // very low
        ), ranges)

        val c2Id = repository.insertRecord(HealthRecord(profileId = catId, fileName = "catherine_aug.pdf", checkupDate = epochOf(y, 8, 22)))
        insertParams(c2Id, listOf(
            Triple("Hemoglobin",          12.0f,   "g/dL"),
            Triple("WBC Count",           8900f,   "cells/uL"),
            Triple("Platelet Count",    305000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    79f,    "mg/dL"),
            Triple("Serum Creatinine",      0.75f, "mg/dL"),
            Triple("Total Cholesterol",   165f,    "mg/dL"),
            Triple("TSH",                   3.9f,  "uIU/mL"),
            Triple("Vitamin D",            22f,    "ng/mL")   // improving
        ), ranges)

        val c3Id = repository.insertRecord(HealthRecord(profileId = catId, fileName = "catherine_dec.pdf", checkupDate = epochOf(y, 12, 18)))
        insertParams(c3Id, listOf(
            Triple("Hemoglobin",          13.5f,   "g/dL"),   // back to normal
            Triple("WBC Count",           7100f,   "cells/uL"),
            Triple("Platelet Count",    275000f,   "cells/uL"),
            Triple("Blood Glucose (F)",    76f,    "mg/dL"),
            Triple("Serum Creatinine",      0.72f, "mg/dL"),
            Triple("Total Cholesterol",   158f,    "mg/dL"),
            Triple("TSH",                   2.1f,  "uIU/mL"),  // normalised on medication
            Triple("Vitamin D",            38f,    "ng/mL")   // normal after supplements
        ), ranges)
    }
}

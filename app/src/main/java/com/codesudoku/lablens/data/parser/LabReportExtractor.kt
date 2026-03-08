package com.codesudoku.lablens.data.parser

import com.codesudoku.lablens.domain.model.HealthParameter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parses raw OCR text from a lab report and extracts structured [HealthParameter] entries.
 *
 * Handles multiple real-world OCR output formats:
 *   1. Tab/multi-space separated:  Hemoglobin    13.5  g/dL   13.0-17.0
 *   2. Single-space separated:     Hemoglobin 13.5 g/dL 13.0-17.0
 *   3. Colon separated:            Hemoglobin: 13.5 g/dL  Ref: 13.0-17.0
 *   4. Value on next line, unit+range on line after
 *   5. H/L flags:                  Hemoglobin 8.5 g/dL L 13.0-17.0
 */
@Singleton
class LabReportExtractor @Inject constructor() {

    // Unit pattern — common lab units
    private val unitPat = """(?:g/dL|g/L|mg/dL|mg/L|mmol/L|umol/L|nmol/L|pmol/L|IU/L|U/L|mU/L|uIU/mL|ng/mL|ng/dL|pg/mL|ug/dL|ug/mL|meq/L|mEq/L|10\^3/uL|10\^6/uL|10\^9/L|10\^12/L|cells/uL|cells/mcL|%|fL|pg|mmHg|sec|min|hours|copies/mL|[A-Za-z]+/[A-Za-z]+|[A-Za-z]+)"""

    // Range pattern — covers: 13.0-17.0 | 13.0 - 17.0 | 13.0–17.0 | (13.0-17.0) | 13.0 to 17.0
    private val rangePat = """\(?\s*([\d.]+)\s*(?:-|–|—|to)\s*([\d.]+)\s*\)?"""

    // Name pattern — at least 2 chars, can contain spaces, parens, slashes, dots
    private val namePat = """([A-Za-z][A-Za-z0-9 ()/,\-%.]{1,60}?)"""

    // Value pattern
    private val valuePat = """([\d]+\.?[\d]*)"""

    /**
     * Strategy 1: Full line — name <sep> value <sep> unit <sep> range
     * sep = 1+ whitespace (handles both single-space and multi-space OCR output)
     */
    private val fullLineRegex = Regex(
        """^\s*$namePat\s*[:\t]\s*$valuePat\s+$unitPat\s+$rangePat""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    /**
     * Strategy 2: Name (2+ spaces OR tab) value unit range
     */
    private val tabbedLineRegex = Regex(
        """^\s*$namePat(?:\t|\s{2,})$valuePat\s+$unitPat\s+$rangePat""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    /**
     * Strategy 3: Name (2+ spaces OR tab) value unit  — no range
     */
    private val tabbedNoRangeRegex = Regex(
        """^\s*$namePat(?:\t|\s{2,})$valuePat\s+$unitPat""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    /**
     * Strategy 4: Name: value unit range (colon-separated, common in printed reports)
     */
    private val colonLineRegex = Regex(
        """^\s*$namePat\s*:\s*$valuePat\s+$unitPat\s+$rangePat""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    /**
     * Strategy 5: Name: value unit  — colon, no range
     */
    private val colonNoRangeRegex = Regex(
        """^\s*$namePat\s*:\s*$valuePat\s+$unitPat""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    /**
     * Strategy 6: Loose — name then value+unit somewhere on same line (single-space OCR)
     * Only fires if name is a known parameter keyword.
     */
    private val looseLineRegex = Regex(
        """^\s*$namePat\s+$valuePat\s+$unitPat(?:\s+$rangePat)?""",
        setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE)
    )

    fun extract(rawText: String, recordId: Long): List<HealthParameter> {
        // Normalise text: replace Unicode dashes/spaces, remove carriage returns
        val text = rawText
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .replace('\u2013', '-')   // en-dash
            .replace('\u2014', '-')   // em-dash
            .replace('\u2212', '-')   // minus sign
            .replace('\u00a0', ' ')   // non-breaking space

        val results = mutableListOf<HealthParameter>()
        val coveredRanges = mutableSetOf<IntRange>()

        fun tryAdd(
            match: MatchResult,
            rawName: String,
            rawValue: String,
            unit: String,
            rawMin: String? = null,
            rawMax: String? = null
        ) {
            if (coveredRanges.any { it.contains(match.range.first) }) return
            val name = normaliseName(rawName)
            if (name.length < 2) return
            val value = rawValue.toFloatOrNull() ?: return
            results += HealthParameter(
                recordId = recordId,
                parameterName = name,
                value = value,
                unit = unit.trim(),
                optimalMin = rawMin?.toFloatOrNull(),
                optimalMax = rawMax?.toFloatOrNull()
            )
            coveredRanges += match.range
        }

        // Apply strategies in order (most specific → least specific)

        // Strategy 1: colon + range
        fullLineRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            tryAdd(m, g[1], g[2], g[3], g[4], g[5])
        }

        // Strategy 2: tabbed + range
        tabbedLineRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            tryAdd(m, g[1], g[2], g[3], g[4], g[5])
        }

        // Strategy 4: colon + range
        colonLineRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            tryAdd(m, g[1], g[2], g[3], g[4], g[5])
        }

        // Strategy 3: tabbed, no range
        tabbedNoRangeRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            tryAdd(m, g[1], g[2], g[3])
        }

        // Strategy 5: colon, no range
        colonNoRangeRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            tryAdd(m, g[1], g[2], g[3])
        }

        // Strategy 6: loose match, only for known parameter names
        looseLineRegex.findAll(text).forEach { m ->
            val g = m.groupValues
            val normName = normaliseName(g[1])
            if (isKnownParameter(normName)) {
                val min = if (g.size > 4) g[4] else null
                val max = if (g.size > 5) g[5] else null
                tryAdd(m, g[1], g[2], g[3], min?.ifBlank { null }, max?.ifBlank { null })
            }
        }

        return results.distinctBy { it.parameterName.lowercase() }
    }

    private fun normaliseName(raw: String): String {
        val trimmed = raw.trim()
            .replace(Regex("\\s+"), " ")
            .trimEnd('.', ':', '-', ' ')
        return ALIAS_MAP[trimmed.uppercase()] ?: trimmed
    }

    private fun isKnownParameter(name: String): Boolean {
        val upper = name.uppercase()
        return ALIAS_MAP.containsKey(upper) || KNOWN_KEYWORDS.any { upper.contains(it) }
    }

    companion object {
        private val KNOWN_KEYWORDS = setOf(
            "HEMOGLOBIN", "HAEMOGLOBIN", "GLUCOSE", "CREATININE", "CHOLESTEROL",
            "TRIGLYCERIDE", "PLATELET", "LEUCOCYTE", "LYMPHOCYTE", "NEUTROPHIL",
            "EOSINOPHIL", "BASOPHIL", "MONOCYTE", "BILIRUBIN", "ALBUMIN", "PROTEIN",
            "SODIUM", "POTASSIUM", "CALCIUM", "PHOSPHORUS", "UREA", "URIC",
            "THYROID", "INSULIN", "FERRITIN", "IRON", "VITAMIN", "FOLATE",
            "HBA1C", "ESR", "CRP", "PCT"
        )

        private val ALIAS_MAP = mapOf(
            // CBC
            "HB" to "Hemoglobin",
            "HGB" to "Hemoglobin",
            "HAEMOGLOBIN" to "Hemoglobin",
            "HEMOGLOBIN" to "Hemoglobin",
            "RBC" to "RBC Count",
            "RBC COUNT" to "RBC Count",
            "WBC" to "WBC Count",
            "WBC COUNT" to "WBC Count",
            "TLC" to "WBC Count",
            "TOTAL LEUCOCYTE COUNT" to "WBC Count",
            "TOTAL WBC COUNT" to "WBC Count",
            "PLT" to "Platelet Count",
            "PLATELETS" to "Platelet Count",
            "PLATELET COUNT" to "Platelet Count",
            "THROMBOCYTE COUNT" to "Platelet Count",
            "HCT" to "Hematocrit",
            "HAEMATOCRIT" to "Hematocrit",
            "HEMATOCRIT" to "Hematocrit",
            "MCV" to "MCV",
            "MCH" to "MCH",
            "MCHC" to "MCHC",
            "NEUTROPHILS" to "Neutrophils",
            "NEUTROPHIL" to "Neutrophils",
            "LYMPHOCYTES" to "Lymphocytes",
            "LYMPHOCYTE" to "Lymphocytes",
            "MONOCYTES" to "Monocytes",
            "MONOCYTE" to "Monocytes",
            "EOSINOPHILS" to "Eosinophils",
            "EOSINOPHIL" to "Eosinophils",
            "BASOPHILS" to "Basophils",
            "BASOPHIL" to "Basophils",
            // Blood glucose
            "FBS" to "Blood Glucose (F)",
            "BLOOD GLUCOSE FASTING" to "Blood Glucose (F)",
            "BLOOD GLUCOSE (F)" to "Blood Glucose (F)",
            "BLOOD SUGAR FASTING" to "Blood Glucose (F)",
            "FASTING BLOOD SUGAR" to "Blood Glucose (F)",
            "FASTING GLUCOSE" to "Blood Glucose (F)",
            "PPBS" to "Blood Glucose (PP)",
            "BLOOD GLUCOSE (PP)" to "Blood Glucose (PP)",
            "POST PRANDIAL BLOOD SUGAR" to "Blood Glucose (PP)",
            "HBA1C" to "HbA1c",
            "GLYCATED HEMOGLOBIN" to "HbA1c",
            "GLYCOSYLATED HEMOGLOBIN" to "HbA1c",
            // Renal
            "CREATININE" to "Serum Creatinine",
            "SERUM CREATININE" to "Serum Creatinine",
            "UREA" to "Blood Urea",
            "BLOOD UREA" to "Blood Urea",
            "BUN" to "Blood Urea Nitrogen",
            "BLOOD UREA NITROGEN" to "Blood Urea Nitrogen",
            "URIC ACID" to "Uric Acid",
            "SERUM URIC ACID" to "Uric Acid",
            // Thyroid
            "TSH" to "TSH",
            "T3" to "T3",
            "T4" to "T4",
            "FREE T3" to "Free T3",
            "FREE T4" to "Free T4",
            "FT3" to "Free T3",
            "FT4" to "Free T4",
            // Lipid
            "CHOLESTEROL" to "Total Cholesterol",
            "TOTAL CHOLESTEROL" to "Total Cholesterol",
            "HDL" to "HDL Cholesterol",
            "HDL CHOLESTEROL" to "HDL Cholesterol",
            "LDL" to "LDL Cholesterol",
            "LDL CHOLESTEROL" to "LDL Cholesterol",
            "TRIGLYCERIDES" to "Triglycerides",
            "TRIGLYCERIDE" to "Triglycerides",
            "VLDL" to "VLDL Cholesterol",
            // Liver
            "SGOT" to "SGOT (AST)",
            "AST" to "SGOT (AST)",
            "SGPT" to "SGPT (ALT)",
            "ALT" to "SGPT (ALT)",
            "ALP" to "Alkaline Phosphatase",
            "ALKALINE PHOSPHATASE" to "Alkaline Phosphatase",
            "TOTAL BILIRUBIN" to "Total Bilirubin",
            "DIRECT BILIRUBIN" to "Direct Bilirubin",
            "INDIRECT BILIRUBIN" to "Indirect Bilirubin",
            "TOTAL PROTEIN" to "Total Protein",
            "ALBUMIN" to "Albumin",
            "GLOBULIN" to "Globulin",
            // Electrolytes
            "SODIUM" to "Sodium",
            "POTASSIUM" to "Potassium",
            "CHLORIDE" to "Chloride",
            "BICARBONATE" to "Bicarbonate",
            "CALCIUM" to "Calcium",
            "PHOSPHORUS" to "Phosphorus",
            "MAGNESIUM" to "Magnesium",
            // Vitamins & Iron
            "VITAMIN D" to "Vitamin D",
            "VITAMIN D3" to "Vitamin D",
            "25-OH VITAMIN D" to "Vitamin D",
            "VITAMIN B12" to "Vitamin B12",
            "FOLATE" to "Folate",
            "FOLIC ACID" to "Folate",
            "FERRITIN" to "Ferritin",
            "SERUM IRON" to "Serum Iron",
            "TIBC" to "TIBC",
            // Inflammation
            "CRP" to "CRP",
            "C REACTIVE PROTEIN" to "CRP",
            "C-REACTIVE PROTEIN" to "CRP",
            "ESR" to "ESR",
        )
    }
}

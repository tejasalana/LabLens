package com.codesudoku.lablens.domain.usecase

import android.net.Uri
import android.util.Log
import com.codesudoku.lablens.data.parser.FileParserManager
import com.codesudoku.lablens.data.parser.LabReportExtractor
import com.codesudoku.lablens.data.repository.LabLensRepository
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.domain.model.HealthParameterWithDate
import com.codesudoku.lablens.domain.model.HealthRecord
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val TAG = "LabLens"

/**
 * Preview-only: runs OCR + extraction but does NOT write to the database.
 * Returns the raw OCR text and extracted parameters so the user can review.
 */
class PreviewExtractUseCase @Inject constructor(
    private val fileParser: FileParserManager,
    private val extractor: LabReportExtractor
) {
    data class Result(val rawText: String, val parameters: List<HealthParameter>)

    suspend operator fun invoke(uri: Uri): Result {
        val rawText = fileParser.extractText(uri)
        Log.d(TAG, "OCR raw text (${rawText.length} chars):\n${rawText.take(2000)}")
        // Use recordId=0 as placeholder; will be re-extracted with real id on confirm
        val parameters = extractor.extract(rawText, recordId = 0L)
        Log.d(TAG, "Extracted ${parameters.size} parameters: ${parameters.map { it.parameterName }}")
        return Result(rawText, parameters)
    }
}

/** Orchestrates: parse file → save record → save parameters. Returns saved record id. */
class ImportHealthReportUseCase @Inject constructor(
    private val fileParser: FileParserManager,
    private val extractor: LabReportExtractor,
    private val repository: LabLensRepository
) {
    suspend operator fun invoke(
        profileId: Long,
        uri: Uri,
        checkupDate: Long,
        previewRawText: String? = null   // reuse already-extracted OCR text if available
    ): Long {
        val fileName = fileParser.getFileName(uri)
        val rawText = previewRawText ?: fileParser.extractText(uri)

        val record = HealthRecord(
            profileId = profileId,
            fileName = fileName,
            checkupDate = checkupDate
        )
        val recordId = repository.insertRecord(record)

        val parameters = extractor.extract(rawText, recordId)
        Log.d(TAG, "Saving ${parameters.size} parameters for record $recordId")
        if (parameters.isNotEmpty()) {
            repository.insertParameters(parameters)
        }

        return recordId
    }
}


class GetRecordsForProfileUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    operator fun invoke(profileId: Long): Flow<List<HealthRecord>> =
        repository.getRecordsForProfile(profileId)
}

class DeleteRecordUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    suspend operator fun invoke(record: HealthRecord) = repository.deleteRecord(record)
}

class GetParametersForRecordUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    operator fun invoke(recordId: Long): Flow<List<HealthParameter>> =
        repository.getParametersForRecord(recordId)
}

class GetAllParametersForProfileUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    operator fun invoke(profileId: Long): Flow<List<HealthParameter>> =
        repository.getAllParametersForProfile(profileId)
}

class GetAllParametersWithDateForProfileUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    operator fun invoke(profileId: Long): Flow<List<HealthParameterWithDate>> =
        repository.getAllParametersWithDateForProfile(profileId)
}


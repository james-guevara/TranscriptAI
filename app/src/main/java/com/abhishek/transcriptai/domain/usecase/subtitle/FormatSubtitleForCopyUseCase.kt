package com.abhishek.transcriptai.domain.usecase.subtitle

import com.abhishek.transcriptai.domain.repository.PromptRepository
import com.abhishek.transcriptai.domain.repository.SummariserConfigRepository
import kotlinx.coroutines.flow.first

/**
 * Use case for formatting subtitle text with AI prompt before copying
 * This use case prepends the selected AI prompt to the subtitle text if AI summariser is enabled
 *
 * @property promptRepository The prompt repository
 * @property configRepository The summariser config repository
 */
class FormatSubtitleForCopyUseCase(
    private val promptRepository: PromptRepository,
    private val configRepository: SummariserConfigRepository
) {
    /**
     * Invoke the use case to format subtitle text
     * @param subtitleText The raw subtitle text
     * @return Formatted text with AI prompt prepended if enabled, otherwise raw text
     */
    suspend operator fun invoke(subtitleText: String): String =
        selectedPrompt()?.let { "$it\n\n$subtitleText" } ?: subtitleText

    suspend fun selectedPrompt(): String? {
        val config = configRepository.getConfig().first()
        val id = config.selectedPromptId ?: return null
        if (!config.isAiSummariserEnabled) return null
        return promptRepository.getPromptById(id)?.text?.takeIf { it.isNotBlank() }
    }
}

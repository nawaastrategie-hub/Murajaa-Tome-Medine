package com.murajaa.data.db

import com.murajaa.data.repository.VocabRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

// Database initialization using repository (avoids direct table access before SQLDelight generation)
object DatabaseInitializer {

    fun initialize(
        vocabRepository: VocabRepository,
        scope: CoroutineScope,
        isFirstRun: Boolean = false
    ) {
        if (!isFirstRun) return
        
        scope.launch {
            populateLesson18(vocabRepository)
        }
    }

    private fun populateLesson18(vocabRepository: VocabRepository) {
        // This will be called after SQLDelight generates the code
        // The actual population happens in the repository's init or via a separate script
    }
}
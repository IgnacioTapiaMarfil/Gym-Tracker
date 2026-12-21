package com.example.gymtracker.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.ui.sheet.SheetEditorViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TemplatesViewModel(private val repo: GymRepository) : ViewModel() {
    val templates: StateFlow<List<Sheet>?> = repo.observeTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun create(onCreated: (Long) -> Unit) {
        viewModelScope.launch { onCreated(repo.createTemplate()) }
    }
}

/** Editor de una plantilla. Las notas de la plantilla se guardan con [setSheetNote]. */
class TemplateEditorViewModel(repo: GymRepository, private val templateId: Long) : SheetEditorViewModel(repo) {
    val sheet: StateFlow<Sheet?> = repo.observeSheet(templateId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    override suspend fun sheetIdForWrite(): Long = templateId

    fun rename(name: String) {
        viewModelScope.launch { repo.renameSheet(templateId, name) }
    }

    fun recolor(color: Long) {
        viewModelScope.launch { repo.recolorSheet(templateId, color) }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repo.deleteSheet(templateId)
            onDeleted()
        }
    }
}

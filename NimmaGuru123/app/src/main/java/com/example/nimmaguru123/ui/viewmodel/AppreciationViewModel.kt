package com.example.nimmaguru123.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nimmaguru123.data.local.AppreciationEntity
import com.example.nimmaguru123.data.repository.AppreciationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppreciationViewModel(private val repository: AppreciationRepository) : ViewModel() {

    val appreciations: StateFlow<List<AppreciationEntity>> = repository.allAppreciations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAppreciation(sender: String, mentor: String, message: String) {
        viewModelScope.launch {
            repository.addAppreciation(
                AppreciationEntity(
                    senderName = sender,
                    mentorName = mentor,
                    message = message
                )
            )
        }
    }
}

class AppreciationViewModelFactory(private val repository: AppreciationRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppreciationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppreciationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

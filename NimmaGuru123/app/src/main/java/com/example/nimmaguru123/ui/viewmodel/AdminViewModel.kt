package com.example.nimmaguru123.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nimmaguru123.data.local.MentorEntity
import com.example.nimmaguru123.data.repository.MentorRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: MentorRepository) : ViewModel() {

    val pendingMentors: StateFlow<List<MentorEntity>> = repository.pendingMentors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingCount: StateFlow<Int> = repository.pendingCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val approvedCount: StateFlow<Int> = repository.approvedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun approveMentor(mentor: MentorEntity) {
        viewModelScope.launch {
            repository.updateMentor(mentor.copy(status = "approved"))
        }
    }

    fun deleteMentor(mentor: MentorEntity) {
        viewModelScope.launch {
            repository.deleteMentor(mentor)
        }
    }
}

class AdminViewModelFactory(private val repository: MentorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

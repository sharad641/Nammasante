package com.example.nimmaguru123.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nimmaguru123.data.local.MentorEntity
import com.example.nimmaguru123.data.repository.MentorRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MentorViewModel(private val repository: MentorRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val mentors: StateFlow<List<MentorEntity>> = combine(
        repository.approvedMentors,
        _searchQuery,
        _selectedCategory
    ) { mentors, query, category ->
        mentors.filter { mentor ->
            (category == "All" || mentor.category == category) &&
            (mentor.name.contains(query, ignoreCase = true) ||
             mentor.subject.contains(query, ignoreCase = true) ||
             mentor.village.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun registerMentor(
        name: String,
        subject: String,
        village: String,
        category: String,
        experience: String,
        phone: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerMentor(
                MentorEntity(
                    name = name,
                    subject = subject,
                    village = village,
                    category = category,
                    experience = experience,
                    phone = phone
                )
            )
            onSuccess()
        }
    }
}

class MentorViewModelFactory(private val repository: MentorRepository) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MentorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MentorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

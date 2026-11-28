package com.dulceespera.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dulceespera.app.data.local.entity.AuditoriaEntity
import com.dulceespera.app.data.repository.AuditoriaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AuditoriaViewModel @Inject constructor(
    repositorio: AuditoriaRepository
) : ViewModel() {
    val eventos: StateFlow<List<AuditoriaEntity>> = repositorio.ultimos(200)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

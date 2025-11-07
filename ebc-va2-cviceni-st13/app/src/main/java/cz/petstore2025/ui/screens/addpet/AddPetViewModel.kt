package cz.petstore2025.ui.screens.addpet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petstore2025.R
import cz.petstore2025.communication.CommunicationResult
import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.model.Pet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AddPetViewModel @Inject constructor(
    private val petsRemoteRepository: IPetsRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddPetUiState>(AddPetUiState.Default)
    val uiState: StateFlow<AddPetUiState> = _uiState

    fun addPet(name: String, status: String, photoUrl: String) {
        // Jednoducha validacia
        if (name.isBlank() || status.isBlank()) {
            _uiState.value = AddPetUiState.Error(R.string.something_went_wrong) // Idealne specificka hlaska
            return
        }

        viewModelScope.launch {
            _uiState.value = AddPetUiState.Loading

            // Vytvorime Pet objekt, ID sa prideli na serveri
            val newPet = Pet(
                name = name,
                status = status,
                photoUrls = if (photoUrl.isNotBlank()) listOf(photoUrl) else emptyList()
                // Category a Tags mozeme tiez pridat, ak by sme mali formular
            )

            val result = withContext(Dispatchers.IO) {
                petsRemoteRepository.addPet(newPet)
            }

            when (result) {
                is CommunicationResult.Success -> {
                    _uiState.value = AddPetUiState.Success
                }
                is CommunicationResult.Error -> {
                    _uiState.value = AddPetUiState.Error(R.string.failed_to_load_pet)
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.value = AddPetUiState.Error(R.string.no_internet_connection)
                }
                is CommunicationResult.Exception -> {
                    _uiState.value = AddPetUiState.Error(R.string.exception)
                }
            }
        }
    }

    // Resetujeme stav, aby sa snackbar nezobrazoval opakovane
    fun resetState() {
        _uiState.value = AddPetUiState.Default
    }
}
package cz.petstore2025.ui.screens.addpet

// Sealed class pro UI state novej obrazovky
sealed class AddPetUiState {
    object Default : AddPetUiState()
    object Loading : AddPetUiState()
    object Success : AddPetUiState()
    data class Error(val messageResId: Int) : AddPetUiState()
}
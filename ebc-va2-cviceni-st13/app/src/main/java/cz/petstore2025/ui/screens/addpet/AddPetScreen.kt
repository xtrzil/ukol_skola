package cz.petstore2025.ui.screens.addpet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.petstore2025.R
import cz.petstore2025.navigation.INavigationRouter
import cz.petstore2025.ui.elements.BaseScreen
import cz.petstore2025.ui.theme.basicMargin

@Composable
fun AddPetScreen(
    navigation: INavigationRouter,
    viewModel: AddPetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("available") } // Predvyplnime 'available'
    var photoUrl by rememberSaveable { mutableStateOf("") }

    // Reakcia na stavy z ViewModelu
    LaunchedEffect(state) {
        when (val currentState = state) {
            is AddPetUiState.Success -> {
                navigation.returnBack() // Po uspechu sa vratime na zoznam
            }
            is AddPetUiState.Error -> {
                snackbarHostState.showSnackbar(message = "Error: ${currentState.messageResId}")
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues -> // Pouzijeme paddingValues zo Scaffold
        BaseScreen(
            topBarText = "Add New Pet",
            onBackClick = { navigation.returnBack() },
            showLoading = state is AddPetUiState.Loading,
            content = { basePaddingValues -> // Pouzijeme basePaddingValues z BaseScreen
                AddPetScreenContent(
                    // Kombinujeme paddingy
                    paddingValues = PaddingValues(
                        top = basePaddingValues.calculateTopPadding(),
                        bottom = basePaddingValues.calculateBottomPadding(),
                        start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                        end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
                    ),
                    name = name,
                    status = status,
                    photoUrl = photoUrl,
                    onNameChange = { name = it },
                    onStatusChange = { status = it },
                    onPhotoUrlChange = { photoUrl = it },
                    onSubmitClick = {
                        viewModel.addPet(name, status, photoUrl)
                    },
                    isLoading = state is AddPetUiState.Loading
                )
            }
        )
    }
}

@Composable
fun AddPetScreenContent(
    paddingValues: PaddingValues,
    name: String,
    status: String,
    photoUrl: String,
    onNameChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onPhotoUrlChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(basicMargin())
    ) {
        Text(text = "Enter Pet Details", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Pet Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = status,
            onValueChange = onStatusChange,
            label = { Text("Status (e.g., available, pending)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = photoUrl,
            onValueChange = onPhotoUrlChange,
            label = { Text("Photo URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        Button(
            onClick = onSubmitClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Add Pet")
            }
        }
    }
}
package cz.petstore2025.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import cz.petstore2025.R
import cz.petstore2025.model.Pet
import cz.petstore2025.model.Tag
import cz.petstore2025.navigation.INavigationRouter
import cz.petstore2025.navigation.PetDetailDestination
import cz.petstore2025.ui.elements.BaseScreen
import cz.petstore2025.ui.theme.basicMargin
import cz.petstore2025.ui.theme.halfMargin

@Composable
fun PetDetailScreen(
    navigation: INavigationRouter,
    destination: PetDetailDestination,
    viewModel: PetDetailScreenViewModel = hiltViewModel()
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() } // Pre potvrdenie/chybu
    val context = LocalContext.current

    LaunchedEffect(destination) {
        viewModel.loadPetDetail(destination.petId)
    }

    LaunchedEffect(state.petDeleted) {
        if (state.petDeleted) {
            navigation.returnBack()
        }
    }

    // Reakcia na objednavku
    LaunchedEffect(state.orderPlaced) {
        if (state.orderPlaced) {
            snackbarHostState.showSnackbar("Order placed successfully!")
            viewModel.resetOrderPlacedStatus() // Resetujeme stav
        }
    }

    // Reakcia na chybu
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(context.getString(it))
            viewModel.resetErrorStatus() // Resetujeme stav
        }
    }

    // Scaffold pre SnackBar
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding -> // Padding zo Scaffold
        BaseScreen(
            topBarText = stringResource(R.string.detail),
            showLoading = state.loading,
            onBackClick = {
                navigation.returnBack()
            }
        ) { baseScreenPadding -> // Padding z BaseScreen (TopAppBar)
            PetDetailScreenContent(
                // Musime skombinovat paddingy
                paddingValues = PaddingValues(
                    top = baseScreenPadding.calculateTopPadding(),
                    bottom = baseScreenPadding.calculateBottomPadding(),
                    start = scaffoldPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                    end = scaffoldPadding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
                ),
                pet = state.pet,
                onDeleteClick = {
                    viewModel.deletePet()
                },
                onOrderClick = { quantity ->
                    viewModel.placeOrder(quantity)
                }
            )
        }
    }
}

@Composable
fun PetDetailScreenContent(
    paddingValues: PaddingValues,
    pet: Pet? = null,
    onDeleteClick: () -> Unit,
    onOrderClick: (Int) -> Unit // Parameter pre objednanie
) {
    // Stav pre dialog
    var showOrderDialog by rememberSaveable { mutableStateOf(false) }

    if (showOrderDialog) {
        OrderPetDialog(
            onDismiss = { showOrderDialog = false },
            onConfirm = { quantity ->
                onOrderClick(quantity)
                showOrderDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .padding(paddingValues) // Pouzivame kombinovany padding
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        pet?.let {
            AsyncImage(
                model = pet.photoUrls?.firstOrNull(),
                contentDescription = pet.name,
                placeholder = painterResource(id = R.drawable.baseline_pets_24),
                error = painterResource(id = R.drawable.placeholder_error),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(basicMargin())
            ) {
                Text(
                    text = pet.name ?: "Unnamed Pet",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(halfMargin()))
                Text(
                    text = "Status: ${pet.status ?: "N/A"}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(basicMargin()))
                pet.category?.name?.let { categoryName ->
                    Text(
                        text = "Category: $categoryName",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(basicMargin()))
                }
                pet.tags?.let { tags ->
                    if (tags.isNotEmpty()) {
                        Text(
                            text = "Tags:",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(halfMargin()))
                        tags.forEach { tag ->
                            tag.name?.let {
                                Text(
                                    text = "• $it",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(start = halfMargin())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(basicMargin()))
                    }
                }

                // Tlacitko Objednat
                OutlinedButton(
                    onClick = { showOrderDialog = true }, // Zobrazi dialog
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Order Pet")
                }

                Spacer(modifier = Modifier.height(halfMargin()))

                // Tlacitko Smazat
                Button(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.delete_pet))
                }
            }
        }
    }
}

// Novy Composable pre AlertDialog
@Composable
fun OrderPetDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var quantity by rememberSaveable { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Order Pet") },
        text = {
            OutlinedTextField(
                value = quantity,
                onValueChange = {
                    // Povolime len cisla
                    if (it.all { char -> char.isDigit() }) {
                        quantity = it
                    }
                },
                label = { Text(text = "Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val quantInt = quantity.toIntOrNull() ?: 1
                    onConfirm(if (quantInt > 0) quantInt else 1) // Minimalne 1
                },
                enabled = quantity.isNotBlank() && (quantity.toIntOrNull() ?: 0) > 0
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
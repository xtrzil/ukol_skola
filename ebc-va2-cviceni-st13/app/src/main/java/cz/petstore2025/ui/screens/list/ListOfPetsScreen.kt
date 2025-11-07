package cz.petstore2025.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import cz.petstore2025.R
import cz.petstore2025.model.Pet
import cz.petstore2025.navigation.INavigationRouter
import cz.petstore2025.ui.elements.BaseScreen
import cz.petstore2025.ui.elements.PlaceholderScreenContent
import cz.petstore2025.ui.theme.basicMargin
import cz.petstore2025.ui.theme.halfMargin


@Composable
fun ListOfPetsScreen(
    navigation: INavigationRouter,
    viewModel: ListOfPetsViewModel = hiltViewModel()
){

    val state = viewModel.uiState.collectAsStateWithLifecycle()

    BaseScreen(
        topBarText = stringResource(R.string.list_of_pets), // Pouzito R.strings
        showLoading = state.value.loading,
        placeholderScreenContent = if (state.value.error != null) {
            PlaceholderScreenContent(
                image = R.drawable.placeholder_error, // Pridan error placeholder
                title = stringResource(R.string.failed_to_load_pets),
                text = stringResource(state.value.error!!.communicationError)
            )
        } else null,
        floatingActionButton = {
            // ZMENA: Pridanie FAB
            FloatingActionButton(
                onClick = { navigation.navigateToAddPetScreen() },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Pet"
                )
            }
        }
    ) {
        ListOfPetsScreenContent(
            paddingValues = it,
            navigation = navigation,
            pets = state.value.pets
        )

    }

}

@Composable
fun ListOfPetsScreenContent(
    paddingValues: PaddingValues,
    navigation: INavigationRouter,
    pets: List<Pet>?
){

    pets?.let { petsList ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(items = petsList){
                PetRow(
                    pet = it
                ) {
                    navigation.navigateToPetDetailScreen(it.id!!)
                }
            }
        }
    }

}

@Composable
fun PetRow(
    pet: Pet,
    onClick: () -> Unit
){
    // ZMENA: Pouzivame Card pro lepsi UI
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = basicMargin(), vertical = halfMargin()) // Konvence: Vlastni dimenze
            .clickable {
                onClick()
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(basicMargin()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ZMENA: Pridan AsyncImage z knihovny Coil
            AsyncImage(
                model = pet.photoUrls?.firstOrNull(), // Vezmeme prvni URL, pokud existuje
                contentDescription = pet.name,
                // Placeholder, ktery se zobrazi behem nacitani
                placeholder = painterResource(id = R.drawable.baseline_pets_24),
                // Reseni pro pripad, ze obrazek neexistuje nebo selze nacteni
                error = painterResource(id = R.drawable.baseline_pets_24), // Pouzito baseline_pets_24
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp) // Pevna velikost
            )

            Spacer(modifier = Modifier.width(basicMargin()))

            // Usporadame text pod sebe
            Column(modifier = Modifier.weight(1f)) {
                pet.name?.let {
                    // Konvence: Pouzivame styly z MaterialTheme
                    Text(text = it, style = MaterialTheme.typography.titleLarge)
                }
                pet.status?.let {
                    Text(text = "Status: $it", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
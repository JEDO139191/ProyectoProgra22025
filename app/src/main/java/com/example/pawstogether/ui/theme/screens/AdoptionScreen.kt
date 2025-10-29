package com.example.pawstogether.ui.theme.screens

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pawstogether.R
import com.example.pawstogether.model.AdoptionPet
import com.example.pawstogether.viewmodel.ChatViewModel
import com.example.pawstogether.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionScreen(
    navController: NavController,
) {
    val viewModel: ProfileViewModel = viewModel()
    val db = FirebaseFirestore.getInstance()
    val chatViewModel: ChatViewModel = viewModel()
    val auth = FirebaseAuth.getInstance()
    var adoptionPets by remember { mutableStateOf(listOf<AdoptionPet>()) }
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("adoptionPets")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("AdoptionScreen", "Error al escuchar cambios en adopción de mascotas", e)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    adoptionPets = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(AdoptionPet::class.java)?.copy(id = doc.id)
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.adoption_screen_title),
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF003554)
                ),
                actions = {
                    IconButton(onClick = { showForm = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.add_pet_icon_desc),
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF101820), Color(0xFF182B3A))
                    )
                )
                .padding(paddingValues)
        ) {
            if (showForm) {
                AddAdoptionForm(
                    onSubmit = { newPet ->
                        val petWithUserInfo = newPet.copy(
                            userId = auth.currentUser?.uid ?: "",
                            userName = viewModel.displayName
                        )

                        db.collection("adoptionPets")
                            .add(petWithUserInfo)
                            .addOnSuccessListener {
                                Log.d("AdoptionScreen", "Mascota agregada con éxito")
                            }
                            .addOnFailureListener { e ->
                                Log.e("AdoptionScreen", "Error al agregar mascota", e)
                            }
                        showForm = false
                    },
                    onCancel = { showForm = false }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(adoptionPets) { pet ->
                        AdoptionPetItem(
                            pet = pet,
                            navController = navController,
                            currentUserId = auth.currentUser?.uid ?: "",
                            chatViewModel = chatViewModel
                        )
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAdoptionForm(
    onSubmit: (AdoptionPet) -> Unit,
    onCancel: () -> Unit
) {
    var petName by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isNeutered by remember { mutableStateOf(false) }
    var hasVaccines by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var medicalHistoryUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val medicalHistoryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> medicalHistoryUri = uri }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF101820), Color(0xFF182B3A))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Agregar mascota en adopción",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = Color(0xFFADE8F4),
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier.padding(bottom = 24.dp),
            textAlign = TextAlign.Center
        )

        // Colores para todos los TextFields
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFADE8F4),
            unfocusedBorderColor = Color(0xFF48CAE4),
            focusedLabelColor = Color(0xFFADE8F4),
            unfocusedLabelColor = Color(0xFF48CAE4),
            cursorColor = Color(0xFFADE8F4)
        )

        OutlinedTextField(
            value = petName,
            onValueChange = { petName = it },
            label = { Text("Nombre de la mascota") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = species,
            onValueChange = { species = it },
            label = { Text("Especie") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = breed,
            onValueChange = { breed = it },
            label = { Text("Raza") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = age,
            onValueChange = { if (it.all { c -> c.isDigit() }) age = it },
            label = { Text("Edad (años)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isNeutered,
                onCheckedChange = { isNeutered = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF00B4D8))
            )
            Text("Esterilizado", color = Color.White)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = hasVaccines,
                onCheckedChange = { hasVaccines = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF00B4D8))
            )
            Text("Vacunado", color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { imageLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar imagen", color = Color.White, fontWeight = FontWeight.Medium)
            }

            imageUri?.let {
                Text(
                    text = "Imagen seleccionada: ${it.lastPathSegment}",
                    color = Color(0xFFADE8F4),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { medicalHistoryLauncher.launch("*/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077B6)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar historial médico", color = Color.White, fontWeight = FontWeight.Medium)
            }

            medicalHistoryUri?.let {
                Text(
                    text = "Archivo: ${it.lastPathSegment}",
                    color = Color(0xFFADE8F4),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        if (petName.isNotBlank() && species.isNotBlank() &&
                            age.isNotBlank() && description.isNotBlank() && imageUri != null) {
                            isLoading = true
                            val storage = FirebaseStorage.getInstance()

                            val imageRef = storage.reference.child("images/${UUID.randomUUID()}")
                            imageRef.putFile(imageUri!!).addOnSuccessListener { imageTaskSnapshot ->
                                imageTaskSnapshot.storage.downloadUrl.addOnSuccessListener { imageUrl ->
                                    val uploadMedicalHistory = medicalHistoryUri?.let { uri ->
                                        val medicalRef = storage.reference.child("medicalHistory/${UUID.randomUUID()}")
                                        medicalRef.putFile(uri).continueWith { task ->
                                            if (task.isSuccessful) {
                                                task.result?.storage?.downloadUrl
                                            } else null
                                        }
                                    }

                                    if (uploadMedicalHistory != null) {
                                        uploadMedicalHistory.addOnSuccessListener { medicalHistoryUrl ->
                                            val newPet = AdoptionPet(
                                                petName = petName,
                                                species = species,
                                                breed = breed,
                                                age = age.toIntOrNull() ?: 0,
                                                description = description,
                                                isNeutered = isNeutered,
                                                hasVaccines = hasVaccines,
                                                medicalHistoryUrl = medicalHistoryUrl?.toString() ?: "",
                                                imageUrl = imageUrl.toString()
                                            )
                                            onSubmit(newPet)
                                            isLoading = false
                                        }
                                    } else {
                                        val newPet = AdoptionPet(
                                            petName = petName,
                                            species = species,
                                            breed = breed,
                                            age = age.toIntOrNull() ?: 0,
                                            description = description,
                                            isNeutered = isNeutered,
                                            hasVaccines = hasVaccines,
                                            imageUrl = imageUrl.toString()
                                        )
                                        onSubmit(newPet)
                                        isLoading = false
                                    }
                                }
                            }.addOnFailureListener { exception ->
                                Log.e("AddAdoptionForm", "Error al subir la imagen", exception)
                                isLoading = false
                            }
                        }
                    },
                    enabled = petName.isNotBlank() && species.isNotBlank() &&
                            age.isNotBlank() && description.isNotBlank() && imageUri != null,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8))
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White)
                    } else {
                        Text("Publicar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

@Composable
fun AdoptionPetItem(
    pet: AdoptionPet,
    navController: NavController,
    currentUserId: String,
    chatViewModel: ChatViewModel
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditForm by remember { mutableStateOf(false) }
    var showAdoptionDialog by remember { mutableStateOf(false) }
    val db = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance()

    // Dialogo de marcar como adoptado
    if (showAdoptionDialog) {
        AlertDialog(
            onDismissRequest = { showAdoptionDialog = false },
            title = { Text(stringResource(R.string.dialog_confirm_adoption_title)) },
            text = { Text(stringResource(R.string.dialog_confirm_adoption_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        db.collection("adoptionPets")
                            .document(pet.id)
                            .update("status", "adopted")
                            .addOnSuccessListener {
                                Log.d("AdoptionPetItem", "Mascota marcada como adoptada")
                                showAdoptionDialog = false
                            }
                            .addOnFailureListener { e ->
                                Log.e("AdoptionPetItem", "Error al marcar como adoptada", e)
                            }
                    }
                ) {
                    Text(stringResource(R.string.button_confirm))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAdoptionDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }

    // Dialogo de eliminar publicación
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_confirm_delete_title)) },
            text = { Text(stringResource(R.string.dialog_confirm_delete_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        if (pet.imageUrl.isNotEmpty()) {
                            val imageRef = storage.getReferenceFromUrl(pet.imageUrl)
                            imageRef.delete()
                        }

                        pet.medicalHistoryUrl?.let { url ->
                            if (url.isNotEmpty()) {
                                val medicalRef = storage.getReferenceFromUrl(url)
                                medicalRef.delete()
                            }
                        }

                        db.collection("adoptionPets")
                            .document(pet.id)
                            .delete()
                            .addOnSuccessListener {
                                Log.d("AdoptionPetItem", "Publicación eliminada con éxito")
                            }
                            .addOnFailureListener { e ->
                                Log.e("AdoptionPetItem", "Error al eliminar la publicación", e)
                            }

                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.button_delete))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }

    // Formulario de edición
    if (showEditForm) {
        EditAdoptionForm(
            pet = pet,
            onDismiss = { showEditForm = false },
            onUpdate = { updatedPet ->
                db.collection("adoptionPets")
                    .document(pet.id)
                    .set(updatedPet)
                    .addOnSuccessListener {
                        Log.d("AdoptionPetItem", "Publicación actualizada con éxito")
                        showEditForm = false
                    }
                    .addOnFailureListener { e ->
                        Log.e("AdoptionPetItem", "Error al actualizar publicación", e)
                    }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_posted_by, pet.userName),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (pet.status == "adopted") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Pets,
                                contentDescription = stringResource(R.string.icon_desc_adopted),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onTertiary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                stringResource(R.string.label_adopted),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                }
            }

            // Contenido principal de la tarjeta
            if (pet.imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = pet.imageUrl,
                    contentDescription = stringResource(R.string.image_content_desc, pet.petName),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }


            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = pet.petName,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = stringResource(R.string.label_species_age, pet.species, pet.age),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (pet.breed.isNotBlank()) {
                Text(
                    text = stringResource(R.string.label_breed, pet.breed),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                if (pet.isNeutered) {
                    AssistChip(
                        onClick = { },
                        label = { Text(stringResource(R.string.label_neutered)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.icon_desc_neutered)
                            )
                        }
                    )
                }
                if (pet.hasVaccines) {
                    Spacer(modifier = Modifier.width(8.dp))
                    AssistChip(
                        onClick = { },
                        label = { Text(stringResource(R.string.label_vaccinated)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.icon_desc_vaccinated)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = pet.description,
                style = MaterialTheme.typography.bodyLarge
            )

            if (pet.medicalHistoryUrl?.isNotEmpty() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { /* Ver historial médico */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = stringResource(R.string.icon_desc_medical_history),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.button_view_medical_history))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botones de acción
            if (currentUserId != pet.userId) {
                if (pet.status != "adopted") {
                    Button(
                        onClick = {
                            chatViewModel.startAdoptionChat(
                                otherUserId = pet.userId,
                                otherUserName = pet.userName,
                                petName = pet.petName
                            )
                            navController.navigateToChat(
                                userId = pet.userId,
                                userName = pet.userName
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = stringResource(R.string.icon_desc_chat),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.button_contact_for_adoption))
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = stringResource(R.string.icon_desc_adopted),
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.label_already_adopted),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            } else {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(
                            onClick = { showEditForm = true },
                            modifier = Modifier.weight(1f),
                            enabled = pet.status != "adopted"
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.icon_desc_edit_post),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.button_edit))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.icon_desc_delete_post),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.button_delete))
                        }
                    }

                    if (pet.status != "adopted") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showAdoptionDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = stringResource(R.string.icon_desc_mark_adopted),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.button_mark_as_adopted))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAdoptionForm(
    pet: AdoptionPet,
    onDismiss: () -> Unit,
    onUpdate: (AdoptionPet) -> Unit
) {
    var petName by remember { mutableStateOf(pet.petName) }
    var species by remember { mutableStateOf(pet.species) }
    var breed by remember { mutableStateOf(pet.breed) }
    var age by remember { mutableStateOf(pet.age.toString()) }
    var description by remember { mutableStateOf(pet.description) }
    var isNeutered by remember { mutableStateOf(pet.isNeutered) }
    var hasVaccines by remember { mutableStateOf(pet.hasVaccines) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var medicalHistoryUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val storage = FirebaseStorage.getInstance()
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    val medicalHistoryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> medicalHistoryUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_edit_pet_title)) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = petName,
                    onValueChange = { petName = it },
                    label = { Text(stringResource(R.string.field_pet_name)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = species,
                    onValueChange = { species = it },
                    label = { Text(stringResource(R.string.field_species)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text(stringResource(R.string.field_breed)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.all { c -> c.isDigit() }) age = it },
                    label = { Text(stringResource(R.string.field_age)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )


                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.field_description)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isNeutered,
                        onCheckedChange = { isNeutered = it }
                    )
                    Text(stringResource(R.string.field_neutered))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = hasVaccines,
                        onCheckedChange = { hasVaccines = it }
                    )
                    Text(stringResource(R.string.field_vaccines))
                }

                OutlinedButton(
                    onClick = { imageLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.button_change_image))
                }

                imageUri?.let {
                    Text(
                        text = stringResource(R.string.new_image_selected, it.lastPathSegment ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                OutlinedButton(
                    onClick = { medicalHistoryLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.button_change_medical_history))
                }

                medicalHistoryUri?.let {
                    Text(
                        text = stringResource(R.string.new_file_selected, it.lastPathSegment ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (petName.isNotBlank() && species.isNotBlank() &&
                        age.isNotBlank() && description.isNotBlank()) {
                        isLoading = true

                        fun updatePetData(newImageUrl: String? = null, newMedicalHistoryUrl: String? = null) {
                            val updatedPet = pet.copy(
                                petName = petName,
                                species = species,
                                breed = breed,
                                age = age.toIntOrNull() ?: 0,
                                description = description,
                                isNeutered = isNeutered,
                                hasVaccines = hasVaccines,
                                imageUrl = newImageUrl ?: pet.imageUrl,
                                medicalHistoryUrl = newMedicalHistoryUrl ?: pet.medicalHistoryUrl
                            )
                            onUpdate(updatedPet)
                        }

                        if (imageUri != null) {
                            val imageRef = storage.reference.child("images/${UUID.randomUUID()}")
                            imageRef.putFile(imageUri!!).addOnSuccessListener { imageTaskSnapshot ->
                                imageTaskSnapshot.storage.downloadUrl.addOnSuccessListener { imageUrl ->
                                    if (medicalHistoryUri != null) {
                                        val medicalRef = storage.reference.child("medicalHistory/${UUID.randomUUID()}")
                                        medicalRef.putFile(medicalHistoryUri!!).addOnSuccessListener { medicalTaskSnapshot ->
                                            medicalTaskSnapshot.storage.downloadUrl.addOnSuccessListener { medicalUrl ->
                                                updatePetData(imageUrl.toString(), medicalUrl.toString())
                                            }
                                        }
                                    } else {
                                        updatePetData(newImageUrl = imageUrl.toString())
                                    }
                                }
                            }
                        } else if (medicalHistoryUri != null) {
                            val medicalRef = storage.reference.child("medicalHistory/${UUID.randomUUID()}")
                            medicalRef.putFile(medicalHistoryUri!!).addOnSuccessListener { medicalTaskSnapshot ->
                                medicalTaskSnapshot.storage.downloadUrl.addOnSuccessListener { medicalUrl ->
                                    updatePetData(newMedicalHistoryUrl = medicalUrl.toString())
                                }
                            }
                        } else {
                            updatePetData()
                        }
                    }
                },
                enabled = petName.isNotBlank() && species.isNotBlank() &&
                        age.isNotBlank() && description.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(stringResource(R.string.button_update))
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.button_cancel))
            }
        }
    )
}

fun NavController.navigateToChat(userId: String, userName: String) {
    this.navigate("chat/$userId/$userName")
}

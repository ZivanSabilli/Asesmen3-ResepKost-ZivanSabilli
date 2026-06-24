package com.zivansabilli3153.resepkost.ui.screen

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import coil.compose.AsyncImage
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.zivansabilli3153.resepkost.BuildConfig
import com.zivansabilli3153.resepkost.data.Recipe
import com.zivansabilli3153.resepkost.model.User
import com.zivansabilli3153.resepkost.network.ApiStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onAddClick: () -> Unit,
    onItemClick: (Long) -> Unit
) {
    val recipes by viewModel.recipes.collectAsState()
    val showList by viewModel.showList.collectAsState()
    val user by viewModel.user.collectAsState()
    val apiStatus by viewModel.apiStatus.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showThemeMenu by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(user.email) {
        if (user.isLoggedIn) {
            viewModel.refreshRecipes(user.email)
        }
    }

    fun doLogin() {
        coroutineScope.launch {
            signIn(
                context = context,
                onSuccess = { loggedInUser ->
                    viewModel.saveUser(loggedInUser)
                    showProfileDialog = true
                },
                onError = { message ->
                    loginError = message
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "ResepKost")
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.changeLayout(!showList)
                        }
                    ) {
                        Icon(
                            imageVector = if (showList) {
                                Icons.Default.GridView
                            } else {
                                Icons.AutoMirrored.Filled.List
                            },
                            contentDescription = "Ubah tampilan"
                        )
                    }

                    IconButton(
                        onClick = {
                            showThemeMenu = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Pilih tema"
                        )
                    }

                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = {
                            showThemeMenu = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = "Biru") },
                            onClick = {
                                viewModel.changeTheme("blue")
                                showThemeMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(text = "Hijau") },
                            onClick = {
                                viewModel.changeTheme("green")
                                showThemeMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(text = "Oranye") },
                            onClick = {
                                viewModel.changeTheme("orange")
                                showThemeMenu = false
                            }
                        )
                    }

                    if (user.isLoggedIn) {
                        IconButton(
                            onClick = {
                                viewModel.refreshRecipes(user.email)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh data"
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (user.isLoggedIn) {
                                showProfileDialog = true
                            } else {
                                doLogin()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (user.isLoggedIn) {
                                Icons.Default.AccountCircle
                            } else {
                                Icons.Default.Login
                            },
                            contentDescription = if (user.isLoggedIn) {
                                "Profil pengguna"
                            } else {
                                "Login Google"
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (user.isLoggedIn) {
                        onAddClick()
                    } else {
                        doLogin()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah resep"
                )
            }
        }
    ) { padding ->
        MainContent(
            recipes = recipes,
            showList = showList,
            user = user,
            apiStatus = apiStatus,
            errorMessage = errorMessage,
            onRetry = {
                viewModel.refreshRecipes(user.email)
            },
            onItemClick = onItemClick,
            modifier = Modifier.padding(padding)
        )
    }

    if (showProfileDialog) {
        ProfileDialog(
            user = user,
            onDismiss = {
                showProfileDialog = false
            },
            onLogout = {
                viewModel.logout()
                showProfileDialog = false
            }
        )
    }

    if (loginError != null) {
        AlertDialog(
            onDismissRequest = {
                loginError = null
            },
            title = {
                Text(text = "Login gagal")
            },
            text = {
                Text(text = loginError ?: "")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        loginError = null
                    }
                ) {
                    Text(text = "Tutup")
                }
            }
        )
    }
}

@Composable
private fun MainContent(
    recipes: List<Recipe>,
    showList: Boolean,
    user: User,
    apiStatus: ApiStatus,
    errorMessage: String,
    onRetry: () -> Unit,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        !user.isLoggedIn -> {
            EmptyContent(
                isLoggedIn = false,
                modifier = modifier.fillMaxSize()
            )
        }

        apiStatus == ApiStatus.LOADING && recipes.isEmpty() -> {
            LoadingContent(
                modifier = modifier.fillMaxSize()
            )
        }

        apiStatus == ApiStatus.FAILED && recipes.isEmpty() -> {
            ErrorContent(
                message = errorMessage,
                onRetry = onRetry,
                modifier = modifier.fillMaxSize()
            )
        }

        recipes.isEmpty() -> {
            EmptyContent(
                isLoggedIn = true,
                modifier = modifier.fillMaxSize()
            )
        }

        else -> {
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                if (apiStatus == ApiStatus.LOADING) {
                    LoadingCacheBanner()
                }

                if (apiStatus == ApiStatus.FAILED) {
                    OfflineCacheBanner(
                        message = errorMessage,
                        onRetry = onRetry
                    )
                }

                if (showList) {
                    RecipeList(
                        recipes = recipes,
                        onItemClick = onItemClick,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    RecipeGrid(
                        recipes = recipes,
                        onItemClick = onItemClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingCacheBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.size(12.dp))

            Text(
                text = "Memperbarui data dari server...",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun OfflineCacheBanner(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "Mode cache aktif",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = message.ifBlank {
                    "Internet atau server sedang bermasalah. Data yang tampil adalah data terakhir yang tersimpan di Room."
                },
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onRetry
            ) {
                Text(text = "Coba refresh lagi")
            }
        }
    }
}

@Composable
private fun LoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Gagal memuat data",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message.ifBlank { "Periksa koneksi internet lalu coba lagi." },
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRetry
        ) {
            Text(text = "Coba lagi")
        }
    }
}

@Composable
private fun EmptyContent(
    isLoggedIn: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Belum ada resep",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isLoggedIn) {
                "Tekan tombol + untuk menambahkan resep makanan anak kost."
            } else {
                "Silakan login terlebih dahulu melalui menu profil untuk memuat dan menambahkan resep."
            },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun RecipeList(
    recipes: List<Recipe>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(recipes) { recipe ->
            RecipeItem(
                recipe = recipe,
                onClick = {
                    onItemClick(recipe.id)
                }
            )
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: List<Recipe>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(recipes) { recipe ->
            RecipeItem(
                recipe = recipe,
                onClick = {
                    onItemClick(recipe.id)
                }
            )
        }
    }
}

@Composable
private fun RecipeItem(
    recipe: Recipe,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            if (recipe.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.35f)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row {
                    Text(
                        text = recipe.category,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = " • ${recipe.duration}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = recipe.ingredients,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Profil Pengguna")
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (user.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = user.photoUrl,
                        contentDescription = "Foto profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Foto profil",
                        modifier = Modifier.size(96.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = user.name.ifBlank { "Pengguna" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Data login tersimpan di DataStore, sehingga pengguna tetap login saat aplikasi dibuka kembali.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(text = "Tutup")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onLogout
            ) {
                Text(text = "Logout")
            }
        }
    )
}

private suspend fun signIn(
    context: Context,
    onSuccess: (User) -> Unit,
    onError: (String) -> Unit
) {
    if (
        BuildConfig.API_KEY.isBlank() ||
        BuildConfig.API_KEY.contains("PASTE") ||
        BuildConfig.API_KEY.contains("ISI_")
    ) {
        onError("API_KEY belum diisi dengan Web Client ID asli di local.properties.")
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.API_KEY)
        .setAutoSelectEnabled(false)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    try {
        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(
            context = context,
            request = request
        )

        val credential = result.credential

        if (
            credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential
                .createFrom(credential.data)

            val user = User(
                name = googleIdTokenCredential.displayName ?: "Pengguna",
                email = googleIdTokenCredential.id,
                photoUrl = googleIdTokenCredential.profilePictureUri?.toString() ?: ""
            )

            onSuccess(user)
        } else {
            onError("Credential Google tidak valid.")
        }
    } catch (exception: GetCredentialException) {
        onError(exception.message ?: "Login dibatalkan atau akun Google tidak tersedia.")
    } catch (exception: Exception) {
        onError(exception.message ?: "Terjadi kesalahan saat login.")
    }
}
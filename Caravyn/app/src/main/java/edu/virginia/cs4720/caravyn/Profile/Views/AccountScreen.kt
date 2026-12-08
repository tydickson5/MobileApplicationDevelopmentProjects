package edu.virginia.cs4720.caravyn.Profile.Views

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import edu.virginia.cs4720.caravyn.Profile.ProfileViewModel
import edu.virginia.cs4720.caravyn.Profile.ThemeMode
import edu.virginia.cs4720.caravyn.Profile.ThemeSettings
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.storage.storage

@Composable
fun AccountScreen(
    onLoggedOut: () -> Unit,
    onPostClick: (String) -> Unit,
    vm: ProfileViewModel = viewModel()
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val posts by vm.posts.collectAsStateWithLifecycle()
    val newUsernameState = rememberTextFieldState()

    val context = LocalContext.current
    val themeMode by ThemeSettings.mode.collectAsStateWithLifecycle()

    data class Choice(val label: String, val value: String)

    val options = listOf(
        Choice("Map", "home"),
        Choice("Camera", "camera")
    )
    var selected by remember { mutableStateOf(options[0]) }
    var expanded by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) { vm.refreshPosts() }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Header spans all 3 columns
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = profile?.username ?: "No username",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            state = newUsernameState,
                            label = { Text("New username") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = {
                                vm.updateUsername(newUsernameState.text.toString().trim())
                                newUsernameState.clearText()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("Update") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("On app open to go: ")

                        Box {
                            OutlinedButton(onClick = { expanded = true },
                                shape = RoundedCornerShape(8.dp)) {
                                Text(selected.label)
                            }

                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            selected = option
                                            expanded = false
                                            vm.updateUserDefaultView(selected.value)
                                        }
                                    )
                                }
                            }
                        }
                    }


                    Text("Theme", style = MaterialTheme.typography.titleMedium)

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { index, option ->
                            SegmentedButton(
                                selected = themeMode == option,
                                onClick = { ThemeSettings.set(context, option) },
                                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                            ) {
                                Text(option.name.lowercase().replaceFirstChar { it.uppercase() })
                            }
                        }
                    }

                    Button(
                        onClick = { vm.signOut(onLoggedOut) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Log out") }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Posts (${posts.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(posts, key = { it.id }) { post ->
            PostImage(
                path = post.media_url,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)   // vertical tile
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onPostClick(post.id) }
            )
        }
    }
}

private const val BUCKET = "post-media"

@Composable
fun PostImage(
    path: String,
    modifier: Modifier = Modifier.fillMaxWidth().height(200.dp)
) {
    val url = supabase.storage.from(BUCKET).publicUrl(path)

    AsyncImage(
        model = url,
        contentDescription = "Post image",
        contentScale = ContentScale.Crop,
        modifier = modifier,
        onError = { Log.e("PostImage", "Could not load: $url", it.result.throwable) }
    )
}
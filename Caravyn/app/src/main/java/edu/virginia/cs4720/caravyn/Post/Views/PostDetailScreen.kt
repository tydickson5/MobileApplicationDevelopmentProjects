package edu.virginia.cs4720.caravyn.Post.Views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.virginia.cs4720.caravyn.Post.PostDetailViewModel
import edu.virginia.cs4720.caravyn.Profile.Views.PostImage
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PostDetailScreen(
    postId: String,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit,
    vm: PostDetailViewModel = viewModel()
) {
    val post by remember(postId) { vm.observePost(postId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val deleting by vm.deleting.collectAsStateWithLifecycle()

    var showConfirm by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val currentUserId = supabase.auth.currentUserOrNull()?.id

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack,
            shape = RoundedCornerShape(8.dp)) { Text("Back") }

        post?.let { p ->
            PostImage(
                path = p.media_url,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(16.dp))
            )

            val username by produceState<String?>(initialValue = null, p.user_id) {
                value = vm.usernameFor(p.user_id)
            }

            Text(
                text = username ?: "...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onUserClick(p.user_id) }
            )

            if (p.caption.isNotBlank()) {
                Text(p.caption, style = MaterialTheme.typography.bodyLarge)
            }

            Text(
                text = "%.5f, %.5f".format(Locale.US, p.latitude, p.longitude),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = formatCreatedAt(p.created_at),
                style = MaterialTheme.typography.bodySmall
            )

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            if (currentUserId != null && p.user_id.equals(currentUserId, ignoreCase = true)) {
                Button(
                    onClick = { showConfirm = true },
                    enabled = !deleting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) { Text(if (deleting) "Deleting..." else "Delete post") }
            }

            if (showConfirm) {
                AlertDialog(
                    onDismissRequest = { showConfirm = false },
                    title = { Text("Delete this post?") },
                    text = { Text("This can't be undone.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showConfirm = false
                            error = null
                            vm.delete(p) { ok ->
                                if (ok) onBack() else error = "Couldn't delete. Try again."
                            }
                        }) { Text("Delete") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
                    }
                )
            }
        }

    }
}

// Example output: "Dec 5, 2026 at 2:30 PM" in the phone's time zone.
private fun formatCreatedAt(createdAt: String): String {
    val match = Regex(
        """(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2}:\d{2})(?:\.\d+)?(Z|[+-]\d{2}(?::?\d{2})?)?"""
    ).matchEntire(createdAt) ?: return createdAt

    val (date, time, zone) = match.destructured
    // A timestamp with no time zone is treated as UTC
    val offset = if (zone.isEmpty() || zone == "Z") "+0000"
    else zone.replace(":", "").padEnd(5, '0')

    val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US)
        .parse("${date}T$time$offset") ?: return createdAt

    return SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(parsed)
}
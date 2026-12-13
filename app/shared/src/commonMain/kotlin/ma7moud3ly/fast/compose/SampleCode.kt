package ma7moud3ly.fast.compose

val sampleCode = """
// 1. Several Components
@Preview
@Composable
fun ComponentsExample() {
    var name by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Welcome", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name") }
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { checked = it })
            Text("Accept terms")
        }

        Button(onClick = { showDialog = true }) {
            Text("Continue")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Hello, ${'$'}name!") },
            text = { Text("Welcome to Jetpack Compose.") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

// 2. Animations and Canvas
@Preview
@Composable
fun AnimatedCanvasExample() {
    val transition = rememberInfiniteTransition(label = "pulse")

    val progress by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress"
    )

    Canvas(
        Modifier.fillMaxWidth().height(180.dp)
    ) {
        drawCircle(
            color = Color(0xFF6750A4),
            radius = size.minDimension * 0.25f * progress,
            center = Offset(size.width / 2, size.height / 2)
        )
    }
}

// 3. Network Image (Coil 3)
@Preview
@Composable
fun NetworkImageExample() {
    Row(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = "https://picsum.photos/id/64/200",
            contentDescription = "Profile picture",
            modifier = Modifier.size(80.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(16.dp))

        Column {
            Text("Lexi", style = MaterialTheme.typography.titleLarge)
            Text("Jetpack Compose Developer")
        }
    }
}

// 4. Sound (WAV and MP3, from files or URLs)
@Preview
@Composable
fun SoundExample() {
    val horse = rememberSound("https://www.w3schools.com/html/horse.mp3", volume = 0.8f)

    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text("Horse", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (horse.isPlaying) "Playing" else "Stopped",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconToggleButton(
                checked = horse.loop,
                onCheckedChange = { horse.loop = it }
            ) {
                Icon(
                    Icons.Default.Repeat,
                    contentDescription = "Loop",
                    tint = if (horse.loop) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = { horse.stop() }) {
                Icon(Icons.Default.Stop, contentDescription = "Stop")
            }

            FilledIconButton(
                onClick = { if (horse.isPlaying) horse.pause() else horse.play() }
            ) {
                Icon(
                    if (horse.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (horse.isPlaying) "Pause" else "Play"
                )
            }
        }
    }
}
""".trimIndent()

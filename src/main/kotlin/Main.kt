import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Properties

// Hints Datenklasse
@Serializable
data class HintsData(
    val frankfurt: MutableList<String> = mutableListOf(),
    val koblenz: MutableList<String> = mutableListOf(),
    val hannover: MutableList<String> = mutableListOf(),
    val bochum: MutableList<String> = mutableListOf(),
    val muenchen: MutableList<String> = mutableListOf(),
    val erfurt: MutableList<String> = mutableListOf(),
    val general: MutableList<String> = mutableListOf()
)

// Hints Manager
object HintsManager {
    private const val HINTS_FILE = "rabbit6_hints.json"
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun getDefaultHints(): HintsData {
        return HintsData(
            frankfurt = mutableListOf(
                "Ich finde die Anordnung der Lippen/Nägel/Augen ein wenig seltsam, ihr nicht auch?"
            ),
            koblenz = mutableListOf(
                "Für die Folie rate ich euch im Westen zu schauen"
            ),
            hannover = mutableListOf(
                "Meint ihr, dass Buster vielleicht in seinem Buch einen Hinweis auf den Tresorcode versteckt hat"
            ),
            bochum = mutableListOf(
                "Die kleine Waffe ist nicht was sie zu sein scheint"
            ),
            muenchen = mutableListOf(
                "Meint ihr, dass die Anzahl der Wachen den Hasen vielleicht bei den Fluchtplänen wichtig war?"
            ),
            erfurt = mutableListOf(
                "Übersetzt die QR-Codes Zeile für Zeile"
            ),
            general = mutableListOf(
                "Ich rate euch, nicht alle an einem Rätsel zu arbeiten..."
            )
        )
    }

    fun load(): HintsData {
        val file = File(HINTS_FILE)

        if (!file.exists()) {
            val defaultHints = getDefaultHints()
            save(defaultHints)
            println("Hints-Datei erstellt: $HINTS_FILE")
            return defaultHints
        }

        return try {
            val jsonText = file.readText()
            json.decodeFromString<HintsData>(jsonText)
        } catch (e: Exception) {
            println("Fehler beim Laden der Hints: ${e.message}")
            getDefaultHints()
        }
    }

    fun save(hints: HintsData) {
        try {
            val jsonText = json.encodeToString(hints)
            File(HINTS_FILE).writeText(jsonText)
        } catch (e: Exception) {
            println("Fehler beim Speichern der Hints: ${e.message}")
        }
    }
}

// Config-Datenklasse
data class GameConfig(
    val lolaMoosCode: String = "244",
    val lolaKofferCode: String = "753",
    val busterTresorCode: String = "560943B",
    val inabaHandyCode: String = "6656"
) {
    companion object {
        private const val CONFIG_FILE = "rabbit6_config.properties"

        fun load(): GameConfig {
            val file = File(CONFIG_FILE)

            if (!file.exists()) {
                val defaultConfig = GameConfig()
                defaultConfig.save()
                println("Config-Datei erstellt: $CONFIG_FILE")
                return defaultConfig
            }

            return try {
                val props = Properties()
                file.inputStream().use { props.load(it) }

                GameConfig(
                    lolaMoosCode = props.getProperty("lola.moos.code", "244"),
                    lolaKofferCode = props.getProperty("lola.koffer.code", "753"),
                    busterTresorCode = props.getProperty("buster.tresor.code", "560943B"),
                    inabaHandyCode = props.getProperty("inaba.handy.code", "6656")
                )
            } catch (e: Exception) {
                println("Fehler beim Laden der Config: ${e.message}")
                GameConfig()
            }
        }
    }

    private fun save() {
        try {
            val props = Properties()
            props.setProperty("lola.moos.code", lolaMoosCode)
            props.setProperty("lola.koffer.code", lolaKofferCode)
            props.setProperty("buster.tresor.code", busterTresorCode)
            props.setProperty("inaba.handy.code", inabaHandyCode)

            File(CONFIG_FILE).outputStream().use {
                props.store(it, "Rabbit 6 - Escape Room Codes\n# Du kannst diese Codes hier ändern")
            }
        } catch (e: Exception) {
            println("Fehler beim Speichern der Config: ${e.message}")
        }
    }
}

// Datenklassen für die Spielzustände
data class GameState(
    // Frankfurt - Lola
    var frankfurtFound: Boolean = false,
    var tabellenGefunden: Boolean = false,
    var lolaMoosRätselGelöst: Boolean = false,
    var lolaVideoAngesehen: Boolean = false,
    var lolaPosterZahlenGefunden: Boolean = false,
    var lolaKofferGeöffnet: Boolean = false,
    var lolaHessenKarteGefunden: Boolean = false,
    var lolaKoordinatenGefunden: Boolean = false,

    // Koblenz - Dr. Darko
    var koblenzFound: Boolean = false,
    var darkoTransparentFolieGefunden: Boolean = false,
    var darkoRichtungPositioniert: Boolean = false,

    // Hannover - Buster
    var hannoverFound: Boolean = false,
    var busterSchlüsselGefunden: Boolean = false,
    var busterKofferGeöffnet: Boolean = false,
    var busterCodeErkannt: Boolean = false,
    var busterTresorGeöffnet: Boolean = false,

    // Bochum - Judy
    var bochumFound: Boolean = false,
    var judyPolaroidsGefunden: Int = 0,
    var judyUVLichtGefunden: Boolean = false,
    var judyUSBStickGefunden: Boolean = false,
    var judyEinkaufswagenGedruckt: Boolean = false,
    var judyPolaroidsSortiert: Boolean = false,

    // München - Inaba
    var münchenFound: Boolean = false,
    var inabaFädenRätselGelöst: Boolean = false,
    var inabaHandyGefunden: Boolean = false,
    var inabaÜbersetzt: Boolean = false,

    // Erfurt - Bugs
    var erfurtFound: Boolean = false,
    var bugsQRCodesGescannt: Int = 0,
    var bugsReihenfolgeErkannt: Boolean = false,
    var bugsBinärÜbersetzt: Boolean = false,
)

@Composable
@Preview
fun Rabbit6GameMasterApp() {
    var gameState by remember { mutableStateOf(GameState()) }
    val config = remember { GameConfig.load() }
    var showResetDialog by remember { mutableStateOf(false) }
    var showHintsDialog by remember { mutableStateOf(false) }

    MaterialTheme(
        colors = darkColors(
            primary = Color(0xFFE91E63),
            primaryVariant = Color(0xFFC2185B),
            secondary = Color(0xFF00BCD4),
            background = Color(0xFF1E1E1E),
            surface = Color(0xFF2D2D2D),
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🐰 RABBIT 6 - Spielleiter Tool",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.primary
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hints Button
                        Button(
                            onClick = { showHintsDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF00BCD4)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Hints",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hints")
                        }

                        // Reset Button
                        Button(
                            onClick = { showResetDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFFFF5252)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset")
                        }

                        StadtÜbersicht(gameState)
                    }
                }

                Divider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colors.primary
                )

                // Scrollbarer Inhalt
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Linke Spalte
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LolaStadtKarte(gameState, config) { gameState = it }
                            DarkoStadtKarte(gameState, config) { gameState = it }
                            BusterStadtKarte(gameState, config) { gameState = it }
                        }

                        // Rechte Spalte
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            JudyStadtKarte(gameState, config) { gameState = it }
                            InabaStadtKarte(gameState, config) { gameState = it }
                            BugsStadtKarte(gameState, config) { gameState = it }
                        }
                    }
                }
            }
        }

        // Hints Dialog
        if (showHintsDialog) {
            HintsDialog(
                onDismiss = { showHintsDialog = false }
            )
        }

        // Reset Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = {
                    Text(
                        text = "Spiel zurücksetzen?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("Möchtest du wirklich alle Checkboxen zurücksetzen? Diese Aktion kann nicht rückgängig gemacht werden.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            gameState = GameState()
                            showResetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Color(0xFFFF5252)
                        )
                    ) {
                        Text("Ja, zurücksetzen")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showResetDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Color.Gray
                        )
                    ) {
                        Text("Abbrechen")
                    }
                }
            )
        }
    }
}

@Composable
fun HintsDialog(onDismiss: () -> Unit) {
    var hints by remember { mutableStateOf(HintsManager.load()) }
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        "Allgemein" to "general",
        "Frankfurt" to "frankfurt",
        "Koblenz" to "koblenz",
        "Hannover" to "hannover",
        "Bochum" to "bochum",
        "München" to "muenchen",
        "Erfurt" to "erfurt"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "💡 Hints für Spieler",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(600.dp)
            ) {
                // Tab Row
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    backgroundColor = Color(0xFF2D2D2D),
                    contentColor = Color.White,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { index, (label, _) ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) }
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Content für ausgewählten Tab
                val (_, cityKey) = tabs[selectedTab]
                HintsTabContent(
                    cityKey = cityKey,
                    hints = hints,
                    onHintsChanged = { newHints ->
                        hints = newHints
                        HintsManager.save(hints)
                    }
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Schließen")
            }
        },
        modifier = Modifier.width(800.dp)
    )
}

@Composable
fun HintsTabContent(
    cityKey: String,
    hints: HintsData,
    onHintsChanged: (HintsData) -> Unit
) {
    var newHintText by remember { mutableStateOf("") }

    val currentHints = when (cityKey) {
        "frankfurt" -> hints.frankfurt
        "koblenz" -> hints.koblenz
        "hannover" -> hints.hannover
        "bochum" -> hints.bochum
        "muenchen" -> hints.muenchen
        "erfurt" -> hints.erfurt
        "general" -> hints.general
        else -> hints.general
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Hints Liste mit Scroll
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentHints.isEmpty()) {
                    Card(
                        backgroundColor = Color(0xFF3F3F3F),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Noch keine Hints vorhanden. Füge unten einen neuen Hint hinzu!",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    }
                } else {
                    currentHints.forEachIndexed { index, hint ->
                        HintCard(
                            hint = hint,
                            onDelete = {
                                currentHints.removeAt(index)
                                onHintsChanged(hints.copy())
                            },
                            onCopy = {
                                // Text in Zwischenablage kopieren
                                val clipboard = java.awt.Toolkit.getDefaultToolkit().systemClipboard
                                val stringSelection = java.awt.datatransfer.StringSelection(hint)
                                clipboard.setContents(stringSelection, null)
                            }
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Neuer Hint hinzufügen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newHintText,
                onValueChange = { newHintText = it },
                label = { Text("Neuer Hint") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = Color.White,
                    cursorColor = Color(0xFF00BCD4),
                    focusedBorderColor = Color(0xFF00BCD4),
                    focusedLabelColor = Color(0xFF00BCD4)
                )
            )

            Button(
                onClick = {
                    if (newHintText.isNotBlank()) {
                        currentHints.add(newHintText)
                        onHintsChanged(hints.copy())
                        newHintText = ""
                    }
                },
                enabled = newHintText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color(0xFF4CAF50)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Hinzufügen",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hinzufügen")
            }
        }
    }
}

@Composable
fun HintCard(
    hint: String,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        backgroundColor = Color(0xFF3F3F3F),
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = hint,
                modifier = Modifier.weight(1f),
                color = Color.White
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Copy Button
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Kopieren",
                        tint = Color(0xFF00BCD4),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Delete Button
                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Löschen",
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hint löschen?") },
            text = { Text("Möchtest du diesen Hint wirklich löschen?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color(0xFFFF5252)
                    )
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color.Gray
                    )
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StadtÜbersicht(gameState: GameState) {
    val gefunden = listOf(
        "Frankfurt" to gameState.frankfurtFound,
        "Koblenz" to gameState.koblenzFound,
        "Hannover" to gameState.hannoverFound,
        "Bochum" to gameState.bochumFound,
        "München" to gameState.münchenFound,
        "Erfurt" to gameState.erfurtFound
    )

    val anzahlGefunden = gefunden.count { it.second }
    val screenWidth = LocalWindowInfo.current.containerSize.width

    Card(
        backgroundColor = MaterialTheme.colors.surface,
        elevation = 4.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if(screenWidth > 1000) "Städte gefunden: $anzahlGefunden/6" else "$anzahlGefunden/6",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            gefunden.forEach { (stadt, gefunden) ->
                Icon(
                    imageVector = if (gefunden) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = stadt,
                    tint = if (gefunden) Color.Green else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun LolaStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Lola",
        stadt = "Frankfurt",
        stadtGefunden = gameState.frankfurtFound,
        farbe = Color(0xFFE91E63),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CheckboxMitLabel("Moos Tabellen Gefunden", gameState.tabellenGefunden) {
                onStateChange(gameState.copy(tabellenGefunden = it))
            }
            CheckboxMitLabel("Moos Rätsel gelöst (→ ${config.lolaMoosCode})", gameState.lolaMoosRätselGelöst) {
                onStateChange(gameState.copy(lolaMoosRätselGelöst = it))
            }
            CheckboxMitLabel("QR-Code gescannt und Lolas Video angesehen", gameState.lolaVideoAngesehen) {
                onStateChange(gameState.copy(lolaVideoAngesehen = it))
            }
            CheckboxMitLabel("Lippen/Nägel/Augen Poster entdeckt", gameState.lolaPosterZahlenGefunden) {
                onStateChange(gameState.copy(lolaPosterZahlenGefunden = it))
            }
            CheckboxMitLabel("Rosa Koffer geöffnet (${config.lolaKofferCode}) & Quartett gefunden", gameState.lolaKofferGeöffnet) {
                onStateChange(gameState.copy(lolaKofferGeöffnet = it))
            }
            CheckboxMitLabel("Hessen-Karte durch Kriterien gefunden", gameState.lolaHessenKarteGefunden) {
                onStateChange(gameState.copy(lolaHessenKarteGefunden = it))
            }
            CheckboxMitLabel("Koordinaten mit Pinnwand verglichen", gameState.lolaKoordinatenGefunden) {
                onStateChange(gameState.copy(lolaKoordinatenGefunden = it))
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ FRANKFURT GEFUNDEN",
                gameState.frankfurtFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(frankfurtFound = it))
            }
        }
    }
}

@Composable
fun DarkoStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Dr. Darko",
        stadt = "Koblenz",
        stadtGefunden = gameState.koblenzFound,
        farbe = Color(0xFF9C27B0),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CheckboxMitLabel("Transparente Folie gefunden", gameState.darkoTransparentFolieGefunden) {
                onStateChange(gameState.copy(darkoTransparentFolieGefunden = it))
            }
            CheckboxMitLabel("Folie richtig positioniert", gameState.darkoRichtungPositioniert) {
                onStateChange(gameState.copy(darkoRichtungPositioniert = it))
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ KOBLENZ GEFUNDEN",
                gameState.koblenzFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(koblenzFound = it))
            }
        }
    }
}

@Composable
fun BusterStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Buster",
        stadt = "Hannover",
        stadtGefunden = gameState.hannoverFound,
        farbe = Color(0xFF2196F3),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CheckboxMitLabel("Schlüssel an Pflanze gefunden", gameState.busterSchlüsselGefunden) {
                onStateChange(gameState.copy(busterSchlüsselGefunden = it))
            }
            CheckboxMitLabel("Koffer unter Stuhl geöffnet --> Tagebuch gefunden", gameState.busterKofferGeöffnet) {
                onStateChange(gameState.copy(busterKofferGeöffnet = it))
            }
            CheckboxMitLabel("Code ${config.busterTresorCode} erkannt", gameState.busterCodeErkannt) {
                onStateChange(gameState.copy(busterCodeErkannt = it))
            }
            CheckboxMitLabel("Tresor unter Kartons geöffnet", gameState.busterTresorGeöffnet) {
                onStateChange(gameState.copy(busterTresorGeöffnet = it))
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ HANNOVER GEFUNDEN",
                gameState.hannoverFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(hannoverFound = it))
            }
        }
    }
}

@Composable
fun JudyStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Judy",
        stadt = "Bochum",
        stadtGefunden = gameState.bochumFound,
        farbe = Color(0xFFFF9800),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Polaroids gefunden: ${gameState.judyPolaroidsGefunden}/9", fontWeight = FontWeight.Bold)
            Text("(3 davon in Lolas Koffer!)", fontSize = 12.sp, color = Color.Yellow)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(9) { index ->
                    Checkbox(
                        checked = gameState.judyPolaroidsGefunden > index,
                        onCheckedChange = { checked ->
                            onStateChange(gameState.copy(
                                judyPolaroidsGefunden = if (checked) index + 1 else index
                            ))
                        },
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            CheckboxMitLabel("UV-Taschenlampe gefunden", gameState.judyUVLichtGefunden) {
                onStateChange(gameState.copy(judyUVLichtGefunden = it))
            }
            CheckboxMitLabel("USB-Pistole gefunden (Hasenmaske)", gameState.judyUSBStickGefunden) {
                onStateChange(gameState.copy(judyUSBStickGefunden = it))
            }
            CheckboxMitLabel("Einkaufswagen gedruckt", gameState.judyEinkaufswagenGedruckt) {
                onStateChange(gameState.copy(judyEinkaufswagenGedruckt = it))
            }
            CheckboxMitLabel("Polaroids sortiert (nur 6 relevant)", gameState.judyPolaroidsSortiert) {
                onStateChange(gameState.copy(judyPolaroidsSortiert = it))
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ BOCHUM GEFUNDEN",
                gameState.bochumFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(bochumFound = it))
            }
        }
    }
}

@Composable
fun InabaStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Inaba",
        stadt = "München",
        stadtGefunden = gameState.münchenFound,
        farbe = Color(0xFF4CAF50),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CheckboxMitLabel("Faden-Rätsel gelöst (Wachen Zählen) --> ${config.inabaHandyCode}", gameState.inabaFädenRätselGelöst) {
                onStateChange(gameState.copy(inabaFädenRätselGelöst = it))
            }
            CheckboxMitLabel("Handy in Tasche mit Zahlenschloss gefunden (${config.inabaHandyCode})", gameState.inabaHandyGefunden) {
                onStateChange(gameState.copy(inabaHandyGefunden = it))
            }
            CheckboxMitLabel("Mit Google Translate übersetzt", gameState.inabaÜbersetzt) {
                onStateChange(gameState.copy(inabaÜbersetzt = it))
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ MÜNCHEN GEFUNDEN",
                gameState.münchenFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(münchenFound = it))
            }
        }
    }
}

@Composable
fun BugsStadtKarte(gameState: GameState, config: GameConfig, onStateChange: (GameState) -> Unit) {
    StadtKarteTemplate(
        name = "Bugs",
        stadt = "Erfurt",
        stadtGefunden = gameState.erfurtFound,
        farbe = Color(0xFFFFEB3B),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("QR-Codes gescannt: ${gameState.bugsQRCodesGescannt}/4", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { index ->
                    Checkbox(
                        checked = gameState.bugsQRCodesGescannt > index,
                        onCheckedChange = { checked ->
                            onStateChange(gameState.copy(
                                bugsQRCodesGescannt = if (checked) index + 1 else index
                            ))
                        }
                    )
                }
            }

            CheckboxMitLabel("Reihenfolge erkannt (Blau-Grün-Weiß)", gameState.bugsReihenfolgeErkannt) {
                onStateChange(gameState.copy(bugsReihenfolgeErkannt = it))
            }

            CheckboxMitLabel("Inabas Handy für Binär-Übersetzung genutzt", gameState.bugsBinärÜbersetzt) {
                onStateChange(gameState.copy(bugsBinärÜbersetzt = it))
            }
            Card(
                backgroundColor = Color(0xFF3F3F3F),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("⚠️ WICHTIGER HINWEIS:", color = Color.Yellow, fontWeight = FontWeight.Bold)
                    Text("Jeder QR-Code hat ZWEI Binärzahlen!", fontSize = 12.sp)
                    Text("Diese müssen EINZELN übersetzt werden!", fontSize = 12.sp)
                    Text("Sonst gibt es chinesische Zeichen!", fontSize = 12.sp, color = Color(0xFFFF5252))
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CheckboxMitLabel(
                "✓ ERFURT GEFUNDEN",
                gameState.erfurtFound,
                fontWeight = FontWeight.Bold,
                color = Color.Green
            ) {
                onStateChange(gameState.copy(erfurtFound = it))
            }
        }
    }
}

@Composable
fun StadtKarteTemplate(
    name: String,
    stadt: String,
    stadtGefunden: Boolean,
    farbe: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colors.surface,
        elevation = 4.dp,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (stadtGefunden) 3.dp else 1.dp,
            color = if (stadtGefunden) Color.Green else farbe
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = farbe
                    )
                    Text(
                        text = "🎯 $stadt",
                        fontSize = 16.sp,
                        color = if (stadtGefunden) Color.Green else Color.Gray
                    )
                }

                if (stadtGefunden) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Gefunden",
                        tint = Color.Green,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = farbe.copy(alpha = 0.5f)
            )

            content()
        }
    }
}

@Composable
fun CheckboxMitLabel(
    label: String,
    checked: Boolean,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = Color.White,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = label,
            fontWeight = fontWeight,
            color = color,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Rabbit 6 - Spielleiter Tool",
        state = rememberWindowState(width = 1600.dp, height = 1000.dp)
    ) {
        Rabbit6GameMasterApp()
    }
}
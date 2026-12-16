package com.example.questmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ───────────── KOLORY GRY ─────────────
private val DarkBg = Color(0xFF0C1020)
private val CardBg = Color(0xFF1A2035)
private val Purple = Color(0xFFAD7AFF)
private val Gold = Color(0xFFFFD580)
private val Green = Color(0xFF36C996)
private val Red = Color(0xFFF06477)
private val LightText = Color(0xFFF6EFFF)
private val MutedText = Color(0xFFA9A2C2)

// ───────────── TYPY BOHATERÓW ─────────────
enum class HeroType(
    val label: String,
    val symbol: String,
    val description: String
) {
    WARRIOR("Wojownik", "⚔️", "120 HP"),
    MAGE("Mag", "🔮", "80 HP"),
    ARCHER("Łucznik", "🏹", "100 HP")
}

// ───────────── HISTORIA WALKI ─────────────
data class BattleLog(
    val round: Int,
    val description: String
)

// ───────────── KLASA BOHATERA ─────────────
abstract class Hero(
    val name: String,
    val maxHealth: Int
) {
    var health by mutableIntStateOf(maxHealth)
        private set

    abstract fun attackPower(): Int

    fun takeDamage(damage: Int) {
        health = (health - damage.coerceAtLeast(0))
            .coerceAtLeast(0)
    }

    fun isAlive(): Boolean = health > 0
}

class Warrior : Hero("Wojownik", 120) {
    override fun attackPower() = 20
}

class Mage : Hero("Mag", 80) {
    override fun attackPower() = 30
}

class Archer : Hero("Łucznik", 100) {
    override fun attackPower() = 25
}

// ───────────── PRZECIWNIK ─────────────
class Enemy {
    val maxHealth = 100

    var health by mutableIntStateOf(maxHealth)
        private set

    fun takeDamage(damage: Int) {
        health = (health - damage.coerceAtLeast(0))
            .coerceAtLeast(0)
    }

    fun isAlive(): Boolean = health > 0
}

fun createHero(type: HeroType): Hero =
    when (type) {
        HeroType.WARRIOR -> Warrior()
        HeroType.MAGE -> Mage()
        HeroType.ARCHER -> Archer()
    }

// ───────────── GŁÓWNA AKTYWNOŚĆ ─────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Purple,
                    secondary = Gold,
                    background = DarkBg,
                    surface = CardBg,
                    onSurface = LightText,
                    onBackground = LightText
                )
            ) {
                QuestScreen()
            }
        }
    }
}

// ───────────── KARTA WYBORU BOHATERA ─────────────
@Composable
fun HeroCard(
    type: HeroType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Purple
                else Color(0xFF343A52),
                shape = shape
            )
            .background(
                if (selected) Color(0xFF35234E)
                else CardBg,
                shape
            )
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = type.symbol,
            fontSize = 30.sp
        )

        Text(
            text = type.label,
            color = LightText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Text(
            text = type.description,
            color = MutedText,
            fontSize = 11.sp
        )

        Text(
            text = if (selected) "● Wybrano" else "○ Wybierz",
            color = if (selected) Purple else MutedText,
            fontSize = 10.sp
        )
    }
}

// ───────────── PASEK ZDROWIA ─────────────
@Composable
fun HealthBar(
    title: String,
    symbol: String,
    health: Int,
    maxHealth: Int,
    barColor: Color
) {
    val progress = (
            health.toFloat() / maxHealth
            ).coerceIn(0f, 1f)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = symbol,
                fontSize = 28.sp
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = title,
                color = LightText,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "$health/$maxHealth HP",
                color = barColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = barColor,
            trackColor = Color(0xFF35384E)
        )
    }
}

// ───────────── EKRAN GŁÓWNY ─────────────
@Composable
fun QuestScreen() {
    var selectedType by remember {
        mutableStateOf(HeroType.WARRIOR)
    }

    var activeType by remember {
        mutableStateOf(HeroType.WARRIOR)
    }

    var hero by remember {
        mutableStateOf<Hero>(Warrior())
    }

    var enemy by remember {
        mutableStateOf(Enemy())
    }

    var logs by remember {
        mutableStateOf(listOf<BattleLog>())
    }

    var round by remember {
        mutableIntStateOf(0)
    }

    var battleStarted by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf(
            "Wybierz bohatera i rozpocznij walkę."
        )
    }

    val heroHealth = hero.health
    val enemyHealth = enemy.health

    val cardShape = RoundedCornerShape(20.dp)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF17122D),
                        DarkBg,
                        Color(0xFF11182B)
                    )
                )
            )
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = 28.dp
        )
    ) {

        // NAGŁÓWEK
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚔️",
                    fontSize = 34.sp
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = "QuestMaster",
                        color = LightText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "FANTASY BATTLE ARENA",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // WYBÓR BOHATERA
        item {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "WYBIERZ SWOJEGO BOHATERA",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    HeroType.entries.forEach { type ->
                        HeroCard(
                            type = type,
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // PRZYCISK NOWA WALKA
        item {
            Button(
                onClick = {
                    activeType = selectedType
                    hero = createHero(selectedType)
                    enemy = Enemy()

                    logs = emptyList()
                    round = 0
                    battleStarted = true
                    message = "⚡️ Walka rozpoczęta!"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple,
                    contentColor = DarkBg
                )
            ) {
                Text(
                    text = "✦  NOWA WALKA",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // PANEL WALKI
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = CardBg
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(18.dp)
                ) {
                    HealthBar(
                        title = hero.name,
                        symbol = activeType.symbol,
                        health = heroHealth,
                        maxHealth = hero.maxHealth,
                        barColor = Green
                    )

                    HorizontalDivider(
                        color = Color(0xFF383B52)
                    )

                    HealthBar(
                        title = "Mroczny przeciwnik",
                        symbol = "👹",
                        health = enemyHealth,
                        maxHealth = enemy.maxHealth,
                        barColor = Red
                    )
                }
            }
        }

        // PRZYCISK ATAKUJ
        item {
            Button(
                enabled = battleStarted &&
                        heroHealth > 0 &&
                        enemyHealth > 0,
                onClick = {
                    round++

                    val damage = hero.attackPower()
                    enemy.takeDamage(damage)

                    var description =
                        "${hero.name} zadaje $damage obrażeń."

                    if (enemy.isAlive()) {
                        hero.takeDamage(12)
                        description +=
                            " Wróg kontratakuje za 12."
                    }

                    logs = logs + BattleLog(
                        round = round,
                        description = description
                    )

                    message = when {
                        !enemy.isAlive() ->
                            "🏆 ZWYCIĘSTWO!"
                        !hero.isAlive() ->
                            "💀 PORAŻKA!"
                        else ->
                            "⚡️ Walka trwa..."
                    }

                    if (!enemy.isAlive() ||
                        !hero.isAlive()
                    ) {
                        battleStarted = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7047C6),
                    contentColor = Color.White,
                    disabledContainerColor =
                        Color(0xFF35334B),
                    disabledContentColor = MutedText
                )
            ) {
                Text(
                    text = "⚔️  ATAKUJ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // KOMUNIKAT
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF25223F),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = message,
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // NAGŁÓWEK HISTORII
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📜 Historia walki",
                    color = LightText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "$round rund",
                    color = MutedText,
                    fontSize = 12.sp
                )
            }
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardBg
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Historia pojawi się po pierwszym ataku.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        color = MutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // HISTORIA RUND
        items(logs) { log ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardBg
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "RUNDA ${log.round}",
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = log.description,
                        color = LightText,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

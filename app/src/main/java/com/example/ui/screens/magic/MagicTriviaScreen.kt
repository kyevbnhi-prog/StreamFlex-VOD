package com.example.ui.screens.magic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaError
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPink
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaSuccess
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable

private data class TriviaQuestion(
    val qEn: String,
    val qFr: String,
    val qAr: String,
    val optionsEn: List<String>,
    val optionsFr: List<String>,
    val optionsAr: List<String>,
    val correctIndex: Int
) {
    fun question(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> qEn
        AppLanguage.FR -> qFr
        AppLanguage.AR -> qAr
    }
    fun options(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> optionsEn
        AppLanguage.FR -> optionsFr
        AppLanguage.AR -> optionsAr
    }
}

private val triviaQuestions = listOf(
    TriviaQuestion(
        qEn = "Which aspect ratio is most common for modern widescreen cinema releases?",
        qFr = "Quel format d'image est le plus courant pour les sorties cinéma grand écran ?",
        qAr = "ما نسبة العرض إلى الارتفاع الأكثر شيوعاً في أفلام السينما الحديثة؟",
        optionsEn = listOf("4:3", "2.39:1", "1:1", "9:16"),
        optionsFr = listOf("4:3", "2.39:1", "1:1", "9:16"),
        optionsAr = listOf("4:3", "2.39:1", "1:1", "9:16"),
        correctIndex = 1
    ),
    TriviaQuestion(
        qEn = "What does 'FPS' stand for in film and video streaming?",
        qFr = "Que signifie « FPS » dans le cinéma et le streaming vidéo ?",
        qAr = "ماذا يعني اختصار FPS في عالم السينما والبث المرئي؟",
        optionsEn = listOf("Frames Per Second", "Focus Point Scale", "Film Pixel Size", "Fast Playback Sync"),
        optionsFr = listOf("Images par seconde", "Échelle de mise au point", "Taille des pixels", "Synchronisation rapide"),
        optionsAr = listOf("إطاراً في الثانية", "مقياس نقطة التركيز", "حجم بكسل الفيلم", "مزامنة التشغيل السريع"),
        correctIndex = 0
    ),
    TriviaQuestion(
        qEn = "Which streaming protocol splits video into small HTTP chunks for adaptive quality?",
        qFr = "Quel protocole divise la vidéo en petits segments HTTP pour une qualité adaptative ?",
        qAr = "أي بروتوكول بث يقسم الفيديو إلى مقاطع HTTP صغيرة لضبط الجودة تلقائياً؟",
        optionsEn = listOf("FTP", "HLS", "SMTP", "DNS"),
        optionsFr = listOf("FTP", "HLS", "SMTP", "DNS"),
        optionsAr = listOf("FTP", "HLS", "SMTP", "DNS"),
        correctIndex = 1
    ),
    TriviaQuestion(
        qEn = "Which planet in our solar system has the largest known moon, Ganymede?",
        qFr = "Quelle planète du système solaire possède la plus grande lune connue, Ganymède ?",
        qAr = "أي كوكب في نظامنا الشمسي يدور حوله أكبر قمر معروف وهو غانيميد؟",
        optionsEn = listOf("Saturn", "Mars", "Jupiter", "Neptune"),
        optionsFr = listOf("Saturne", "Mars", "Jupiter", "Neptune"),
        optionsAr = listOf("زحل", "المريخ", "المشتري", "نبتون"),
        correctIndex = 2
    ),
    TriviaQuestion(
        qEn = "What is the standard resolution width of 4K UHD television?",
        qFr = "Quelle est la largeur de définition standard de la télévision 4K UHD ?",
        qAr = "ما العرض القياسي لدقة البث التلفزيوني 4K UHD؟",
        optionsEn = listOf("1920 px", "2560 px", "3840 px", "1280 px"),
        optionsFr = listOf("1920 px", "2560 px", "3840 px", "1280 px"),
        optionsAr = listOf("1920 بكسل", "2560 بكسل", "3840 بكسل", "1280 بكسل"),
        correctIndex = 2
    ),
    TriviaQuestion(
        qEn = "In filmmaking, what is 'Foley' responsible for?",
        qFr = "Au cinéma, à quoi correspond le métier de bruiteur (« Foley ») ?",
        qAr = "في صناعة السينما، ما المسؤول عن مؤثرات الصوت اليدوية (Foley)؟",
        optionsEn = listOf("Color grading", "Everyday sound effects", "Camera cranes", "Lens coatings"),
        optionsFr = listOf("Étalonnage des couleurs", "Effets sonores réalistes", "Grues de caméra", "Revêtement d'objectifs"),
        optionsAr = listOf("تدرج الألوان", "تسجيل المؤثرات الصوتية اليومية", "رافعات الكاميرا", "طلاء العدسات"),
        correctIndex = 1
    )
)

@Composable
fun MagicTriviaScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("magic_trivia_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(LuminaCardBg, CircleShape)
                    .luminaFocusable(shape = CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backAction, tint = LuminaTextPrimary)
            }
            Text(strings.catTriviaTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
        }

        // Score & Streak Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = LuminaCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LuminaNeonPurple.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.triviaScoreLabel(score),
                    style = MaterialTheme.typography.titleSmall,
                    color = LuminaNeonCyan,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Surface(
                color = LuminaCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LuminaNeonPink.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.triviaStreakLabel(streak),
                    style = MaterialTheme.typography.titleSmall,
                    color = LuminaNeonPink,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isFinished) {
            Surface(
                color = Color(0xFF14172C),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, LuminaNeonPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = LuminaGold,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = strings.triviaCompletedTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = LuminaTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${score} / ${triviaQuestions.size}",
                        style = MaterialTheme.typography.displayMedium,
                        color = LuminaNeonCyan
                    )
                    Button(
                        onClick = {
                            currentIdx = 0
                            selectedOption = null
                            score = 0
                            streak = 0
                            isFinished = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuminaNeonPurple),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.triviaPlayAgain)
                    }
                }
            }
        } else {
            val q = triviaQuestions[currentIdx]
            LinearProgressIndicator(
                progress = { (currentIdx + 1).toFloat() / triviaQuestions.size.toFloat() },
                color = LuminaNeonCyan,
                trackColor = LuminaBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Text(
                text = strings.triviaQuestionCounter(currentIdx + 1, triviaQuestions.size),
                style = MaterialTheme.typography.labelLarge,
                color = LuminaTextSecondary
            )

            Surface(
                color = Color(0xFF14172C),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = q.question(language),
                    style = MaterialTheme.typography.titleLarge,
                    color = LuminaTextPrimary,
                    modifier = Modifier.padding(20.dp)
                )
            }

            q.options(language).forEachIndexed { idx, opt ->
                val isAnswered = selectedOption != null
                val isCorrect = idx == q.correctIndex
                val isSelected = selectedOption == idx
                val borderColor = when {
                    !isAnswered -> LuminaBorder
                    isCorrect -> LuminaSuccess
                    isSelected -> LuminaError
                    else -> LuminaBorder.copy(alpha = 0.4f)
                }
                val bgColor = when {
                    !isAnswered -> LuminaCardBg
                    isCorrect -> LuminaSuccess.copy(alpha = 0.16f)
                    isSelected -> LuminaError.copy(alpha = 0.16f)
                    else -> LuminaCardBg.copy(alpha = 0.5f)
                }

                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedOption = idx
                            if (idx == q.correctIndex) {
                                score++
                                streak++
                            } else {
                                streak = 0
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(opt, style = MaterialTheme.typography.bodyLarge, color = LuminaTextPrimary)
                        if (isAnswered && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LuminaSuccess)
                        }
                    }
                }
            }

            if (selectedOption != null) {
                val gotIt = selectedOption == q.correctIndex
                Text(
                    text = if (gotIt) strings.triviaCorrect else strings.triviaIncorrect,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (gotIt) LuminaSuccess else LuminaNeonPink
                )
                Button(
                    onClick = {
                        if (currentIdx + 1 < triviaQuestions.size) {
                            currentIdx++
                            selectedOption = null
                        } else {
                            isFinished = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaNeonPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(strings.triviaNextQuestion)
                }
            }
        }
    }
}

package com.ahmadthakur.kaze

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.saveable.rememberSaveable
import com.ahmadthakur.kaze.audio.Sound
import com.ahmadthakur.kaze.audio.SoundManager
import com.ahmadthakur.kaze.ui.theme.*

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {

    private lateinit var soundManager: SoundManager

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundManager = SoundManager(this)

        // Register all Kaze sounds grouped logically
        val sounds = listOf(
            // Nature & Weather
            Sound("rain", "Rain", "audio/rain.ogg", R.drawable.rain_symbolic, bgRes = R.drawable.rain_bg, category = "Nature & Weather"),
            Sound("storm", "Storm", "audio/storm.ogg", R.drawable.storm_symbolic, bgRes = R.drawable.storm_bg, category = "Nature & Weather"),
            Sound("wind", "Wind", "audio/wind.ogg", R.drawable.wind_symbolic, bgRes = R.drawable.wind_bg, category = "Nature & Weather"),
            Sound("waves", "Waves", "audio/waves.ogg", R.drawable.waves_symbolic, bgRes = R.drawable.waves_bg, category = "Nature & Weather"),
            Sound("stream", "Stream", "audio/stream.ogg", R.drawable.stream_symbolic, bgRes = R.drawable.stream_bg, category = "Nature & Weather"),
            Sound("birds", "Birds", "audio/birds.ogg", R.drawable.birds_symbolic, bgRes = R.drawable.birds_bg, category = "Nature & Weather"),
            Sound("summer_night", "Summer Night", "audio/summer-night.ogg", R.drawable.summer_night_symbolic, bgRes = R.drawable.summer_night_bg, category = "Nature & Weather"),

            // Places & Ambience
            Sound("fireplace", "Fireplace", "audio/fireplace.ogg", R.drawable.fireplace_symbolic, bgRes = R.drawable.fireplace_bg, category = "Places & Ambience"),
            Sound("coffee_shop", "Coffee Shop", "audio/coffee-shop.ogg", R.drawable.coffee_shop_symbolic, bgRes = R.drawable.coffee_shop_bg, category = "Places & Ambience"),
            Sound("city", "City", "audio/city.ogg", R.drawable.city_symbolic, bgRes = R.drawable.city_bg, category = "Places & Ambience"),
            Sound("boat", "Boat", "audio/boat.ogg", R.drawable.boat_symbolic, bgRes = R.drawable.boat_bg, category = "Places & Ambience"),
            Sound("train", "Train", "audio/train.ogg", R.drawable.train_symbolic, bgRes = R.drawable.train_bg, category = "Places & Ambience"),

            // Color Noises
            Sound("white_noise", "White Noise", "audio/white-noise.ogg", R.drawable.white_noise_symbolic, bgRes = R.drawable.white_noise_bg, category = "Noise & Tones"),
            Sound("pink_noise", "Pink Noise", "audio/pink-noise.ogg", R.drawable.pink_noise_symbolic, bgRes = R.drawable.pink_noise_bg, category = "Noise & Tones"),
            Sound("brown_noise", "Brown Noise", "audio/brown-noise.ogg", R.drawable.sound_wave_symbolic, bgRes = R.drawable.brown_noise_bg, category = "Noise & Tones")
        )

        sounds.forEach { soundManager.registerSound(it) }

        // Do NOT auto-start sounds; user will control playback via top FAB or per-item slider

        // Compose UI
        setContent {
            var isDarkMode by rememberSaveable { mutableStateOf(true) }

            KazeTheme(darkTheme = isDarkMode) {
                var masterPlaying by remember { mutableStateOf(false) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(text = "Kaze", style = MaterialTheme.typography.titleLarge)
                                    val playingCount = soundManager.activeCount
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MiniAudioVisualizer(
                                            isAnimating = masterPlaying && playingCount > 0,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Playing: $playingCount",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(onClick = { isDarkMode = !isDarkMode }) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                                        ),
                                        contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        )
                    },
                    // Floating action button is the single play/pause control now.
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = {
                                val newState = !masterPlaying
                                masterPlaying = newState
                                Log.d(TAG, "FAB play/pause clicked -> $newState")
                                if (newState) {
                                    // start all sounds that have volume > 0
                                    sounds.filter { it.volume > 0f }.forEach {
                                        Log.d(TAG, "FAB play -> enabling ${it.id} (volume=${it.volume})")
                                        soundManager.enableSound(it.id)
                                    }
                                } else {
                                    Log.d(TAG, "FAB pause -> stopping all")
                                    soundManager.stopAll()
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            val icon = if (masterPlaying) R.drawable.ic_pause else R.drawable.ic_play
                            Image(
                                painter = painterResource(id = icon),
                                contentDescription = if (masterPlaying) "Pause all" else "Play enabled",
                                modifier = Modifier.size(24.dp),
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer)
                            )
                        }
                    },
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        SoundListUI(sounds, soundManager, masterPlaying)
                    }
                }
            }
        }
     }

     override fun onDestroy() {
         super.onDestroy()
         soundManager.stopAll()
     }
 }

 private fun categoryColor(category: String): Color {
     return when (category) {
         "Nature & Weather" -> Windy
         "Places & Ambience" -> SalmonSmoke
         "Noise & Tones" -> TamedBeauty
         else -> MoonGlass
     }
 }

 @Composable
 fun MiniAudioVisualizer(
     isAnimating: Boolean,
     modifier: Modifier = Modifier,
     barCount: Int = 3,
     color: Color = Windy
 ) {
     val barColors = listOf(Windy, MoonGlass, Icy)
     val infiniteTransition = rememberInfiniteTransition(label = "visualizerTransition")

     val durations = listOf(450, 600, 520)
     val delays = listOf(0, 150, 75)
     val targetHeights = listOf(14f, 16f, 12f)
     val minHeight = 3f

     val animatedHeights = (0 until barCount).map { index ->
         val duration = durations.getOrElse(index) { 500 }
         val delay = delays.getOrElse(index) { 100 }
         val target = targetHeights.getOrElse(index) { 14f }

         if (isAnimating) {
             val height by infiniteTransition.animateFloat(
                 initialValue = minHeight,
                 targetValue = target,
                 animationSpec = infiniteRepeatable(
                     animation = tween(
                         durationMillis = duration,
                         delayMillis = delay,
                         easing = FastOutSlowInEasing
                     ),
                     repeatMode = RepeatMode.Reverse
                 ),
                 label = "barHeight$index"
             )
             height
         } else {
             minHeight
         }
     }

     Row(
         modifier = modifier.height(16.dp),
         horizontalArrangement = Arrangement.spacedBy(2.dp),
         verticalAlignment = Alignment.Bottom
     ) {
         animatedHeights.forEachIndexed { index, heightVal ->
             Box(
                 modifier = Modifier
                     .width(3.dp)
                     .height(heightVal.dp)
                     .clip(RoundedCornerShape(1.5.dp))
                     .background(barColors.getOrElse(index) { color })
             )
         }
     }
 }

 @Composable
 fun SoundListUI(sounds: List<Sound>, soundManager: SoundManager, masterPlaying: Boolean) {
     val groupedSounds = remember(sounds) {
         sounds.groupBy { it.category }
     }

     Column(
         modifier = Modifier
             .fillMaxSize()
             .verticalScroll(rememberScrollState())
             .padding(16.dp)
     ) {
         groupedSounds.forEach { (category, categorySounds) ->
             val catColor = categoryColor(category)
             Text(
                 text = category,
                 style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                 color = catColor,
                 modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp)
             )

             categorySounds.forEach { sound ->
                 SoundCard(
                     sound = sound,
                     soundManager = soundManager,
                     masterPlaying = masterPlaying
                 )
             }
         }

         Spacer(modifier = Modifier.height(72.dp))
     }
 }

 @OptIn(ExperimentalMaterial3Api::class)
 @Composable
 fun SoundCard(
     sound: Sound,
     soundManager: SoundManager,
     masterPlaying: Boolean
 ) {
     val volume = sound.volume
     val hasPhotoBg = sound.bgRes != 0
     val accentColor = categoryColor(sound.category)

     Card(
         modifier = Modifier
             .fillMaxWidth()
             .padding(vertical = 6.dp),
         colors = CardDefaults.cardColors(
             containerColor = if (hasPhotoBg) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
         )
     ) {
         Box(modifier = Modifier.fillMaxWidth()) {
             // Background Image
             if (hasPhotoBg) {
                 // Crisp, vibrant photo background
                 Image(
                     painter = painterResource(id = sound.bgRes),
                     contentDescription = null,
                     modifier = Modifier
                         .matchParentSize()
                         .graphicsLayer(
                             scaleX = 1.15f,
                             scaleY = 1.15f
                         ),
                     contentScale = ContentScale.Crop,
                     alpha = 0.85f
                 )
                 // High-contrast gradient scrim to keep title & slider crystal clear
                 Box(
                     modifier = Modifier
                         .matchParentSize()
                         .background(
                             Brush.verticalGradient(
                                 colors = listOf(
                                     Color.Black.copy(alpha = 0.55f),
                                     Color.Black.copy(alpha = 0.70f)
                                 )
                             )
                         )
                 )
             }

             // Foreground controls
             Column(
                 modifier = Modifier
                     .fillMaxWidth()
                     .padding(16.dp)
             ) {
                 Row(
                     verticalAlignment = Alignment.CenterVertically,
                     modifier = Modifier.fillMaxWidth()
                 ) {
                     Text(
                         text = sound.label,
                         style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                         color = if (hasPhotoBg) Color.White else MaterialTheme.colorScheme.onSurface,
                         modifier = Modifier.weight(1f)
                     )
                 }

                 Spacer(modifier = Modifier.height(12.dp))

                 val sliderColors = if (hasPhotoBg) {
                     SliderDefaults.colors(
                         thumbColor = accentColor,
                         activeTrackColor = accentColor,
                         inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                     )
                 } else {
                     SliderDefaults.colors(
                         thumbColor = accentColor,
                         activeTrackColor = accentColor,
                         inactiveTrackColor = accentColor.copy(alpha = 0.25f)
                     )
                 }

                 val interactionSource = remember { MutableInteractionSource() }

                 Slider(
                     value = volume,
                     onValueChange = { v ->
                         sound.volume = v
                         soundManager.setVolume(sound.id, v)

                         if (masterPlaying) {
                             if (v > 0f) {
                                 soundManager.enableSound(sound.id)
                             } else {
                                 soundManager.disableSound(sound.id)
                             }
                         }
                     },
                     valueRange = 0f..1f,
                     colors = sliderColors,
                     interactionSource = interactionSource,
                     track = { sliderState ->
                         SliderDefaults.Track(
                             sliderState = sliderState,
                             colors = sliderColors,
                             modifier = Modifier.height(4.dp)
                         )
                     },
                     thumb = { _ ->
                         SliderDefaults.Thumb(
                             interactionSource = interactionSource,
                             colors = sliderColors,
                             modifier = Modifier.size(14.dp)
                         )
                     },
                     modifier = Modifier.fillMaxWidth()
                 )
             }
         }
     }
 }
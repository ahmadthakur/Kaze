# 🍃 Kaze (風)

**Kaze** is a cozy, modern ambient sound generator app for Android, built with **Jetpack Compose** and **Material 3**. Designed to help you focus, relax, or fall asleep, Kaze lets you layer multiple high-quality environmental sounds and custom noise tones to craft your perfect background atmosphere.

---

## ✨ Features

- 🎧 **Multi-Track Audio Mixer:** Layer multiple ambient sounds simultaneously with individual volume controls.
- 🎨 **Cozy Theme & Light/Dark Mode:** Tailored color palette with instant toggle between cozy Dark and Light modes.
- 🖼️ **Immersive Imagery:** Card backgrounds with high-contrast gradient scrims for clear visibility.
- 🎵 **Mini Audio Visualizer:** Animated audio playback visualizer in the top app bar reflecting active playback state.
- 📁 **Categorized Sound Library:** 15 curated ambient tracks grouped into 3 distinct categories:
  - **Nature & Weather:** Rain, Storm, Wind, Waves, Stream, Birds, Summer Night
  - **Places & Ambience:** Fireplace, Coffee Shop, City, Boat, Train
  - **Noise & Tones:** White Noise, Pink Noise, Brown Noise
- 💾 **Automatic Persistence:** Sound volume settings are saved automatically across app sessions.

---

## 🛠️ Tech Stack & Architecture

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material 3](https://m3.material.io/)
- **Audio Engine:** Custom `SoundManager` & `SoundPlayer` wrapping Android `MediaPlayer` with asynchronous asset loading and seamless audio looping.
- **State Management:** Compose State & `rememberSaveable`
- **Target SDK:** API 36 (Android 15) | **Minimum SDK:** API 26 (Android 8.0)

---

## 🚀 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Ladybug / 2024.2.1+ recommended)
- JDK 17 or higher
- Android SDK 36

### Building & Running

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/Kaze.git
   cd Kaze
   ```

2. **Build the Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run on Device or Emulator:**
   Open the project in Android Studio, select your target device, and click **Run (Shift + F10)**.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

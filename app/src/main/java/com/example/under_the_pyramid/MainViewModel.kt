package com.example.under_the_pyramid

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.under_the_pyramid.model.Artwork
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Locale

class MainViewModel : ViewModel(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    val artworks = mutableStateOf<List<Artwork>>(emptyList())
    val selectedArtwork = mutableStateOf<Artwork?>(null)
    val searchText = mutableStateOf("")
    val isPlaying = mutableStateOf(false)
    val playbackSpeed = mutableStateOf(1.0f)

    fun loadArtworks(context: Context) {
        val json = context.assets.open("artworks.json").bufferedReader().use { it.readText() }
        val artworkListType = object : TypeToken<List<Artwork>>() {}.type
        artworks.value = Gson().fromJson(json, artworkListType)
        selectedArtwork.value = artworks.value.firstOrNull()
    }

    fun onSearchTextChanged(text: String) {
        searchText.value = text
    }

    fun onArtworkSelected(artwork: Artwork) {
        selectedArtwork.value = artwork
        searchText.value = ""
    }

    fun playOrStop() {
        if (isPlaying.value) {
            tts.stop()
        } else {
            selectedArtwork.value?.let {
                tts.speak(it.text, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
        isPlaying.value = !isPlaying.value
    }

    fun nextArtwork() {
        val currentIndex = artworks.value.indexOf(selectedArtwork.value)
        if (currentIndex != -1 && currentIndex < artworks.value.size - 1) {
            selectedArtwork.value = artworks.value[currentIndex + 1]
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        playbackSpeed.value = speed
        tts.setSpeechRate(speed)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        }
    }

    fun initTts(context: Context) {
        tts = TextToSpeech(context, this)
    }

    override fun onCleared() {
        super.onCleared()
        tts.stop()
        tts.shutdown()
    }
}

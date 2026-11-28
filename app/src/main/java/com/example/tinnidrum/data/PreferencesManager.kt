package com.example.tinnidrum.data

import android.content.Context
import android.content.SharedPreferences
import com.example.tinnidrum.audio.DrumState
import com.example.tinnidrum.audio.DrumStyle
import com.example.tinnidrum.audio.NoiseFilterMode
import com.example.tinnidrum.audio.NoiseState
import com.example.tinnidrum.audio.NoiseType
import com.example.tinnidrum.audio.Preset
import com.example.tinnidrum.audio.ToneState
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("tinnidrum_prefs", Context.MODE_PRIVATE)

    var isDisclaimerAccepted: Boolean
        get() = prefs.getBoolean(KEY_DISCLAIMER_ACCEPTED, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCLAIMER_ACCEPTED, value).apply()

    fun getCustomPresets(): List<Preset> {
        val jsonStr = prefs.getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<Preset>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                jsonToPreset(obj)?.let { list.add(it) }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomPresets(presets: List<Preset>) {
        val array = JSONArray()
        for (p in presets) {
            array.put(presetToJson(p))
        }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, array.toString()).apply()
    }

    private fun presetToJson(preset: Preset): JSONObject {
        val json = JSONObject()
        json.put("name", preset.name)
        json.put("description", preset.description)
        json.put("isCustom", true)

        val toneObj = JSONObject()
        toneObj.put("enabled", preset.tone.enabled)
        toneObj.put("frequency", preset.tone.frequency.toDouble())
        toneObj.put("volume", preset.tone.volume.toDouble())
        toneObj.put("pulseEnabled", preset.tone.pulseEnabled)
        toneObj.put("pulseFrequencyHz", preset.tone.pulseFrequencyHz.toDouble())
        json.put("tone", toneObj)

        val noiseObj = JSONObject()
        noiseObj.put("enabled", preset.noise.enabled)
        noiseObj.put("type", preset.noise.type.name)
        noiseObj.put("filterMode", preset.noise.filterMode.name)
        noiseObj.put("meanFrequency", preset.noise.meanFrequency.toDouble())
        noiseObj.put("statisticalMean", preset.noise.statisticalMean.toDouble())
        noiseObj.put("statisticalStdDev", preset.noise.statisticalStdDev.toDouble())
        noiseObj.put("bandwidthQ", preset.noise.bandwidthQ.toDouble())
        noiseObj.put("volume", preset.noise.volume.toDouble())
        noiseObj.put("stereoWidth", preset.noise.stereoWidth.toDouble())
        json.put("noise", noiseObj)

        val drumObj = JSONObject()
        drumObj.put("enabled", preset.drum.enabled)
        drumObj.put("pulseFrequencyHz", preset.drum.pulseFrequencyHz.toDouble())
        drumObj.put("pitchHz", preset.drum.pitchHz.toDouble())
        drumObj.put("style", preset.drum.style.name)
        drumObj.put("decayMs", preset.drum.decayMs.toDouble())
        drumObj.put("volume", preset.drum.volume.toDouble())
        json.put("drum", drumObj)

        return json
    }

    private fun jsonToPreset(json: JSONObject): Preset? {
        return try {
            val name = json.getString("name")
            val description = json.optString("description", "")

            val toneObj = json.getJSONObject("tone")
            val tone = ToneState(
                enabled = toneObj.optBoolean("enabled", true),
                frequency = toneObj.optDouble("frequency", 4000.0).toFloat(),
                volume = toneObj.optDouble("volume", 0.5).toFloat(),
                pulseEnabled = toneObj.optBoolean("pulseEnabled", false),
                pulseFrequencyHz = toneObj.optDouble("pulseFrequencyHz", 2.0).toFloat(),
            )

            val noiseObj = json.getJSONObject("noise")
            val noiseType = try {
                NoiseType.valueOf(noiseObj.optString("type", NoiseType.WHITE_GAUSSIAN.name))
            } catch (_: Exception) {
                NoiseType.WHITE_GAUSSIAN
            }
            val filterMode = try {
                NoiseFilterMode.valueOf(noiseObj.optString("filterMode", NoiseFilterMode.TUNED_BANDPASS.name))
            } catch (_: Exception) {
                NoiseFilterMode.TUNED_BANDPASS
            }
            val noise = NoiseState(
                enabled = noiseObj.optBoolean("enabled", true),
                type = noiseType,
                filterMode = filterMode,
                meanFrequency = noiseObj.optDouble("meanFrequency", 4000.0).toFloat(),
                statisticalMean = noiseObj.optDouble("statisticalMean", 0.0).toFloat(),
                statisticalStdDev = noiseObj.optDouble("statisticalStdDev", 1.0).toFloat(),
                bandwidthQ = noiseObj.optDouble("bandwidthQ", 2.0).toFloat(),
                volume = noiseObj.optDouble("volume", 0.5).toFloat(),
                stereoWidth = noiseObj.optDouble("stereoWidth", 0.7).toFloat(),
            )

            val drumObj = json.getJSONObject("drum")
            val drumStyle = try {
                DrumStyle.valueOf(drumObj.optString("style", DrumStyle.ACOUSTIC_KICK.name))
            } catch (_: Exception) {
                DrumStyle.ACOUSTIC_KICK
            }
            val drum = DrumState(
                enabled = drumObj.optBoolean("enabled", true),
                pulseFrequencyHz = drumObj.optDouble("pulseFrequencyHz", 1.0).toFloat(),
                pitchHz = drumObj.optDouble("pitchHz", 120.0).toFloat(),
                style = drumStyle,
                decayMs = drumObj.optDouble("decayMs", 180.0).toFloat(),
                volume = drumObj.optDouble("volume", 0.5).toFloat(),
            )

            Preset(
                name = name,
                description = description,
                tone = tone,
                noise = noise,
                drum = drum,
                isCustom = true,
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val KEY_DISCLAIMER_ACCEPTED = "key_disclaimer_accepted"
        private const val KEY_CUSTOM_PRESETS = "key_custom_presets"
    }
}

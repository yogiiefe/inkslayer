package com.yogiiefe.inkslayer.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import com.yogiiefe.inkslayer.audio.GameAudio.Channel;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Memuat dan memutar audio pelafalan bahasa Jepang untuk setiap Kanji (dengan cache). */
public final class PronunciationAudio implements Disposable {
    private final Map<String, Sound> clips = new HashMap<>();
    private final Map<String, Boolean> available = new HashMap<>();
    private Sound activeSound;
    private long activeVoice = -1;

    public boolean hasClip(String glyph) {
        if (glyph == null || glyph.isEmpty()) return false;
        return available.computeIfAbsent(glyph, key -> Gdx.files.internal(path(key)).exists());
    }

    public void play(String glyph, GameAudio audio) {
        if (!hasClip(glyph)) return;
        float volume = audio.volume(Channel.MASTER) * audio.volume(Channel.SFX) / 10_000f;
        if (volume <= 0f) return;

        Sound sound = clips.get(glyph);
        if (sound == null) {
            FileHandle file = Gdx.files.internal(path(glyph));
            try {
                sound = Gdx.audio.newSound(file);
                clips.put(glyph, sound);
            } catch (RuntimeException ex) {
                Gdx.app.error("Pronunciation", "Gagal memuat audio: " + file.path(), ex);
                available.put(glyph, false);
                return;
            }
        }

        stop();
        activeSound = sound;
        activeVoice = sound.play(volume);
    }

    public void stop() {
        if (activeSound != null && activeVoice >= 0) {
            activeSound.stop(activeVoice);
        }
        activeSound = null;
        activeVoice = -1;
    }

    private static String path(String glyph) {
        return String.format(Locale.ROOT, "audio/pronunciation/%05x.mp3", glyph.codePointAt(0));
    }

    @Override
    public void dispose() {
        stop();
        clips.values().forEach(Sound::dispose);
        clips.clear();
        available.clear();
    }
}
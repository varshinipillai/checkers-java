package util;

import javax.sound.sampled.*;

/**
 * Generates simple beep tones programmatically using Java's AudioSystem.
 * No external audio files are needed — pure synthesis.
 */
public class SoundPlayer {

    private static boolean enabled = true;

    public static void setEnabled(boolean on) { enabled = on; }
    public static boolean isEnabled()         { return enabled; }

    public enum SoundType { MOVE, CAPTURE, KING, WIN, INVALID }

    public static void play(SoundType type) {
        if (!enabled) return;
        // Run on a daemon thread so audio never blocks the EDT
        Thread t = new Thread(() -> {
            switch (type) {
                case MOVE    -> tone(440, 80,  0.3f);
                case CAPTURE -> { tone(300, 80, 0.5f); tone(200, 120, 0.5f); }
                case KING    -> { tone(523, 100, 0.4f); tone(659, 150, 0.5f); }
                case WIN     -> { tone(523,100,0.5f); tone(659,100,0.5f);
                                  tone(784,100,0.5f); tone(1047,300,0.6f); }
                case INVALID -> tone(200, 100, 0.3f);
            }
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Synthesises a sine-wave tone.
     * @param hz        frequency in Hertz
     * @param ms        duration in milliseconds
     * @param volume    amplitude 0.0 – 1.0
     */
    private static void tone(int hz, int ms, float volume) {
        try {
            int sampleRate = 44100;
            int samples    = sampleRate * ms / 1000;
            byte[] buf     = new byte[samples * 2];

            for (int i = 0; i < samples; i++) {
                double angle = 2.0 * Math.PI * i * hz / sampleRate;
                // Fade out last 20% to avoid clicking
                double fade  = (i > samples * 0.8)
                        ? (samples - i) / (samples * 0.2) : 1.0;
                short val    = (short)(Math.sin(angle) * Short.MAX_VALUE * volume * fade);
                buf[i * 2]     = (byte)(val & 0xFF);
                buf[i * 2 + 1] = (byte)((val >> 8) & 0xFF);
            }

            AudioFormat fmt = new AudioFormat(sampleRate, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(fmt);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
            line.close();
        } catch (Exception ignored) { /* Silently skip if audio unavailable */ }
    }
}

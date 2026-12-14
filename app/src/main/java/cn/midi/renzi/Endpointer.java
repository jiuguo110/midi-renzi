package cn.midi.renzi;

/** 判断孩子什么时候开始读、什么时候读完（按音量）。不依赖安卓。 */
public class Endpointer {
    public static final int GOING = 0, DONE = 1, NO_SPEECH = 2;
    private final int sampleRate;
    private float floor = -1;
    private boolean speech = false;
    private int loudMs = 0, quietMs = 0, totalMs = 0;

    public Endpointer(int sampleRate) { this.sampleRate = sampleRate; }

    public boolean heardSpeech() { return speech; }

    public int feed(short[] buf, int n) {
        if (n <= 0) return GOING;
        double sum = 0;
        for (int i = 0; i < n; i++) sum += (double) buf[i] * buf[i];
        float rms = (float) Math.sqrt(sum / n);
        int ms = n * 1000 / sampleRate;
        totalMs += ms;
        // 开头 0.3 秒估计环境噪音
        if (totalMs <= 300) floor = floor < 0 ? rms : Math.min(floor, rms);
        float thr = Math.min(2000f, Math.max(350f, (floor < 0 ? 0 : floor) * 3f));
        if (rms > thr) {
            loudMs += ms; quietMs = 0;
            if (loudMs >= 100) speech = true;
        } else {
            if (!speech) loudMs = 0; else quietMs += ms;
        }
        if (speech && quietMs >= 800) return DONE;      // 读完后安静 0.8 秒
        if (!speech && totalMs >= 5000) return NO_SPEECH; // 5 秒没出声
        if (totalMs >= 8000) return DONE;                // 最长 8 秒
        return GOING;
    }
}

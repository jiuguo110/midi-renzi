package cn.midi.renzi;

import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineParaformerModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;

/** 离线语音识别（sherpa-onnx + Paraformer 中文小模型）。不依赖安卓，可以在电脑上测试。 */
public class AsrCore {
    private final OfflineRecognizer rec;

    public AsrCore(String model, String tokens, int threads) {
        OfflineParaformerModelConfig p = OfflineParaformerModelConfig.builder().setModel(model).build();
        OfflineModelConfig m = OfflineModelConfig.builder().setParaformer(p).setTokens(tokens)
                .setNumThreads(threads).setDebug(false).build();
        OfflineRecognizerConfig c = OfflineRecognizerConfig.builder().setOfflineModelConfig(m)
                .setDecodingMethod("greedy_search").build();
        rec = new OfflineRecognizer(c);
    }

    public synchronized String recognize(float[] samples, int sampleRate) {
        OfflineStream s = rec.createStream();
        s.acceptWaveform(samples, sampleRate);
        rec.decode(s);
        String t = rec.getResult(s).getText();
        s.release();
        return t == null ? "" : t.trim();
    }
}

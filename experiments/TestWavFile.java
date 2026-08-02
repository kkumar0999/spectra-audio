import io.github.kkumar0999.audiovisualizer.audio.*;
import java.util.Arrays;

//began on jul 25
public class TestWavFile {
    public static void main(String[] args) throws Exception {
        WavFile f = WavFile.parse("elevator.wav")
                .finish();
        FormatChunk fmt = (FormatChunk) f.getChunk("fmt");
        System.out.println(fmt);

        AudioData data = new AudioData(f);
//        for(int i=0; i< data.getNumChannels(); i++) {
//            System.out.println(Arrays.toString(data.getChannel(i)));
//        }
    }
}

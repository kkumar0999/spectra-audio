package io.github.kkumar0999.audiovisualizer.util;

//since aug 2
public class FFT {
    //TODO I'm not sure how this works, so I'm gonna have to look into it
    public static void fft(float[] real, float[] imag) {
        int n = real.length;

        //Bit-reversal sorting
        int j = 0;
        for(int i = 0; i < n - 1; i++) {
            if(i < j) {
                float tempReal = real[i];
                real[i] = real[j];
                real[j] = tempReal;

                float tempImag = imag[i];
                imag[i] = imag[j];
                imag[j] = tempImag;
            }
            int k = n / 2;
            while(k <= j) {
                j -= k;
                k /= 2;
            }
            j += k;
        }

        //Butterfly updates
        for(int len = 2; len <= n; len *= 2) {
            double angle = -2 * Math.PI / len;
            float wlenReal = (float) Math.cos(angle);
            float wlenImag = (float) Math.sin(angle);

            for(int i = 0; i < n; i += len) {
                float wReal = 1.0f;
                float wImag = 0.0f;

                for(int k = 0; k < len / 2; k++) {
                    int uIndex = i + k;
                    int vIndex = i + k + len / 2;

                    //Butterfly multiplication
                    float vReal = real[vIndex] * wReal - imag[vIndex] * wImag;
                    float vImag = real[vIndex] * wImag + imag[vIndex] * wReal;

                    real[vIndex] = real[uIndex] - vReal;
                    imag[vIndex] = imag[uIndex] - vImag;

                    real[uIndex] += vReal;
                    imag[uIndex] += vImag;

                    //Update root of unity
                    float nextWReal = wReal * wlenReal - wImag * wlenImag;
                    float nextWImag = wReal * wlenImag + wImag * wlenReal;
                    wReal = nextWReal;
                    wImag = nextWImag;
                }
            }
        }
    }
}

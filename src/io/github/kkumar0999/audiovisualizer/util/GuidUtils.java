package io.github.kkumar0999.audiovisualizer.util;

import java.util.UUID;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt16;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt32;

/**
 * @author  Krish Kumar
 * @since   July 24, 2026
 */
public class GuidUtils {
    public static UUID readGuid(byte[] arr, int offset) {
        long data1 = readUInt32(arr, offset);
        int data2 = readUInt16(arr, offset + 4);
        int data3 = readUInt16(arr, offset + 6);

        //Big Endian reading
        long data4 = 0;
        for(int i = 0; i < 8; i++) {
            long b = arr[offset + 8 + i] & 0xFF;
            data4 = (data4 << 8) | b;
        }

        long mostSigBits = (data1 << 32) | ((long) data2 << 16) | data3;
        long leastSigBits = data4;

        return new UUID(mostSigBits, leastSigBits);
    }
}

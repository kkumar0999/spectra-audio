package io.github.kkumar0999.audiovisualizer.util;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Simple utility class for reading Little Endian formatted data.
 * <p>
 *     This class was created primarily to parse primitives (ints and floats)
 *     from binary file headers, such as RIFF/WAV formats.
 * </p>
 * <strong>Example Usage:</strong>
 * <pre>
 *  {@code
 *  byte[] wavHeader = ...; //Loaded header bytes
 *
 *  //Read WAV metadata using offsets
 *  long sampleRate = LittleEndian.readUInt32(wavHeader, 24);
 *  int channels = LittleEndian.readUInt16(wavHeader, 22);
 *  int bitsPerSample = LittleEndian.readUInt16(wavHeader, 34);
 *  }
 * </pre>
 * <p>
 *     All methods in this class are thread-safe as the class has no mutable state.
 * </p>
 *
 * @author  Krish Kumar
 * @since   July 2, 2026
 */
public class LittleEndian {
    //Makes the class uninstantiable
    private LittleEndian() {}

    //Helper method to provide a Little-Endian ByteBuffer of a specific length
    private static ByteBuffer getBuffer(byte[] arr, int offset, int length) {
        return ByteBuffer.wrap(arr, offset, length).order(ByteOrder.LITTLE_ENDIAN);
    }

    /**
     * Reads an 8-bit signed integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 8-bit signed int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static byte readInt8(byte[] arr, int offset) {
        if(offset + 1 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read an 8-bit integer at offset " +
                    offset + " for array of length " + arr.length);
        }

        return arr[offset];
    }

    /**
     * Reads an 8-bit signed integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readInt8(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 8-bit signed int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static byte readInt8(byte[] arr) {
        return readInt8(arr, 0);
    }

    /**
     * Reads an 8-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 8-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static int readUInt8(byte[] arr, int offset) {
        return Byte.toUnsignedInt(readInt8(arr, offset));
    }

    /**
     * Reads an 8-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt8(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 8-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static int readUInt8(byte[] arr) {
        return readUInt8(arr, 0);
    }

    /**
     * Reads a 16-bit signed integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 16-bit signed int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static short readInt16(byte[] arr, int offset) {
        if(offset + 2 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 16-bit integer at offset " +
                    offset + " for array of length " + arr.length);
        }

        return getBuffer(arr, offset, 2).getShort();
    }

    /**
     * Reads a 16-bit signed integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readInt16(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 16-bit signed int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static short readInt16(byte[] arr) {
        return readInt16(arr, 0);
    }

    /**
     * Reads a 16-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 16-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static int readUInt16(byte[] arr, int offset) {
        return Short.toUnsignedInt(readInt16(arr, offset));
    }

    /**
     * Reads a 16-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt16(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 16-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static int readUInt16(byte[] arr) {
        return readUInt16(arr, 0);
    }

    /**
     * Reads a 24-bit signed integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 24-bit signed int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static int readInt24(byte[] arr, int offset) {
        int val = readUInt24(arr, offset);

        //Make sure the sign of return value is correct
        if ((val & 0x800000) != 0) {
            val |= 0xFF000000;
        }

        return val;
    }

    /**
     * Reads a 24-bit signed integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readInt24(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 24-bit signed int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static int readInt24(byte[] arr) {
        return readInt24(arr, 0);
    }

    /**
     * Reads a 24-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 24-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static int readUInt24(byte[] arr, int offset) {
        if(offset + 3 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 3-byte integer at offset " +
                    offset + " for array of length " + arr.length);
        }

        int b0 = arr[offset] & 0xFF;
        int b1 = arr[offset + 1] & 0xFF;
        int b2 = arr[offset + 2] & 0xFF;

        return b0 | (b1 << 8) | (b2 << 16);
    }

    /**
     * Reads a 24-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt24(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 24-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static int readUInt24(byte[] arr) {
        return readUInt24(arr, 0);
    }

    /**
     * Reads a 32-bit signed integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 32-bit signed int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static int readInt32(byte[] arr, int offset) {
        if(offset + 4 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 32-bit integer at offset " +
                    offset + " for array of length " + arr.length);
        }

        return getBuffer(arr, offset, 4).getInt();
    }

    /**
     * Reads a 32-bit signed integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readInt32(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 32-bit signed int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static int readInt32(byte[] arr) {
        return readInt32(arr, 0);
    }

    /**
     * Reads a 32-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 32-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static long readUInt32(byte[] arr, int offset) {
        return Integer.toUnsignedLong(readInt32(arr, offset));
    }

    /**
     * Reads a 32-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt32(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 32-bit unsigned int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static long readUInt32(byte[] arr) {
        return readUInt32(arr, 0);
    }

    /**
     * Reads a 64-bit signed integer from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 64-bit signed int value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static long readInt64(byte[] arr, int offset) {
        if(offset + 8 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 64-bit integer at offset " +
                    offset + " for array of length " + arr.length);
        }

        return getBuffer(arr, offset, 8).getLong();
    }

    /**
     * Reads a 64-bit signed integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readInt64(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 64-bit signed int value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static long readInt64(byte[] arr) {
        return readInt64(arr, 0);
    }

    /**
     * Reads a 64-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     * <p>
     *     Note: This method returns the value as a raw long so the data is stored as raw bits, and not as a
     *     primitive value suited for arithmetic operations. Use this method if you need raw speed.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 64-bit unsigned int value as a raw long
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static long readUInt64(byte[] arr, int offset) {
        return readInt64(arr, offset);
    }

    /**
     * Reads a 64-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt64(arr, 0)}.
     * </p>
     * <p>
     *     Note: This method returns the value as a raw long so the data is stored as raw bits, and not as a
     *     primitive value suited for arithmetic operations. Use this method if you need raw speed.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 64-bit unsigned int value as a raw long
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static long readUInt64(byte[] arr) {
        return readUInt64(arr, 0);
    }

    /**
     * Reads a 64-bit unsigned integer from a byte array at the provided offset in Little Endian order.
     * <p>
     *     Note: This method returns the value as a BigInteger, which is suited for performing arithmetic
     *     operations, at the cost of a heap allocation. Use this method if you prefer ease of use.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 64-bit unsigned int value as a BigInt
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static BigInteger readUInt64BigInt(byte[] arr, int offset) {
        return new BigInteger(Long.toUnsignedString(readInt64(arr, offset)));
    }

    /**
     * Reads a 64-bit unsigned integer from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readUInt64BigInt(arr, 0)}.
     * </p>
     * <p>
     *     Note: This method returns the value as a BigInteger, which is suited for performing arithmetic
     *     operations, at the cost of a heap allocation. Use this method if you prefer ease of use.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 64-bit unsigned int value as a BigInt
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static BigInteger readUInt64BigInt(byte[] arr) {
        return readUInt64BigInt(arr, 0);
    }

    /**
     * Reads a 32-bit floating point number from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 32-bit float value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static float readFloat32(byte[] arr, int offset) {
        if(offset + 4 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 32-bit float at offset " +
                    offset + " for array of length " + arr.length);
        }

        return getBuffer(arr, offset, 4).getFloat();
    }

    /**
     * Reads a 32-bit floating point number from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readFloat32(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 32-bit float value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static float readFloat32(byte[] arr) {
        return readFloat32(arr, 0);
    }

    /**
     * Reads a 64-bit floating point number from a byte array at the provided offset in Little Endian order.
     *
     * @param arr                           the byte array to read from
     * @param offset                        the offset to start at
     * @return                              the parsed 64-bit float value
     * @throws  IndexOutOfBoundsException   if the offset is out of bounds or the array
     *                                      doesn't have enough remaining bytes
     */
    public static double readFloat64(byte[] arr, int offset) {
        if(offset + 8 > arr.length) {
            throw new IndexOutOfBoundsException("Cannot read a 64-bit float at offset " +
                    offset + " for array of length " + arr.length);
        }

        return getBuffer(arr, offset, 8).getDouble();
    }

    /**
     * Reads a 64-bit floating point number from the start of a byte array in Little Endian order.
     * <p>
     *     This method has the same effect as calling {@code readFloat64(arr, 0)}.
     * </p>
     *
     * @param arr                           the byte array to read from
     * @return                              the parsed 64-bit float value
     * @throws  IndexOutOfBoundsException   if the array doesn't have enough
     *                                      remaining bytes
     */
    public static double readFloat64(byte[] arr) {
        return readFloat64(arr, 0);
    }
}

/*
 * Base58Util.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;


/**
 * Implements the base 58 encoding. It is similar to base 64 encoding but without the number 0 (zero),
 * the letters I (upper i), l (lower L), O (upper o) and the characters + (plus) and / (slash).
 *
 * <p>The alphabet is <code>123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz</code> (bitcoin order).
 * It is used as example for short urls and bitcoin addresses.</p>
 *
 * <p>The runtime of the encoding and decoding grows quadratically with the length of the input: base58 is made for short
 * values like keys, hashes and ids. The length is not limited; limit the length of untrusted input before it is passed to
 * this class.</p>
 *
 * @author patrick
 */
public final class Base58Util {
    private static final char[] ENCODING_MAP = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
    private static final int[] DECODING_MAP = createDecodingMap();
    private static final int BASE_58 = 58;

    /** The number of base58 digits which are processed by one division step */
    private static final int DIGITS_PER_STEP = 5;

    /** 58^5, the value range of the base58 digits of one division step */
    private static final long STEP_BASE = 656356768L;

    /** The number of bytes which are processed by one division step */
    private static final int BYTES_PER_STEP = 4;
    private static final long INT_MASK = 0xFFFFFFFFL;
    private static final int CHECKSUM_LENGTH = 4;
    private static final int VERSION_LENGTH = 1;
    private static final int MAX_VERSION = 255;
    private static final int ASCII_LIMIT = 128;
    private static final int BYTE_MASK = 0xFF;


    /**
     * Private class, the only instance of the singleton which will be created by accessing the holder class.
     */
    private static final class HOLDER {
        static final Base58Util INSTANCE = new Base58Util();
    }


    /**
     * Constructor
     */
    private Base58Util() {
        // NOP
    }


    /**
     * Get the instance.
     *
     * @return the instance
     */
    public static Base58Util getInstance() {
        return HOLDER.INSTANCE;
    }


    /**
     * Encode the given bytes as base58 string. The runtime grows quadratically with the length of the data.
     *
     * @param data the data to encode
     * @return the base58 encoded string, <code>null</code> if the data is <code>null</code> and an empty string if the data is empty
     */
    public String encode(byte[] data) {
        if (data == null) {
            return null;
        }

        if (data.length == 0) {
            return "";
        }

        // count leading zeros
        int zeroCount = 0;
        while (zeroCount < data.length && data[zeroCount] == 0) {
            ++zeroCount;
        }

        // the number in base 2^32, most significant part first
        final int length = data.length - zeroCount;
        final int[] number = new int[(length + BYTES_PER_STEP - 1) / BYTES_PER_STEP];
        for (int i = 0; i < length; i++) {
            final int part = number.length - 1 - i / BYTES_PER_STEP;
            number[part] |= (data[data.length - 1 - i] & BYTE_MASK) << (Byte.SIZE * (i % BYTES_PER_STEP));
        }

        // a byte needs less than 1.5 base58 digits, the last step can add some leading zeros
        final char[] temp = new char[zeroCount + length + length / 2 + 2 * DIGITS_PER_STEP];
        int j = temp.length;

        int startAt = skipZeros(number, 0);
        while (startAt < number.length) {
            // divide the number by 58^5, the remainder contains the next 5 digits
            long remainder = 0;
            for (int i = startAt; i < number.length; i++) {
                final long value = (remainder << Integer.SIZE) | (number[i] & INT_MASK);
                final long quotient = value / STEP_BASE;
                number[i] = (int) quotient;
                remainder = value - quotient * STEP_BASE;
            }

            int digits = (int) remainder;
            for (int i = 0; i < DIGITS_PER_STEP; i++) {
                temp[--j] = ENCODING_MAP[digits % BASE_58];
                digits /= BASE_58;
            }

            startAt = skipZeros(number, startAt);
        }

        // strip extra leading '1' if any
        while (j < temp.length && temp[j] == ENCODING_MAP[0]) {
            ++j;
        }

        // add as many leading '1' as there were leading zeros
        while (--zeroCount >= 0) {
            temp[--j] = ENCODING_MAP[0];
        }

        return new String(temp, j, temp.length - j);
    }


    /**
     * Decode the given base58 string. The runtime grows quadratically with the length of the data, limit the length of
     * untrusted input.
     *
     * @param data the base58 encoded string
     * @return the decoded bytes, <code>null</code> if the data is <code>null</code> and an empty array if the data is empty
     * @throws IllegalArgumentException in case the data contains an invalid base58 character
     */
    public byte[] decode(String data) {
        if (data == null) {
            return null;
        }

        if (data.isEmpty()) {
            return new byte[0];
        }

        // transform the string to a base58 byte sequence
        final byte[] input58 = new byte[data.length()];
        for (int i = 0; i < data.length(); ++i) {
            final char c = data.charAt(i);

            int digit58 = -1;
            if (c < ASCII_LIMIT) {
                digit58 = DECODING_MAP[c];
            }

            if (digit58 < 0) {
                throw new IllegalArgumentException("Invalid base58 character at position " + i + "!");
            }

            input58[i] = (byte) digit58;
        }

        // count leading zeros
        int zeroCount = 0;
        while (zeroCount < input58.length && input58[zeroCount] == 0) {
            ++zeroCount;
        }

        // the number in base 58^5, most significant part first
        final int length = input58.length - zeroCount;
        final int[] number = new int[(length + DIGITS_PER_STEP - 1) / DIGITS_PER_STEP];
        for (int i = 0; i < length; i++) {
            final int part = (i + number.length * DIGITS_PER_STEP - length) / DIGITS_PER_STEP;
            number[part] = number[part] * BASE_58 + input58[zeroCount + i];
        }

        // the last step can add some leading zeros
        final byte[] temp = new byte[data.length() + BYTES_PER_STEP];
        int j = temp.length;

        int startAt = skipZeros(number, 0);
        while (startAt < number.length) {
            // divide the number by 2^32, the remainder contains the next 4 bytes
            long remainder = 0;
            for (int i = startAt; i < number.length; i++) {
                final long value = remainder * STEP_BASE + number[i];
                number[i] = (int) (value >>> Integer.SIZE);
                remainder = value & INT_MASK;
            }

            for (int i = 0; i < BYTES_PER_STEP; i++) {
                temp[--j] = (byte) (remainder >>> (Byte.SIZE * i));
            }

            startAt = skipZeros(number, startAt);
        }

        // do not add extra leading zeros, move j to first non zero byte
        while (j < temp.length && temp[j] == 0) {
            ++j;
        }

        return Arrays.copyOfRange(temp, j - zeroCount, temp.length);
    }


    /**
     * Encode the given string (UTF-8) as base58 string.
     *
     * @param data the string to encode
     * @return the base58 encoded string, <code>null</code> if the data is <code>null</code> and an empty string if the data is empty
     */
    public String encodeString(String data) {
        if (data == null) {
            return null;
        }

        return encode(data.getBytes(StandardCharsets.UTF_8));
    }


    /**
     * Decode the given base58 string to a string (UTF-8).
     *
     * @param data the base58 encoded string
     * @return the decoded string, <code>null</code> if the data is <code>null</code> and an empty string if the data is empty
     * @throws IllegalArgumentException in case the data contains an invalid base58 character
     */
    public String decodeString(String data) {
        if (data == null) {
            return null;
        }

        return new String(decode(data), StandardCharsets.UTF_8);
    }


    /**
     * Encode the given version and payload as base58 string, the checksum (4 bytes of a double SHA-256) is appended.
     *
     * @param version the version to encode, between 0 and 255
     * @param payload the bytes to encode, e.g. a public key hash
     * @return the base58 encoded string
     * @throws IllegalArgumentException in case the version is out of range or the payload is <code>null</code>
     */
    public String encodeChecked(int version, byte[] payload) {
        if (version < 0 || version > MAX_VERSION) {
            throw new IllegalArgumentException("Invalid version " + version + ", must be between 0 and " + MAX_VERSION + "!");
        }

        if (payload == null) {
            throw new IllegalArgumentException("Invalid base58 payload, it must not be null!");
        }

        // 1 byte version + payload bytes + 4 bytes checksum
        final byte[] addressBytes = new byte[VERSION_LENGTH + payload.length + CHECKSUM_LENGTH];
        addressBytes[0] = (byte) version;
        System.arraycopy(payload, 0, addressBytes, VERSION_LENGTH, payload.length);
        final byte[] checksum = hashSha256(addressBytes, 0, VERSION_LENGTH + payload.length);
        System.arraycopy(checksum, 0, addressBytes, VERSION_LENGTH + payload.length, CHECKSUM_LENGTH);
        return encode(addressBytes);
    }


    /**
     * Decode the given base58 string which contains a version and a checksum. The checksum is verified;
     * the version and the checksum are removed from the returned payload. The runtime grows quadratically with the length
     * of the data (also if the checksum does not match), limit the length of untrusted input.
     *
     * @param data the base58 encoded string, including version and checksum
     * @return the payload, <code>null</code> if the data is <code>null</code>
     * @throws IllegalArgumentException in case the data contains an invalid base58 character, is too short or the checksum does not match
     */
    public byte[] decodeChecked(String data) {
        if (data == null) {
            return null;
        }

        final byte[] decoded = decode(data);
        if (decoded.length < VERSION_LENGTH + CHECKSUM_LENGTH) {
            throw new IllegalArgumentException("Invalid base58 checked input, too short: " + decoded.length + " bytes!");
        }

        final int checksumOffset = decoded.length - CHECKSUM_LENGTH;
        final byte[] checksum = Arrays.copyOfRange(decoded, checksumOffset, decoded.length);
        final byte[] actualChecksum = Arrays.copyOf(hashSha256(decoded, 0, checksumOffset), CHECKSUM_LENGTH);
        if (!MessageDigest.isEqual(checksum, actualChecksum)) {
            throw new IllegalArgumentException("Invalid base58 checksum!");
        }

        return Arrays.copyOfRange(decoded, VERSION_LENGTH, checksumOffset);
    }


    /**
     * Create the decoding map.
     *
     * @return the decoding map
     */
    private static int[] createDecodingMap() {
        final int[] decodingMap = new int[ASCII_LIMIT];
        Arrays.fill(decodingMap, -1);
        for (int i = 0; i < ENCODING_MAP.length; i++) {
            decodingMap[ENCODING_MAP[i]] = i;
        }

        return decodingMap;
    }


    /**
     * Skip the leading zeros of a number.
     *
     * @param number the number, most significant part first
     * @param startAt the index to start
     * @return the index of the first part which is not zero or the length of the number if there is none
     */
    private static int skipZeros(int[] number, int startAt) {
        int result = startAt;
        while (result < number.length && number[result] == 0) {
            ++result;
        }

        return result;
    }


    /**
     * Calculates the SHA-256 hash of the given byte range, and then hashes the resulting hash again.
     *
     * @param input the array containing the bytes to hash
     * @param offset the offset within the array of the bytes to hash
     * @param length the number of bytes to hash
     * @return the double hash
     * @throws IllegalStateException in case SHA-256 is not available
     */
    private static byte[] hashSha256(byte[] input, int offset, int length) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(input, offset, length);
            return digest.digest(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available!", e);
        }
    }
}

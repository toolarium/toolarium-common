/*
 * Base58UtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link Base58Util}.
 *
 * @author patrick
 */
public class Base58UtilTest {

    /**
     * Test that getInstance always returns the same singleton.
     */
    @Test
    public void testSingleton() {
        assertSame(Base58Util.getInstance(), Base58Util.getInstance());
    }


    /**
     * Test null and empty input.
     */
    @Test
    public void testNullAndEmpty() {
        assertNull(Base58Util.getInstance().encode(null));
        assertEquals("", Base58Util.getInstance().encode(new byte[0]));
        assertNull(Base58Util.getInstance().decode(null));
        assertArrayEquals(new byte[0], Base58Util.getInstance().decode(""));

        assertNull(Base58Util.getInstance().encodeString(null));
        assertEquals("", Base58Util.getInstance().encodeString(""));
        assertNull(Base58Util.getInstance().decodeString(null));
        assertEquals("", Base58Util.getInstance().decodeString(""));

        assertNull(Base58Util.getInstance().decodeChecked(null));
        assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().encodeChecked(0, null));
    }


    /**
     * Test some simple encodings and decodings.
     */
    @Test
    public void testSimple() {
        assertBase58("1", "r");
        assertBase58("12", "4k9");
        assertBase58("123", "HXRC");
        assertBase58("1234", "2FwFnT");
        assertBase58("12345", "6YvUFcg");
        assertBase58("DIES IST EIN TEST", "eDfPSuHZgYSkaexhCoEfEw5");
        assertBase58("hello world", "StV1DL6CwTryKyV");
        assertBase58("Hello World", "JxF12TrwUP45BMd");
        assertBase58("Zurich", "n3fAnNTy");
    }


    /**
     * Test the encoding of leading zero bytes.
     */
    @Test
    public void testLeadingZeros() {
        BigInteger bi = BigInteger.valueOf(3471844090L);
        assertEquals("16Ho7Hs", Base58Util.getInstance().encode(bi.toByteArray()));
        assertArrayEquals(bi.toByteArray(), Base58Util.getInstance().decode("16Ho7Hs"));

        assertEquals("1", Base58Util.getInstance().encode(new byte[1]));
        assertArrayEquals(new byte[1], Base58Util.getInstance().decode("1"));

        assertEquals("1111111", Base58Util.getInstance().encode(new byte[7]));
        assertArrayEquals(new byte[7], Base58Util.getInstance().decode("1111111"));
    }


    /**
     * Test that random byte arrays survive an encode and decode round trip.
     */
    @Test
    public void testRoundTrip() {
        Random random = new Random(58);
        for (int i = 0; i < 200; i++) {
            byte[] data = new byte[random.nextInt(64) + 1];
            random.nextBytes(data);
            if (i % 10 == 0) {
                data[0] = 0;
            }

            String encoded = Base58Util.getInstance().encode(data);
            assertNotNull(encoded);
            assertArrayEquals(data, Base58Util.getInstance().decode(encoded));
        }
    }


    /**
     * Test that UTF-8 is used for the string methods.
     */
    @Test
    public void testStringUtf8() {
        String encoded = Base58Util.getInstance().encodeString("Zürich");
        assertEquals(Base58Util.getInstance().encode("Zürich".getBytes(StandardCharsets.UTF_8)), encoded);
        assertEquals("Zürich", Base58Util.getInstance().decodeString(encoded));
    }


    /**
     * Test encode and decode checked.
     */
    @Test
    public void testEncodeAndDecodeChecked() {
        String encoded = Base58Util.getInstance().encodeChecked(128, "My Test".getBytes(StandardCharsets.UTF_8));
        assertEquals("3RRrVT1M9XR8pmQCa", encoded);
        assertEquals("My Test", new String(Base58Util.getInstance().decodeChecked(encoded), StandardCharsets.UTF_8));

        assertEquals("mfWxJ45yp2SFn7UciZyNpvDKrzbhyfKrY8", Base58Util.getInstance().encodeChecked(111, new byte[20]));
        assertEquals("5HpHagT65TZzG1PH3CSu63k8DbpvD8s5ip4nEB3kEsreAbuatmU", Base58Util.getInstance().encodeChecked(128, new byte[32]));

        assertNotNull(Base58Util.getInstance().decodeChecked("4stwEBjT6FYyVV"));
        assertNotNull(Base58Util.getInstance().decodeChecked("93VYUMzRG9DdbRP72uQXjaWibbQwygnvaCu9DumcqDjGybD864T"));

        String emptyPayload = Base58Util.getInstance().encodeChecked(0, new byte[0]);
        assertArrayEquals(new byte[0], Base58Util.getInstance().decodeChecked(emptyPayload));
    }


    /**
     * Test an invalid version for encode checked.
     */
    @Test
    public void testEncodeCheckedInvalidVersion() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().encodeChecked(256, new byte[1]));
        assertEquals("Invalid version 256, must be between 0 and 255!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().encodeChecked(-1, new byte[1]));
    }


    /**
     * Test decode of a character which is not in the alphabet.
     */
    @Test
    public void testDecodeInvalidCharacter() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decode("J0F12TrwUP45BMd"));
        assertEquals("Invalid base58 character at position 1!", e.getMessage());

        assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decodeChecked("J0F12TrwUP45BMd"));
        assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decode("Zürich"));
        assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decodeString("Zürich"));
    }


    /**
     * Test decode checked with an invalid checksum.
     */
    @Test
    public void testDecodeCheckedInvalidChecksum() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decodeChecked("4stwEBjT6FYyVW"));
        assertEquals("Invalid base58 checksum!", e.getMessage());
    }


    /**
     * Test decode checked with a too short input.
     */
    @Test
    public void testDecodeCheckedShortInput() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Base58Util.getInstance().decodeChecked("4s"));
        assertEquals("Invalid base58 checked input, too short: 1 bytes!", e.getMessage());
    }


    /**
     * Assert that the source is encoded to the expected result and decoded back to the source.
     *
     * @param source the source string
     * @param result the expected base58 encoded string
     */
    private void assertBase58(String source, String result) {
        String encoded = Base58Util.getInstance().encodeString(source);
        assertEquals(result, encoded);
        assertEquals(source, Base58Util.getInstance().decodeString(encoded));
    }
}

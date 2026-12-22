/*
 * StringUtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link StringUtil}.
 *  
 * @author patrick
 */
public class StringUtilTest {
    private static final String EMPTY_ARRAY_STRING = "[]";
    private static final String SLASH = "/";
    private static final String TIMEOUT = "timeout";
    private static final String GRINNING_FACE = new String(Character.toChars(0x1F600));
    private static final String BEAMING_FACE = new String(Character.toChars(0x1F601));
    private static final String NUMBERS = "12345678901234567890";
    private static final String A_SIMPLE_EXAMPLE = "a simple example";
    private static final String A_SIMPLE_EXAMPLE_CAMEL_CASE = "aSimpleExample";
    private static final String A_SIMPLE_EXAMPLE_SNAKE_CASE = "a_simple_example";
    private static final String A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE = "A_SIMPLE_EXAMPLE";
    
    private static final String THIS_IS_AN_EXAMPLE = "This is an example";
    private static final String THIS_IS_AN_EXAMPLE2 = "This.is.an.example";
    private static final String THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE = "This_is_an_example";
    private static final String THIS_IS_AN_EXAMPLE_CAMEL_CASE = "thisIsAnExample";
    private static final String THIS_IS_AN_EXAMPLE_SNAKE_CASE = "this_is_an_example";
    private static final String THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE = "THIS_IS_AN_EXAMPLE";
    private static final String THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE = "ThisIsAnExample";
    
    private static final String IS_IT_A_SIMPLE_EXAMPLE = "is it a simple example";
    private static final String IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE = "IS_IT_A_SIMPLE_EXAMPLE";

    
    /** 
     * Test
     * @throws Exception in case of error
     */
    @Test
    public void testReplace() {
        assertEquals("Z4567890Z4567890", "12345678901234567890".replace("123", "Z"));
        assertEquals("YYYYYYYYY", "ZZZZZZZZZ".replace("Z", "Y"));
        assertEquals("YYYYYYYYY", "ABABABABABABABABAB".replace("AB", "Y"));
        assertEquals("ABABABABABABABABAB", "BBBBBBBBB".replace("B", "AB"));
        assertEquals("\\.\\.\\.\\.", "....".replace(".", "\\."));
        assertEquals("AB\\.CD", "AB*CD".replace("*", "\\."));
    }

    
    /**
     * Test new string
     */
    @Test
    public void testNewString() {
        assertNull(StringUtil.getInstance().newString(null, 0));
        assertEquals("", StringUtil.getInstance().newString(' ', 0));
        assertEquals("", StringUtil.getInstance().newString(' ', -1));
        assertEquals("      ", StringUtil.getInstance().newString(' ', 6));
        
        assertNull(StringUtil.getInstance().newString(null, 0));
        assertEquals("", StringUtil.getInstance().newString("", 0));
        assertEquals("", StringUtil.getInstance().newString(" ", 0));
        assertEquals("", StringUtil.getInstance().newString(" ", -1));
        assertEquals("     ", StringUtil.getInstance().newString(" ", 5));
    }
    
    
    /**
     * Test the count ending character
     */
    @Test
    public void testCountCharacters() {
        char sep = '_';
        assertEquals(0, StringUtil.getInstance().countCharacters(null, sep));
        assertEquals(0, StringUtil.getInstance().countCharacters("", sep));
        assertEquals(0, StringUtil.getInstance().countCharacters(" ", sep));
        assertEquals(1, StringUtil.getInstance().countCharacters("_", sep));
        assertEquals(2, StringUtil.getInstance().countCharacters("__", sep));
        assertEquals(0, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk", sep));
        assertEquals(1, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk_", sep));
        assertEquals(2, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__", sep));
        assertEquals(3, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk___", sep));
        assertEquals(4, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk____", sep));
        assertEquals(5, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk_____", sep));
        assertEquals(6, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk______", sep));
        assertEquals(3, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__ _", sep));
        assertEquals(3, StringUtil.getInstance().countCharacters("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__A_", sep));
        assertEquals(1, StringUtil.getInstance().countCharacters("_dsdfjlsdhjhsdfjfhsdjkfhsdfhk", sep));
    }

    
    /**
     * Test the count ending character
     */
    @Test
    public void testCountEndingCharacter() {
        char sep = '_';
        assertEquals(0, StringUtil.getInstance().countEndingCharacter(null, sep));
        assertEquals(0, StringUtil.getInstance().countEndingCharacter("", sep));
        assertEquals(0, StringUtil.getInstance().countEndingCharacter(" ", sep));
        assertEquals(1, StringUtil.getInstance().countEndingCharacter("_", sep));
        assertEquals(2, StringUtil.getInstance().countEndingCharacter("__", sep));
        assertEquals(0, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk", sep));
        assertEquals(1, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk_", sep));
        assertEquals(2, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__", sep));
        assertEquals(3, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk___", sep));
        assertEquals(4, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk____", sep));
        assertEquals(5, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk_____", sep));
        assertEquals(6, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk______", sep));
        assertEquals(1, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__ _", sep));
        assertEquals(1, StringUtil.getInstance().countEndingCharacter("dsdfjlsdhjhsdfjfhsdjkfhsdfhk__A_", sep));
        assertEquals(0, StringUtil.getInstance().countEndingCharacter("_dsdfjlsdhjhsdfjfhsdjkfhsdfhk", sep));
    }
    
    
    /**
     * Test left trim
     */
    @Test
    public void testLeftTrim() {
        assertEquals(null, StringUtil.getInstance().trimLeft(null));
        assertEquals(null, StringUtil.getInstance().trimLeft(null, 'a'));
        assertEquals("", StringUtil.getInstance().trimLeft(""));
        assertEquals("", StringUtil.getInstance().trimLeft("", 'b'));
        assertEquals("y string ", StringUtil.getInstance().trimLeft("mmy string ", 'm'));
        assertEquals("mmy string ", StringUtil.getInstance().trimLeft(" mmy string ", ' '));
    }

    
    /**
     * Test left trim
     */
    @Test
    public void testRightTrim() {
        assertEquals(null, StringUtil.getInstance().trimRight(null));
        assertEquals(null, StringUtil.getInstance().trimRight(null, 'a'));
        assertEquals("", StringUtil.getInstance().trimRight(""));
        assertEquals("", StringUtil.getInstance().trimRight("", 'b'));
        assertEquals("mmy string", StringUtil.getInstance().trimRight("mmy string  ", ' '));
        assertEquals("  mmy string", StringUtil.getInstance().trimRight("  mmy string ", ' '));
    }

    
    /**
     * Test left trim
     */
    @Test
    public void testTrimLeftRight() {
        String subPath = "my/path";
        assertEquals(subPath, trimSlash(subPath));
        assertEquals(subPath, trimSlash("/" + subPath));
        assertEquals(subPath, trimSlash(subPath + "/"));
        assertEquals(subPath, trimSlash("/" + subPath + "/"));
        assertEquals(subPath, trimSlash("/////" + subPath));
        assertEquals(subPath, trimSlash(subPath + "////"));
        assertEquals(subPath, trimSlash("/////" + subPath + "////"));
    }

    /**
     * Trim slahes
     *
     * @param subPath the path
     * @return the trimmed path
     */
    String trimSlash(String subPath) {
        if (subPath == null) {
            return null;
        }
        
        return subPath.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    
    /**
     * Test 
     */
    @Test
    public void testWidth() {
        assertEquals("     ", StringUtil.getInstance().width(null, 5, ' ', true));
        assertEquals("     ", StringUtil.getInstance().width("", 5, ' ', true));
        assertEquals("     ", StringUtil.getInstance().width(null, 5));
        assertEquals("     ", StringUtil.getInstance().width("", 5));
        assertEquals("Test   ", StringUtil.getInstance().width("Test", 7));
    }
    
    
    /**
     * Test the split
     */
    @Test
    public void testSplitAsList() {
        assertNull(StringUtil.getInstance().splitAsList(null, null));
        assertEquals(EMPTY_ARRAY_STRING, StringUtil.getInstance().splitAsList("", null).toString());
        assertEquals(EMPTY_ARRAY_STRING, StringUtil.getInstance().splitAsList("", "").toString());
        assertNull(StringUtil.getInstance().splitAsList(null, ""));

        assertEquals("[1]", StringUtil.getInstance().splitAsList("1", "").toString());
        assertEquals("[1, 2, 3]", StringUtil.getInstance().splitAsList("123", "").toString());
        assertEquals("[1, 2, a]", StringUtil.getInstance().splitAsList("1/2/a", SLASH).toString());
        assertEquals("[1, 2, 3]", StringUtil.getInstance().splitAsList("1/@*2/@*3", "/@*").toString());
        assertEquals("[1]", StringUtil.getInstance().splitAsList("1", SLASH).toString());
        assertEquals("[1]", StringUtil.getInstance().splitAsList("1/", SLASH).toString());
        assertEquals("[1]", Arrays.asList("1".split(SLASH)).toString());
        assertEquals("[1]", Arrays.asList("1/".split(SLASH)).toString());
    }

    
    /**
     * Test the split with leading and double separators
     */
    @Test
    public void testSplitAsListLeadingSeparator() {
        assertEquals(Arrays.asList("", "a", "b"), StringUtil.getInstance().splitAsList("/a/b", SLASH));
        assertEquals(Arrays.asList("", "a", "..", "..", "etc"), StringUtil.getInstance().splitAsList("/a/../../etc", SLASH));
        assertEquals(Arrays.asList("a", "", "b"), StringUtil.getInstance().splitAsList("a//b", SLASH));
        assertEquals(Arrays.asList("", "1", "2"), StringUtil.getInstance().splitAsList("/@*1/@*2", "/@*"));
        assertEquals(Arrays.asList(""), StringUtil.getInstance().splitAsList(SLASH, SLASH));
        assertEquals(Arrays.asList(""), StringUtil.getInstance().splitAsList("", SLASH));
    }

    
    /**
     * Test the split
     */
    @Test
    public void testSplitAsArray() {
        assertNull(StringUtil.getInstance().splitAsArray(null, null));
        assertEquals(EMPTY_ARRAY_STRING, Arrays.asList(StringUtil.getInstance().splitAsArray("", null)).toString());
        assertEquals(EMPTY_ARRAY_STRING, Arrays.asList(StringUtil.getInstance().splitAsArray("", "")).toString());
        assertNull(StringUtil.getInstance().splitAsArray(null, ""));

        assertEquals("[1, 2, 3]", Arrays.asList(StringUtil.getInstance().splitAsArray("123", "")).toString());
        assertEquals("[1, 2, 3]", Arrays.asList(StringUtil.getInstance().splitAsArray("1/2/3", SLASH)).toString());
        assertEquals("[1, 2, 3]", Arrays.asList(StringUtil.getInstance().splitAsArray("1/@*2/@*3", "/@*")).toString());
    }

    
    /**
     * Test the split
     */
    @Test
    public void testSplitAsListByLength() {
        assertNull(StringUtil.getInstance().splitAsList(null, -1));
        assertNull(StringUtil.getInstance().splitAsList(null, 0));
        assertNull(StringUtil.getInstance().splitAsList(null, 1));
        assertEquals(EMPTY_ARRAY_STRING, StringUtil.getInstance().splitAsList("", -1).toString());
        assertEquals(EMPTY_ARRAY_STRING, StringUtil.getInstance().splitAsList("", 0).toString());
        assertEquals(EMPTY_ARRAY_STRING, StringUtil.getInstance().splitAsList("", 1).toString());

        assertEquals("[1, 2, 3, 4, 5, 6]", StringUtil.getInstance().splitAsList("123456", 1).toString());
        assertEquals("[12, 34, 56, 7]", StringUtil.getInstance().splitAsList("1234567", 2).toString());
        assertEquals("[123456]", StringUtil.getInstance().splitAsList("123456", 6).toString());
        assertEquals("[123456]", StringUtil.getInstance().splitAsList("123456", 7).toString());
    }

    
    /**
     * Test the split
     */
    @Test
    public void testSplitAsArrayByLength() {
        assertNull(StringUtil.getInstance().splitAsArray(null, -1));
        assertNull(StringUtil.getInstance().splitAsArray(null, 0));
        assertNull(StringUtil.getInstance().splitAsArray(null, 1));
        assertEquals(EMPTY_ARRAY_STRING, Arrays.asList(StringUtil.getInstance().splitAsArray("", -1)).toString());
        assertEquals(EMPTY_ARRAY_STRING, Arrays.asList(StringUtil.getInstance().splitAsArray("", 0)).toString());
        assertEquals(EMPTY_ARRAY_STRING, Arrays.asList(StringUtil.getInstance().splitAsArray("", 1)).toString());

        assertEquals("[1, 2, 3, 4, 5]", Arrays.asList(StringUtil.getInstance().splitAsArray("12345", 1)).toString());
        assertEquals("[12, 34, 5]", Arrays.asList(StringUtil.getInstance().splitAsArray("12345", 2)).toString());
        assertEquals("[12345]", Arrays.asList(StringUtil.getInstance().splitAsArray("12345", 5)).toString());
        assertEquals("[12345]", Arrays.asList(StringUtil.getInstance().splitAsArray("12345", 6)).toString());
    }

    
    /** 
     * Test
     * @throws Exception in case of error
     */
    @Test
    public void testCamelCase() throws Exception {
        assertEquals(null, StringUtil.getInstance().toCamelCase(null, false));
        assertEquals("", StringUtil.getInstance().toCamelCase("", false));
        assertEquals("", StringUtil.getInstance().toCamelCase("    ", false));
        
        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(A_SIMPLE_EXAMPLE, true));
        assertEquals("isItASimpleExample", StringUtil.getInstance().toCamelCase(IS_IT_A_SIMPLE_EXAMPLE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE2, true));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, true));
        assertEquals(NUMBERS, StringUtil.getInstance().toCamelCase(NUMBERS, true));

        assertEquals("ASimpleExample", StringUtil.getInstance().toCamelCase(A_SIMPLE_EXAMPLE, false));
        assertEquals("IsItASimpleExample", StringUtil.getInstance().toCamelCase(IS_IT_A_SIMPLE_EXAMPLE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE2, false));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, false));
        assertEquals(NUMBERS, StringUtil.getInstance().toCamelCase(NUMBERS, false));

        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, true));
        assertEquals("isItASimpleExample", StringUtil.getInstance().toCamelCase(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, true));
        assertEquals(NUMBERS, StringUtil.getInstance().toCamelCase(NUMBERS, true));

        assertEquals("ASimpleExample", StringUtil.getInstance().toCamelCase(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, false));
        assertEquals("IsItASimpleExample", StringUtil.getInstance().toCamelCase(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, StringUtil.getInstance().toCamelCase(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, false));
        assertEquals(NUMBERS, StringUtil.getInstance().toCamelCase(NUMBERS, false));
        
        assertEquals("MySimpleExample", StringUtil.getInstance().toCamelCase("my simple example", false));
        assertEquals("mySimpleExample", StringUtil.getInstance().toCamelCase("my simple example", true));
        assertEquals("ASimpleExample", StringUtil.getInstance().toCamelCase("a simple example", false));
        assertEquals("aSimpleExample", StringUtil.getInstance().toCamelCase("a simple example", true));
        assertEquals("MySimpleExample", StringUtil.getInstance().toCamelCase("My Simple example", false));
        assertEquals("mySimpleExample", StringUtil.getInstance().toCamelCase("My Simple example", true));
        assertEquals("ASimpleExample", StringUtil.getInstance().toCamelCase("A Simple example", false));
        assertEquals("aSimpleExample", StringUtil.getInstance().toCamelCase("A Simple example", true));
        
        String testString = "This is a very interesting case with a full Roundtrip";
        assertEquals("thisIsAVeryInterestingCaseWithAFullRoundtrip", StringUtil.getInstance().toCamelCase(testString, true));
        assertEquals("ThisIsAVeryInterestingCaseWithAFullRoundtrip", StringUtil.getInstance().toCamelCase(testString, false));
        assertEquals("this_is_a_very_interesting_case_with_a_full_roundtrip", StringUtil.getInstance().fromCamelCaseToSnakeCase("thisIsAVeryInterestingCaseWithAFullRoundtrip", true));
        assertEquals("THIS_IS_A_VERY_INTERESTING_CASE_WITH_A_FULL_ROUNDTRIP", StringUtil.getInstance().fromCamelCaseToSnakeCase("thisIsAVeryInterestingCaseWithAFullRoundtrip", false));
        assertEquals("This_is_a_very_interesting_case_with_a_full_Roundtrip", StringUtil.getInstance().toSnakeCase(testString));

        assertEquals("thisIsAVeryInterestingCaseWithAFullRoundtrip", StringUtil.getInstance().toCamelCase("this_is_a_very_interesting_case_with_a_full_roundtrip", true));
        assertEquals("ThisIsAVeryInterestingCaseWithAFullRoundtrip", StringUtil.getInstance().toCamelCase("this_is_a_very_interesting_case_with_a_full_roundtrip", false));
        assertEquals("ThisIsAVeryInterestingCaseWithAFullRoundtrip", StringUtil.getInstance().toCamelCase(testString, false));

        // to camel case == to snake -> to camel
        assertEquals(StringUtil.getInstance().toCamelCase(testString, false /* startWithLowerCase */), 
                     StringUtil.getInstance().toCamelCase(StringUtil.getInstance().toSnakeCase(testString), false));
        assertEquals(StringUtil.getInstance().toCamelCase(testString, true /* startWithLowerCase */), 
                     StringUtil.getInstance().toCamelCase(StringUtil.getInstance().toSnakeCase(testString), true));

        // to snake case == to camel -> to snake
        assertEquals(StringUtil.getInstance().fromCamelCaseToSnakeCase(StringUtil.getInstance().toCamelCase(testString, false), true),
                     StringUtil.getInstance().toSnakeCase(testString).toLowerCase());
        assertEquals(StringUtil.getInstance().fromCamelCaseToSnakeCase(StringUtil.getInstance().toCamelCase(testString, false), false),
                     StringUtil.getInstance().toSnakeCase(testString).toUpperCase());
    }

    
    /** 
     * Test
     * @throws Exception in case of error
     */
    @Test
    public void testSnakeCase() throws Exception {
        assertEquals(null, StringUtil.getInstance().toSnakeCase(null));
        assertEquals("", StringUtil.getInstance().toSnakeCase(""));
        assertEquals("", StringUtil.getInstance().toSnakeCase("    "));

        assertEquals(A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().toSnakeCase(A_SIMPLE_EXAMPLE));
        assertEquals("is_it_a_simple_example", StringUtil.getInstance().toSnakeCase(IS_IT_A_SIMPLE_EXAMPLE));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE2));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE));
        assertEquals(NUMBERS, StringUtil.getInstance().toSnakeCase(NUMBERS));

        assertEquals(A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().toSnakeCase(A_SIMPLE_EXAMPLE));
        assertEquals("is_it_a_simple_example", StringUtil.getInstance().toSnakeCase(IS_IT_A_SIMPLE_EXAMPLE));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE2));
        assertEquals(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE));
        assertEquals(NUMBERS, StringUtil.getInstance().toSnakeCase(NUMBERS));

        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, StringUtil.getInstance().toSnakeCase(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE));
        assertEquals(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().toSnakeCase(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE));
        assertEquals(NUMBERS, StringUtil.getInstance().toSnakeCase(NUMBERS));

        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, StringUtil.getInstance().toSnakeCase(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE));
        assertEquals(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().toSnakeCase(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().toSnakeCase(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE));
        assertEquals(NUMBERS, StringUtil.getInstance().toSnakeCase(NUMBERS));
    }

    
    /** 
     * Test camel and snake case with consecutive separators
     */
    @Test
    public void testConsecutiveSeparators() {
        assertEquals("fooBar", StringUtil.getInstance().toCamelCase("FOO__BAR", true));
        assertEquals("FooBar", StringUtil.getInstance().toCamelCase("FOO__BAR", false));
        assertEquals("fooBarBaz", StringUtil.getInstance().toCamelCase("foo. bar__baz", true));
        assertEquals("fooBar", StringUtil.getInstance().toCamelCase("_foo_bar", true));
        assertEquals("FOO_BAR", StringUtil.getInstance().toSnakeCase("FOO__BAR"));
        assertEquals("my_simple_example", StringUtil.getInstance().toSnakeCase("my  simple . example"));
        assertEquals("foo", StringUtil.getInstance().toSnakeCase("_foo_"));
    }

    // toCaml -> aSimple
    // toSnake > a_simple
    // fromCam > aSimple -> a_simple
    /** 
     * Test
     * @throws Exception in case of error
     */
    @Test
    public void testFromCamelCaseToSnakeCase() throws Exception {
        assertEquals(null, StringUtil.getInstance().fromCamelCaseToSnakeCase(null, true));
        assertEquals("", StringUtil.getInstance().fromCamelCaseToSnakeCase("", true));
        assertEquals("", StringUtil.getInstance().fromCamelCaseToSnakeCase("    ", true));

        assertEquals(A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(A_SIMPLE_EXAMPLE_CAMEL_CASE, true));
        assertEquals("is_it_a_simple_example", StringUtil.getInstance().fromCamelCaseToSnakeCase("isItASimpleExample", true));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_CASE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, true));
        assertEquals(NUMBERS, StringUtil.getInstance().fromCamelCaseToSnakeCase(NUMBERS, true));

        assertEquals(A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(A_SIMPLE_EXAMPLE, true));
        assertEquals("is_it_a_simple_example", StringUtil.getInstance().fromCamelCaseToSnakeCase(IS_IT_A_SIMPLE_EXAMPLE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE, true));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE2, true));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, true));
        assertEquals(NUMBERS, StringUtil.getInstance().fromCamelCaseToSnakeCase(NUMBERS, true));

        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(A_SIMPLE_EXAMPLE_CAMEL_CASE, false));
        assertEquals("IS_IT_A_SIMPLE_EXAMPLE", StringUtil.getInstance().fromCamelCaseToSnakeCase("isItASimpleExample", false));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_CASE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_CASE_START_UPPERCASE, false));
        assertEquals(NUMBERS, StringUtil.getInstance().fromCamelCaseToSnakeCase(NUMBERS, false));

        assertEquals(A_SIMPLE_EXAMPLE_CAMEL_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(A_SIMPLE_EXAMPLE, false));
        assertEquals(IS_IT_A_SIMPLE_EXAMPLE_SNAKE_CASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(IS_IT_A_SIMPLE_EXAMPLE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE, false));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE2, false));
        assertEquals(THIS_IS_AN_EXAMPLE_SNAKE_AND_UPPERCASE, StringUtil.getInstance().fromCamelCaseToSnakeCase(THIS_IS_AN_EXAMPLE_CAMEL_AND_MIXEDCASE, false));
        assertEquals(NUMBERS, StringUtil.getInstance().fromCamelCaseToSnakeCase(NUMBERS, false));

        assertEquals("THIS_IS_AN_EXAMPLE_", StringUtil.getInstance().fromCamelCaseToSnakeCase("This.is.an.example.", false));
        assertEquals("THIS_IS_AN_EXAMPLE_", StringUtil.getInstance().fromCamelCaseToSnakeCase("This.is.an.example.  ", false));
    }


    /**
     * Only an upper case letter starts a new word and separators are never doubled
     */
    @Test
    public void testFromCamelCaseToSnakeCaseSeparators() {
        assertEquals("foo_bar", StringUtil.getInstance().fromCamelCaseToSnakeCase("foo Bar", true));
        assertEquals("my_var", StringUtil.getInstance().fromCamelCaseToSnakeCase("my_Var", true));
        assertEquals("MY_VAR", StringUtil.getInstance().fromCamelCaseToSnakeCase("my_Var", false));
        assertEquals("foo_bar", StringUtil.getInstance().fromCamelCaseToSnakeCase("foo. Bar", true));
        assertEquals("version2_beta", StringUtil.getInstance().fromCamelCaseToSnakeCase("version2Beta", true));
        assertEquals("日本語", StringUtil.getInstance().fromCamelCaseToSnakeCase("日本語", true)); // Japanese, no case
    }
    
    
    /**
     * Test to string methods
     */
    @Test
    public void testToString() {
        assertNull(StringUtil.getInstance().toString((String[])null));
        assertNull(StringUtil.getInstance().toString((Object[])null));
        assertEquals("", StringUtil.getInstance().toString(new String[] {}));
        assertEquals("A B", StringUtil.getInstance().toString(new String[] {"A", "B"}));
        assertEquals("A,B", StringUtil.getInstance().toString(new String[] {"A", "B"}, ","));
        
        assertEquals("", StringUtil.getInstance().toString(new Object[] {}));
        assertEquals("A, B", StringUtil.getInstance().toString(new Object[] {"A", "B"}));
        assertEquals("A:B", StringUtil.getInstance().toString(new Object[] {"A", "B"}, ":"));

        assertEquals("A2:01", StringUtil.getInstance().toString(new byte[] {(byte)0xA2, (byte)0x01 }));
        
    }


    /**
     * Test new string builder with zero or negative repetitions
     */
    @Test
    public void testNewStringBuilderNotPositive() {
        assertEquals("", StringUtil.getInstance().newStringBuilder("ab", -1).toString());
        assertEquals("", StringUtil.getInstance().newStringBuilder("ab", 0).toString());
        assertEquals("abab", StringUtil.getInstance().newStringBuilder("ab", 2).toString());
    }


    /**
     * Test the bounds check of the byte array to string conversion
     */
    @Test
    public void testByteArrayToStringBounds() {
        byte[] b = new byte[] {1, 2, 3};
        assertEquals("02:03", StringUtil.getInstance().toString(b, 1, 2));
        assertEquals("", StringUtil.getInstance().toString(b, 3, 0));
        assertThrows(IllegalArgumentException.class, () -> StringUtil.getInstance().toString(b, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> StringUtil.getInstance().toString(b, 1, 3));
        assertThrows(IllegalArgumentException.class, () -> StringUtil.getInstance().toString(b, 0, -1));
    }

    /**
     * The split list can always be modified
     */
    @Test
    public void testSplitAsListByLengthIsModifiable() {
        List<String> shortList = StringUtil.getInstance().splitAsList("abc", 5);
        shortList.add("x");
        assertEquals(2, shortList.size());

        List<String> longList = StringUtil.getInstance().splitAsList("abcdef", 2);
        longList.add("x");
        assertEquals(4, longList.size());
    }


    /**
     * The case conversion does not depend on the default locale
     */
    @Test
    public void testCaseConversionTurkishLocale() {
        Locale defaultLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"));
            assertEquals("Id", StringUtil.getInstance().changeFirstLetterToUpperCase("id"));
            assertEquals("iD", StringUtil.getInstance().changeFirstLetterToLowerCase("ID"));
            assertEquals("idName", StringUtil.getInstance().toCamelCase("ID_NAME", true));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }


    /**
     * Test new string builder with a character does not overflow
     */
    @Test
    public void testNewStringBuilderCharTooLarge() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.getInstance().newStringBuilder('a', Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> StringUtil.getInstance().newString('a', Integer.MAX_VALUE));
        assertEquals("aaa", StringUtil.getInstance().newStringBuilder('a', 3).toString());
    }


    /**
     * Test the Levenshtein distance.
     */
    @Test
    public void testLevenshteinDistance() {
        assertEquals(2, StringUtil.getInstance().levenshteinDistance("Meier", "Mayer"));
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("Meier", "Meyer"));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance("kitten", "sitting"));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance("sitting", "kitten"));
        assertEquals(0, StringUtil.getInstance().levenshteinDistance("same", "same"));
        assertEquals(4, StringUtil.getInstance().levenshteinDistance("abcd", "wxyz"));
    }


    /**
     * Test the Levenshtein distance with null and empty strings: null is treated as empty string.
     */
    @Test
    public void testLevenshteinDistanceNullAndEmpty() {
        assertEquals(0, StringUtil.getInstance().levenshteinDistance(null, null));
        assertEquals(0, StringUtil.getInstance().levenshteinDistance(null, ""));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance(null, "abc"));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance("abc", null));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance("", "abc"));
        assertEquals(3, StringUtil.getInstance().levenshteinDistance("abc", ""));
    }


    /**
     * Test the Levenshtein distance with ignore case.
     */
    @Test
    public void testLevenshteinDistanceIgnoreCase() {
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("Meier", "meier"));
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("Meier", "meier", false));
        assertEquals(0, StringUtil.getInstance().levenshteinDistance("Meier", "meier", true));
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("MEIER", "meyer", true));
        assertEquals(0, StringUtil.getInstance().levenshteinDistance("Zürich", "ZÜRICH", true));
    }


    /**
     * Test the Levenshtein distance counts Unicode code points and not UTF-16 chars.
     */
    @Test
    public void testLevenshteinDistanceCodePoints() {
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("z" + GRINNING_FACE, "z" + BEAMING_FACE));
        assertEquals(1, StringUtil.getInstance().levenshteinDistance("z", "z" + GRINNING_FACE));
        assertEquals(2, StringUtil.getInstance().levenshteinDistance("", GRINNING_FACE + BEAMING_FACE));
    }


    /**
     * Test find similar.
     */
    @Test
    public void testFindSimilar() {
        List<String> candidates = Arrays.asList(TIMEOUT, "timeOut", "retries", "time", null, "timeouts", "host");
        assertEquals(Arrays.asList(TIMEOUT, "timeOut", "time", "timeouts"), StringUtil.getInstance().findSimilar("timeot", candidates, 2, false));
        assertEquals(Arrays.asList(TIMEOUT, "timeOut", "time", "timeouts"), StringUtil.getInstance().findSimilar("timeot", candidates, 2, true));
        assertEquals(Arrays.asList(TIMEOUT), StringUtil.getInstance().findSimilar("timeot", candidates, 1, false));
        assertEquals(Arrays.asList(TIMEOUT, "timeOut"), StringUtil.getInstance().findSimilar("timeot", candidates, 1, true));
        assertEquals(Arrays.asList(), StringUtil.getInstance().findSimilar("xyz", candidates, 1, true));
        assertEquals(Arrays.asList(), StringUtil.getInstance().findSimilar(TIMEOUT, candidates, -1, true));
        assertEquals(Arrays.asList(), StringUtil.getInstance().findSimilar(null, candidates, 2, true));
        assertEquals(Arrays.asList(), StringUtil.getInstance().findSimilar("timeot", null, 2, true));
    }


    /**
     * Test find similar with candidates of a different length: the length is the number of code points and the maximum
     * distance is inclusive.
     */
    @Test
    public void testFindSimilarLength() {
        // each emoji is one code point, but two characters
        String twoFaces = GRINNING_FACE + BEAMING_FACE;
        List<String> candidates = Arrays.asList("", "Q", GRINNING_FACE, twoFaces, twoFaces + GRINNING_FACE, twoFaces + twoFaces);
        assertEquals(Arrays.asList(twoFaces), StringUtil.getInstance().findSimilar(twoFaces, candidates, 0, true));
        assertEquals(Arrays.asList(twoFaces, GRINNING_FACE, twoFaces + GRINNING_FACE), StringUtil.getInstance().findSimilar(twoFaces, candidates, 1, true));
        assertEquals(Arrays.asList(twoFaces, GRINNING_FACE, twoFaces + GRINNING_FACE, "", "Q", twoFaces + twoFaces),
                     StringUtil.getInstance().findSimilar(twoFaces, candidates, 2, true));

        // the upper case of the sharp s has two characters, it is compared as one code point
        assertEquals(Arrays.asList("STRASSE"), StringUtil.getInstance().findSimilar("straße", Arrays.asList("STRASSE", "STRASSEN"), 2, true));
    }


    /**
     * Test that find similar with a very long input ignores the short candidates and still finds a similar long candidate.
     */
    @Test
    public void testFindSimilarLongInput() {
        String input = StringUtil.getInstance().newString('x', 2000);
        List<String> candidates = Arrays.asList(TIMEOUT, input + "y", SLASH, input);
        assertEquals(Arrays.asList(input, input + "y"), StringUtil.getInstance().findSimilar(input, candidates, 2, false));
    }
}

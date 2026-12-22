/*
 * SemanticVersionTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.version;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Test the {@link SemanticVersion}.
 *  
 * @author patrick
 */
public class SemanticVersionTest extends AbstractVersionTest {
    private static final Logger LOG = LoggerFactory.getLogger(SemanticVersionTest.class);
    private static final String T1 = "1";
    private static final String T2 = "2";
    private static final String T3 = "3";
    private static final String V1_0_0 = "1.0.0";
    private static final String V1_0_0_01 = "1.0.0-01";
    private static final String V1_0_0_ALPHA = "1.0.0-alpha";
    private static final String V2_0_0 = "2.0.0";
    private static final String V1_2_0 = "1.2.0";
    private static final String V1_2 = "1.2";
    private static final String V1_0_0_ALPHA_1 = "1.0.0-alpha.1";
    private static final String V1_0_0_ALPHA_BETA = "1.0.0-alpha.beta";
    private static final String V1_0_0_BETA = "1.0.0-beta";
    private static final String V1_0_0_BETA_2 = "1.0.0-beta.2";
    private static final String V1_0_0_BETA_11 = "1.0.0-beta.11";
    private static final String V1_0_0_RC_1 = "1.0.0-rc.1";
    private static final String V1_2_3 = "1.2.3";
    private static final String SHA_0NSFGKJKJSDF = "sha.0nsfgkjkjsdf";
    private static final String BETA = "beta";
    private static final String ELEVEN = "11";
    private static final String V1_2_3_BUILD_5 = "1.2.3+build.5";

    
    /**
     * Test
     */
    @Test
    public void constructor_with_empty_build_fails() {
        IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            new SemanticVersion("1.0.0+");
        });
        Assertions.assertEquals("Invalid version (build cannot be empty):1.0.0+", thrown.getMessage());
    }

    
    /**
     * Test the default constuctor
     */
    @Test
    public void default_constructor_test_full_version() {
        String versionStr = "1.2.3-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion version = new SemanticVersion(versionStr);
        assertIsVersion(version, versionStr, 1, 2, 3, new String[]{BETA, ELEVEN }, SHA_0NSFGKJKJSDF);
    }

    
    /**
     * Test
     */
    @Test
    public void default_constructor_test_only_major_and_minor() {
        IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            new SemanticVersion("1.2-beta.11+sha.0nsfgkjkjsdf");
        });
        Assertions.assertEquals("Invalid version (no patch version):1.2-beta.11+sha.0nsfgkjkjsdf", thrown.getMessage());
    }


    /**
     * Test
     */
    @Test
    public void default_constructor_test_only_major() {
        IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            new SemanticVersion("1-beta.11+sha.0nsfgkjkjsdf");
        });
        Assertions.assertEquals("Invalid version (no minor version):1-beta.11+sha.0nsfgkjkjsdf", thrown.getMessage());
    }
    
    
    /**
     * Test
     */
    @Test 
    public void npm_constructor_test_full_version() {
        String versionStr = "1.2.3-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion version = new SemanticVersion(versionStr, VersionType.NPM);
        assertIsVersion(version, versionStr, 1, 2, 3, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }

    
    /**
     * Test
     */
    @Test public void npm_constructor_test_only_major_and_minor() {
        String versionStr = "1.2-beta.11+sha.0nsfgkjkjsdf"; 
        SemanticVersion version = new SemanticVersion(versionStr, VersionType.NPM);
        assertIsVersion(version, versionStr, 1, 2, null, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }
    
    
    /**
     * Test
     */
    @Test public void npm_constructor_test_only_major() {
        String versionStr = "1-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion version = new SemanticVersion(versionStr, VersionType.NPM);
        assertIsVersion(version, versionStr, 1, null, null, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }

    
    /**
     * Test
     */
    @Test public void npm_constructor_with_leading_v() {
        SemanticVersion version = new SemanticVersion("v1.2.3-beta.11+sha.0nsfgkjkjsdf", VersionType.NPM);
        assertIsVersion(version, "1.2.3-beta.11+sha.0nsfgkjkjsdf", 1, 2, 3, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    
        String versionStr = "v 1.2.3-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion versionWithSpace = new SemanticVersion(versionStr, VersionType.NPM);
        assertIsVersion(versionWithSpace, versionStr.replace('v', ' ').trim(), 1, 2, 3, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }
    
    
    /**
     * Test
     */
    @Test
    public void loose_constructor_test_only_major_and_minor() {
        String versionStr = "1.2-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion version = new SemanticVersion(versionStr, VersionType.LOOSE);
        assertIsVersion(version, versionStr, 1, 2, null, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }

    
    /**
     * Test
     */
    @Test
    public void loose_constructor_test_only_major() {
        String versionStr = "1-beta.11+sha.0nsfgkjkjsdf";
        SemanticVersion version = new SemanticVersion(versionStr, VersionType.LOOSE);
        assertIsVersion(version, versionStr, 1, null, null, new String[]{BETA, ELEVEN}, SHA_0NSFGKJKJSDF);
    }
    
    
    /**
     * Test
     */
    @Test public void default_constructor_test_myltiple_hyphen_signs() {
        String versionStr = "1.2.3-beta.1-1.ab-c+sha.0nsfgkjkjs-df";
        SemanticVersion version = new SemanticVersion(versionStr);
        assertIsVersion(version, versionStr, 1, 2, 3, new String[]{BETA, "1-1", "ab-c"}, "sha.0nsfgkjkjs-df");
    }
    
    
    /**
     * Test
     */
    @Test
    public void isGreaterThan_test() {
        // 1.0.0-alpha < 1.0.0-alpha.1 < 1.0.0-alpha.beta < 1.0.0-beta < 1.0.0-beta.2 < 1.0.0-beta.11 < 1.0.0-rc.1 < 1.0.0
    
        assertTrue(new SemanticVersion(V1_0_0_ALPHA_1).isGreaterThan(V1_0_0_ALPHA));
        assertTrue(new SemanticVersion(V1_0_0_ALPHA_BETA).isGreaterThan(V1_0_0_ALPHA_1));
        assertTrue(new SemanticVersion(V1_0_0_BETA).isGreaterThan(V1_0_0_ALPHA_BETA));
        assertTrue(new SemanticVersion(V1_0_0_BETA_2).isGreaterThan(V1_0_0_BETA));
        assertTrue(new SemanticVersion(V1_0_0_BETA_11).isGreaterThan(V1_0_0_BETA_2));
        assertTrue(new SemanticVersion(V1_0_0_RC_1).isGreaterThan(V1_0_0_BETA_11));
        assertTrue(new SemanticVersion(V1_0_0).isGreaterThan(V1_0_0_RC_1));
    
    
        assertFalse(new SemanticVersion(V1_0_0_ALPHA).isGreaterThan(V1_0_0_ALPHA_1));
        assertFalse(new SemanticVersion(V1_0_0_ALPHA_1).isGreaterThan(V1_0_0_ALPHA_BETA));
        assertFalse(new SemanticVersion(V1_0_0_ALPHA_BETA).isGreaterThan(V1_0_0_BETA));
        assertFalse(new SemanticVersion(V1_0_0_BETA).isGreaterThan(V1_0_0_BETA_2));
        assertFalse(new SemanticVersion(V1_0_0_BETA_2).isGreaterThan(V1_0_0_BETA_11));
        assertFalse(new SemanticVersion(V1_0_0_BETA_11).isGreaterThan(V1_0_0_RC_1));
        assertFalse(new SemanticVersion(V1_0_0_RC_1).isGreaterThan(V1_0_0));
    
        assertFalse(new SemanticVersion(V1_0_0).isGreaterThan(V1_0_0));
        assertFalse(new SemanticVersion("1.0.0-alpha.12").isGreaterThan("1.0.0-alpha.12"));
    
        assertFalse(new SemanticVersion("0.0.1").isGreaterThan("5.0.0"));
        assertFalse(new SemanticVersion("1.0.0-alpha.12.ab-c").isGreaterThan("1.0.0-alpha.12.ab-c"));
    }
    
    
    /**
     * Test
     */
    @Test
    public void isLowerThan_test() {
        // 1.0.0-alpha < 1.0.0-alpha.1 < 1.0.0-alpha.beta < 1.0.0-beta < 1.0.0-beta.2 < 1.0.0-beta.11 < 1.0.0-rc.1 < 1.0.0
    
        assertFalse(new SemanticVersion(V1_0_0_ALPHA_1).isLowerThan(V1_0_0_ALPHA));
        assertFalse(new SemanticVersion(V1_0_0_ALPHA_BETA).isLowerThan(V1_0_0_ALPHA_1));
        assertFalse(new SemanticVersion(V1_0_0_BETA).isLowerThan(V1_0_0_ALPHA_BETA));
        assertFalse(new SemanticVersion(V1_0_0_BETA_2).isLowerThan(V1_0_0_BETA));
        assertFalse(new SemanticVersion(V1_0_0_BETA_11).isLowerThan(V1_0_0_BETA_2));
        assertFalse(new SemanticVersion(V1_0_0_RC_1).isLowerThan(V1_0_0_BETA_11));
        assertFalse(new SemanticVersion(V1_0_0).isLowerThan(V1_0_0_RC_1));
    
        assertTrue(new SemanticVersion(V1_0_0_ALPHA).isLowerThan(V1_0_0_ALPHA_1));
        assertTrue(new SemanticVersion(V1_0_0_ALPHA_1).isLowerThan(V1_0_0_ALPHA_BETA));
        assertTrue(new SemanticVersion(V1_0_0_ALPHA_BETA).isLowerThan(V1_0_0_BETA));
        assertTrue(new SemanticVersion(V1_0_0_BETA).isLowerThan(V1_0_0_BETA_2));
        assertTrue(new SemanticVersion(V1_0_0_BETA_2).isLowerThan(V1_0_0_BETA_11));
        assertTrue(new SemanticVersion(V1_0_0_BETA_11).isLowerThan(V1_0_0_RC_1));
        assertTrue(new SemanticVersion(V1_0_0_RC_1).isLowerThan(V1_0_0));
    
        assertFalse(new SemanticVersion(V1_0_0).isLowerThan(V1_0_0));
        assertFalse(new SemanticVersion("1.0.0-alpha.12").isLowerThan("1.0.0-alpha.12"));
        assertFalse(new SemanticVersion("1.0.0-alpha.12.x-yz").isLowerThan("1.0.0-alpha.12.x-yz"));
    }
    
    
    /**
     * Test
     */
    @Test
    public void isEquivalentTo_isEqualTo_and_build() {
        SemanticVersion version = new SemanticVersion("1.0.0+ksadhjgksdhgksdhgfj");
        String version2 = "1.0.0+sdgfsdgsdhsdfgdsfgf";
        assertFalse(version.isEqualTo(version2));
        assertTrue(version.isEquivalentTo(version2));
    }
    

    /**
     * Test
     */
    @Test
    public void withIncMajor_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+SHA123456789");
        assertTrue(version.withIncrementMajor(2).isEqualTo("3.2.3-Beta.4+SHA123456789"));
    }

    
    /**
     * Test
     */
    @Test
    public void withIncMinor_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+SHA123456789");
        assertTrue(version.withIncrementMinor(2).isEqualTo("1.4.3-Beta.4+SHA123456789"));
    }

    
    /**
     * Test
     */
    @Test
    public void withIncPatch_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+SHA123456789");
        assertTrue(version.withIncrementPatch(2).isEqualTo("1.2.5-Beta.4+SHA123456789"));
    }
    

    /**
     * Test
     */
    @Test
    public void withClearedSuffix_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+SHA123456789");
        assertTrue(version.withClearedSuffix().isEqualTo("1.2.3+SHA123456789"));
    }

    
    /**
     * Test
     */
    @Test
    public void withClearedBuild_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+sha123456789");
        assertTrue(version.withClearedBuild().isEqualTo("1.2.3-Beta.4"));
    }

    
    /**
     * Test
     */
    @Test
    public void withClearedBuild_test_multiple_hyphen_signs() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4-test+sha12345-6789");
        assertTrue(version.withClearedBuild().isEqualTo("1.2.3-Beta.4-test"));
    }

    
    /**
     * Test
     */
    @Test
    public void withClearedSuffixAndBuild_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-Beta.4+SHA123456789");
        assertTrue(version.withClearedSuffixAndBuild().isEqualTo(V1_2_3));
    }
    
    
    /**
     * Test
     */
    @Test
    public void withSuffix_test_change_suffix() {
        SemanticVersion version = new SemanticVersion("1.2.3-Alpha.4+SHA123456789");
        SemanticVersion result = version.withSuffix("Beta.1");
    
        assertEquals("1.2.3-Beta.1+SHA123456789", result.toString());
        assertEquals(Arrays.asList("Beta", T1), result.getSuffixTokens());
    }
    

    /**
     * Test
     */
    @Test
    public void withSuffix_test_add_suffix() {
        SemanticVersion version = new SemanticVersion("1.2.3+SHA123456789");
        SemanticVersion result = version.withSuffix("Beta.1");
    
        assertEquals("1.2.3-Beta.1+SHA123456789", result.toString());
        assertEquals(Arrays.asList("Beta", T1), result.getSuffixTokens());
    }
    

    /**
     * Test
     */
    @Test
    public void withBuild_test_change_build() {
        SemanticVersion version = new SemanticVersion("1.2.3-Alpha.4+SHA123456789");
        SemanticVersion result = version.withBuild("SHA987654321");
    
        assertEquals("1.2.3-Alpha.4+SHA987654321", result.toString());
        assertEquals("SHA987654321", result.getBuild());
    }

    
    /**
     * Test
     */
    @Test
    public void withBuild_test_add_build() {
        SemanticVersion version = new SemanticVersion("1.2.3-Alpha.4");
        SemanticVersion result = version.withBuild("SHA987654321");
    
        assertEquals("1.2.3-Alpha.4+SHA987654321", result.toString());
        assertEquals("SHA987654321", result.getBuild());
    }
    
    
    /**
     * Test
     */
    @Test
    public void nextMajor_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-beta.4+sha123456789");
        version.nextMajor().isEqualTo(V2_0_0);
    }

    
    /**
     * Test
     */
    @Test
    public void nextMinor_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-beta.4+sha123456789");
        version.nextMinor().isEqualTo("1.3.0");
    }

    
    /**
     * Test
     */
    @Test
    public void nextPatch_test() {
        SemanticVersion version = new SemanticVersion("1.2.3-beta.4+sha123456789");
        version.nextPatch().isEqualTo("1.2.4");
    }
    

    /**
     * Test
     */
    @Test
    public void toStrict_test() {
        String[][] versionGroups = new String[][]{
            new String[]{"3.0.0-beta.4+sha123456789", "3.0-beta.4+sha123456789", "3-beta.4+sha123456789"},
            new String[]{"3.0.0+sha123456789", "3.0+sha123456789", "3+sha123456789"},
            new String[]{"3.0.0-beta.4", "3.0-beta.4", "3-beta.4"},
            new String[]{"3.0.0", "3.0", "3"},
        };
    
        VersionType[] types = new VersionType[] {VersionType.NPM, VersionType.IVY, VersionType.LOOSE };
        for (String[] versions : versionGroups) {
            SemanticVersion strict = new SemanticVersion(versions[0]);
            assertEquals(strict, strict.toStrict());
            for (VersionType type : types) {
                for (String version : versions) {
                    SemanticVersion sem = new SemanticVersion(version, type);
                    assertEquals(strict, sem.toStrict());
                }
            }
        }
    }
    
    
    /**
     * Test
     */
    @Test
    public void diff() {
        SemanticVersion version = new SemanticVersion("1.2.3-beta.4+sha899d8g79f87");
        assertEquals(VersionDiff.NONE, version.diff("1.2.3-beta.4+sha899d8g79f87"));
        assertEquals(VersionDiff.MAJOR, version.diff("2.3.4-alpha.5+sha32iddfu987"));
        assertEquals(VersionDiff.MINOR, version.diff("1.3.4-alpha.5+sha32iddfu987"));
        assertEquals(VersionDiff.PATCH, version.diff("1.2.4-alpha.5+sha32iddfu987"));
        assertEquals(VersionDiff.SUFFIX, version.diff("1.2.3-alpha.4+sha32iddfu987"));
        assertEquals(VersionDiff.SUFFIX, version.diff("1.2.3-beta.5+sha32iddfu987"));
        assertEquals(VersionDiff.BUILD, version.diff("1.2.3-beta.4+sha32iddfu987"));
        assertEquals(VersionDiff.BUILD, version.diff("1.2.3-beta.4+sha899-d8g79f87"));
    }
    
    
    /**
     * Test
     */
    @Test
    public void compareTo_test() {
        // GIVEN
        SemanticVersion[] array = new SemanticVersion[] {new SemanticVersion(V1_2_3), new SemanticVersion("1.2.3-rc3"), new SemanticVersion("1.2.3-rc2"),
                                                         new SemanticVersion("1.2.3-rc1"), new SemanticVersion("1.2.2"), new SemanticVersion("1.2.2-rc2"),
                                                         new SemanticVersion("1.2.2-rc1"), new SemanticVersion(V1_2_0) };
        int len = array.length;
        List<SemanticVersion> list = new ArrayList<SemanticVersion>(len);
        Collections.addAll(list, array);
    
        // WHEN
        Collections.sort(list);
    
        // THEN
        for (int i = 0; i < list.size(); i++) {
            assertEquals(array[len - 1 - i], list.get(i));
        }
    }

    
    /**
     * Test
     */
    @Test
    public void compareTo_without_path_or_minor() {
        assertTrue(new SemanticVersion(V1_2_3,VersionType.LOOSE).isGreaterThan(V1_2));
        assertTrue(new SemanticVersion("1.3",VersionType.LOOSE).isGreaterThan(V1_2_3));
        assertTrue(new SemanticVersion(V1_2_3,VersionType.LOOSE).isGreaterThan(T1));
        assertTrue(new SemanticVersion("2",VersionType.LOOSE).isGreaterThan(V1_2_3));
    }

    
    /**
     * Test
     */
    @Test
    public void getValue_returns_the_original_value_trimmed_and_with_the_same_case() {
        SemanticVersion version = new SemanticVersion("  1.2.3-BETA.11+sHa.0nSFGKjkjsdf  ");
        assertEquals("1.2.3-BETA.11+sHa.0nSFGKjkjsdf", version.toString());
    }

    
    /**
     * Test
     */
    @Test
    public void compareTo_with_buildNumber() {
        SemanticVersion v3 = new SemanticVersion("1.24.1-rc3+903423.234");
        assertEquals(1, v3.getMajor());
        assertEquals(24, v3.getMinor());
        assertEquals(1, v3.getPatch());
        assertEquals("[rc3]", "" + v3.getSuffixTokens());
        assertEquals("903423.234", v3.getBuild());

        
        SemanticVersion v4 = new SemanticVersion("1.24.1-rc3+903423.235");
        assertEquals(1, v4.getMajor());
        assertEquals(24, v4.getMinor());
        assertEquals(1, v4.getPatch());
        assertEquals("[rc3]", "" + v4.getSuffixTokens());
        assertEquals("903423.235", v4.getBuild());

        assertEquals(0, v3.compareTo(v4));
    }

    
    /**
     * Test
     */
    @Test
    public void isStable_test() {
        assertTrue(new SemanticVersion("1.2.3+sHa.0nSFGKjkjsdf").isStable());
        assertTrue(new SemanticVersion(V1_2_3).isStable());
        assertFalse(new SemanticVersion("1.2.3-BETA.11+sHa.0nSFGKjkjsdf").isStable());
        assertFalse(new SemanticVersion("0.1.2+sHa.0nSFGKjkjsdf").isStable());
        assertFalse(new SemanticVersion("0.1.2").isStable());
    }
    
    
    
    /**
     * Test sort version
     */
    @Test
    public void testSortVersion() {
        List<String> list = getVersionList(true);
        Collections.sort(list, Collections.reverseOrder());
        final String orderedList = list.toString().replace("0.4.5, 0.4.2, 0.4.11-b, 0.4.11,", "0.4.11, 0.4.11-b, 0.4.5, 0.4.2,");
        list.addAll(VERSION_LIST_INVALID);
        Collections.shuffle(list);
        
        List<String> invalidVersionList = new ArrayList<String>();
        List<SemanticVersion> versionList = SemanticVersion.convert(list, invalidVersionList);

        assertEquals(orderedList, versionList.toString());
        Collections.sort(VERSION_LIST_INVALID);
        assertEquals(VERSION_LIST_INVALID.toString(), invalidVersionList.toString());
    }

    
    /**
     * Test filter version
     */
    @Test
    public void testFilterVersions() {
        List<String> list = getVersionList(true);
        list.addAll(VERSION_LIST_INVALID);
        Collections.shuffle(list);
        
        List<String> invalidVersionList = new ArrayList<String>();
        List<SemanticVersion> versionList = SemanticVersion.convert(list, invalidVersionList);
        Collections.shuffle(versionList);

        final String firstVerison = "[2.2.1]";
        assertEquals("[]", SemanticVersion.filter(versionList, 0, 0, 0, 0).toString());
        assertEquals(firstVerison, SemanticVersion.filter(versionList, 0, 1, 0, 0).toString());
        assertEquals(firstVerison, SemanticVersion.filter(versionList, 0, 1, 1, 0).toString());
        assertEquals(firstVerison, SemanticVersion.filter(versionList, 0, 1, 1, 1).toString());
        assertEquals("[2.2.1, 2.2.0]", SemanticVersion.filter(versionList, 0, 1, 1, 2).toString());
        assertEquals("[2.2.1, 2.1.2]", SemanticVersion.filter(versionList, 0, 1, 2, 1).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1]", SemanticVersion.filter(versionList, 0, 1, 2, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 2.1.0]", SemanticVersion.filter(versionList, 0, 1, 2, 3).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 2.1.0, 2.0.2, 2.0.1, 2.0.0]", SemanticVersion.filter(versionList, 0, 1, 3, 3).toString());
        
        // test previous major settings
        assertEquals("[2.2.1, 1.3.4]", SemanticVersion.filter(versionList, 0, 2, 1, 1).toString());
        assertEquals("[2.2.1, 2.2.0, 1.3.4]", SemanticVersion.filter(versionList, 0, 2, 1, 2, 1, 1).toString());
        assertEquals("[2.2.1, 2.2.0, 1.3.4, 1.3.3]", SemanticVersion.filter(versionList, 0, 2, 1, 2, 1, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 1.3.4, 1.2.4]", SemanticVersion.filter(versionList, 0, 2, 1, 2, 2, 1).toString());
        assertEquals("[2.2.1, 2.2.0, 1.3.4, 1.3.3, 1.2.4, 1.2.3]", SemanticVersion.filter(versionList, 0, 2, 1, 2, 2, 2).toString());
        
        // same test cases
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3, 1.2.4, 1.2.3]", SemanticVersion.filter(versionList, 0, 2, 2, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3, 1.2.4, 1.2.3]", SemanticVersion.filter(versionList, 0, 2, 2, 2, 2, 2).toString());
        assertEquals("[2.1.0, 2.0.2, 2.0.1, 2.0.0, 1.3.2, 1.3.1, 1.3.0, 1.2.2, 1.2.1, 1.2.0, 1.1.4, 1.1.3, 1.1.2, 1.1.1, 1.1.0, 1.0.3, 1.0.2, 1.0.1, 1.0.0, "
                     + "0.7.3, 0.7.2, 0.7.1, 0.7.0, 0.6.3, 0.6.2, 0.6.1, 0.6.0, 0.5.33, 0.5.2, 0.5.1, 0.5.0, 0.4.11, 0.4.11-b, 0.4.5, 0.4.2, 0.4.1, 0.4.0, "
                     + "0.1.5, 0.1.4, 0.1.3, 0.1.2, 0.1.1, 0.1.0, 0.0.6, 0.0.5, 0.0.4, 0.0.3, 0.0.2]", SemanticVersion.invertFilter(versionList, 2, 2, 2).toString());
        
        Collections.sort(VERSION_LIST_INVALID);
        assertEquals(VERSION_LIST_INVALID.toString(), invalidVersionList.toString());
    }
    
    
    /**
     * Test filter version
     */
    @Test
    public void testFilterVersionsNewRelease() {
        List<String> list = getVersionList(true);
        list.addAll(parseVersionList("3.0.0, 3.0.1, 3.0.2, 3.0.3"));
        list.addAll(VERSION_LIST_INVALID);
        Collections.shuffle(list);
        
        List<SemanticVersion> versionList = SemanticVersion.convert(list, new ArrayList<String>());
        Collections.shuffle(versionList);
        assertEquals("[3.0.3, 3.0.2, 2.2.1, 2.2.0]", SemanticVersion.filter(versionList, 0, 2, 2, 2, 1, 2).toString());
        
        //
        
        list.addAll(parseVersionList("3.1.0, 3.1.1, 3.1.2"));
        list.addAll(VERSION_LIST_INVALID);
        Collections.shuffle(list);
        
        versionList = SemanticVersion.convert(list, new ArrayList<String>());
        Collections.shuffle(versionList);
        assertEquals("[3.1.2, 3.1.1, 3.0.3, 3.0.2, 2.2.1, 2.2.0]", SemanticVersion.filter(versionList, 0, 2, 2, 2, 1, 2).toString());
    }

    
    /**
     * Test filter version
     */
    @Test
    public void testFilterMaxVersions() {
        List<String> list = getVersionList(true);
        list.addAll(VERSION_LIST_INVALID);
        Collections.shuffle(list);
        
        List<String> invalidVersionList = new ArrayList<String>();
        List<SemanticVersion> versionList = SemanticVersion.convert(list, invalidVersionList);
        Collections.shuffle(versionList);

        // same test cases
        assertEquals("[2.2.1]", SemanticVersion.filter(versionList, 0, 1, 0, 0).toString());
        assertEquals("[2.2.1]", SemanticVersion.filter(versionList, 1, 1, 0, 0).toString());
        
        assertEquals("[2.2.1, 2.1.2, 1.3.4, 1.2.4]", SemanticVersion.filter(versionList, 0, 2, 2, 0).toString());
        assertEquals("[2.2.1]", SemanticVersion.filter(versionList, 1, 2, 2, 0).toString());
        
        assertEquals("[2.2.1]", SemanticVersion.filter(versionList, 1, 2, 2, 1).toString());
        assertEquals("[2.2.1, 2.2.0]", SemanticVersion.filter(versionList, 1, 2, 2, 2).toString());

        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1]", SemanticVersion.filter(versionList, 2, 2, 2, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3]", SemanticVersion.filter(versionList, 3, 2, 2, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3, 1.2.4, 1.2.3]", SemanticVersion.filter(versionList, 4, 2, 2, 2).toString());
        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3, 1.2.4, 1.2.3]", SemanticVersion.filter(versionList, 4, 2, 2, 2, 2, 2).toString());

        assertEquals("[2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3]", SemanticVersion.filter(versionList, 3, 2, 2, 2).toString());
        assertEquals("[2.1.0, 2.0.2, 2.0.1, 2.0.0, 1.3.2, 1.3.1, 1.3.0, 1.2.2, 1.2.1, 1.2.0, 1.1.4, 1.1.3, 1.1.2, 1.1.1, 1.1.0, 1.0.3, 1.0.2, 1.0.1, 1.0.0, "
                     + "0.7.3, 0.7.2, 0.7.1, 0.7.0, 0.6.3, 0.6.2, 0.6.1, 0.6.0, 0.5.33, 0.5.2, 0.5.1, 0.5.0, 0.4.11, 0.4.11-b, 0.4.5, 0.4.2, 0.4.1, 0.4.0, "
                     + "0.1.5, 0.1.4, 0.1.3, 0.1.2, 0.1.1, 0.1.0, 0.0.6, 0.0.5, 0.0.4, 0.0.3, 0.0.2]", SemanticVersion.invertFilter(versionList, 2, 2, 2).toString());
        
        Collections.sort(VERSION_LIST_INVALID);
        assertEquals(VERSION_LIST_INVALID.toString(), invalidVersionList.toString());
    }

    
    /**
     * Test that compareTo is a consistent three-way comparison
     */
    @Test
    public void compareTo_is_consistent() {
        String[][] pairs = new String[][] {
            {T1, V1_0_0}, {V1_2, V1_2_0}, {V1_0_0_ALPHA, "1.0.0-ALPHA"}, {V1_0_0_01, "1.0.0-1"},
            {"1.0.0-1", "1.0.0-alpha"}, {V1_0_0_ALPHA, "1.0.0-alpha.1"}, {"1.0.0-beta.2", "1.0.0-beta.11"},
            {"1.0.0-rc.1", V1_0_0}, {"1.0.0+a", "1.0.0+b"}, {"1.0.0-alpha+a", "1.0.0-alpha"}};
        for (String[] pair : pairs) {
            SemanticVersion v1 = new SemanticVersion(pair[0], VersionType.LOOSE);
            SemanticVersion v2 = new SemanticVersion(pair[1], VersionType.LOOSE);
            assertEquals(Integer.signum(v1.compareTo(v2)), -Integer.signum(v2.compareTo(v1)), pair[0] + " <> " + pair[1]);
            assertEquals(v1.compareTo(v2) > 0, v1.isGreaterThan(v2));
            assertEquals(v1.compareTo(v2) < 0, v1.isLowerThan(v2));
            assertEquals(v1.compareTo(v2) == 0, v1.isEquivalentTo(v2));
            assertEquals(v1.compareTo(v2) >= 0, v1.isGreaterThanOrEqualTo(v2));
            assertEquals(v1.compareTo(v2) <= 0, v1.isLowerThanOrEqualTo(v2));
            if (v1.equals(v2)) {
                assertEquals(0, v1.compareTo(v2));
                assertEquals(v1.hashCode(), v2.hashCode());
            }
        }

        // missing parts are treated as 0
        assertEquals(0, new SemanticVersion(T1, VersionType.LOOSE).compareTo(new SemanticVersion(V1_0_0)));
        assertEquals(new SemanticVersion(T1, VersionType.LOOSE), new SemanticVersion(V1_0_0));
        assertEquals(new SemanticVersion(T1, VersionType.LOOSE).hashCode(), new SemanticVersion(V1_0_0).hashCode());

        // ASCII sort order, numeric identifiers compared numerically and lower than alphanumeric
        assertTrue(new SemanticVersion("1.0.0-ALPHA").isLowerThan(V1_0_0_ALPHA));
        assertTrue(new SemanticVersion(V1_0_0_ALPHA).isGreaterThan("1.0.0-ALPHA"));
        assertTrue(new SemanticVersion("1.0.0-999").isLowerThan("1.0.0-a"));
        assertTrue(new SemanticVersion("1.0.0-alpha.10").isGreaterThan("1.0.0-alpha.9"));
        assertTrue(new SemanticVersion("1.0.0-alpha.99999999999").isGreaterThan("1.0.0-alpha.9999999999"));

        // a leading zero in a numeric pre-release identifier is rejected by STRICT (semver), LOOSE accepts it and compares it numerically
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion(V1_0_0_01));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion(V1_0_0_01, VersionType.STRICT));
        assertEquals(0, new SemanticVersion(V1_0_0_01, VersionType.LOOSE).compareTo(new SemanticVersion("1.0.0-1")));
        assertEquals(new SemanticVersion(V1_0_0_01, VersionType.LOOSE), new SemanticVersion("1.0.0-1"));

        // build is ignored for the precedence but not for equals
        assertEquals(0, new SemanticVersion("1.0.0+a").compareTo(new SemanticVersion("1.0.0+b")));
        assertFalse(new SemanticVersion("1.0.0+a").equals(new SemanticVersion("1.0.0+b")));
    }


    /**
     * Test sorting a list (with a lot of equal elements) does not violate the comparator contract
     */
    @Test
    public void compareTo_sort_contract() {
        String[] versions = {T1, "1.0", V1_0_0, V1_0_0_ALPHA, "1.0.0-ALPHA", V1_0_0_01, "1.0.0-1", "1.0.0-alpha.1", "1.0.0-alpha.beta",
                             "1.0.0-beta", "1.0.0-beta.2", "1.0.0-beta.11", "1.0.0-rc.1", "1.0.0+b", V2_0_0, "0.9"};
        List<SemanticVersion> list = new ArrayList<SemanticVersion>();
        for (int i = 0; i < 10; i++) {
            for (String v : versions) {
                list.add(new SemanticVersion(v, VersionType.LOOSE));
            }
        }

        for (int i = 0; i < 20; i++) {
            Collections.shuffle(list);
            Collections.sort(list);
            for (int j = 1; j < list.size(); j++) {
                assertTrue(list.get(j - 1).compareTo(list.get(j)) <= 0);
            }
        }

        assertEquals("0.9", list.get(0).toString());
        assertEquals(V2_0_0, list.get(list.size() - 1).toString());
    }


    /**
     * Test isEquivalentTo keeps the version type
     */
    @Test
    public void isEquivalentTo_keeps_the_version_type() {
        SemanticVersion loose = new SemanticVersion("1.2+build", VersionType.LOOSE);
        assertTrue(loose.isEquivalentTo(V1_2_0));
        assertTrue(loose.isEquivalentTo("1.2.0+other"));
        assertTrue(loose.isGreaterThanOrEqualTo(V1_2));
        assertTrue(loose.isLowerThan("1.2.1+build"));
        assertFalse(loose.isEqualTo(V1_2_0));
        assertTrue(loose.isEqualTo("1.2.0+build"));

        SemanticVersion npm = new SemanticVersion("1.2+build", VersionType.NPM);
        assertTrue(npm.isEquivalentTo(V1_2_0));
        assertTrue(npm.isEquivalentTo(V1_2));
        assertTrue(npm.satisfies(V1_2));
        assertTrue(npm.satisfies(">=1.2.0 <1.3.0"));
    }


    /**
     * Test build containing a hyphen
     */
    @Test
    public void build_with_hyphen() {
        assertIsVersion(new SemanticVersion("1.0.0+21AF26D3----117B344092BD"), "1.0.0+21AF26D3----117B344092BD", 1, 0, 0, new String[0], "21AF26D3----117B344092BD");
        assertIsVersion(new SemanticVersion("1.2.3+build-5"), "1.2.3+build-5", 1, 2, 3, new String[0], "build-5");
        assertIsVersion(new SemanticVersion("1.0.0-alpha+001-x"), "1.0.0-alpha+001-x", 1, 0, 0, new String[] {"alpha"}, "001-x");
        assertIsVersion(new SemanticVersion("1.0.0-x-y.1+b-c"), "1.0.0-x-y.1+b-c", 1, 0, 0, new String[] {"x-y", "1"}, "b-c");
    }


    /**
     * Test the suffix tokens are unmodifiable
     */
    @Test
    public void suffixTokens_are_unmodifiable() {
        SemanticVersion version = new SemanticVersion("1.2.3-beta.4");
        Assertions.assertThrows(UnsupportedOperationException.class, () -> version.getSuffixTokens().set(0, "alpha"));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> new SemanticVersion(V1_2_3).getSuffixTokens().add("alpha"));
        assertEquals(Arrays.asList(BETA, "4"), version.getSuffixTokens());
    }


    /**
     * Test serialization
     *
     * @throws IOException in case of error
     * @throws ClassNotFoundException in case of error
     */
    @Test
    public void serialization_round_trip() throws IOException, ClassNotFoundException {
        for (String v : new String[] {V1_2_3, "1.2.3-beta.4+sha123", "1.0.0+21AF26D3----117B344092BD"}) {
            SemanticVersion version = new SemanticVersion(v);
            SemanticVersion copy = (SemanticVersion) roundTrip(version);
            assertEquals(version, copy);
            assertEquals(version.toString(), copy.toString());
            assertEquals(version.getBuild(), copy.getBuild());
            assertEquals(version.getSuffixTokens(), copy.getSuffixTokens());
            assertEquals(version.getType(), copy.getType());
        }

        SemanticVersion npm = (SemanticVersion) roundTrip(new SemanticVersion("v1.2", VersionType.NPM));
        assertEquals(VersionType.NPM, npm.getType());
        assertTrue(npm.satisfies(V1_2));
    }


    /**
     * Test a semantic version is never equal to a version
     */
    @Test
    public void not_equal_to_version() {
        assertFalse(new SemanticVersion(V1_2_3).equals(new Version(V1_2_3)));
        assertFalse(new Version(V1_2_3).equals(new SemanticVersion(V1_2_3)));
    }


    /**
     * Serialize and deserialize an object
     *
     * @param object the object
     * @return the deserialized object
     * @throws IOException in case of error
     * @throws ClassNotFoundException in case of error
     */
    static Object roundTrip(Object object) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(object);
        }

        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
            return in.readObject();
        }
    }


    /**
     * Test
     *
     * @param version rge version
     * @param value the value
     * @param major the major number
     * @param minor the minor number
     * @param patch the major patch
     * @param suffixTokens the suffix tokens
     * @param build the build
     */
    private static void assertIsVersion(SemanticVersion version, String value, Integer major, Integer minor, Integer patch, String[] suffixTokens, String build) {
        assertEquals(value, version.toString());
        assertEquals(major, version.getMajor());
        assertEquals(minor, version.getMinor());
        assertEquals(patch, version.getPatch());
        assertEquals(suffixTokens.length, version.getSuffixTokens().size());
        for (int i = 0; i < suffixTokens.length; i++) {
            assertEquals(suffixTokens[i], version.getSuffixTokens().get(i));
        }
        assertEquals(build, version.getBuild());
    }


    /**
     * Test that filter does not mutate the input list
     */
    @Test
    public void testFilterDoesNotMutateInputList() {
        List<SemanticVersion> input = new ArrayList<>();
        input.add(new SemanticVersion(V1_0_0));
        input.add(new SemanticVersion(V2_0_0));
        input.add(new SemanticVersion("0.5.0"));

        List<SemanticVersion> copy = new ArrayList<>(input);
        SemanticVersion.filter(input, 0, 1, 1, 1);

        assertEquals(copy.size(), input.size());
        for (int i = 0; i < copy.size(); i++) {
            assertEquals(copy.get(i).toString(), input.get(i).toString());
        }
    }


    /**
     * Test isGreaterThan with equal major versions
     */
    @Test
    public void testIsGreaterThanEqualMajor() {
        SemanticVersion v1 = new SemanticVersion(V1_0_0);
        SemanticVersion v2 = new SemanticVersion(V1_0_0);
        assertFalse(v1.isGreaterThan(v2));
        assertFalse(v2.isGreaterThan(v1));

        SemanticVersion v3 = new SemanticVersion(V2_0_0);
        assertTrue(v3.isGreaterThan(v1));
        assertFalse(v1.isGreaterThan(v3));
    }


    /**
     * Test that SemanticVersion.filter and .invertFilter produce the exact same results
     * as the cb-version-filter CLI tool. Each test case was validated against the CLI output.
     *
     * <p>Note: Java's filter(list, majorMinorMax, major, minor, patch) passes minor/patch
     * as previousMajorMinor/PatchThreshold too. When comparing with the CLI, explicit
     * --previousMajorMinorThreshold and --previousMajorPatchThreshold must be set to match.
     */
    @Test
    public void testFilterMatchesCbVersionFilterCli() {
        List<SemanticVersion> versionList = createCliVersionList();

        // cb-version-filter --majorThreshold 1 --minorThreshold 1 --patchThreshold 1
        //   --previousMajorMinorThreshold 1 --previousMajorPatchThreshold 1
        assertFilterResult(versionList, 0, 1, 1, 1,
                "2.2.1");

        // cb-version-filter --majorThreshold 1 --minorThreshold 3 --patchThreshold 3
        //   --previousMajorMinorThreshold 3 --previousMajorPatchThreshold 3
        assertFilterResult(versionList, 0, 1, 3, 3,
                "2.2.1, 2.2.0, 2.1.2, 2.1.1, 2.1.0, 2.0.2, 2.0.1, 2.0.0");

        // cb-version-filter --majorThreshold 2 --minorThreshold 1 --patchThreshold 1
        //   --previousMajorMinorThreshold 1 --previousMajorPatchThreshold 1
        assertFilterResult(versionList, 0, 2, 1, 1,
                "2.2.1, 1.3.4");

        // cb-version-filter --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        assertFilterResult(versionList, 0, 2, 2, 2,
                "2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3, 1.2.4, 1.2.3");

        // cb-version-filter --majorThreshold 2 --minorThreshold 1 --patchThreshold 2
        //   --previousMajorMinorThreshold 1 --previousMajorPatchThreshold 1
        assertFilterResult(versionList, 0, 2, 1, 2, 1, 1,
                "2.2.1, 2.2.0, 1.3.4");

        // cb-version-filter --majorThreshold 2 --minorThreshold 1 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        assertFilterResult(versionList, 0, 2, 1, 2, 2, 2,
                "2.2.1, 2.2.0, 1.3.4, 1.3.3, 1.2.4, 1.2.3");

        // cb-version-filter --majorMinorMax 1 --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        assertFilterResult(versionList, 1, 2, 2, 2,
                "2.2.1, 2.2.0");

        // cb-version-filter --majorMinorMax 2 --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        assertFilterResult(versionList, 2, 2, 2, 2,
                "2.2.1, 2.2.0, 2.1.2, 2.1.1");

        // cb-version-filter --majorMinorMax 3 --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        assertFilterResult(versionList, 3, 2, 2, 2,
                "2.2.1, 2.2.0, 2.1.2, 2.1.1, 1.3.4, 1.3.3");
    }


    /**
     * Test that SemanticVersion.invertFilter produces the exact same results
     * as cb-version-filter --invertFilter. Each test case was validated against the CLI output.
     */
    @Test
    public void testInvertFilterMatchesCbVersionFilterCli() {
        List<SemanticVersion> versionList = createCliVersionList();

        // cb-version-filter --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2 --invertFilter
        assertEquals("[2.1.0, 2.0.2, 2.0.1, 2.0.0, "
                        + "1.3.2, 1.3.1, 1.3.0, 1.2.2, 1.2.1, 1.2.0, "
                        + "1.1.4, 1.1.3, 1.1.2, 1.1.1, 1.1.0, 1.0.3, 1.0.2, 1.0.1, 1.0.0, "
                        + "0.7.3, 0.7.2, 0.7.1, 0.7.0, 0.6.3, 0.6.2, 0.6.1, 0.6.0, "
                        + "0.5.33, 0.5.2, 0.5.1, 0.5.0, 0.4.11, 0.4.5, 0.4.2, 0.4.1, 0.4.0, "
                        + "0.1.5, 0.1.4, 0.1.3, 0.1.2, 0.1.1, 0.1.0, 0.0.6, 0.0.5, 0.0.4, 0.0.3, 0.0.2]",
                SemanticVersion.invertFilter(versionList, 2, 2, 2).toString());

        // cb-version-filter --majorThreshold 2 --minorThreshold 1 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2 --invertFilter
        assertEquals("[2.1.2, 2.1.1, 2.1.0, 2.0.2, 2.0.1, 2.0.0, "
                        + "1.3.2, 1.3.1, 1.3.0, 1.2.2, 1.2.1, 1.2.0, "
                        + "1.1.4, 1.1.3, 1.1.2, 1.1.1, 1.1.0, 1.0.3, 1.0.2, 1.0.1, 1.0.0, "
                        + "0.7.3, 0.7.2, 0.7.1, 0.7.0, 0.6.3, 0.6.2, 0.6.1, 0.6.0, "
                        + "0.5.33, 0.5.2, 0.5.1, 0.5.0, 0.4.11, 0.4.5, 0.4.2, 0.4.1, 0.4.0, "
                        + "0.1.5, 0.1.4, 0.1.3, 0.1.2, 0.1.1, 0.1.0, 0.0.6, 0.0.5, 0.0.4, 0.0.3, 0.0.2]",
                SemanticVersion.invertFilter(versionList, 2, 1, 2, 2, 2).toString());
    }


    /**
     * Test filter and invertFilter by executing cb-version-filter on the command line
     * and comparing the output. Skipped if cb-version-filter is not available.
     */
    @Test
    public void testFilterAgainstLiveCbVersionFilter() {
        if (!isCbVersionFilterAvailable()) {
            LOG.info("cb-version-filter not available on PATH, skipping live CLI comparison test.");
            return;
        }

        String versions = createCliVersionInput();
        List<SemanticVersion> versionList = createCliVersionList();

        // filter: --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        String cliResult = runCbVersionFilter(versions,
                "--majorThreshold", T2, "--minorThreshold", T2, "--patchThreshold", T2,
                "--previousMajorMinorThreshold", T2, "--previousMajorPatchThreshold", T2);
        String javaResult = toSpaceSeparated(SemanticVersion.filter(versionList, 0, 2, 2, 2));
        assertEquals(cliResult, javaResult);

        // filter: --majorThreshold 2 --minorThreshold 1 --patchThreshold 2
        //   --previousMajorMinorThreshold 1 --previousMajorPatchThreshold 1
        cliResult = runCbVersionFilter(versions,
                "--majorThreshold", T2, "--minorThreshold", T1, "--patchThreshold", T2,
                "--previousMajorMinorThreshold", T1, "--previousMajorPatchThreshold", T1);
        javaResult = toSpaceSeparated(SemanticVersion.filter(versionList, 0, 2, 1, 2, 1, 1));
        assertEquals(cliResult, javaResult);

        // filter: --majorMinorMax 3 --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2
        cliResult = runCbVersionFilter(versions,
                "--majorMinorMax", T3, "--majorThreshold", T2, "--minorThreshold", T2, "--patchThreshold", T2,
                "--previousMajorMinorThreshold", T2, "--previousMajorPatchThreshold", T2);
        javaResult = toSpaceSeparated(SemanticVersion.filter(versionList, 3, 2, 2, 2));
        assertEquals(cliResult, javaResult);

        // invertFilter: --majorThreshold 2 --minorThreshold 2 --patchThreshold 2
        //   --previousMajorMinorThreshold 2 --previousMajorPatchThreshold 2 --invertFilter
        cliResult = runCbVersionFilter(versions,
                "--majorThreshold", T2, "--minorThreshold", T2, "--patchThreshold", T2,
                "--previousMajorMinorThreshold", T2, "--previousMajorPatchThreshold", T2, "--invertFilter");
        javaResult = toSpaceSeparated(SemanticVersion.invertFilter(versionList, 2, 2, 2));
        assertEquals(cliResult, javaResult);

        // filter: --majorThreshold 1 --minorThreshold 1 --patchThreshold 1
        //   --previousMajorMinorThreshold 1 --previousMajorPatchThreshold 1
        cliResult = runCbVersionFilter(versions,
                "--majorThreshold", T1, "--minorThreshold", T1, "--patchThreshold", T1,
                "--previousMajorMinorThreshold", T1, "--previousMajorPatchThreshold", T1);
        javaResult = toSpaceSeparated(SemanticVersion.filter(versionList, 0, 1, 1, 1));
        assertEquals(cliResult, javaResult);
    }


    /**
     * Check if cb-version-filter is available on the PATH
     *
     * @return true if available
     */
    private boolean isCbVersionFilterAvailable() {
        try {
            Process process = new ProcessBuilder("cb-version-filter", "--help")
                    .redirectErrorStream(true).start();
            process.getInputStream().readAllBytes();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * Create the space-separated version input string for the CLI
     *
     * @return the version input
     */
    private String createCliVersionInput() {
        return "2.2.1 2.2.0 2.1.2 2.1.1 2.1.0 2.0.2 2.0.1 2.0.0 "
                + "1.3.4 1.3.3 1.3.2 1.3.1 1.3.0 1.2.4 1.2.3 1.2.2 1.2.1 1.2.0 "
                + "1.1.4 1.1.3 1.1.2 1.1.1 1.1.0 1.0.3 1.0.2 1.0.1 1.0.0 "
                + "0.7.3 0.7.2 0.7.1 0.7.0 0.6.3 0.6.2 0.6.1 0.6.0 "
                + "0.5.33 0.5.2 0.5.1 0.5.0 0.4.11 0.4.5 0.4.2 0.4.1 0.4.0 "
                + "0.1.5 0.1.4 0.1.3 0.1.2 0.1.1 0.1.0 0.0.6 0.0.5 0.0.4 0.0.3 0.0.2";
    }


    /**
     * Run cb-version-filter with the given arguments and return the output as a space-separated string
     *
     * @param input the version input to pipe
     * @param args the CLI arguments
     * @return the output versions as space-separated string
     * @throws RuntimeException if cb-version-filter execution fails
     */
    private String runCbVersionFilter(String input, String... args) {
        try {
            List<String> command = new ArrayList<>();
            command.add("bash");
            command.add("-c");

            StringBuilder cmd = new StringBuilder("echo '");
            cmd.append(input).append("' | cb-version-filter");
            for (String arg : args) {
                cmd.append(' ').append(arg);
            }
            command.add(cmd.toString());

            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                output = reader.lines()
                        .filter(line -> !line.trim().isEmpty())
                        .collect(Collectors.joining(" "));
            }
            process.waitFor();
            return output.trim();
        } catch (Exception e) {
            throw new RuntimeException("Failed to run cb-version-filter: " + e.getMessage(), e);
        }
    }


    /**
     * Convert a version list to space-separated string (matching CLI output format)
     *
     * @param versions the version list
     * @return space-separated version string
     */
    private String toSpaceSeparated(List<SemanticVersion> versions) {
        return versions.stream().map(SemanticVersion::toString).collect(Collectors.joining(" "));
    }


    /**
     * Create the version list used for CLI comparison tests
     *
     * @return the version list
     */
    private List<SemanticVersion> createCliVersionList() {
        return SemanticVersion.convert(Arrays.asList(
                "2.2.1", "2.2.0", "2.1.2", "2.1.1", "2.1.0", "2.0.2", "2.0.1", V2_0_0,
                "1.3.4", "1.3.3", "1.3.2", "1.3.1", "1.3.0", "1.2.4", V1_2_3, "1.2.2", "1.2.1", V1_2_0,
                "1.1.4", "1.1.3", "1.1.2", "1.1.1", "1.1.0", "1.0.3", "1.0.2", "1.0.1", V1_0_0,
                "0.7.3", "0.7.2", "0.7.1", "0.7.0", "0.6.3", "0.6.2", "0.6.1", "0.6.0",
                "0.5.33", "0.5.2", "0.5.1", "0.5.0", "0.4.11", "0.4.5", "0.4.2", "0.4.1", "0.4.0",
                "0.1.5", "0.1.4", "0.1.3", "0.1.2", "0.1.1", "0.1.0", "0.0.6", "0.0.5", "0.0.4", "0.0.3", "0.0.2"),
                null);
    }


    /**
     * Assert filter result with 4-param filter (previousMajor thresholds default to minor/patch)
     *
     * @param versionList the version list
     * @param majorMinorMax the major minor max
     * @param majorThreshold the major threshold
     * @param minorThreshold the minor threshold
     * @param patchThreshold the patch threshold
     * @param expected the expected comma-separated version string
     */
    private void assertFilterResult(List<SemanticVersion> versionList, int majorMinorMax,
                                    int majorThreshold, int minorThreshold, int patchThreshold, String expected) {
        assertEquals("[" + expected + "]",
                SemanticVersion.filter(versionList, majorMinorMax, majorThreshold, minorThreshold, patchThreshold).toString());
    }


    /**
     * Assert filter result with 6-param filter (explicit previousMajor thresholds)
     *
     * @param versionList the version list
     * @param majorMinorMax the major minor max
     * @param majorThreshold the major threshold
     * @param minorThreshold the minor threshold
     * @param patchThreshold the patch threshold
     * @param prevMinor the previous major minor threshold
     * @param prevPatch the previous major patch threshold
     * @param expected the expected comma-separated version string
     */
    private void assertFilterResult(List<SemanticVersion> versionList, int majorMinorMax,
                                    int majorThreshold, int minorThreshold, int patchThreshold,
                                    int prevMinor, int prevPatch, String expected) {
        assertEquals("[" + expected + "]",
                SemanticVersion.filter(versionList, majorMinorMax, majorThreshold, minorThreshold, patchThreshold, prevMinor, prevPatch).toString());
    }


    /**
     * A long whitespace run in a range expression is handled fast
     */
    @Test
    public void testSatisfiesLongWhitespace() {
        final SemanticVersion version = new SemanticVersion(V1_2_3);
        final String spaces = " ".repeat(200_000);
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            assertTrue(version.satisfies(">=1.0.0" + spaces + "||" + spaces + "<0.5.0"));
            assertFalse(version.satisfies("<1.0.0" + spaces + "<0.5.0"));
        });
    }


    /**
     * NPM wildcard versions like 1.x are supported
     */
    @Test
    public void testNpmWildcardVersion() {
        assertEquals("1.x", new SemanticVersion("1.x", VersionType.NPM).toString());
        assertEquals("1.2.*", new SemanticVersion("1.2.*", VersionType.NPM).toString());
        SemanticVersion version = new SemanticVersion("1.5.0", VersionType.NPM);
        assertTrue(version.satisfies(">=1.x"));
        assertFalse(version.satisfies(">=2.x"));
        assertTrue(version.satisfies("~1.x"));
        assertFalse(new SemanticVersion("2.0.0", VersionType.NPM).satisfies("~1.x"));
    }


    /**
     * Malformed npm ranges throw an IllegalArgumentException
     */
    @Test
    public void testMalformedNpmRange() {
        SemanticVersion version = new SemanticVersion("1.5.0", VersionType.NPM);
        assertThrows(IllegalArgumentException.class, () -> version.satisfies("~-"));
        assertThrows(IllegalArgumentException.class, () -> version.satisfies("^-"));
        assertThrows(IllegalArgumentException.class, () -> version.satisfies("1.0.0 - ."));
    }


    /**
     * Whitespace between an npm operator and its version is ignored
     */
    @Test
    public void testSatisfiesWithWhitespaceAfterOperator() {
        final SemanticVersion version = new SemanticVersion(V1_2_3, VersionType.NPM);
        assertTrue(version.satisfies(">= 1.0.0"));
        assertTrue(version.satisfies(">=  1.0.0 <  2.0.0"));
        assertFalse(version.satisfies("<= 1.0.0"));
        assertFalse(version.satisfies("> 1.2.3"));
        assertTrue(version.satisfies("~ 1.2.0"));
        assertTrue(version.satisfies("^ 1.0.0"));
    }


    /**
     * Hyphen, tilde and caret ranges support a wildcard upper bound and a v prefix like npm
     */
    @Test
    public void testNpmRangeWithWildcardAndPrefix() {
        final String hyphenRange = "1.0.0 - 2.x";
        final SemanticVersion version = new SemanticVersion(V1_2_3, VersionType.NPM);
        assertTrue(version.satisfies(hyphenRange));
        assertFalse(new SemanticVersion("3.0.0", VersionType.NPM).satisfies(hyphenRange));
        assertTrue(version.satisfies("1.0.0 - x"));
        assertTrue(version.satisfies("1.0.0 - *"));
        assertTrue(version.satisfies("v1.0.0 - v2"));
        assertTrue(version.satisfies("~v1.2.3"));
        assertFalse(version.satisfies("~v1.2.4"));
        assertTrue(version.satisfies("^v1.2.3"));
        assertTrue(version.satisfies("~x"));
        assertTrue(version.satisfies("^X"));

        final String caretMinorWildcard = "^0.x";
        final String caretPatchWildcard = "^0.0.x";
        assertTrue(new SemanticVersion("0.5.0", VersionType.NPM).satisfies(caretMinorWildcard));
        assertFalse(new SemanticVersion(V1_0_0, VersionType.NPM).satisfies(caretMinorWildcard));
        assertTrue(new SemanticVersion("0.0.5", VersionType.NPM).satisfies(caretPatchWildcard));
        assertFalse(new SemanticVersion("0.1.0", VersionType.NPM).satisfies(caretPatchWildcard));
    }


    /**
     * The pre-release suffix and the build are validated according to semantic versioning 2.0
     */
    @Test
    public void testInvalidSuffixAndBuild() {
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3-"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3-a..b"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3-a."));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3-a_b"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3+a+b"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3-a+b+c"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3+a..b"));

        final SemanticVersion version = new SemanticVersion("1.2.3-beta.1+b5");
        assertEquals("1.2.3+b5", version.withSuffix(null).toString());
        assertThrows(IllegalArgumentException.class, () -> version.withSuffix("a..b"));
    }


    /**
     * Only the ASCII digits 0 to 9 are numbers
     */
    @Test
    public void testNonAsciiDigits() {
        final String arabicOne = String.valueOf((char) 0x0661);
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion(arabicOne + ".2.3"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1." + arabicOne + ".3"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2." + arabicOne));
    }


    /**
     * Like npm the build is ignored in a range: an exact version and all comparators match a version with build
     */
    @Test
    public void testSatisfiesIgnoresBuild() {
        final SemanticVersion version = new SemanticVersion(V1_2_3_BUILD_5, VersionType.NPM);
        assertTrue(version.satisfies(V1_2_3));
        assertTrue(version.satisfies("=1.2.3"));
        assertTrue(version.satisfies("=1.2.3+other"));
        assertTrue(version.satisfies(">=1.2.3"));
        assertTrue(version.satisfies("<=1.2.3"));
        assertFalse(version.satisfies(">1.2.3"));
        assertFalse(version.satisfies("<1.2.3"));
        assertFalse(version.satisfies("1.2.4"));
        assertTrue(new SemanticVersion(V1_2_3, VersionType.NPM).satisfies(V1_2_3_BUILD_5));
    }


    /**
     * A strict version has exactly three numeric parts, additional parts are not silently ignored
     */
    @Test
    public void testStrictRejectsAdditionalParts() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3.4"));
        assertEquals("Invalid version (too many version parts):1.2.3.4", thrown.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3.foo"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3.4-beta+b1"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3."));
        assertEquals("1.2.3-beta.1.2+b.1.2", new SemanticVersion("1.2.3-beta.1.2+b.1.2").toString());
        assertEquals("b.4", new SemanticVersion("1.2.3+b.4").getBuild());
    }


    /**
     * A strict version rejects leading zeros in the numbers and in numeric pre-release identifiers, the other types accept them
     */
    @Test
    public void testStrictRejectsLeadingZeros() {
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("01.2.3"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.02.3"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.03"));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion(V1_0_0_01));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.0.0-alpha.01"));
        assertEquals("0.0.0-0.0a.01a+01", new SemanticVersion("0.0.0-0.0a.01a+01").toString());
        assertEquals(1, new SemanticVersion("01.02.03", VersionType.LOOSE).getMajor().intValue());
        assertEquals(2, new SemanticVersion("1.02.3", VersionType.NPM).getMinor().intValue());
    }


    /**
     * A npm version has at most three numeric parts and no empty part
     */
    @Test
    public void testNpmRejectsAdditionalAndEmptyParts() {
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3.4", VersionType.NPM));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.3.", VersionType.NPM));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1.2.", VersionType.NPM));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion("1..2", VersionType.NPM));
        assertEquals(V1_2, new SemanticVersion(V1_2, VersionType.NPM).toString());
        assertEquals("1.2.3-beta+b.1", new SemanticVersion("1.2.3-beta+b.1", VersionType.NPM).toString());
    }


    /**
     * An operator without version is a malformed range
     */
    @Test
    public void testSatisfiesOperatorWithoutVersion() {
        final SemanticVersion version = new SemanticVersion(V1_2_3, VersionType.NPM);
        assertThrows(IllegalArgumentException.class, () -> version.satisfies("<"));
        assertThrows(IllegalArgumentException.class, () -> version.satisfies(">="));
        assertThrows(IllegalArgumentException.class, () -> new SemanticVersion(V1_2_3).satisfies("="));
        assertThrows(IllegalArgumentException.class, () -> version.satisfies(">=foo"));
    }


    /**
     * The range is evaluated with the npm rules whatever the version type: a partial version in the range is a wildcard
     */
    @Test
    public void testSatisfiesPartialRangeIndependentOfVersionType() {
        final String[] ranges = {V1_2, "=1.2", "<=1.2", T1, ">1", "<1.2", ">=1.2", "~1.2", "^1"};
        for (String v : new String[] {"1.2.5", V1_2_0, V2_0_0, "1.1.9"}) {
            final SemanticVersion npm = new SemanticVersion(v, VersionType.NPM);
            for (String range : ranges) {
                assertEquals(npm.satisfies(range), new SemanticVersion(v).satisfies(range), v + " ~ " + range);
                assertEquals(npm.satisfies(range), new SemanticVersion(v, VersionType.LOOSE).satisfies(range), v + " ~ " + range);
            }
        }

        final SemanticVersion strict = new SemanticVersion("1.2.5");
        assertTrue(strict.satisfies(V1_2));
        assertTrue(strict.satisfies("=1.2"));
        assertTrue(strict.satisfies("<=1.2"));
        assertTrue(strict.satisfies(T1));
        assertFalse(strict.satisfies(">1"));
        assertFalse(strict.satisfies("<1.2"));
        assertTrue(new SemanticVersion(V2_0_0).satisfies(">1"));
    }


    /**
     * Like npm a pre-release does not satisfy any version, only a range with a pre-release of the same major, minor and patch
     */
    @Test
    public void testPreReleaseDoesNotSatisfyAnyVersion() {
        final SemanticVersion preRelease = new SemanticVersion(V1_0_0_BETA, VersionType.NPM);
        assertFalse(preRelease.satisfies("*"));
        assertFalse(preRelease.satisfies("x"));
        assertFalse(preRelease.satisfies(""));
        assertFalse(preRelease.satisfies(">=0.0.0"));
        assertFalse(preRelease.satisfies("1.x"));
        assertTrue(preRelease.satisfies(">=1.0.0-alpha"));
        assertTrue(preRelease.satisfies("* || >=1.0.0-alpha"));
        assertTrue(new SemanticVersion(V1_0_0, VersionType.NPM).satisfies("*"));
    }


    /**
     * The next minor and patch version of a partial version is a full version
     */
    @Test
    public void testNextVersionOfPartialVersion() {
        assertEquals("1.1.0", new SemanticVersion(T1, VersionType.NPM).nextMinor().toString());
        assertEquals("1.0.1", new SemanticVersion(T1, VersionType.NPM).nextPatch().toString());
        assertEquals("1.2.1", new SemanticVersion(V1_2, VersionType.NPM).nextPatch().toString());
        assertEquals("1.3.0", new SemanticVersion(V1_2, VersionType.NPM).nextMinor().toString());
        assertEquals("1.3.0", new SemanticVersion("1.2.3-beta.4+sha123").nextMinor().toString());
        assertEquals("1.2.4", new SemanticVersion("1.2.3-beta.4+sha123").nextPatch().toString());
    }


    /**
     * With a major threshold of 0 no version is kept: filter and invert filter are complementary
     */
    @Test
    public void testFilterMajorThresholdZero() {
        List<SemanticVersion> versionList = new ArrayList<SemanticVersion>();
        for (String v : new String[] {V1_2_3, V1_2_0, "1.1.0", V2_0_0, "2.0.1"}) {
            versionList.add(new SemanticVersion(v));
        }

        assertEquals("[]", SemanticVersion.filter(versionList, 0, 0, 1, 1).toString());
        assertEquals("[2.0.1, 2.0.0, 1.2.3, 1.2.0, 1.1.0]", SemanticVersion.invertFilter(versionList, 0, 1, 1).toString());
        for (int majorThreshold = 0; majorThreshold < 3; majorThreshold++) {
            for (int threshold = 0; threshold < 3; threshold++) {
                List<SemanticVersion> filtered = SemanticVersion.filter(versionList, 0, majorThreshold, threshold, threshold);
                List<SemanticVersion> inverted = SemanticVersion.invertFilter(versionList, majorThreshold, threshold, threshold);
                assertEquals(versionList.size(), filtered.size() + inverted.size(), majorThreshold + "/" + threshold);
                for (SemanticVersion version : versionList) {
                    assertTrue(filtered.contains(version) != inverted.contains(version), version + " " + majorThreshold + "/" + threshold);
                }
            }
        }
    }


    /**
     * An increment which exceeds the maximum number is rejected for all version types, negative increments are allowed
     */
    @Test
    public void testIncrementOverflow() {
        final String max = "" + Integer.MAX_VALUE;
        for (VersionType type : VersionType.values()) {
            final SemanticVersion major = new SemanticVersion(max + ".2.3", type);
            final SemanticVersion minor = new SemanticVersion("1." + max + ".3", type);
            final SemanticVersion patch = new SemanticVersion("1.2." + max, type);
            assertThrows(IllegalArgumentException.class, () -> major.nextMajor());
            assertThrows(IllegalArgumentException.class, () -> major.withIncrementMajor());
            assertThrows(IllegalArgumentException.class, () -> major.withIncrementMajor(Integer.MAX_VALUE));
            assertThrows(IllegalArgumentException.class, () -> minor.nextMinor());
            assertThrows(IllegalArgumentException.class, () -> minor.withIncrementMinor());
            assertThrows(IllegalArgumentException.class, () -> minor.withIncrementMinor(Integer.MAX_VALUE));
            assertThrows(IllegalArgumentException.class, () -> patch.nextPatch());
            assertThrows(IllegalArgumentException.class, () -> patch.withIncrementPatch());
            assertThrows(IllegalArgumentException.class, () -> patch.withIncrementPatch(Integer.MAX_VALUE));

            // the other numbers can still be incremented, also up to the maximum
            assertEquals("2.0.0", minor.nextMajor().toString());
            assertEquals("1.3.0", patch.nextMinor().toString());
            assertEquals("1.2." + max, new SemanticVersion(V1_2_3, type).withIncrementPatch(Integer.MAX_VALUE - 3).toString());
            assertEquals("1.1.3", new SemanticVersion(V1_2_3, type).withIncrementMinor(-1).toString());
        }
    }
}

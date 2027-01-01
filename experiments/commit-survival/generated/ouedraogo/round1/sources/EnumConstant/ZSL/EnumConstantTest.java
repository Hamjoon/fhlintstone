/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.valueset;

import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnumConstant}.
 */
public class EnumConstantTest {

    private static final String SYSTEM_A = "http://terminology.hl7.org/CodeSystem/test-score-al";
    private static final String SYSTEM_B = "http://terminology.hl7.org/CodeSystem/other-system";
    private static final String CODE_A = "code-a";
    private static final String CODE_B = "code-b";
    private static final String NAME_A = "CONSTANT_A";
    private static final String NAME_B = "CONSTANT_B";
    private static final String DISPLAY_A = "Display A";
    private static final String DISPLAY_B = "Display B";

    /**
     * Helper building a fully populated EnumConstant.
     */
    private EnumConstant buildFull(final String name, final String code, final String system,
            final Optional<String> display) {
        return EnumConstant.builder()
                .withConstantName(name)
                .withCode(code)
                .withSystem(system)
                .withDisplay(display)
                .build();
    }

    // ------------------------------------------------------------------
    // Builder / construction
    // ------------------------------------------------------------------

    @Test
    public void testBuilderSetsAllFields() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(NAME_A, sut.getConstantName());
        assertEquals(CODE_A, sut.getCode());
        assertEquals(SYSTEM_A, sut.getSystem());
        assertEquals(Optional.of(DISPLAY_A), sut.getDisplay());
    }

    @Test
    public void testBuilderDisplayDefaultsToEmptyOptional() {
        final EnumConstant sut = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_A)
                .withSystem(SYSTEM_A)
                .build();

        assertNotNull(sut);
        assertNotNull("display must never be null", sut.getDisplay());
        assertTrue("display should default to Optional.empty()", sut.getDisplay().isEmpty());
        assertEquals(Optional.empty(), sut.getDisplay());
    }

    @Test
    public void testBuilderAcceptsExplicitEmptyDisplay() {
        final EnumConstant sut = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_A)
                .withSystem(SYSTEM_A)
                .withDisplay(Optional.empty())
                .build();

        assertEquals(Optional.empty(), sut.getDisplay());
    }

    @Test
    public void testBuilderAcceptsEmptyStringDisplay() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(""));

        assertEquals(Optional.of(""), sut.getDisplay());
    }

    @Test
    public void testBuilderWithoutAnyValueYieldsNullStrings() {
        final EnumConstant sut = EnumConstant.builder().build();

        assertNull(sut.getConstantName());
        assertNull(sut.getCode());
        assertNull(sut.getSystem());
        assertEquals(Optional.empty(), sut.getDisplay());
    }

    @Test
    public void testBuilderIsRepeatableAndProducesIndependentInstances() {
        final EnumConstant.EnumConstantBuilder<?> builder = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_A)
                .withSystem(SYSTEM_A);

        final EnumConstant first = builder.build();
        final EnumConstant second = builder.withConstantName(NAME_B).build();

        assertNotSame(first, second);
        assertEquals(NAME_A, first.getConstantName());
        assertEquals(NAME_B, second.getConstantName());
        assertEquals(CODE_A, first.getCode());
        assertEquals(CODE_A, second.getCode());
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    @Test
    public void testGettersReturnExactlyTheGivenValues() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertThat(sut.getConstantName(), Matchers.is(NAME_A));
        assertThat(sut.getCode(), Matchers.is(CODE_A));
        assertThat(sut.getSystem(), Matchers.is(SYSTEM_A));
        assertThat(sut.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY_A)));
        assertThat(sut.getDisplay().orElse(null), Matchers.is(DISPLAY_A));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(sut, sut);
    }

    @Test
    public void testEqualsIsSymmetric() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(one, two);
        assertEquals(two, one);
    }

    @Test
    public void testEqualsIsTransitive() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant three = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(one, two);
        assertEquals(two, three);
        assertEquals(one, three);
    }

    @Test
    public void testEqualsIsNullReturnsFalse() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertNotEquals(null, sut);
        assertFalse(sut.equals(null));
    }

    @Test
    public void testEqualsWithOtherTypeReturnsFalse() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertFalse(sut.equals(NAME_A));
        assertFalse(sut.equals("some string"));
    }

    @Test
    public void testEqualsDistinguishesConstantName() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_B, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertNotEquals(one, two);
    }

    @Test
    public void testEqualsDistinguishesCode() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_B, SYSTEM_A, Optional.of(DISPLAY_A));

        assertNotEquals(one, two);
    }

    @Test
    public void testEqualsDistinguishesSystem() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_B, Optional.of(DISPLAY_A));

        assertNotEquals(one, two);
    }

    @Test
    public void testEqualsDistinguishesDisplay() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_B));
        final EnumConstant three = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.empty());

        assertNotEquals(one, two);
        assertNotEquals(one, three);
        assertNotEquals(two, three);
    }

    @Test
    public void testHashCodeIsEqualForEqualObjects() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(one, two);
        assertEquals(one.hashCode(), two.hashCode());
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertEquals(sut.hashCode(), sut.hashCode());
    }

    @Test
    public void testHashCodeDiffersForDistinctConstants() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_B, CODE_B, SYSTEM_B, Optional.of(DISPLAY_B));

        assertNotEquals(one, two);
        assertNotEquals(one.hashCode(), two.hashCode());
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringContainsAllFieldValues() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        final String printed = sut.toString();

        assertThat(printed, Matchers.notNullValue());
        assertThat(printed, Matchers.containsString("EnumConstant"));
        assertThat(printed, Matchers.containsString(NAME_A));
        assertThat(printed, Matchers.containsString(CODE_A));
        assertThat(printed, Matchers.containsString(SYSTEM_A));
        assertThat(printed, Matchers.containsString(DISPLAY_A));
    }

    @Test
    public void testToStringWithEmptyDisplay() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.empty());

        final String printed = sut.toString();

        assertThat(printed, Matchers.containsString(NAME_A));
        assertThat(printed, Matchers.containsString(CODE_A));
        assertThat(printed, Matchers.containsString(SYSTEM_A));
    }

    // ------------------------------------------------------------------
    // equalsOnSystemAndCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsOnSystemAndCodeIsReflexive() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertTrue(sut.equalsOnSystemAndCode(sut));
    }

    @Test
    public void testEqualsOnSystemAndCodeReturnsTrueForIdenticalConstants() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresDisplay() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_B));
        final EnumConstant three = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.empty());

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(one.equalsOnSystemAndCode(three));
        assertTrue(two.equalsOnSystemAndCode(three));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresConstantName() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_B, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresDisplayAndConstantName() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_B, CODE_B, SYSTEM_A, Optional.of(DISPLAY_B));

        assertTrue(one.equalsOnSystemAndCode(two));
        // full equality must still fail because display/constantName differ
        assertNotEquals(one, two);
    }

    @Test
    public void testEqualsOnSystemAndCodeReturnsFalseForDifferentSystem() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_B, Optional.of(DISPLAY_A));

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeReturnsFalseForDifferentCode() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_A, CODE_B, SYSTEM_A, Optional.of(DISPLAY_A));

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeReturnsFalseForDifferentSystemAndCode() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant two = buildFull(NAME_B, CODE_B, SYSTEM_B, Optional.of(DISPLAY_B));

        assertFalse(one.equalsOnSystemAndCode(two));
    }

    @Test
    public void testEqualsOnSystemAndCodeComparesCaseSensitively() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant upperCode = buildFull(NAME_A, CODE_A.toUpperCase(), SYSTEM_A, Optional.of(DISPLAY_A));
        final EnumConstant upperSystem = buildFull(NAME_A, CODE_A, SYSTEM_A.toUpperCase(), Optional.of(DISPLAY_A));

        assertFalse(one.equalsOnSystemAndCode(upperCode));
        assertFalse(one.equalsOnSystemAndCode(upperSystem));
    }

    @Test
    public void testEqualsOnSystemAndCodeWithBothEmptyDisplays() {
        final EnumConstant one = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.empty());
        final EnumConstant two = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.empty());

        assertTrue(one.equalsOnSystemAndCode(two));
        assertEquals(one, two);
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullThrowsNullPointerException() {
        final EnumConstant sut = buildFull(NAME_A, CODE_A, SYSTEM_A, Optional.of(DISPLAY_A));

        sut.equalsOnSystemAndCode(null);
    }
}

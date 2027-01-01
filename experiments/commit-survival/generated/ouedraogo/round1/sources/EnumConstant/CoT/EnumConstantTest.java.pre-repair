
/*
 * Tests for de.fhlintstone.generator.valueset.EnumConstant
 */
package de.fhlintstone.generator.valueset;

import java.util.Optional;

import de.fhlintstone.generator.valueset.EnumConstant;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link EnumConstant}.
 */
public class EnumConstantTest {

    private static final String CONSTANT_NAME = "PUBLICATION_ACTIVE";
    private static final String CODE = "active";
    private static final String SYSTEM = "http://hl7.org/fhir/publication-status";
    private static final String DISPLAY = "Active";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static EnumConstant create(final String constantName,
                                       final String code,
                                       final String system,
                                       final Optional<String> display) {
        return EnumConstant.builder()
                .withConstantName(constantName)
                .withCode(code)
                .withSystem(system)
                .withDisplay(display)
                .build();
    }

    private static EnumConstant complete() {
        return create(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
    }

    // ==================================================================
    // 1. Builder / getters - basic functionality
    // ==================================================================

    @Test
    public void testBuilderReturnsNonNullBuilder() {
        assertNotNull(EnumConstant.builder());
    }

    @Test
    public void testGettersReturnValuesGivenToBuilder() {
        final EnumConstant cut = complete();

        assertEquals(CONSTANT_NAME, cut.getConstantName());
        assertEquals(CODE, cut.getCode());
        assertEquals(SYSTEM, cut.getSystem());
        assertEquals(Optional.of(DISPLAY), cut.getDisplay());
    }

    @Test
    public void testGetDisplayIsEmptyByDefault() {
        final EnumConstant cut = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .build();

        assertTrue(cut.getDisplay().isPresent() == false);
        assertEquals(Optional.empty(), cut.getDisplay());
    }

    @Test
    public void testGetDisplayIsAbsentForEmptyOptional() {
        final EnumConstant cut = create(CONSTANT_NAME, CODE, SYSTEM, Optional.empty());

        assertFalse(cut.getDisplay().isPresent());
        assertEquals(Optional.empty(), cut.getDisplay());
    }

    @Test
    public void testBuilderSettersAreChainableAndReturnSameBuilder() {
        final EnumConstant.EnumConstantBuilder builder = EnumConstant.builder();

        assertSame(builder, builder.withConstantName(CONSTANT_NAME));
        assertSame(builder, builder.withCode(CODE));
        assertSame(builder, builder.withSystem(SYSTEM));
        assertSame(builder, builder.withDisplay(Optional.of(DISPLAY)));

        final EnumConstant cut = builder.build();
        assertEquals(CONSTANT_NAME, cut.getConstantName());
        assertEquals(CODE, cut.getCode());
        assertEquals(SYSTEM, cut.getSystem());
        assertEquals(Optional.of(DISPLAY), cut.getDisplay());
    }

    @Test
    public void testBuildWithoutAnyValueYieldsAllNullProperties() {
        final EnumConstant cut = EnumConstant.builder().build();

        assertNull(cut.getConstantName());
        assertNull(cut.getCode());
        assertNull(cut.getSystem());
        // display is decorated with @Builder.Default -> always Optional.empty()
        assertEquals(Optional.empty(), cut.getDisplay());
    }

    @Test
    public void testRepeatedBuildFromSameBuilderProducesEqualInstances() {
        final EnumConstant.EnumConstantBuilder builder = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .withDisplay(Optional.of(DISPLAY));

        final EnumConstant first = builder.build();
        final EnumConstant second = builder.build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testChangingBuilderAfterBuildDoesNotAffectBuiltInstance() {
        final EnumConstant.EnumConstantBuilder builder = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .withDisplay(Optional.of(DISPLAY));

        final EnumConstant original = builder.build();
        builder.withCode("draft");

        assertEquals(CODE, original.getCode());
        assertEquals("draft", builder.build().getCode());
        assertNotEquals(original, builder.build());
    }

    @Test
    public void testOverwritingBuilderPropertyUsesLastValue() {
        final EnumConstant cut = EnumConstant.builder()
                .withCode("first")
                .withCode("second")
                .withConstantName(CONSTANT_NAME)
                .withSystem(SYSTEM)
                .withDisplay(Optional.of("First"))
                .withDisplay(Optional.of("Second"))
                .build();

        assertEquals("second", cut.getCode());
        assertEquals(Optional.of("Second"), cut.getDisplay());
    }

    // ==================================================================
    // 2. equalsOnSystemAndCode - basic functionality
    // ==================================================================

    @Test
    public void testEqualsOnSystemAndCodeForIdenticalInstances() {
        final EnumConstant left = complete();
        final EnumConstant right = complete();

        assertTrue(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void testEqualsOnSystemAndCodeIsReflexive() {
        final EnumConstant cut = complete();

        assertTrue(cut.equalsOnSystemAndCode(cut));
    }

    @Test
    public void testEqualsOnSystemAndCodeSymmetricForIdenticalInstances() {
        final EnumConstant left = complete();
        final EnumConstant right = complete();

        assertEquals(left.equalsOnSystemAndCode(right), right.equalsOnSystemAndCode(left));
    }

    @Test
    public void testEqualsOnSystemAndCodeFalseForDifferentCode() {
        final EnumConstant left = create(CONSTANT_NAME, "active", SYSTEM, Optional.of(DISPLAY));
        final EnumConstant right = create(CONSTANT_NAME, "draft", SYSTEM, Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
        assertFalse(right.equalsOnSystemAndCode(left));
    }

    @Test
    public void testEqualsOnSystemAndCodeFalseForDifferentSystem() {
        final EnumConstant left = create(CONSTANT_NAME, CODE, "http://example.org/status-a", Optional.of(DISPLAY));
        final EnumConstant right = create(CONSTANT_NAME, CODE, "http://example.org/status-b", Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
        assertFalse(right.equalsOnSystemAndCode(left));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresDisplayAndConstantName() {
        final EnumConstant left = create("NAME_A", CODE, SYSTEM, Optional.of("Display A"));
        final EnumConstant right = create("NAME_B", CODE, SYSTEM, Optional.of("Display B"));

        // documented behaviour: only system + code are relevant
        assertTrue(left.equalsOnSystemAndCode(right));
        assertTrue(right.equalsOnSystemAndCode(left));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresMissingDisplay() {
        final EnumConstant withDisplay = create(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        final EnumConstant withoutDisplay = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .build();

        assertTrue(withDisplay.equalsOnSystemAndCode(withoutDisplay));
        assertTrue(withoutDisplay.equalsOnSystemAndCode(withDisplay));
    }

    @Test
    public void testEqualsOnSystemAndCodeDiffersFromEquals() {
        final EnumConstant left = create("NAME_A", CODE, SYSTEM, Optional.of("Display A"));
        final EnumConstant right = create("NAME_B", CODE, SYSTEM, Optional.of("Display B"));

        // full value equality is false ...
        assertNotEquals(left, right);
        // ... but system+code equality is true
        assertTrue(left.equalsOnSystemAndCode(right));
    }

    // ==================================================================
    // 3. equalsOnSystemAndCode - edge cases and exceptions
    // ==================================================================

    @Test
    public void testEqualsOnSystemAndCodeWithNullThrowsNullPointerException() {
        final EnumConstant cut = complete();
        try {
            cut.equalsOnSystemAndCode(null);
            fail("Expected NullPointerException when comparing against null");
        } catch (final NullPointerException e) {
            // expected - the implementation dereferences 'other'
        }
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullSystemOfLeftOperandThrows() {
        final EnumConstant left = create(CONSTANT_NAME, CODE, null, Optional.of(DISPLAY));
        left.equalsOnSystemAndCode(complete());
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullCodeOfLeftOperandThrows() {
        final EnumConstant left = create(CONSTANT_NAME, null, SYSTEM, Optional.of(DISPLAY));
        left.equalsOnSystemAndCode(complete());
    }

    @Test
    public void testEqualsOnSystemAndCodeWithNullSystemOfRightOperandReturnsFalse() {
        final EnumConstant left = complete();
        final EnumConstant right = create(CONSTANT_NAME, CODE, null, Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void testEqualsOnSystemAndCodeWithNullCodeOfRightOperandReturnsFalse() {
        final EnumConstant left = complete();
        final EnumConstant right = create(CONSTANT_NAME, null, SYSTEM, Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void testEqualsOnSystemAndCodeWithNullDisplayOfRightOperandStaysTrue() {
        final EnumConstant left = create(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        final EnumConstant right = create(CONSTANT_NAME, CODE, SYSTEM, null);

        // Optional.equals(null) is false -> warning branch, result remains true
        assertTrue(left.equalsOnSystemAndCode(right));
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullConstantNameThrows() {
        final EnumConstant left = create(null, CODE, SYSTEM, Optional.of(DISPLAY));
        final EnumConstant right = create(null, CODE, SYSTEM, Optional.of(DISPLAY));

        // displays are equal, therefore constantName comparison is evaluated -> NPE
        left.equalsOnSystemAndCode(right);
    }

    @Test
    public void testEqualsOnSystemAndCodeShortCircuitsOnDifferingDisplay() {
        final EnumConstant left = create(null, CODE, SYSTEM, Optional.of("Display A"));
        final EnumConstant right = create(null, CODE, SYSTEM, Optional.of("Display B"));

        // differing display short circuits the || so the null constantName is never dereferenced
        assertTrue(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void testEqualsOnSystemAndCodeWithEmptyStrings() {
        final EnumConstant left = create("", "", "", Optional.of(""));
        final EnumConstant same = create("", "", "", Optional.of(""));
        final EnumConstant other = create("x", "y", "z", Optional.of("w"));

        assertTrue(left.equalsOnSystemAndCode(same));
        assertFalse(left.equalsOnSystemAndCode(other));
    }

    @Test
    public void testEqualsOnSystemAndCodeHandlesManyPairsConsistently() {
        final EnumConstant base = create("A", "code", "sys", Optional.of("d"));

        assertTrue(base.equalsOnSystemAndCode(create("A", "code", "sys", Optional.of("d"))));
        assertTrue(base.equalsOnSystemAndCode(create("B", "code", "sys", Optional.empty())));
        assertFalse(base.equalsOnSystemAndCode(create("A", "code2", "sys", Optional.of("d"))));
        assertFalse(base.equalsOnSystemAndCode(create("A", "code", "sys2", Optional.of("d"))));
        assertFalse(base.equalsOnSystemAndCode(create("A", "CODE", "SYS", Optional.of("D"))));
    }

    // ==================================================================
    // 4. equals / hashCode / toString (generated by Lombok)
    // ==================================================================

    @Test
    public void testEqualsIsReflexive() {
        final EnumConstant cut = complete();

        assertEquals(cut, cut);
        assertEquals(cut.hashCode(), cut.hashCode());
    }

    @Test
    public void testEqualsForEqualValues() {
        final EnumConstant left = complete();
        final EnumConstant right = complete();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testEqualsIsFalseForDifferentConstantName() {
        assertNotEquals(complete(), create("OTHER_NAME", CODE, SYSTEM, Optional.of(DISPLAY)));
    }

    @Test
    public void testEqualsIsFalseForDifferentCode() {
        assertNotEquals(complete(), create(CONSTANT_NAME, "draft", SYSTEM, Optional.of(DISPLAY)));
    }

    @Test
    public void testEqualsIsFalseForDifferentSystem() {
        assertNotEquals(complete(), create(CONSTANT_NAME, CODE, "http://other.example.org", Optional.of(DISPLAY)));
    }

    @Test
    public void testEqualsIsFalseForDifferentDisplay() {
        assertNotEquals(complete(), create(CONSTANT_NAME, CODE, SYSTEM, Optional.of("Draft")));
        assertNotEquals(complete(), create(CONSTANT_NAME, CODE, SYSTEM, Optional.empty()));
    }

    @Test
    public void testEqualsIsSymmetricAndTransitive() {
        final EnumConstant a = complete();
        final EnumConstant b = complete();
        final EnumConstant c = complete();

        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(b, c);
        assertEquals(a, c);
        assertEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsWithNullAndForeignType() {
        final EnumConstant cut = complete();

        assertNotEquals(null, cut);
        assertFalse(cut.equals(null));
        assertFalse(cut.equals("active"));
        assertFalse(cut.equals(new Object()));
    }

    @Test
    public void testHashCodeDiffersForClearlyDifferentValues() {
        final EnumConstant left = complete();
        final EnumConstant right = create("OTHER", "other-code", "other-system", Optional.of("Other"));

        assertNotEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testToStringContainsAllProperties() {
        final String text = complete().toString();

        assertThat(text, Matchers.startsWith("EnumConstant("));
        assertThat(text, Matchers.containsString("constantName=" + CONSTANT_NAME));
        assertThat(text, Matchers.containsString("code=" + CODE));
        assertThat(text, Matchers.containsString("system=" + SYSTEM));
        assertThat(text, Matchers.containsString("display=Optional[" + DISPLAY + "]"));
    }

    @Test
    public void testToStringForEmptyDisplay() {
        final String text = create(CONSTANT_NAME, CODE, SYSTEM, Optional.empty()).toString();

        assertThat(text, Matchers.containsString("display=Optional.empty"));
    }

    @Test
    public void testInstanceCanBeUsedAsHashMapKey() {
        final java.util.Map<EnumConstant, String> map = new java.util.HashMap<>();
        map.put(complete(), "value");

        assertEquals("value", map.get(complete()));
        assertEquals(1, map.size());

        map.put(create("OTHER", CODE, SYSTEM, Optional.of(DISPLAY)), "other");
        assertEquals(2, map.size());
    }
}

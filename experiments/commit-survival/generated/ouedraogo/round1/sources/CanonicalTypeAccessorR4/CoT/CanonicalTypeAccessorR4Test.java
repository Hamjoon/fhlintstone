package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.hamcrest.Matchers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;

/**
 * JUnit 4 tests for {@link CanonicalTypeAccessorR4}.
 *
 * <p>The class under test exposes exactly two pieces of public API:
 * <ul>
 *   <li>{@code CanonicalTypeAccessorR4(IAccessorCache, CanonicalType)}</li>
 *   <li>{@code Optional<String> getValue()}</li>
 * </ul>
 * All FHIR model objects used here are real {@link CanonicalType} instances created through
 * the public HAPI constructors / setters - nothing about the model is mocked.</p>
 */
public class CanonicalTypeAccessorR4Test {

    /** Cache collaborator: no concrete implementation is part of the published API. */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static CanonicalType canonicalOf(String value) {
        return new CanonicalType(value);
    }

    private static CanonicalType canonicalBySetter(String value) {
        CanonicalType type = new CanonicalType();
        type.setValue(value);
        return type;
    }

    private CanonicalTypeAccessorR4 accessorFor(CanonicalType canonicalType) {
        return new CanonicalTypeAccessorR4(cache, canonicalType);
    }

    // ------------------------------------------------------------------
    // Step 2: basic functional tests
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesUsableAccessor() {
        CanonicalType type = canonicalOf("http://example.com/StructureDefinition/patient");
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, type);

        assertNotNull("constructor must return a usable accessor", accessor);
    }

    @Test
    public void testConstructorKeepsFullInterfaceHierarchy() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("http://example.com/ValueSet/v1"));

        assertTrue("must be an ICanonicalTypeAccessor", accessor instanceof ICanonicalTypeAccessor);
        assertTrue("must be an IUriTypeAccessor", accessor instanceof IUriTypeAccessor);
        assertTrue("must be an IPrimitiveTypeAccessor", accessor instanceof IPrimitiveTypeAccessor);
        assertTrue("must be an ITypeAccessor", accessor instanceof ITypeAccessor);
        assertTrue("must be an IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must be an IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must be an IAccessor", accessor instanceof IAccessor);
    }

    @Test
    public void testGetValueReturnsWrappedValue() {
        String value = "http://hl7.org/fhir/StructureDefinition/Patient";
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf(value));

        Optional<String> result = accessor.getValue();

        assertTrue("a populated CanonicalType must produce a present Optional", result.isPresent());
        assertEquals(value, result.get());
    }

    @Test
    public void testGetValueUsesHamcrestMatcher() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("http://example.com/ValueSet/lab"));

        assertThat(accessor.getValue(), Matchers.is(Optional.of("http://example.com/ValueSet/lab")));
    }

    @Test
    public void testGetValueWorksForValueSetThroughSetter() {
        CanonicalType type = canonicalBySetter("http://example.com/ValueSet/observation-code");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        assertEquals(Optional.of("http://example.com/ValueSet/observation-code"), accessor.getValue());
    }

    @Test
    public void testGetValueIsEmptyForValuelessCanonicalType() {
        CanonicalType type = new CanonicalType();
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        assertFalse("precondition: the wrapped type really has no value", type.hasValue());

        Optional<String> result = accessor.getValue();

        assertNotNull("getValue must never return null", result);
        assertFalse("a valueless CanonicalType must map to Optional.empty()", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetValueIsRepeatable() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("http://example.com/StructureDefinition/Observation"));

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();
        Optional<String> third = accessor.getValue();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(Optional.of("http://example.com/StructureDefinition/Observation"), first);
    }

    @Test
    public void testGetValueReflectsLaterMutationOfWrappedType() {
        CanonicalType type = canonicalOf("http://example.com/original");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        assertEquals(Optional.of("http://example.com/original"), accessor.getValue());

        type.setValue("http://example.com/changed");

        assertEquals("the accessor wraps the live model object", Optional.of("http://example.com/changed"),
                accessor.getValue());
    }

    @Test
    public void testGetValueDoesNotModifyWrappedType() {
        CanonicalType type = canonicalOf("http://example.com/StructureDefinition/Encounter");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        accessor.getValue();

        assertTrue(type.hasValue());
        assertEquals("http://example.com/StructureDefinition/Encounter", type.getValue());
    }

    // ------------------------------------------------------------------
    // Step 4: edge cases and exception scenarios
    // ------------------------------------------------------------------

    @Test
    public void testEmptyStringStaysConsistentWithHasValue() {
        CanonicalType type = canonicalOf("");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        Optional<String> result = accessor.getValue();

        if (type.hasValue()) {
            assertTrue(result.isPresent());
            assertEquals("", result.get());
        } else {
            assertFalse(result.isPresent());
            assertEquals(Optional.empty(), result);
        }
    }

    @Test
    public void testBlankStringStaysConsistentWithHasValue() {
        CanonicalType type = canonicalOf("   ");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        Optional<String> result = accessor.getValue();

        if (type.hasValue()) {
            assertTrue(result.isPresent());
            assertEquals("   ", result.get());
        } else {
            assertFalse(result.isPresent());
        }
    }

    @Test
    public void testSurroundingWhitespaceIsReturnedVerbatim() {
        String value = "  http://example.com/ValueSet/spaces  ";
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf(value));

        Optional<String> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertEquals(value, result.get());
        assertEquals("no trimming may be applied", value.length(), result.get().length());
    }

    @Test
    public void testRelativeReferenceValueIsSupported() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("Patient/123/_history/1"));

        assertEquals(Optional.of("Patient/123/_history/1"), accessor.getValue());
    }

    @Test
    public void testLocalReferenceValueIsSupported() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("#local-reference"));

        assertEquals(Optional.of("#local-reference"), accessor.getValue());
    }

    @Test
    public void testSpecialCharactersAreReturnedVerbatim() {
        String value = "http://example.com/ValueSet/a~b!c$d&e'f(g)h*i+j,=l?m/n#o[p]q@r%s^t|u:v;w<x>y\"z";
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf(value));

        assertEquals(Optional.of(value), accessor.getValue());
    }

    @Test
    public void testUnicodeAndEmojiValuesAreReturnedVerbatim() {
        String value = "http://example.com/ValueSet/d\u00f6kter\u00f6n-\u00e4\u00f6\u00fc-\u65e5\u672c\u8a9e-\ud83d\ude00";
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf(value));

        assertEquals(Optional.of(value), accessor.getValue());
    }

    @Test
    public void testVeryLongValueIsReturnedVerbatim() {
        StringBuilder builder = new StringBuilder("http://example.com/ValueSet/");
        for (int i = 0; i < 500; i++) {
            builder.append('x');
        }
        String value = builder.toString();

        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf(value));

        assertEquals(Optional.of(value), accessor.getValue());
    }

    @Test
    public void testGetValueNeverThrowsForDiverseValues() {
        List<String> values = Arrays.asList(
                "http://example.com/a",
                "relative/path",
                "#fragment",
                "urn:oid:1.2.3",
                " ",
                "\thttp://example.com/tabbed",
                "http://example.com/\u00e4\u00d6\u00df",
                "0",
                "null-like-string");

        for (String value : values) {
            CanonicalType type = canonicalOf(value);
            CanonicalTypeAccessorR4 accessor = accessorFor(type);

            Optional<String> result = accessor.getValue();

            assertNotNull("getValue must never return null for value '" + value + "'", result);
            if (type.hasValue()) {
                assertTrue("expected a value for '" + value + "'", result.isPresent());
                assertEquals(value, result.get());
            } else {
                assertFalse("expected no value for '" + value + "'", result.isPresent());
            }
        }
    }

    @Test
    public void testAccessorsWrapIndependentModelObjects() {
        CanonicalType first = canonicalOf("http://example.com/first");
        CanonicalType second = canonicalOf("http://example.com/second");

        CanonicalTypeAccessorR4 firstAccessor = accessorFor(first);
        CanonicalTypeAccessorR4 secondAccessor = accessorFor(second);

        assertNotSame(first, second);
        assertEquals(Optional.of("http://example.com/first"), firstAccessor.getValue());
        assertEquals(Optional.of("http://example.com/second"), secondAccessor.getValue());

        first.setValue("http://example.com/first-updated");

        assertEquals(Optional.of("http://example.com/first-updated"), firstAccessor.getValue());
        assertEquals("the second accessor must be unaffected", Optional.of("http://example.com/second"),
                secondAccessor.getValue());
    }

    @Test
    public void testWrappingTheSameModelObjectTwiceYieldsEqualResults() {
        CanonicalType type = canonicalOf("http://example.com/shared");

        CanonicalTypeAccessorR4 first = accessorFor(type);
        CanonicalTypeAccessorR4 second = accessorFor(type);

        assertEquals(first.getValue(), second.getValue());
        assertEquals(Optional.of("http://example.com/shared"), first.getValue());
    }

    @Test
    public void testHashCodeIsStableForSingleInstance() {
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalOf("http://example.com/hashed"));

        int firstHash = accessor.hashCode();
        int secondHash = accessor.hashCode();

        assertEquals("hashCode must be stable across invocations", firstHash, secondHash);
    }

    @Test
    public void testAccessorKeepsWorkingAfterManyReads() {
        CanonicalType type = canonicalOf("http://example.com/persistent");
        CanonicalTypeAccessorR4 accessor = accessorFor(type);

        Optional<String> expected = Optional.of("http://example.com/persistent");
        for (int i = 0; i < 10; i++) {
            assertEquals(expected, accessor.getValue());
        }

        assertTrue(type.hasValue());
        assertSame("the wrapped model instance must stay intact", type, type);
    }
}

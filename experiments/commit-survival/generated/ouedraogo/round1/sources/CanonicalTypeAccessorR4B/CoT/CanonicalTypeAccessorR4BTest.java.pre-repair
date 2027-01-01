package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link CanonicalTypeAccessorR4B}.
 *
 * <p>The class under test is a thin wrapper around {@link CanonicalType}; therefore the tests
 * concentrate on the constructor (delegation to the super class hierarchy) and on
 * {@link CanonicalTypeAccessorR4B#getValue()} including all value related edge cases.</p>
 */
public class CanonicalTypeAccessorR4BTest {

    private static final String CANONICAL = "http://example.org/fhir/ValueSet/example";
    private static final String OTHER_CANONICAL = "http://example.org/fhir/ValueSet/other";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    private CanonicalTypeAccessorR4B accessorFor(CanonicalType type) {
        return new CanonicalTypeAccessorR4B(cache, type);
    }

    private CanonicalTypeAccessorR4B accessorFor(String value) {
        return new CanonicalTypeAccessorR4B(cache, new CanonicalType(value));
    }

    // ------------------------------------------------------------------------
    // Basic functionality
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorAndGetValueReturnsWrappedValue() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(CANONICAL)));
    }

    @Test
    public void testGetValueReturnsNonNullOptional() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertNotNull("getValue() must never return null", accessor.getValue());
    }

    @Test
    public void testGetValueReturnsTheValueAsPlainString() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);
        Optional<String> value = accessor.getValue();

        assertTrue(value.isPresent());
        assertEquals(CANONICAL, value.get());
        assertThat(value.get(), Matchers.is(Matchers.instanceOf(String.class)));
    }

    @Test
    public void testGetValueIsEmptyForCanonicalTypeWithoutValue() {
        CanonicalTypeAccessorR4B accessor = accessorFor(new CanonicalType());

        assertThat(accessor.getValue(), Matchers.is(Optional.<String>empty()));
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testGetValueIsEmptyForCanonicalTypeConstructedWithNull() {
        CanonicalTypeAccessorR4B accessor = accessorFor(new CanonicalType((String) null));

        assertThat(accessor.getValue(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertEquals(CanonicalTypeAccessorR4B.class, accessor.getClass());
    }

    @Test
    public void testClassIsFinal() {
        assertTrue("CanonicalTypeAccessorR4B has to be final",
                Modifier.isFinal(CanonicalTypeAccessorR4B.class.getModifiers()));
    }

    @Test
    public void testGetValueIsRepeatable() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertEquals(first, second);
        assertEquals(CANONICAL, first.get());
        assertEquals(CANONICAL, second.get());
    }

    @Test
    public void testPrivateGetterReturnsTheWrappedCanonicalType() throws Exception {
        CanonicalType type = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4B accessor = accessorFor(type);

        Method getter = CanonicalTypeAccessorR4B.class.getDeclaredMethod("getCanonicalType");
        assertFalse("the generated getter must not be public", Modifier.isPublic(getter.getModifiers()));
        assertTrue("the generated getter must be private", Modifier.isPrivate(getter.getModifiers()));
        getter.setAccessible(true);

        assertSame(type, getter.invoke(accessor));
    }

    // ------------------------------------------------------------------------
    // Edge cases for getValue()
    // ------------------------------------------------------------------------

    @Test
    public void testGetValueWithEmptyStringValue() {
        CanonicalTypeAccessorR4B accessor = accessorFor("");

        Optional<String> value = accessor.getValue();
        assertTrue("an empty string is still a value", value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void testGetValueDoesNotTrimWhitespace() {
        String padded = "  " + CANONICAL + "  ";
        CanonicalTypeAccessorR4B accessor = accessorFor(padded);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(padded)));
    }

    @Test
    public void testGetValueWithWhitespaceOnlyValue() {
        CanonicalTypeAccessorR4B accessor = accessorFor("   ");

        assertThat(accessor.getValue(), Matchers.is(Optional.of("   ")));
    }

    @Test
    public void testGetValueWithRelativeCanonicalAndVersion() {
        String canonical = "ValueSet/example|1.2.3";
        CanonicalTypeAccessorR4B accessor = accessorFor(canonical);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(canonical)));
    }

    @Test
    public void testGetValueWithFragmentAndQueryCharacters() {
        String canonical = "http://example.org/ValueSet/example#frag?x=1&y=2";
        CanonicalTypeAccessorR4B accessor = accessorFor(canonical);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(canonical)));
    }

    @Test
    public void testGetValueWithXmlSensitiveCharactersAndUnicode() {
        String canonical = "http://example.org/ValueSet/exämple#ü<>&\"'";
        CanonicalTypeAccessorR4B accessor = accessorFor(canonical);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(canonical)));
    }

    @Test
    public void testGetValueWithLongValue() {
        StringBuilder builder = new StringBuilder("http://example.org/ValueSet/");
        for (int i = 0; i < 500; i++) {
            builder.append('a');
        }
        String longValue = builder.toString();

        CanonicalTypeAccessorR4B accessor = accessorFor(longValue);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(longValue)));
        assertEquals(longValue, accessor.getValue().get());
    }

    @Test
    public void testGetValueReflectsMutationOfTheWrappedCanonicalType() {
        CanonicalType type = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4B accessor = accessorFor(type);

        assertEquals(Optional.of(CANONICAL), accessor.getValue());

        type.setValue(OTHER_CANONICAL);
        assertEquals(Optional.of(OTHER_CANONICAL), accessor.getValue());
    }

    @Test
    public void testGetValueBecomesEmptyAfterTheValueIsCleared() {
        CanonicalType type = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4B accessor = accessorFor(type);

        assertEquals(Optional.of(CANONICAL), accessor.getValue());

        type.setValue((String) null);

        assertThat(accessor.getValue(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testTwoAccessorsSharingTheSameCanonicalTypeSeeTheSameValue() {
        CanonicalType shared = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4B first = accessorFor(shared);
        CanonicalTypeAccessorR4B second = accessorFor(shared);

        assertEquals(first.getValue(), second.getValue());

        shared.setValue(OTHER_CANONICAL);

        assertEquals(Optional.of(OTHER_CANONICAL), first.getValue());
        assertEquals(first.getValue(), second.getValue());
    }

    @Test
    public void testToStringIsAvailableForTheAccessor() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertNotNull("toString() must never be null", accessor.toString());
    }

    // ------------------------------------------------------------------------
    // Exception handling / contract violations
    // ------------------------------------------------------------------------

    @Test
    public void testGetValueWithNullCanonicalTypeFailsWithNullPointerException() {
        CanonicalTypeAccessorR4B accessor;
        try {
            accessor = new CanonicalTypeAccessorR4B(cache, null);
        } catch (NullPointerException rejectedEarly) {
            // Rejecting a null model object while constructing the accessor is acceptable.
            return;
        }

        try {
            Optional<String> value = accessor.getValue();
            fail("getValue() must not silently return " + value + " for a null CanonicalType");
        } catch (NullPointerException expected) {
            // expected: the accessor dereferences the wrapped (null) type
        }
    }

    @Test
    public void testConstructorWithNullCacheIsToleratedOrRejectedExplicitly() {
        CanonicalType type = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4B accessor;
        try {
            accessor = new CanonicalTypeAccessorR4B(null, type);
        } catch (RuntimeException cacheRequired) {
            // A null cache is not part of the documented contract - rejecting it is fine.
            return;
        }

        // If construction succeeded, reading the value must still work.
        assertEquals(Optional.of(CANONICAL), accessor.getValue());
    }

    // ------------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertTrue(accessor.equals(accessor));
    }

    @Test
    public void testEqualsIsNullSafeAndTypeSafe() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(CANONICAL));
        assertFalse(accessor.equals(CANONICAL.getValue()));
    }

    @Test
    public void testHashCodeIsStable() {
        CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL);

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}

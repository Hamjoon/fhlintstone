package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Tests for {@link CanonicalTypeAccessorR4B}.
 *
 * <p>Only the API surface that is actually published for this class is exercised:
 * <ul>
 *   <li>{@code CanonicalTypeAccessorR4B(IAccessorCache, CanonicalType)}</li>
 *   <li>{@code Optional<String> getValue()}</li>
 * </ul>
 * plus smoke tests for the inherited R4B accessor hierarchy. {@code IAccessorCache} has no
 * concrete implementation in the published API, therefore a plain stub is used for it; the
 * wrapped {@link CanonicalType} is always a real object.
 */
public class CanonicalTypeAccessorR4BTest {

    private static final String CANONICAL_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String VERSIONED_CANONICAL_URL =
            "http://hl7.org/fhir/StructureDefinition/Patient|1.2.3";

    private IAccessorCache cache;
    private CanonicalType canonicalType;
    private CanonicalTypeAccessorR4B accessor;

    @Before
    public void setUp() {
        // The cache is only a management hook for the accessor; no concrete implementation is
        // published by the library, so a neutral stand-in is used here.
        cache = Mockito.mock(IAccessorCache.class);
        canonicalType = new CanonicalType();
        accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
    }

    // ------------------------------------------------------------------
    // Step 2 - basic functionality of every public member
    // ------------------------------------------------------------------

    /** Method 1: the constructor builds a usable wrapper around the given model object. */
    @Test
    public void constructorWrapsGivenCanonicalType() {
        assertNotNull("the constructor must return a usable accessor", accessor);
        CanonicalType populated = new CanonicalType();
        populated.setValue(CANONICAL_URL);

        CanonicalTypeAccessorR4B populatedAccessor = new CanonicalTypeAccessorR4B(cache, populated);

        assertNotNull(populatedAccessor);
        assertEquals(Optional.of(CANONICAL_URL), populatedAccessor.getValue());
    }

    /** Method 1 (side-effect free): construction must not change the wrapped model object. */
    @Test
    public void constructorDoesNotModifyTheWrappedModelObject() {
        assertFalse("precondition: the fixture is empty", canonicalType.hasValue());
        assertNull(canonicalType.getValue());

        new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertFalse("construction must not populate the model", canonicalType.hasValue());
        assertNull(canonicalType.getValue());
    }

    /** Method 2: no value -> {@link Optional#empty()}, never {@code null}. */
    @Test
    public void getValueReturnsEmptyOptionalWhenWrappedTypeHasNoValue() {
        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertFalse(value.isPresent());
        assertThat(value, Matchers.equalTo(Optional.<String>empty()));
    }

    /** Method 2: a value -> {@link Optional} carrying exactly that value. */
    @Test
    public void getValueReturnsPresentOptionalWithTheWrappedValue() {
        canonicalType.setValue(CANONICAL_URL);

        Optional<String> value = accessor.getValue();

        assertTrue(value.isPresent());
        assertEquals(CANONICAL_URL, value.get());
        assertThat(value, Matchers.equalTo(Optional.of(CANONICAL_URL)));
    }

    /** Method 2: repeated calls are stable (idempotent, no hidden state). */
    @Test
    public void getValueIsIdempotentAndNeverReturnsNull() {
        canonicalType.setValue(CANONICAL_URL);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertEquals(Optional.of(CANONICAL_URL), first);
    }

    // ------------------------------------------------------------------
    // Step 3/4 - edge cases, degenerate input and error scenarios
    // ------------------------------------------------------------------

    /** Edge case: the accessor wraps (not copies) the model object, so it stays in sync. */
    @Test
    public void getValueFollowsTheLiveStateOfTheWrappedType() {
        assertFalse(accessor.getValue().isPresent());

        canonicalType.setValue(CANONICAL_URL);
        assertEquals(Optional.of(CANONICAL_URL), accessor.getValue());

        canonicalType.setValue(VERSIONED_CANONICAL_URL);
        assertEquals(Optional.of(VERSIONED_CANONICAL_URL), accessor.getValue());

        canonicalType.setValue(null);
        assertFalse("clearing the model must yield an empty Optional again",
                accessor.getValue().isPresent());
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Edge case: for arbitrary/degenerate strings the presence of the Optional must always be
     * exactly what {@link CanonicalType#hasValue()} reports - the accessor adds no policy of
     * its own (no trimming, no blank rejection).
     */
    @Test
    public void getValuePresenceAlwaysMirrorsHasValue() {
        List<String> candidates = Arrays.asList(
                "", " ", "  \t ", "\n", "a", CANONICAL_URL, VERSIONED_CANONICAL_URL,
                "urn:oid:1.2.276", "relative#fragment", "\"quoted\"", "uml\u00e4ut\u2713",
                repeat('x', 512));

        for (String candidate : candidates) {
            CanonicalType type = new CanonicalType();
            type.setValue(candidate);
            CanonicalTypeAccessorR4B localAccessor = new CanonicalTypeAccessorR4B(cache, type);

            Optional<String> localValue = localAccessor.getValue();
            assertNotNull(localValue);
            assertEquals("presence mismatch for <" + candidate + ">",
                    type.hasValue(), localValue.isPresent());
            if (type.hasValue()) {
                assertEquals("value mismatch for <" + candidate + ">", candidate, localValue.get());
            }
        }
    }

    /** Edge case: reading must never write back into the wrapped model object. */
    @Test
    public void getValueDoesNotPopulateTheWrappedModelObject() {
        assertFalse(canonicalType.hasValue());

        accessor.getValue();
        accessor.getValue();

        assertFalse("getValue() must not create a value", canonicalType.hasValue());
        assertNull(canonicalType.getValue());
    }

    /** Edge case: two accessors keep their own model objects (no shared/static state). */
    @Test
    public void separateAccessorsKeepTheirOwnModelObjects() {
        CanonicalType otherType = new CanonicalType();
        otherType.setValue(VERSIONED_CANONICAL_URL);
        CanonicalTypeAccessorR4B otherAccessor = new CanonicalTypeAccessorR4B(cache, otherType);

        canonicalType.setValue(CANONICAL_URL);

        assertEquals(Optional.of(CANONICAL_URL), accessor.getValue());
        assertEquals(Optional.of(VERSIONED_CANONICAL_URL), otherAccessor.getValue());

        CanonicalType emptyOther = new CanonicalType();
        CanonicalTypeAccessorR4B emptyOtherAccessor = new CanonicalTypeAccessorR4B(cache, emptyOther);
        assertFalse(emptyOtherAccessor.getValue().isPresent());
        assertEquals(Optional.of(CANONICAL_URL), accessor.getValue());
    }

    /** Error scenario: a missing model object must fail fast - or at least never fake a value. */
    @Test
    public void nullCanonicalTypeIsRejectedOrCannotProduceAValue() {
        try {
            CanonicalTypeAccessorR4B nullModelAccessor = new CanonicalTypeAccessorR4B(cache, null);
            try {
                Optional<String> value = nullModelAccessor.getValue();
                assertFalse("a null model object must never yield a value", value.isPresent());
            } catch (NullPointerException expected) {
                // acceptable: dereferencing the absent model object fails fast
            }
        } catch (NullPointerException expected) {
            // acceptable: the accessor refuses to wrap a missing model object
        }
    }

    /** Error scenario: the cache is only a management hook and must not influence getValue(). */
    @Test
    public void accessorStillExposesTheValueWhenNoCacheIsSupplied() {
        canonicalType.setValue(CANONICAL_URL);
        try {
            CanonicalTypeAccessorR4B noCacheAccessor = new CanonicalTypeAccessorR4B(null, canonicalType);
            assertEquals(Optional.of(CANONICAL_URL), noCacheAccessor.getValue());
        } catch (NullPointerException expected) {
            // acceptable: a cache may be mandatory - the important part is that no
            // UnsupportedOperationException / IllegalStateException leaks out of getValue()
        }
    }

    // ------------------------------------------------------------------
    // Inherited R4B accessor surface (smoke tests)
    // ------------------------------------------------------------------

    /** Contract: the wrapper participates in the whole published accessor hierarchy. */
    @Test
    public void accessorImplementsTheFullR4BAccessorContract() {
        assertTrue(accessor instanceof CanonicalTypeAccessorR4B);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof UriTypeAccessorR4B);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    /** Smoke test: rendering the wrapper must not blow up for empty or populated models. */
    @Test
    public void inheritedToStringIsSafe() {
        assertNotNull(accessor.toString());

        canonicalType.setValue(CANONICAL_URL);
        assertNotNull(accessor.toString());
    }

    /** Smoke test: the child collection of a primitive type is available and well formed. */
    @Test
    public void inheritedChildLookupIsWellFormed() {
        Iterable<IPropertyAccessor> children = accessor.children();
        assertNotNull("children() must return a collection, not null", children);

        Optional<IPropertyAccessor> child = accessor.getChildByName("value");
        assertNotNull("getChildByName() must return an Optional, not null", child);
    }

    /**
     * Exception path: {@code getStringifiedValue()} declares {@link UnsupportedTypeException};
     * either it yields a value or it signals the unsupported type through that checked
     * exception - a runtime exception would be a contract violation.
     */
    @Test
    public void inheritedGetStringifiedValueSignalsUnsupportedTypesViaCheckedException() {
        canonicalType.setValue(CANONICAL_URL);
        try {
            Optional<StringifiedValue> stringifiedValue = accessor.getStringifiedValue();
            assertNotNull(stringifiedValue);
        } catch (UnsupportedTypeException expected) {
            // documented behaviour: the type is not stringify-able
        }
    }

    private static String repeat(char c, int times) {
        StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(c);
        }
        return builder.toString();
    }
}

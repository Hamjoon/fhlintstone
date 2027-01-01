/*
 * Fhlintstone FHIR implementation generator - test suite for CanonicalTypeAccessorR5
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CanonicalTypeAccessorR5}.
 *
 * <p>The class under test is a thin, final wrapper: it stores the wrapped
 * {@link CanonicalType} (exposed only through a private Lombok getter) and maps
 * {@code hasValue()} onto {@link Optional}.</p>
 *
 * <p>No real {@link IAccessorCache} can be built from the published API (it is a
 * lookup-only interface with no factory), so an inert Mockito mock is handed to the
 * super-constructor chain; this keeps any internal registration side effect harmless.</p>
 */
public class CanonicalTypeAccessorR5Test {

    private static final String STRUCTURE_DEFINITION_URL =
            "http://example.org/fhir/StructureDefinition/patient";
    private static final String OTHER_STRUCTURE_DEFINITION_URL =
            "http://example.org/fhir/StructureDefinition/organization";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------ helpers

    private CanonicalTypeAccessorR5 accessorFor(final CanonicalType canonicalType) {
        return new CanonicalTypeAccessorR5(cache, canonicalType);
    }

    private Optional<String> valueOf(final CanonicalType canonicalType) {
        return accessorFor(canonicalType).getValue();
    }

    // ------------------------------------------------------- constructor wiring

    /**
     * Typical use case: a fully populated CanonicalType is wrapped and the resulting
     * object honours the complete accessor interface hierarchy while still reading
     * from the very instance that was passed in.
     */
    @Test
    public void constructorWrapsGivenTypeAndExposesFullAccessorContract() {
        final CanonicalType type = new CanonicalType(STRUCTURE_DEFINITION_URL);

        final CanonicalTypeAccessorR5 accessor = accessorFor(type);

        assertNotNull("construction must yield an instance", accessor);
        assertTrue(accessor instanceof CanonicalTypeAccessorR5);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BaseAccessorR5);

        // the wrapper must delegate to the wrapped instance, not to a copy
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));
    }

    /** Construction must also work for a type that carries no value at all. */
    @Test
    public void constructorAcceptsUnsetValueWithoutFailing() {
        final CanonicalType type = new CanonicalType();

        final CanonicalTypeAccessorR5 accessor = accessorFor(type);

        assertNotNull(accessor);
        assertThat(accessor.getValue(),
                Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
    }

    /** Accessors are independent: each one reflects only its own wrapped type. */
    @Test
    public void constructorIsRepeatableAndKeepsAccessorsIndependent() {
        final CanonicalType first = new CanonicalType(STRUCTURE_DEFINITION_URL);
        final CanonicalType second = new CanonicalType(OTHER_STRUCTURE_DEFINITION_URL);

        final CanonicalTypeAccessorR5 firstAccessor = accessorFor(first);
        final CanonicalTypeAccessorR5 secondAccessor = accessorFor(second);

        assertThat(firstAccessor.getValue(), Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));
        assertThat(secondAccessor.getValue(), Matchers.equalTo(Optional.of(OTHER_STRUCTURE_DEFINITION_URL)));
    }

    // -------------------------------------------------------- getValue() basics

    /** Typical use case: a present value is unwrapped into a non-empty Optional. */
    @Test
    public void getValueReturnsWrappedValueWhenPresent() {
        final CanonicalType type = new CanonicalType(STRUCTURE_DEFINITION_URL);

        final Optional<String> value = accessorFor(type).getValue();

        assertThat(value.isPresent(), Matchers.is(true));
        assertThat(value, Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));
    }

    /** Canonicals may be relative references or carry fragments; they are echoed verbatim. */
    @Test
    public void getValueEchoesRelativeReferencesAndFragmentsVerbatim() {
        final String relative = "Patient/123/_history/2";
        final String withFragment = STRUCTURE_DEFINITION_URL + "#gender";
        final String urn = "urn:oid:1.2.3.4";

        assertThat(valueOf(new CanonicalType(relative)), Matchers.equalTo(Optional.of(relative)));
        assertThat(valueOf(new CanonicalType(withFragment)), Matchers.equalTo(Optional.of(withFragment)));
        assertThat(valueOf(new CanonicalType(urn)), Matchers.equalTo(Optional.of(urn)));
    }

    /** Long, unusual-but-legal payloads survive unchanged. */
    @Test
    public void getValueHandlesLongAndSpecialCharacterPayloads() {
        final StringBuilder builder = new StringBuilder("http://example.org/fhir/StructureDefinition/x");
        for (int i = 0; i < 200; i++) {
            builder.append('-').append(i);
        }
        final String longValue = builder.toString();

        assertThat(valueOf(new CanonicalType(longValue)), Matchers.equalTo(Optional.of(longValue)));
    }

    /** The method must never return a null Optional - callers rely on Optional chaining. */
    @Test
    public void getValueNeverReturnsNullOptional() {
        assertNotNull(valueOf(new CanonicalType(STRUCTURE_DEFINITION_URL)));
        assertNotNull(valueOf(new CanonicalType()));
        assertNotNull(valueOf(new CanonicalType("")));
    }

    /** The accessor is a live view: it tracks mutations of the wrapped type. */
    @Test
    public void getValueTracksMutationsOfTheWrappedType() {
        final CanonicalType type = new CanonicalType();
        final CanonicalTypeAccessorR5 accessor = accessorFor(type);

        assertThat(accessor.getValue(), Matchers.<Optional<String>>equalTo(Optional.<String>empty()));

        type.setValue(STRUCTURE_DEFINITION_URL);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));

        type.setValue(OTHER_STRUCTURE_DEFINITION_URL);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(OTHER_STRUCTURE_DEFINITION_URL)));

        type.setValue(null);
        assertThat(accessor.getValue(), Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
    }

    /** Repeated invocations are idempotent. */
    @Test
    public void getValueIsStableAcrossRepeatedCalls() {
        final CanonicalTypeAccessorR5 accessor = accessorFor(new CanonicalType(STRUCTURE_DEFINITION_URL));

        assertThat(accessor.getValue(), Matchers.equalTo(accessor.getValue()));
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));
    }

    // ------------------------------------------- getValue() absence / blank cases

    /**
     * Error / edge scenario: absent and blank payloads.
     *
     * <p>HAPI's notion of "has a value" is deliberately not re-implemented here
     * (some releases treat whitespace-only strings as absent, others do not), so the
     * expectation is derived from the very instance under test: the accessor must
     * report presence exactly when the wrapped type reports {@code hasValue()}.</p>
     */
    @Test
    public void getValueReportsAbsenceExactlyAsTheWrappedTypeReportsHasValue() {
        final String[] candidates = {null, "", " ", "   ", "\t", "\n\r", " \t "};

        for (final String candidate : candidates) {
            final CanonicalType type = new CanonicalType();
            type.setValue(candidate);

            final CanonicalTypeAccessorR5 accessor = accessorFor(type);
            final Optional<String> value = accessor.getValue();

            assertNotNull("getValue() must never return null", value);
            assertThat("presence must mirror hasValue() for '" + candidate + "'",
                    value.isPresent(), Matchers.is(type.hasValue()));

            if (type.hasValue()) {
                assertThat(value, Matchers.equalTo(Optional.of(candidate)));
            } else {
                assertThat(value, Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
            }
        }
    }

    /** A freshly created type is indistinguishable from an explicitly cleared one. */
    @Test
    public void getValueTreatsFreshAndClearedTypesIdentically() {
        final CanonicalType fresh = new CanonicalType();
        final CanonicalType cleared = new CanonicalType(STRUCTURE_DEFINITION_URL);
        cleared.setValue(null);

        assertThat(valueOf(fresh), Matchers.equalTo(valueOf(cleared)));
        assertThat(valueOf(fresh), Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
    }

    // ------------------------------- inherited behaviour, identity and encapsulation

    /** Two accessors over the *same* instance must agree on every observable value. */
    @Test
    public void twoAccessorsOverTheSameWrappedInstanceAgreeOnObservableValues() {
        final CanonicalType type = new CanonicalType(STRUCTURE_DEFINITION_URL);

        final CanonicalTypeAccessorR5 left = accessorFor(type);
        final CanonicalTypeAccessorR5 right = accessorFor(type);

        assertThat(left.getValue(), Matchers.equalTo(right.getValue()));
        assertThat(left.getValue(), Matchers.equalTo(Optional.of(STRUCTURE_DEFINITION_URL)));
    }

    /**
     * @EqualsAndHashCode(callSuper = true) still guarantees reflexivity and a stable
     * hash code; cross-instance equality is intentionally *not* asserted because the
     * super-class equals contract is not part of the published API.
     */
    @Test
    public void equalsAndHashCodeAreReflexiveAndStable() {
        final CanonicalTypeAccessorR5 accessor = accessorFor(new CanonicalType(STRUCTURE_DEFINITION_URL));

        assertEquals(accessor, accessor);

        final int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
        assertEquals(firstHash, accessorFor(new CanonicalType(STRUCTURE_DEFINITION_URL)).hashCode());
    }

    /** Differently wrapped values (and foreign/null arguments) must not be equal. */
    @Test
    public void accessorsWrappingDifferentValuesAreNotEqual() {
        final CanonicalTypeAccessorR5 left = accessorFor(new CanonicalType(STRUCTURE_DEFINITION_URL));
        final CanonicalTypeAccessorR5 right = accessorFor(new CanonicalType(OTHER_STRUCTURE_DEFINITION_URL));

        assertNotEquals(left, right);
        assertNotEquals(right, left);
        assertNotEquals(left, null);
        assertNotEquals(left, new Object());
    }

    /** toString() is inherited from the accessor hierarchy and must always be defined. */
    @Test
    public void toStringIsProvidedByTheInheritedHierarchy() {
        assertNotNull(accessorFor(new CanonicalType(STRUCTURE_DEFINITION_URL)).toString());
        assertNotNull(accessorFor(new CanonicalType()).toString());
    }

    /**
     * Encapsulation contract: the Lombok getter is generated with
     * {@code AccessLevel.PRIVATE}, so the raw CanonicalType must never become publicly
     * reachable.
     */
    @Test
    public void rawCanonicalTypeIsNotExposedThroughAnyPublicMethod() {
        for (final Method method : CanonicalTypeAccessorR5.class.getDeclaredMethods()) {
            if ("getCanonicalType".equals(method.getName())) {
                assertFalse("the generated getter must stay private",
                        Modifier.isPublic(method.getModifiers()));
            }
        }
    }
}

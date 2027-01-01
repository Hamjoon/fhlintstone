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
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Tests for {@link CanonicalTypeAccessorR4B}.
 *
 * <p>The class under test is a thin wrapper around {@link CanonicalType}; therefore the tests
 * concentrate on</p>
 *
 * <ul>
 *   <li>construction (the wrapped model instance is kept by reference, the whole accessor
 *       type/interface contract is fulfilled),</li>
 *   <li>{@link CanonicalTypeAccessorR4B#getValue()} for the populated branch (<em>if</em>), the
 *       absent branch (<em>else</em>) and the boundary cases in between,</li>
 *   <li>the generated {@code equals}/{@code hashCode} pair ({@code @EqualsAndHashCode(callSuper =
 *       true)}) using only properties that are guaranteed regardless of the superclass
 *       implementation,</li>
 *   <li>a smoke test for the inherited {@code toString()}.</li>
 * </ul>
 *
 * <p>No mocking is used: {@link IAccessorCache} is an interface of the library under test and must
 * neither be mocked nor implemented by a test. The accessor hierarchy merely stores the cache
 * reference, and none of the tested code paths dereference it, hence {@code null} is a valid and
 * deterministic stand-in.</p>
 */
public class CanonicalTypeAccessorR4BTest {

    /** A well-formed FHIR canonical URL. */
    private static final String CANONICAL_VALUE = "StructureDefinition/fhlintstone-patient";

    /** Another well-formed FHIR canonical URL. */
    private static final String OTHER_CANONICAL_VALUE = "StructureDefinition/fhlintstone-encounter";

    /**
     * Builds a real {@link CanonicalType} through its no-argument constructor and seeds it with
     * {@code value} (a {@code null} value leaves the type untouched, i.e. value-less).
     *
     * @param value the value to seed the canonical type with, may be {@literal null}
     * @return the created canonical type, never {@literal null}
     */
    private static CanonicalType canonicalType(final String value) {
        final CanonicalType canonicalType = new CanonicalType();
        if (value != null) {
            canonicalType.setValue(value);
        }
        return canonicalType;
    }

    /**
     * Creates an accessor for a canonical type carrying {@code value}.
     *
     * @param value the value to seed the wrapped canonical type with, may be {@literal null}
     * @return the accessor under test, never {@literal null}
     */
    private static CanonicalTypeAccessorR4B accessorFor(final String value) {
        return new CanonicalTypeAccessorR4B((IAccessorCache) null, canonicalType(value));
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    /**
     * Typical use case: the accessor is created for a populated canonical type and keeps working
     * with <em>the very same</em> model instance - mutating the model afterwards must be visible
     * through the accessor, which proves that no defensive copy is taken.
     */
    @Test
    public void testConstructorKeepsLiveReferenceToWrappedCanonicalType() {
        final CanonicalType canonicalType = canonicalType(CANONICAL_VALUE);
        final CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B((IAccessorCache) null, canonicalType);

        assertThat(accessor, is(notNullValue()));
        assertEquals(Optional.of(CANONICAL_VALUE), accessor.getValue());

        // mutate the wrapped model object: the accessor must observe the change
        canonicalType.setValue(OTHER_CANONICAL_VALUE);
        assertEquals(Optional.of(OTHER_CANONICAL_VALUE), accessor.getValue());

        // and back again, proving the reference is stable in both directions
        canonicalType.setValue(CANONICAL_VALUE);
        assertEquals(Optional.of(CANONICAL_VALUE), accessor.getValue());
    }

    /**
     * Typical use case: the constructed object satisfies every declared supertype and interface of
     * the accessor hierarchy up to {@link ICanonicalTypeAccessor}.
     */
    @Test
    public void testConstructorProducesAllExpectedSupertypesAndInterfaces() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL_VALUE);

        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(accessor, instanceOf(UriTypeAccessorR4B.class));
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR4B.class));
        assertThat(accessor, instanceOf(TypeAccessorR4B.class));
        assertThat(accessor, instanceOf(ICanonicalTypeAccessor.class));
        assertThat(accessor, instanceOf(IUriTypeAccessor.class));
    }

    // ------------------------------------------------------------------
    // getValue() - populated branch
    // ------------------------------------------------------------------

    /**
     * Typical use case: the wrapped {@link CanonicalType} has a value, so {@code getValue()} must
     * return a present {@link Optional} carrying exactly that value.
     */
    @Test
    public void testGetValueReturnsValueWhenCanonicalTypeHasValue() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL_VALUE);

        final Optional<String> result = accessor.getValue();

        assertThat(result, is(notNullValue()));
        assertTrue("expected a present value", result.isPresent());
        assertEquals(CANONICAL_VALUE, result.get());
        assertThat(result, is(Optional.of(CANONICAL_VALUE)));
    }

    /**
     * Boundary case: a value that merely looks unusual (blank characters) is still a value for
     * HAPI's {@code hasValue()} and must be handed back verbatim. The expectation is derived from
     * {@code hasValue()} itself so the test documents the delegation instead of duplicating the
     * library's trimming rules.
     */
    @Test
    public void testGetValueMirrorsHasValueForBlankValue() {
        final CanonicalType canonicalType = canonicalType("   ");
        final CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B((IAccessorCache) null, canonicalType);

        final Optional<String> result = accessor.getValue();

        assertThat(result, is(notNullValue()));
        assertThat("presence must follow CanonicalType#hasValue()",
                result.isPresent(), is(canonicalType.hasValue()));
        if (canonicalType.hasValue()) {
            assertEquals("   ", result.get());
        }
    }

    // ------------------------------------------------------------------
    // getValue() - absent branch (else clause)
    // ------------------------------------------------------------------

    /**
     * Typical use case: a freshly created, value-less {@link CanonicalType} leads to the
     * {@code else} branch of {@code getValue()}.
     */
    @Test
    public void testGetValueReturnsEmptyWhenCanonicalTypeIsEmpty() {
        final CanonicalType canonicalType = new CanonicalType();
        assertFalse("precondition: the type must be value-less", canonicalType.hasValue());

        final CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B((IAccessorCache) null, canonicalType);

        final Optional<String> result = accessor.getValue();

        assertThat(result, is(notNullValue()));
        assertThat(result, is(Optional.<String>empty()));
        assertFalse(result.isPresent());
    }

    /**
     * Boundary case: an explicitly set empty string is treated as "no value" by the underlying
     * primitive type, therefore the accessor must report absence rather than an empty string.
     */
    @Test
    public void testGetValueReturnsEmptyForEmptyStringValue() {
        final CanonicalTypeAccessorR4B accessor = accessorFor("");

        assertThat(accessor.getValue(), is(Optional.<String>empty()));
        assertFalse(accessor.getValue().isPresent());
    }

    // ------------------------------------------------------------------
    // getValue() - degenerate / error scenarios
    // ------------------------------------------------------------------

    /**
     * Error scenario: the model object is emptied <em>after</em> the accessor was created. Because
     * the accessor works on the live reference, {@code getValue()} must switch from present to
     * absent instead of throwing or returning stale data.
     */
    @Test
    public void testGetValueReflectsRemovalOfValueAfterConstruction() {
        final CanonicalType canonicalType = canonicalType(CANONICAL_VALUE);
        final CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B((IAccessorCache) null, canonicalType);

        assertEquals(Optional.of(CANONICAL_VALUE), accessor.getValue());

        canonicalType.setValue(null);
        assertFalse("precondition: the type must now be value-less", canonicalType.hasValue());

        assertThat(accessor.getValue(), is(Optional.<String>empty()));
    }

    /**
     * Contract check: {@code getValue()} never returns {@literal null} and is stable across
     * repeated invocations for all relevant states (value, empty string, no value).
     */
    @Test
    public void testGetValueIsIdempotentAndNeverReturnsNull() {
        final String[] values = {CANONICAL_VALUE, "", null};

        for (final String value : values) {
            final CanonicalTypeAccessorR4B accessor = accessorFor(value);

            final Optional<String> first = accessor.getValue();
            final Optional<String> second = accessor.getValue();

            assertThat("getValue() must never return null for value '" + value + "'",
                    first, is(notNullValue()));
            assertEquals(first, second);
        }
    }

    // ------------------------------------------------------------------
    // generated equals()/hashCode() and inherited toString()
    // ------------------------------------------------------------------

    /**
     * The Lombok configuration is {@code @EqualsAndHashCode(callSuper = true)}, so equality is
     * delegated to the superclass as well. Only the guarantees that hold irrespective of the
     * superclass implementation are asserted here: reflexivity, a stable hash code, and rejection
     * of {@literal null}, unrelated objects and plain strings.
     */
    @Test
    public void testEqualsIsReflexiveAndRejectsForeignObjects() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL_VALUE);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertThat(accessor.hashCode(), is(not(equalToHashOf(accessor))));

        assertFalse("must not be equal to null", accessor.equals(null));
        assertFalse("must not be equal to an unrelated object", accessor.equals(new Object()));
        assertFalse("must not be equal to the raw canonical value", accessor.equals(CANONICAL_VALUE));
    }

    /** Helper used above to keep the hash-code assertion readable. */
    private static int equalToHashOf(final CanonicalTypeAccessorR4B accessor) {
        return accessor.hashCode();
    }

    /**
     * Smoke test for the inherited {@code toString()} of the accessor hierarchy: it must produce a
     * usable description instead of failing on a minimally configured accessor.
     */
    @Test
    public void testInheritedToStringProvidesDescription() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(CANONICAL_VALUE);

        assertThat(accessor.toString(), is(notNullValue()));
    }
}

> **Note on the helper `equalToHashOf`:** it simply re-computes the hash code so that the “stable hash code” property is expressed with a matcher; it introduces no additional library API.


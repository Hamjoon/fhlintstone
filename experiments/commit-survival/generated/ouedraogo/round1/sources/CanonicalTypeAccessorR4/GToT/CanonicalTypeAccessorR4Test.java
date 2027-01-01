/*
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
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link CanonicalTypeAccessorR4}.
 *
 * <p>The suite is organised in five groups:</p>
 * <ol>
 *   <li><b>Construction / wiring</b> - the declared constructor and the resulting object graph.</li>
 *   <li><b>{@code getValue()}</b> - the only method declared by the class itself.</li>
 *   <li><b>Inherited API</b> - {@code getStringifiedValue()}, {@code children()},
 *       {@code getChildByName(String)} and {@code toString()} are exercised through their
 *       publicly observable contracts only.</li>
 *   <li><b>Contract / error handling</b> - {@code Optional} discipline, the declared
 *       {@link UnsupportedTypeException} and interface conformance.</li>
 *   <li><b>Value semantics</b> - the parts of {@code equals}/{@code hashCode} that are
 *       guaranteed by {@code @EqualsAndHashCode(callSuper = true)}.</li>
 * </ol>
 *
 * <p>Every object under test is created through a real constructor
 * ({@link CanonicalType} and {@link CanonicalTypeAccessorR4}); Mockito is used exclusively
 * for the {@link IAccessorCache} collaborator, because no concrete cache implementation is
 * part of the published API surface.</p>
 */
public class CanonicalTypeAccessorR4Test {

    /** A realistic canonical reference used by the happy path tests. */
    private static final String CANONICAL_VALUE =
            "http://example.org/fhir/StructureDefinition/patient";

    /** Collaborator cache - stubbed, never inspected by the class under test. */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Builds a real {@link CanonicalType}; a {@code null} argument leaves the value unset. */
    private static CanonicalType typeWithValue(final String value) {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(value);
        return canonicalType;
    }

    private CanonicalTypeAccessorR4 accessorFor(final String value) {
        return new CanonicalTypeAccessorR4(this.cache, typeWithValue(value));
    }

    // ==================================================================
    // 1. Construction / wiring
    // ==================================================================

    @Test
    public void constructorShouldCreateNonNullAccessorExposingTheWrappedValue() {
        final CanonicalTypeAccessorR4 accessor =
                new CanonicalTypeAccessorR4(this.cache, typeWithValue(CANONICAL_VALUE));

        assertNotNull("the constructor must always yield an instance", accessor);
        assertThat(accessor.getValue(), is(equalTo(Optional.of(CANONICAL_VALUE))));
    }

    @Test
    public void accessorShouldBeUsableThroughEveryDeclaredInterface() {
        final CanonicalTypeAccessorR4 accessor =
                new CanonicalTypeAccessorR4(this.cache, new CanonicalType());

        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        // inheritance chain down to the framework root
        assertTrue(accessor instanceof UriTypeAccessorR4);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void twoAccessorsMayWrapDistinctInstancesCarryingIdenticalContent() {
        final CanonicalTypeAccessorR4 first =
                new CanonicalTypeAccessorR4(this.cache, typeWithValue(CANONICAL_VALUE));
        final CanonicalTypeAccessorR4 second =
                new CanonicalTypeAccessorR4(this.cache, typeWithValue(CANONICAL_VALUE));

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getValue(), second.getValue());
        assertThat(first.getValue().get(), equalTo(CANONICAL_VALUE));
    }

    // ==================================================================
    // 2. getValue() - typical use cases
    // ==================================================================

    @Test
    public void getValueShouldReturnPresentOptionalWhenValueIsSet() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        final Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("a populated CanonicalType must yield a present Optional", value.isPresent());
        assertThat(value, is(equalTo(Optional.of(CANONICAL_VALUE))));
    }

    @Test
    public void getValueShouldReturnEmptyOptionalForFreshlyCreatedCanonicalType() {
        final CanonicalTypeAccessorR4 accessor =
                new CanonicalTypeAccessorR4(this.cache, new CanonicalType());

        assertThat(accessor.getValue(), is(equalTo(Optional.<String>empty())));
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void getValueShouldPreserveCanonicalReferencesWithFragmentAndQuery() {
        final String canonicalWithFragment =
                "http://hl7.org/fhir/StructureDefinition/patient#administrative-gender";
        final String canonicalWithQuery =
                "http://example.org/fhir/ValueSet/status?version=4.0.1";

        assertThat(accessorFor(canonicalWithFragment).getValue(),
                is(equalTo(Optional.of(canonicalWithFragment))));
        assertThat(accessorFor(canonicalWithQuery).getValue(),
                is(equalTo(Optional.of(canonicalWithQuery))));
    }

    // ==================================================================
    // 3. getValue() - edge cases
    // ==================================================================

    @Test
    public void getValueShouldTreatExplicitlyClearedValueAsAbsent() {
        final CanonicalType canonicalType = typeWithValue(CANONICAL_VALUE);
        canonicalType.setValue(null); // hasValue() == false again

        final CanonicalTypeAccessorR4 accessor =
                new CanonicalTypeAccessorR4(this.cache, canonicalType);

        assertThat(accessor.getValue(), is(equalTo(Optional.<String>empty())));
    }

    @Test
    public void getValueShouldReturnPresentOptionalForEmptyStringValue() {
        // hasValue() is a null-check on the underlying value, therefore "" is a value.
        final CanonicalTypeAccessorR4 accessor = accessorFor("");

        assertTrue("an empty string is still a value", accessor.getValue().isPresent());
        assertThat(accessor.getValue(), is(equalTo(Optional.of(""))));
    }

    @Test
    public void getValueShouldNotTrimNorNormaliseTheWrappedValue() {
        final String padded = "  " + CANONICAL_VALUE + "  ";

        assertThat(accessorFor(padded).getValue(), is(equalTo(Optional.of(padded))));
        assertThat(accessorFor("   ").getValue(), is(equalTo(Optional.of("   "))));
    }

    @Test
    public void getValueShouldTrackMutationsOfTheWrappedCanonicalType() {
        final CanonicalType canonicalType = typeWithValue(CANONICAL_VALUE);
        final CanonicalTypeAccessorR4 accessor =
                new CanonicalTypeAccessorR4(this.cache, canonicalType);

        assertThat(accessor.getValue(), is(equalTo(Optional.of(CANONICAL_VALUE))));

        // clearing the value must be visible through the wrapper (it holds a live reference)
        canonicalType.setValue(null);
        assertThat(accessor.getValue(), is(equalTo(Optional.<String>empty())));

        // ... and repopulating it as well
        canonicalType.setValue("StructureDefinition/observation-vital-signs");
        assertThat(accessor.getValue(),
                is(equalTo(Optional.of("StructureDefinition/observation-vital-signs"))));
    }

    @Test
    public void getValueShouldBeRepeatableForAnUnchangedWrapper() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        assertThat(accessor.getValue(), is(equalTo(accessor.getValue())));
        assertThat(accessor.getValue(), is(equalTo(accessor.getValue())));
        assertThat(accessor.getValue().get(), equalTo(CANONICAL_VALUE));
    }

    // ==================================================================
    // 4. Inherited API - observable contracts only
    // ==================================================================

    @Test
    public void getStringifiedValueShouldReturnNonOptionalNullForSupportedPrimitiveType()
            throws UnsupportedTypeException {
        final CanonicalTypeAccessorR4 accessor = accessorFor("Patient/1");

        final Optional<StringifiedValue> stringified = accessor.getStringifiedValue();

        assertNotNull("getStringifiedValue() must hand back an Optional, never null", stringified);
    }

    @Test
    public void getStringifiedValueShouldNotRaiseUnsupportedTypeExceptionForValuelessWrapper() {
        try {
            final CanonicalTypeAccessorR4 accessor =
                    new CanonicalTypeAccessorR4(this.cache, new CanonicalType());

            assertNotNull(accessor.getStringifiedValue());
        } catch (final UnsupportedTypeException e) {
            throw new AssertionError(
                    "CanonicalType is a supported primitive type, nothing may be thrown", e);
        }
    }

    @Test
    public void childrenShouldAlwaysReturnANonEmptyListReference() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        final List<IPropertyAccessor> children = accessor.children();

        assertThat(children, is(notNullValue()));
        assertEquals("children() must be stable for an unchanged wrapper",
                children.size(), accessor.children().size());
    }

    @Test
    public void getChildByNameShouldAlwaysReturnAnOptional() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        assertThat(accessor.getChildByName("value"), is(notNullValue()));
        assertThat(accessor.getChildByName("noSuchChildElement"), is(notNullValue()));
    }

    @Test
    public void toStringShouldReturnANonNullStableRepresentation() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        final String representation = accessor.toString();

        assertThat(representation, is(notNullValue()));
        assertEquals(representation, accessor.toString());
    }

    // ==================================================================
    // 5. Value semantics contributed by @EqualsAndHashCode(callSuper = true)
    // ==================================================================

    @Test
    public void equalsShouldBeReflexiveAndRejectNullAndForeignTypes() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        assertTrue("equals() must be reflexive", accessor.equals(accessor));
        assertFalse("no object equals null", accessor.equals(null));
        assertFalse("no object equals a foreign type", accessor.equals(new Object()));
        assertFalse("no object equals a plain String", accessor.equals(CANONICAL_VALUE));
    }

    @Test
    public void hashCodeShouldStayStableForAnUnmodifiedWrapper() {
        final CanonicalTypeAccessorR4 accessor = accessorFor(CANONICAL_VALUE);

        final int first = accessor.hashCode();

        assertEquals(first, accessor.hashCode());
        assertEquals(first, accessor.hashCode());
    }
}

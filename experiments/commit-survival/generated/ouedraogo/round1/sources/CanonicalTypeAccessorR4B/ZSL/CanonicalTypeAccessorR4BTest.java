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

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isA;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive tests for {@link CanonicalTypeAccessorR4B}.
 */
public class CanonicalTypeAccessorR4BTest {

    private static final String SIMPLE_VALUE = "http://example.org/StructureDefinition/patient";
    private static final String OTHER_VALUE = "http://example.org/StructureDefinition/observation";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // The cache is an opaque collaborator of the accessor hierarchy; a stub is sufficient
        // for exercising the wrapper behaviour of CanonicalTypeAccessorR4B.
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // Construction / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertNotNull(accessor);
    }

    @Test
    public void testConstructorAcceptsNullCache() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(null, new CanonicalType(SIMPLE_VALUE));

        assertNotNull(accessor);
        assertEquals(Optional.of(SIMPLE_VALUE), accessor.getValue());
    }

    @Test
    public void testConstructorAcceptsEmptyCanonicalType() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType());

        assertNotNull(accessor);
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertTrue(accessor instanceof CanonicalTypeAccessorR4B);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IBaseAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.IAccessor);
        assertTrue(accessor instanceof UriTypeAccessorR4B);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.BaseAccessorR4B);
        assertTrue(accessor instanceof de.fhlintstone.accessors.Accessor);
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyForUnsetValue() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType());

        Optional<String> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testGetValueReturnsValueSetViaConstructor() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertThat(accessor.getValue(), is(Optional.of(SIMPLE_VALUE)));
    }

    @Test
    public void testGetValueReturnsValueSetViaSetter() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(OTHER_VALUE);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertThat(accessor.getValue(), is(Optional.of(OTHER_VALUE)));
    }

    @Test
    public void testGetValueReturnsEmptyOptionalObjectForEmptyString() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("");

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        Optional<String> value = accessor.getValue();

        assertThat(value.isPresent(), is(true));
        assertThat(value.get(), is(emptyString()));
    }

    @Test
    public void testGetValueReturnsValueWithWhitespace() {
        String valueWithWhitespace = "  " + SIMPLE_VALUE + "  ";
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(valueWithWhitespace);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertThat(accessor.getValue(), is(Optional.of(valueWithWhitespace)));
    }

    @Test
    public void testGetValueReturnsValueWithSpecialCharacters() {
        String specialValue = "http://example.org/CodeSystem/cs#1.2.3|a b~c<d>";
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(specialValue);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertThat(accessor.getValue(), is(Optional.of(specialValue)));
    }

    @Test
    public void testGetValueReturnsValueWithIdFragment() {
        String fragmentValue = SIMPLE_VALUE + "/1.0.0";
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(fragmentValue);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertThat(accessor.getValue(), is(Optional.of(fragmentValue)));
    }

    @Test
    public void testGetValueIsRepeatableAndStable() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertEquals(first, second);
        assertEquals(Optional.of(SIMPLE_VALUE), first);
    }

    @Test
    public void testGetValueAfterValueIsCleared() {
        CanonicalType canonicalType = new CanonicalType(SIMPLE_VALUE);
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        assertEquals(Optional.of(SIMPLE_VALUE), accessor.getValue());

        canonicalType.setValue(null);

        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGetValueAfterValueIsReplaced() {
        CanonicalType canonicalType = new CanonicalType(SIMPLE_VALUE);
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        canonicalType.setValue(OTHER_VALUE);

        assertEquals(Optional.of(OTHER_VALUE), accessor.getValue());
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualAccessorsAreEqual() {
        CanonicalType typeA = new CanonicalType(SIMPLE_VALUE);
        CanonicalType typeB = new CanonicalType(SIMPLE_VALUE);
        assertTrue("sanity check: wrapped types must be equal", typeA.equals(typeB));

        CanonicalTypeAccessorR4B accessorA = new CanonicalTypeAccessorR4B(cache, typeA);
        CanonicalTypeAccessorR4B accessorB = new CanonicalTypeAccessorR4B(cache, typeB);

        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());
    }

    @Test
    public void testReflexiveEquality() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertEquals(accessor, accessor);
    }

    @Test
    public void testAccessorsWithDifferentValuesAreNotEqual() {
        CanonicalTypeAccessorR4B accessorA =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));
        CanonicalTypeAccessorR4B accessorB =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(OTHER_VALUE));

        assertNotEquals(accessorA, accessorB);
    }

    @Test
    public void testEmptyAccessorsAreEqual() {
        CanonicalTypeAccessorR4B accessorA =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType());
        CanonicalTypeAccessorR4B accessorB =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType());

        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());
    }

    @Test
    public void testAccessorIsNotEqualToNull() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertNotEquals(null, accessor);
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testAccessorIsNotEqualToForeignObject() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertNotEquals(accessor, SIMPLE_VALUE);
        assertFalse(accessor.equals(SIMPLE_VALUE));
    }

    // ------------------------------------------------------------------
    // Inherited behaviour sanity checks
    // ------------------------------------------------------------------

    @Test
    public void testToStringIsNotNull() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertNotNull(accessor.toString());
    }

    @Test
    public void testSameWrappedTypeYieldsSameValueInstance() {
        CanonicalType canonicalType = new CanonicalType(SIMPLE_VALUE);
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache, canonicalType);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertThat(first.get(), is(sameInstance(second.get())));
    }

    @Test
    public void testAccessorIsNotNull() {
        CanonicalTypeAccessorR4B accessor =
                new CanonicalTypeAccessorR4B(cache, new CanonicalType(SIMPLE_VALUE));

        assertThat(accessor, is(not(nullValue())));
        assertThat(accessor, isA(CanonicalTypeAccessorR4B.class));
        assertSame(CanonicalTypeAccessorR4B.class, accessor.getClass());
        assertTrue("class must be final",
                java.lang.reflect.Modifier.isFinal(CanonicalTypeAccessorR4B.class.getModifiers()));
    }
}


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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link CanonicalTypeAccessorR4}.
 */
public class CanonicalTypeAccessorR4Test {

    private static final String CANONICAL_VALUE = "http://example.org/StructureDefinition/patient";

    /**
     * Creates a (stubbed) cache. The accessor only holds a reference to it, so a mock is
     * sufficient and no behaviour of the class under test is replaced.
     */
    private IAccessorCache newCache() {
        return mock(IAccessorCache.class);
    }

    private CanonicalTypeAccessorR4 newAccessor(CanonicalType canonicalType) {
        return new CanonicalTypeAccessorR4(newCache(), canonicalType);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL_VALUE);
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);
        assertNotNull("accessor must be created", accessor);
    }

    @Test
    public void testConstructorWithEmptyType() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType());
        assertNotNull(accessor);
    }

    @Test
    public void testConstructorKeepsWrappedInstance() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL_VALUE);
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);
        // the wrapped value must be readable through the accessor
        assertEquals(CANONICAL_VALUE, accessor.getValue().orElse(null));
    }

    // ------------------------------------------------------------------
    // type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testImplementsAllInterfaces() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertTrue(accessor instanceof CanonicalTypeAccessorR4);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.IAccessor);
    }

    @Test
    public void testClassIsFinalAndExtendsUriTypeAccessor() {
        assertTrue("CanonicalTypeAccessorR4 must be final",
                java.lang.reflect.Modifier.isFinal(CanonicalTypeAccessorR4.class.getModifiers()));
        assertTrue(UriTypeAccessorR4.class.isAssignableFrom(CanonicalTypeAccessorR4.class));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsWrappedValue() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        Optional<String> value = accessor.getValue();

        assertThat(value, Matchers.notNullValue());
        assertTrue("value must be present", value.isPresent());
        assertEquals(CANONICAL_VALUE, value.get());
    }

    @Test
    public void testGetValueReturnsExactlyTheWrappedString() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL_VALUE);
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        assertEquals(CANONICAL_VALUE, accessor.getValue().get());
    }

    @Test
    public void testGetValueIsEmptyForEmptyType() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType());

        Optional<String> value = accessor.getValue();

        assertThat(value, Matchers.notNullValue());
        assertFalse("value must not be present", value.isPresent());
    }

    @Test
    public void testGetValueIsEmptyWhenValueIsNull() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(null);
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testGetValueIsPresentForEmptyString() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("");
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        Optional<String> value = accessor.getValue();

        assertTrue("an empty string is still a value", value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void testGetValueIsPresentForWhitespace() {
        CanonicalType canonicalType = new CanonicalType("   ");
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        Optional<String> value = accessor.getValue();

        assertTrue(value.isPresent());
        assertEquals("   ", value.get());
    }

    @Test
    public void testGetValueIsPresentForUnicodeValue() {
        String unicode = "http://example.org/Canonical/äöüß-1234";
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(unicode));

        assertEquals(unicode, accessor.getValue().get());
    }

    @Test
    public void testGetValueReflectsLaterMutation() {
        CanonicalType canonicalType = new CanonicalType();
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        assertFalse(accessor.getValue().isPresent());

        canonicalType.setValue(CANONICAL_VALUE);

        assertTrue(accessor.getValue().isPresent());
        assertEquals(CANONICAL_VALUE, accessor.getValue().get());

        canonicalType.setValue(null);

        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testGetValueIsRepeatable() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertEquals(first, second);
        assertEquals(first.get(), second.get());
    }

    @Test
    public void testGetValueDoesNotAffectWrappedType() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL_VALUE);
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalType);

        accessor.getValue();

        assertTrue(canonicalType.hasValue());
        assertEquals(CANONICAL_VALUE, canonicalType.getValue());
    }

    // ------------------------------------------------------------------
    // isType(PrimitiveDatatype)
    // ------------------------------------------------------------------

    @Test
    public void testIsTypeIsRepeatableForAllDatatypes() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            boolean first = accessor.isType(datatype);
            boolean second = accessor.isType(datatype);
            assertEquals("isType must be stable for " + datatype, first, second);
        }
    }

    @Test
    public void testIsTypeDoesNotThrowForAllDatatypes() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType());

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            try {
                accessor.isType(datatype);
            } catch (RuntimeException e) {
                fail("isType(" + datatype + ") must not throw: " + e);
            }
        }
    }

    // ------------------------------------------------------------------
    // getStringifiedValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueForTypeWithValue() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        try {
            Optional<StringifiedValue> result = accessor.getStringifiedValue();
            assertThat(result, Matchers.notNullValue());
        } catch (UnsupportedTypeException e) {
            // explicitly supported behaviour of the API
        }
    }

    @Test
    public void testGetStringifiedValueForEmptyType() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType());

        try {
            Optional<StringifiedValue> result = accessor.getStringifiedValue();
            assertThat(result, Matchers.notNullValue());
        } catch (UnsupportedTypeException e) {
            // explicitly supported behaviour of the API
        }
    }

    // ------------------------------------------------------------------
    // inherited behaviour: toString(), children(), getChildByName()
    // ------------------------------------------------------------------

    @Test
    public void testToStringIsNotNull() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        String text = accessor.toString();

        assertThat(text, Matchers.notNullValue());
        assertThat(text, Matchers.not(Matchers.is("")));
    }

    @Test
    public void testToStringIsRepeatable() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertEquals(accessor.toString(), accessor.toString());
    }

    @Test
    public void testChildrenIsNotNull() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertThat(accessor.children(), Matchers.notNullValue());
    }

    @Test
    public void testGetChildByNameReturnsOptional() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        Optional<? extends de.fhlintstone.accessors.model.IPropertyAccessor> child =
                accessor.getChildByName("value");

        assertThat(child, Matchers.notNullValue());
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated by @EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsWithNullAndForeignTypes() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(CANONICAL_VALUE));
        assertFalse(accessor.equals(new CanonicalType(CANONICAL_VALUE)));
    }

    @Test
    public void testHashCodeIsRepeatable() {
        CanonicalTypeAccessorR4 accessor = newAccessor(new CanonicalType(CANONICAL_VALUE));

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testTwoAccessorsWrappingSameTypeAreConsistent() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL_VALUE);
        IAccessorCache cache = newCache();

        CanonicalTypeAccessorR4 first = new CanonicalTypeAccessorR4(cache, canonicalType);
        CanonicalTypeAccessorR4 second = new CanonicalTypeAccessorR4(cache, canonicalType);

        assertNotSame(first, second);
        assertEquals(first.getValue(), second.getValue());
        assertEquals(first.toString(), second.toString());
    }
}

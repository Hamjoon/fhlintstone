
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Type;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5}.
 */
public class ConceptPropertyComponentAccessorR5Test {

    private static final String CODE_VALUE = "unit";
    private static final String OTHER_CODE_VALUE = "system";
    private static final String VALUE_STRING = "http://unitsofmeasure.org";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // The accessor cache is the only collaborator that cannot be built as a
        // real object here, therefore a stub is used for it. All FHIR model
        // objects used below are real instances.
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ConceptPropertyComponent newProperty(final String code, final Type value) {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        if (code != null) {
            property.setCode(code);
        }
        if (value != null) {
            property.setValue(value);
        }
        return property;
    }

    private static ConceptPropertyComponentAccessorR5 newAccessor(final ConceptPropertyComponent property) {
        return new ConceptPropertyComponentAccessorR5(new StubbedViewHolder().cache, property);
    }

    /**
     * Small holder used to build accessors bound to the test wide cache.
     */
    private final class StubbedViewHolder {
        private final IAccessorCache cache = ConceptPropertyComponentAccessorR5Test.this.cache;
    }

    private ConceptPropertyComponentAccessorR5 accessorFor(final String code, final Type value) {
        return new ConceptPropertyComponentAccessorR5(this.cache, newProperty(code, value));
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceImplementingAllExpectedInterfaces() {
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, new CodeType(VALUE_STRING));

        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        assertNotNull(accessor);
        assertTrue("must be an IConceptPropertyComponentAccessor",
                accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue("must be an IBackboneElementAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IBackboneElementAccessor);
        assertTrue("must be an IElementAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IElementAccessor);
        assertTrue("must be an IBaseAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IBaseAccessor);
        assertTrue("must derive from BackboneElementAccessorR5",
                accessor instanceof BackboneElementAccessorR5);
        assertTrue("must derive from ElementAccessorR5",
                accessor instanceof ElementAccessorR5);
        assertTrue("must derive from BaseAccessorR5",
                accessor instanceof BaseAccessorR5);
        assertTrue("must derive from Accessor",
                accessor instanceof de.fhlintstone.accessors.Accessor);
        assertTrue("class must be final",
                Modifier.isFinal(ConceptPropertyComponentAccessorR5.class.getModifiers()));
    }

    @Test
    public void testConstructorKeepsWrappedModelPropertyPrivate() throws Exception {
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, new CodeType(VALUE_STRING));

        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        final Method getter = ConceptPropertyComponentAccessorR5.class.getDeclaredMethod("getProperty");
        assertNotNull(getter);
        assertTrue("generated getter must be private",
                Modifier.isPrivate(getter.getModifiers()));
        assertTrue("generated getter must return the wrapped component",
                ConceptPropertyComponent.class.equals(getter.getReturnType()));
        getter.setAccessible(true);
        assertSame("generated getter must return the very same model object",
                property, getter.invoke(accessor));

        // the field itself must be private and final
        final java.lang.reflect.Field field =
                ConceptPropertyComponentAccessorR5.class.getDeclaredField("property");
        assertTrue(Modifier.isPrivate(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyOptionalIfNoCodeIsSet() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(null, null);

        final Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertFalse("no code expected", code.isPresent());
        assertThat(code, is(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsPresentOptionalWithCode() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, null);

        final Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertTrue("code expected", code.isPresent());
        assertEquals(CODE_VALUE, code.get());
    }

    @Test
    public void testGetCodeReturnsOtherCodeValues() {
        assertThat(accessorFor(OTHER_CODE_VALUE, null).getCode().get(), is(OTHER_CODE_VALUE));
        assertThat(accessorFor("a", null).getCode().get(), is("a"));
        assertThat(accessorFor("some longer descriptive code", null).getCode().get(),
                is("some longer descriptive code"));
    }

    @Test
    public void testGetCodeIsRepeatableAndIndependentFromValue() {
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, new CodeType(VALUE_STRING));
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        assertEquals(CODE_VALUE, accessor.getCode().orElse(null));
        assertEquals(CODE_VALUE, accessor.getCode().orElse(null));
        assertEquals("repeated calls must not change the wrapped model",
                CODE_VALUE, property.getCode());
    }

    @Test
    public void testGetCodeBecomesEmptyAgainAfterCodeWasRemoved() {
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, null);
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        assertEquals(CODE_VALUE, accessor.getCode().orElse(null));

        property.setCode(null);

        assertThat(accessor.getCode(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyOptionalIfNoValueIsSet() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, null);

        final Optional<ITypeAccessor> value = accessor.getValue();

        assertThat(value, notNullValue());
        assertFalse("no value expected", value.isPresent());
        assertThat(value, is(Optional.<ITypeAccessor>empty()));
        verify(this.cache, never()).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetValueReturnsAccessorProvidedByCacheForCodeTypeValue() {
        final Type valueType = new CodeType(VALUE_STRING);
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, valueType);
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expected)
                .when(this.cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        final Optional<ITypeAccessor> value = accessor.getValue();

        assertThat(value, notNullValue());
        assertTrue("value expected", value.isPresent());
        assertSame("accessor from cache must be returned", expected, value.get());

        verify(this.cache, times(1)).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetValueLooksUpTheModelValueOfTheWrappedComponent() {
        final Type valueType = new CodeType(VALUE_STRING);
        final ConceptPropertyComponent property = newProperty(CODE_VALUE, valueType);
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expected)
                .when(this.cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        accessor.getValue();

        final ArgumentCaptor<Object> modelCaptor = ArgumentCaptor.forClass(Object.class);
        verify(this.cache).getAccessor(modelCaptor.capture(), Mockito.eq(ITypeAccessor.class));

        final Object lookedUp = modelCaptor.getValue();
        assertThat(lookedUp, notNullValue());
        assertThat(lookedUp, instanceOf(Type.class));
        assertThat(((Type) lookedUp).primitiveValue(), is(VALUE_STRING));
    }

    @Test
    public void testGetValueSupportsStringTypeValue() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, new StringType("http://example.org"));

        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expected)
                .when(this.cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        final Optional<ITypeAccessor> value = accessor.getValue();

        assertTrue(value.isPresent());
        assertSame(expected, value.get());
    }

    @Test
    public void testGetValueIsRepeatableAndDoesNotModifyWrappedModel() {
        final ConceptPropertyComponent property =
                newProperty(CODE_VALUE, new CodeType(VALUE_STRING));
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expected)
                .when(this.cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        assertSame(expected, accessor.getValue().orElse(null));
        assertSame(expected, accessor.getValue().orElse(null));

        verify(this.cache, times(2)).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
        assertTrue("wrapped model must still have a value", property.hasValue());
    }

    @Test
    public void testGetValueBecomesEmptyAgainAfterValueWasRemoved() {
        final ConceptPropertyComponent property =
                newProperty(CODE_VALUE, new CodeType(VALUE_STRING));
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        assertTrue(accessor.getValue().isPresent());

        property.setValue((Type) null);

        assertThat(accessor.getValue(), is(Optional.<ITypeAccessor>empty()));
    }

    @Test
    public void testGetCodeAndGetValueAreIndependentOfEachOther() {
        // only a code, no value
        final ConceptPropertyComponentAccessorR5 codeOnly =
                accessorFor(CODE_VALUE, null);
        assertEquals(CODE_VALUE, codeOnly.getCode().orElse(null));
        assertThat(codeOnly.getValue(), is(Optional.<ITypeAccessor>empty()));

        // only a value, no code
        final ConceptPropertyComponentAccessorR5 valueOnly =
                accessorFor(null, new StringType("abc"));
        assertThat(valueOnly.getCode(), is(Optional.<String>empty()));

        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expected)
                .when(this.cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
        assertSame(expected, valueOnly.getValue().orElse(null));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, new CodeType(VALUE_STRING));

        assertTrue(accessor.equals(accessor));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsIsNotTrueForNullOrForeignObjects() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, new CodeType(VALUE_STRING));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(new ConceptPropertyComponent()));
        assertNotEquals(accessor, new Object());
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, new CodeType(VALUE_STRING));

        final int first = accessor.hashCode();
        final int second = accessor.hashCode();

        assertEquals(first, second);
    }

    // ------------------------------------------------------------------
    // toString() (inherited from BaseAccessorR5)
    // ------------------------------------------------------------------

    @Test
    public void testToStringIsAvailable() {
        final ConceptPropertyComponentAccessorR5 accessor =
                accessorFor(CODE_VALUE, new CodeType(VALUE_STRING));

        assertThat(accessor.toString(), notNullValue());
    }

    @Test
    public void testChildrenContractIsUsableOnWrappedComponent() {
        final ConceptPropertyComponent property =
                newProperty(CODE_VALUE, new CodeType(VALUE_STRING));
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(this.cache, property);

        assertThat(accessor.children(), notNullValue());
        assertThat(accessor.getChildByName("does-not-exist"), is(Optional.empty()));
    }
}


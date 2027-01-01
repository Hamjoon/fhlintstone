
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementDefinitionAccessorR4B}.
 */
public class ElementDefinitionAccessorR4BTest {

    private static final String ELEMENT_ID = "Patient.name";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final int ELEMENT_MIN = 0;
    private static final String ELEMENT_MAX = "1";
    private static final String ELEMENT_DEFINITION = "The name of a patient.";
    private static final String ELEMENT_SHORT = "A name of a patient.";
    private static final String TYPE_CODE_BACKBONE = "BackboneElement";
    private static final String TYPE_CODE_ELEMENT = "Element";
    private static final String VALUE_SET_URI = "http://example.com/fhlintstone/ValueSet/name-use";

    /**
     * A small, real {@link IAccessorCache} implementation which is able to serve pre-registered
     * accessors and to create accessors for wrapped {@link ElementDefinition} instances.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new HashMap<>();

        void register(final Object modelObject, final IAccessor accessor) {
            this.accessors.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            final IAccessor registered = this.accessors.get(modelObject);
            if (registered != null) {
                return registered;
            }
            return this.create(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            final IAccessor accessor = this.accessors.get(modelObject);
            if (accessor != null) {
                return accessorType.cast(accessor);
            }
            return accessorType.cast(this.createDefault(accessorType));
        }

        private IAccessor create(final Object modelObject) {
            if (modelObject instanceof ElementDefinition) {
                return new ElementDefinitionAccessorR4B(this, (ElementDefinition) modelObject);
            }
            throw new IllegalArgumentException("No accessor known for " + modelObject);
        }

        private IAccessor createDefault(final Class<? extends IAccessor> accessorType) {
            if (ITypeAccessor.class.isAssignableFrom(accessorType)) {
                // ElementDefinition is a BackboneType which in turn is a DataType
                return new TypeAccessorR4B(this, new ElementDefinition());
            }
            throw new IllegalArgumentException("No accessor known for " + accessorType);
        }
    }

    @Test
    public void testAccessorImplementsAllExpectedInterfaces() {
        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), new ElementDefinition());

        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testEmptyElementDefinitionProducesEmptyResults() {
        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getId());
        assertEquals(Optional.empty(), accessor.getPath());
        assertEquals(Optional.empty(), accessor.getMin());
        assertEquals(Optional.empty(), accessor.getMax());
        assertEquals(Optional.empty(), accessor.getDefinition());
        assertEquals(Optional.empty(), accessor.getShort());
        assertEquals(Optional.empty(), accessor.getFixed());
        assertEquals(Optional.empty(), accessor.getPattern());
        assertEquals(Optional.empty(), accessor.getBinding());
        assertNotNull(accessor.getType());
        assertTrue(accessor.getType().isEmpty());
        assertEquals(0, accessor.getType().size());
    }

    @Test
    public void testGetIdReturnsIdWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_ID);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getId().isPresent());
        assertEquals(Optional.of(ELEMENT_ID), accessor.getId());
        assertEquals(ELEMENT_ID, accessor.getId().get());
    }

    @Test
    public void testGetPathReturnsPathWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getPath().isPresent());
        assertEquals(Optional.of(ELEMENT_PATH), accessor.getPath());
    }

    @Test
    public void testGetMinReturnsMinWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(ELEMENT_MIN);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getMin().isPresent());
        assertEquals(Optional.of(Integer.valueOf(ELEMENT_MIN)), accessor.getMin());
    }

    @Test
    public void testGetMaxReturnsMaxWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax(ELEMENT_MAX);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getMax().isPresent());
        assertEquals(Optional.of(ELEMENT_MAX), accessor.getMax());
    }

    @Test
    public void testGetDefinitionReturnsDefinitionWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition(ELEMENT_DEFINITION);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getDefinition().isPresent());
        assertEquals(Optional.of(ELEMENT_DEFINITION), accessor.getDefinition());
    }

    @Test
    public void testGetShortReturnsShortWhenPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(ELEMENT_SHORT);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertTrue(accessor.getShort().isPresent());
        assertEquals(Optional.of(ELEMENT_SHORT), accessor.getShort());
    }

    @Test
    public void testGetFixedIsEmptyWhenNotSet() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertFalse(accessor.getFixed().isPresent());
        assertEquals(Optional.empty(), accessor.getFixed());
    }

    @Test
    public void testGetFixedReturnsTypeAccessorWhenSet() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition =
                Mockito.mock(ElementDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        final Object fixedValue = elementDefinition.getFixed();
        final ITypeAccessor expected = new TypeAccessorR4B(cache, new ElementDefinition());
        cache.register(fixedValue, expected);

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        assertTrue(accessor.getFixed().isPresent());
        assertThat(accessor.getFixed().get(), org.hamcrest.Matchers.instanceOf(ITypeAccessor.class));
        assertSame(expected, accessor.getFixed().get());
    }

    @Test
    public void testGetPatternIsEmptyWhenNotSet() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertFalse(accessor.getPattern().isPresent());
        assertEquals(Optional.empty(), accessor.getPattern());
    }

    @Test
    public void testGetPatternReturnsTypeAccessorWhenSet() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition =
                Mockito.mock(ElementDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(elementDefinition.hasPattern()).thenReturn(true);

        final Object patternValue = elementDefinition.getPattern();
        final ITypeAccessor expected = new TypeAccessorR4B(cache, new ElementDefinition());
        cache.register(patternValue, expected);

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        assertTrue(accessor.getPattern().isPresent());
        assertThat(accessor.getPattern().get(), org.hamcrest.Matchers.instanceOf(ITypeAccessor.class));
        assertSame(expected, accessor.getPattern().get());
    }

    @Test
    public void testGetBindingIsEmptyWhenNotSet() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertFalse(accessor.getBinding().isPresent());
        assertEquals(Optional.empty(), accessor.getBinding());
    }

    @Test
    public void testGetBindingReturnsComponentAccessorWhenSet() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(VALUE_SET_URI);
        elementDefinition.setBinding(binding);

        final IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        cache.register(binding, expected);

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        assertTrue(accessor.getBinding().isPresent());
        assertThat(accessor.getBinding().get(),
                org.hamcrest.Matchers.instanceOf(IElementDefinitionBindingComponentAccessor.class));
        assertSame(expected, accessor.getBinding().get());
    }

    @Test
    public void testGetTypeReturnsEmptyListWhenNoTypesAreSet() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertNotNull(accessor.getType());
        assertTrue(accessor.getType().isEmpty());
    }

    @Test
    public void testGetTypeResolvesEveryComponentViaTheCache() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();

        final ElementDefinition.TypeRefComponent firstComponent = new ElementDefinition.TypeRefComponent();
        firstComponent.setCode(TYPE_CODE_BACKBONE);
        final ElementDefinition.TypeRefComponent secondComponent = new ElementDefinition.TypeRefComponent();
        secondComponent.setCode(TYPE_CODE_ELEMENT);
        elementDefinition.setType(ImmutableList.of(firstComponent, secondComponent));

        final IElementTypeRefComponentAccessor firstAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        final IElementTypeRefComponentAccessor secondAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        cache.register(firstComponent, firstAccessor);
        cache.register(secondComponent, secondAccessor);

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        final ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertNotNull(types);
        assertEquals(2, types.size());
        assertSame(firstAccessor, types.get(0));
        assertSame(secondAccessor, types.get(1));

        // repeated calls must deliver the same result
        assertEquals(types, accessor.getType());
    }

    @Test
    public void testGetTypeReturnsImmutableList() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
        component.setCode(TYPE_CODE_BACKBONE);
        elementDefinition.setType(ImmutableList.of(component));
        cache.register(component, Mockito.mock(IElementTypeRefComponentAccessor.class));

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        try {
            types.add(Mockito.mock(IElementTypeRefComponentAccessor.class));
            fail("Expected the returned type list to be immutable.");
        } catch (final UnsupportedOperationException expectedException) {
            // expected
        }
        assertEquals(1, types.size());
    }

    @Test
    public void testFullyPopulatedElementDefinition() {
        final TestAccessorCache cache = new TestAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_ID);
        elementDefinition.setPath(ELEMENT_PATH);
        elementDefinition.setMin(ELEMENT_MIN);
        elementDefinition.setMax(ELEMENT_MAX);
        elementDefinition.setDefinition(ELEMENT_DEFINITION);
        elementDefinition.setShort(ELEMENT_SHORT);

        final ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
        component.setCode(TYPE_CODE_BACKBONE);
        elementDefinition.setType(ImmutableList.of(component));
        cache.register(component, Mockito.mock(IElementTypeRefComponentAccessor.class));

        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(VALUE_SET_URI);
        elementDefinition.setBinding(binding);
        final IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        cache.register(binding, bindingAccessor);

        final ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        assertEquals(Optional.of(ELEMENT_ID), accessor.getId());
        assertEquals(Optional.of(ELEMENT_PATH), accessor.getPath());
        assertEquals(Optional.of(Integer.valueOf(ELEMENT_MIN)), accessor.getMin());
        assertEquals(Optional.of(ELEMENT_MAX), accessor.getMax());
        assertEquals(Optional.of(ELEMENT_DEFINITION), accessor.getDefinition());
        assertEquals(Optional.of(ELEMENT_SHORT), accessor.getShort());
        assertFalse(accessor.getFixed().isPresent());
        assertFalse(accessor.getPattern().isPresent());
        assertSame(bindingAccessor, accessor.getBinding().get());
        assertEquals(1, accessor.getType().size());
    }

    @Test
    public void testToStringIsAvailable() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_ID);
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertNotNull(accessor.toString());
    }

    @Test
    public void testChildrenAreDelegatedToTheWrappedElement() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_ID);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertThat(children, org.hamcrest.Matchers.notNullValue());
        assertThat(accessor.getChildByName("thisElementDoesNotExist"),
                org.hamcrest.Matchers.instanceOf(Optional.class));
    }

    @Test
    public void testEqualsAndHashCodeAreConsistent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(ELEMENT_PATH);

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(new TestAccessorCache(), elementDefinition);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }
}

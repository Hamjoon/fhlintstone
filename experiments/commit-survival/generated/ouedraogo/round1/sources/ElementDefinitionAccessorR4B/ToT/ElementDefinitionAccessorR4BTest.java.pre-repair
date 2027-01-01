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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ElementDefinitionAccessorR4B}.
 *
 * <p>The class under test is always instantiated for real. Only the collaborator
 * {@link IAccessorCache} - an interface for which no public implementation is part of the tested API -
 * is substituted, and the cached accessors handed back by that cache are either real accessors or
 * stand-ins for collaborators that are not exposed by the API under test.</p>
 */
public class ElementDefinitionAccessorR4BTest {

    private static final String ELEMENT_ID = "Patient.name.family";
    private static final String PATH = "Patient.name.family";
    private static final String MAX = "1";
    private static final String DEFINITION =
            "http://hl7.org/fhir/StructureDefinition/Patient#Patient.name.family";
    private static final String SHORT = "A family name of a patient.";
    private static final String VALUE_SET = "http://example.org/fhir/ValueSet/name-use";

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    /** Builds an accessor around a real model object with a plain (null returning) cache. */
    private static ElementDefinitionAccessorR4B accessorWrapping(ElementDefinition definition) {
        return new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), definition);
    }

    /** A real accessor that is usable wherever an {@link ITypeAccessor} is expected. */
    private static ITypeAccessor typeAccessor() {
        return new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), new ElementDefinition());
    }

    /** A cache that resolves every request for {@code accessorType} to {@code result}. */
    private static <T extends IAccessor> IAccessorCache cacheHandingOut(Class<T> accessorType, T result) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(accessorType))).thenReturn(result);
        return cache;
    }

    /** A cache that resolves every accessor flavour used by the class under test. */
    private static IAccessorCache cacheHandingOutEverything() {
        IAccessorCache fallback = Mockito.mock(IAccessorCache.class);
        ITypeAccessor typeAccessor = new ElementDefinitionAccessorR4B(fallback, new ElementDefinition());
        IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        IElementTypeRefComponentAccessor typeComponentAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(typeAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(bindingAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(typeComponentAccessor);
        return cache;
    }

    // -----------------------------------------------------------------------------------------
    // wiring / contract
    // -----------------------------------------------------------------------------------------

    @Test
    public void testAccessorImplementsTheWholeAccessorHierarchy() {
        ElementDefinitionAccessorR4B accessor = accessorWrapping(new ElementDefinition());

        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    // -----------------------------------------------------------------------------------------
    // getId()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetIdReturnsWrappedIdWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setId(ELEMENT_ID);

        Optional<String> id = accessorWrapping(definition).getId();

        assertTrue(id.isPresent());
        assertEquals(ELEMENT_ID, id.get());
    }

    @Test
    public void testGetIdIsEmptyWhenNoIdWasSet() {
        Optional<String> id = accessorWrapping(new ElementDefinition()).getId();

        assertThat(id, is(Optional.empty()));
        assertFalse(id.isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // getPath()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetPathReturnsWrappedPathWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setPath(PATH);

        Optional<String> path = accessorWrapping(definition).getPath();

        assertTrue(path.isPresent());
        assertEquals(PATH, path.get());
    }

    @Test
    public void testGetPathIsEmptyWhenNoPathWasSet() {
        Optional<String> path = accessorWrapping(new ElementDefinition()).getPath();

        assertThat(path, is(Optional.empty()));
    }

    // -----------------------------------------------------------------------------------------
    // getMin()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetMinReturnsWrappedMinimumWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setMin(3);

        Optional<Integer> min = accessorWrapping(definition).getMin();

        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(3), min.get());
    }

    @Test
    public void testGetMinReportsAnExplicitZeroAsAPresentValue() {
        ElementDefinition definition = new ElementDefinition();
        definition.setMin(0);

        Optional<Integer> min = accessorWrapping(definition).getMin();

        assertTrue("min=0 is a legal FHIR cardinality and must not be reported as absent", min.isPresent());
        assertEquals(Integer.valueOf(0), min.get());
    }

    @Test
    public void testGetMinIsEmptyWhenNoMinimumWasSet() {
        Optional<Integer> min = accessorWrapping(new ElementDefinition()).getMin();

        assertThat(min, is(Optional.empty()));
    }

    // -----------------------------------------------------------------------------------------
    // getMax()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsWrappedMaximumWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setMax("*");

        Optional<String> max = accessorWrapping(definition).getMax();

        assertTrue(max.isPresent());
        assertEquals("*", max.get());
    }

    @Test
    public void testGetMaxIsEmptyWhenNoMaximumWasSet() {
        Optional<String> max = accessorWrapping(new ElementDefinition()).getMax();

        assertThat(max, is(Optional.empty()));
    }

    // -----------------------------------------------------------------------------------------
    // getDefinition()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsWrappedDefinitionWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setDefinition(DEFINITION);

        Optional<String> definitionUrl = accessorWrapping(definition).getDefinition();

        assertTrue(definitionUrl.isPresent());
        assertEquals(DEFINITION, definitionUrl.get());
    }

    @Test
    public void testGetDefinitionIsEmptyWhenNoDefinitionWasSet() {
        Optional<String> definitionUrl = accessorWrapping(new ElementDefinition()).getDefinition();

        assertThat(definitionUrl, is(Optional.empty()));
    }

    // -----------------------------------------------------------------------------------------
    // getShort()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetShortReturnsWrappedShortDescriptionWhenPresent() {
        ElementDefinition definition = new ElementDefinition();
        definition.setShort(SHORT);

        Optional<String> shortDescription = accessorWrapping(definition).getShort();

        assertTrue(shortDescription.isPresent());
        assertEquals(SHORT, shortDescription.get());
    }

    @Test
    public void testGetShortKeepsWhitespaceOnlyText() {
        ElementDefinition definition = new ElementDefinition();
        definition.setShort(" ");

        Optional<String> shortDescription = accessorWrapping(definition).getShort();

        assertTrue("whitespace is not an empty primitive and stays visible", shortDescription.isPresent());
        assertEquals(" ", shortDescription.get());
    }

    @Test
    public void testGetShortIsEmptyWhenNoShortDescriptionWasSet() {
        Optional<String> shortDescription = accessorWrapping(new ElementDefinition()).getShort();

        assertThat(shortDescription, is(Optional.empty()));
    }

    // -----------------------------------------------------------------------------------------
    // getFixed()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetFixedIsEmptyWhenNoFixedValueIsDefined() {
        Optional<ITypeAccessor> fixed = accessorWrapping(new ElementDefinition()).getFixed();

        assertThat(fixed, is(Optional.empty()));
    }

    @Test
    public void testGetFixedHandsTheFixedValueToTheCacheAndWrapsTheResult() {
        // fixed[x] is a choice typed element of the model; only the presence flag is pinned down here,
        // the resolved value is forwarded untouched to the cache.
        ElementDefinition definition = Mockito.spy(new ElementDefinition());
        Mockito.doReturn(Boolean.TRUE).when(definition).hasFixed();

        ITypeAccessor cached = typeAccessor();
        IAccessorCache cache = cacheHandingOut(ITypeAccessor.class, cached);

        Optional<ITypeAccessor> fixed = new ElementDefinitionAccessorR4B(cache, definition).getFixed();

        assertTrue(fixed.isPresent());
        assertSame(cached, fixed.get());
        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetFixedPropagatesAMissingCacheEntryAsNullPointerException() {
        ElementDefinition definition = Mockito.spy(new ElementDefinition());
        Mockito.doReturn(Boolean.TRUE).when(definition).hasFixed();

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), definition);

        try {
            accessor.getFixed();
            fail("Optional.of(null) must reject an unresolved fixed[x] value");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------------------------
    // getPattern()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetPatternIsEmptyWhenNoPatternIsDefined() {
        Optional<ITypeAccessor> pattern = accessorWrapping(new ElementDefinition()).getPattern();

        assertThat(pattern, is(Optional.empty()));
    }

    @Test
    public void testGetPatternHandsThePatternValueToTheCacheAndWrapsTheResult() {
        ElementDefinition definition = Mockito.spy(new ElementDefinition());
        Mockito.doReturn(Boolean.TRUE).when(definition).hasPattern();

        ITypeAccessor cached = typeAccessor();
        IAccessorCache cache = cacheHandingOut(ITypeAccessor.class, cached);

        Optional<ITypeAccessor> pattern = new ElementDefinitionAccessorR4B(cache, definition).getPattern();

        assertTrue(pattern.isPresent());
        assertSame(cached, pattern.get());
        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetPatternPropagatesAMissingCacheEntryAsNullPointerException() {
        ElementDefinition definition = Mockito.spy(new ElementDefinition());
        Mockito.doReturn(Boolean.TRUE).when(definition).hasPattern();

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), definition);

        try {
            accessor.getPattern();
            fail("Optional.of(null) must reject an unresolved pattern[x] value");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------------------------
    // getBinding()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetBindingIsEmptyWhenNoBindingIsDefined() {
        Optional<IElementDefinitionBindingComponentAccessor> binding =
                accessorWrapping(new ElementDefinition()).getBinding();

        assertThat(binding, is(Optional.empty()));
    }

    @Test
    public void testGetBindingHandsTheBindingComponentToTheCacheAndWrapsTheResult() {
        ElementDefinition definition = new ElementDefinition();
        definition.addBinding().setValueSet(VALUE_SET);

        IElementDefinitionBindingComponentAccessor cached =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        IAccessorCache cache = cacheHandingOut(IElementDefinitionBindingComponentAccessor.class, cached);

        Optional<IElementDefinitionBindingComponentAccessor> binding =
                new ElementDefinitionAccessorR4B(cache, definition).getBinding();

        assertTrue(binding.isPresent());
        assertSame(cached, binding.get());
        Mockito.verify(cache).getAccessor(definition.getBinding(), IElementDefinitionBindingComponentAccessor.class);
    }

    @Test
    public void testGetBindingPropagatesAMissingCacheEntryAsNullPointerException() {
        ElementDefinition definition = new ElementDefinition();
        definition.addBinding();

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), definition);

        try {
            accessor.getBinding();
            fail("Optional.of(null) must reject an unresolved binding component");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------------------------
    // getType()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsAnEmptyListWhenNoTypeIsDefined() {
        ImmutableList<IElementTypeRefComponentAccessor> types =
                accessorWrapping(new ElementDefinition()).getType();

        assertThat(types, hasSize(0));
        assertTrue(types.isEmpty());
    }

    @Test
    public void testGetTypeMapsASingleTypeComponent() {
        ElementDefinition definition = new ElementDefinition();
        definition.addType();

        IElementTypeRefComponentAccessor cached = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IAccessorCache cache = cacheHandingOut(IElementTypeRefComponentAccessor.class, cached);

        ImmutableList<IElementTypeRefComponentAccessor> types =
                new ElementDefinitionAccessorR4B(cache, definition).getType();

        assertThat(types, hasSize(1));
        assertSame(cached, types.get(0));
    }

    @Test
    public void testGetTypeMapsEveryTypeComponentInDeclarationOrder() {
        ElementDefinition definition = new ElementDefinition();
        definition.addType();
        definition.addType();

        IElementTypeRefComponentAccessor cached = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IAccessorCache cache = cacheHandingOut(IElementTypeRefComponentAccessor.class, cached);

        ImmutableList<IElementTypeRefComponentAccessor> types =
                new ElementDefinitionAccessorR4B(cache, definition).getType();

        assertThat(types, hasSize(2));
        assertSame(cached, types.get(0));
        assertSame(cached, types.get(1));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(captor.capture(), Mockito.eq(IElementTypeRefComponentAccessor.class));
        assertSame(definition.getType().get(0), captor.getAllValues().get(0));
        assertSame(definition.getType().get(1), captor.getAllValues().get(1));
    }

    @Test
    public void testGetTypePropagatesAMissingCacheEntryAsNullPointerException() {
        ElementDefinition definition = new ElementDefinition();
        definition.addType();

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(Mockito.mock(IAccessorCache.class), definition);

        try {
            accessor.getType();
            fail("ImmutableList.toImmutableList() must reject an unresolved type component");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------------------------
    // combined behaviour
    // -----------------------------------------------------------------------------------------

    @Test
    public void testFullyPopulatedDefinitionIsMappedCompletely() {
        ElementDefinition definition = new ElementDefinition();
        definition.setId(ELEMENT_ID);
        definition.setPath(PATH);
        definition.setMin(1);
        definition.setMax(MAX);
        definition.setDefinition(DEFINITION);
        definition.setShort(SHORT);
        definition.addType();
        definition.addBinding().setValueSet(VALUE_SET);

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(cacheHandingOutEverything(), definition);

        assertEquals(Optional.of(ELEMENT_ID), accessor.getId());
        assertEquals(Optional.of(PATH), accessor.getPath());
        assertEquals(Optional.of(1), accessor.getMin());
        assertEquals(Optional.of(MAX), accessor.getMax());
        assertEquals(Optional.of(DEFINITION), accessor.getDefinition());
        assertEquals(Optional.of(SHORT), accessor.getShort());
        assertThat(accessor.getType(), hasSize(1));
        assertTrue(accessor.getBinding().isPresent());
        assertThat(accessor.getFixed(), is(Optional.empty()));
        assertThat(accessor.getPattern(), is(Optional.empty()));
    }

    @Test
    public void testEqualsAndHashCodeStayWithinTheObjectContract() {
        ElementDefinition definition = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = accessorWrapping(definition);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, definition);
    }
}

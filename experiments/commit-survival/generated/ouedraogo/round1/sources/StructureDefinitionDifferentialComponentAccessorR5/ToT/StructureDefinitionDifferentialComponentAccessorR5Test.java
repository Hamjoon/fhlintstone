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
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 *
 * <p>The accessor under test is always a real instance; only the {@link IAccessorCache}
 * collaborator (for which no concrete implementation is part of the available API) and the
 * produced {@link IElementDefinitionAccessor} values are stubbed with Mockito.</p>
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    private static final String PATH_NAME = "Patient.name";
    private static final String PATH_GENDER = "Patient.gender";

    private IAccessorCache cache;
    private StructureDefinitionDifferentialComponent differentialComponent;
    private StructureDefinitionDifferentialComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.differentialComponent = new StructureDefinitionDifferentialComponent();
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR5(
                this.cache, this.differentialComponent);
    }

    private static ElementDefinition newElement(String path) {
        ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        return element;
    }

    // ------------------------------------------------------------------
    // Construction / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorShouldProduceAccessorForAllExpectedInterfaces() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR5);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    // ------------------------------------------------------------------
    // getElement() - empty branch
    // ------------------------------------------------------------------

    @Test
    public void getElementShouldReturnEmptyListWhenDifferentialHasNoElement() {
        assertFalse(differentialComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertThat(elements, hasSize(0));
        // The empty branch must not touch the cache at all.
        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(ElementDefinition.class),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void getElementShouldReturnImmutableEmptyList() {
        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList does not support modification
        }
    }

    // ------------------------------------------------------------------
    // getElement() - mapping branch
    // ------------------------------------------------------------------

    @Test
    public void getElementShouldWrapEveryElementAndPreserveOrder() {
        ElementDefinition first = newElement(PATH_NAME);
        ElementDefinition second = newElement(PATH_GENDER);
        differentialComponent.addElement(first);
        differentialComponent.addElement(second);
        assertTrue(differentialComponent.hasElement());

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(secondAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(2));
        assertThat(elements, contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
    }

    @Test
    public void getElementShouldAskCacheExactlyOncePerElement() {
        IElementDefinitionAccessor[] expected = new IElementDefinitionAccessor[5];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = Mockito.mock(IElementDefinitionAccessor.class);
            differentialComponent.addElement(newElement(PATH_NAME + "." + i));
        }
        Mockito.when(cache.getAccessor(Mockito.any(ElementDefinition.class),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(expected[0], expected[1], expected[2], expected[3], expected[4]);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, contains(expected));
        Mockito.verify(cache, Mockito.times(5)).getAccessor(
                Mockito.any(ElementDefinition.class),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void getElementShouldHandleElementWithoutAnyValues() {
        ElementDefinition valueless = new ElementDefinition();
        differentialComponent.addElement(valueless);

        IElementDefinitionAccessor valuelessAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(valueless), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(valuelessAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, contains(valuelessAccessor));
    }

    @Test
    public void getElementShouldReturnConsistentResultsOnRepeatedCalls() {
        ElementDefinition element = newElement(PATH_NAME);
        differentialComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertThat(firstCall, contains(elementAccessor));
        assertThat(secondCall, contains(elementAccessor));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(
                Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void getElementShouldReflectElementsAddedAfterWrapping() {
        ImmutableList<IElementDefinitionAccessor> before = accessor.getElement();
        assertTrue(before.isEmpty());

        ElementDefinition element = newElement(PATH_NAME);
        differentialComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> after = accessor.getElement();
        assertThat(after, contains(elementAccessor));
    }

    // ------------------------------------------------------------------
    // Side-effect freedom
    // ------------------------------------------------------------------

    @Test
    public void getElementShouldNotModifyWrappedDifferentialComponent() {
        ElementDefinition element = newElement(PATH_NAME);
        differentialComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);

        accessor.getElement();

        assertTrue(differentialComponent.hasElement());
        assertEquals(1, differentialComponent.getElement().size());
        assertSame(element, differentialComponent.getElement().get(0));
    }

    // ------------------------------------------------------------------
    // Error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getElementShouldPropagateCacheFailures() {
        differentialComponent.addElement(newElement(PATH_NAME));
        Mockito.when(cache.getAccessor(Mockito.any(ElementDefinition.class),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenThrow(new IllegalStateException("cache failure"));

        try {
            accessor.getElement();
            fail("Expected the cache failure to be propagated");
        } catch (IllegalStateException expected) {
            assertEquals("cache failure", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Generated equals/hashCode (only the guarantees that do not depend
    // on the super classes' equality semantics)
    // ------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeShouldFollowGeneratedContract() {
        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}

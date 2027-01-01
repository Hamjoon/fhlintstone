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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinition.StructureDefinitionSnapshotComponent newSnapshotComponent(final String id) {
        final StructureDefinition.StructureDefinitionSnapshotComponent component =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        component.setId(id);
        return component;
    }

    private static ElementDefinition newElementDefinition(final String id, final String path) {
        final ElementDefinition element = new ElementDefinition();
        element.setId(id);
        element.setPath(path);
        return element;
    }

    /**
     * Creates a cache that always returns the given accessor for element definitions.
     */
    private static IAccessorCache newCacheAlwaysReturning(
            final IElementDefinitionAccessor elementDefinitionAccessor) {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.<Class<IElementDefinitionAccessor>>any())).thenReturn(elementDefinitionAccessor);
        return cache;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingAccessor() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertNotNull(accessor);
    }

    @Test
    public void testAccessorImplementsExpectedTypes() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testToStringIsAvailable() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertEquals(accessor, accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(newSnapshotComponent("Other")));
    }

    // ------------------------------------------------------------------
    // getElement() - empty cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListIfNoElementsPresent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertFalse(component.hasElement());

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
    }

    @Test
    public void testGetElementDoesNotTouchCacheIfNoElementsPresent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        accessor.getElement();

        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetElementReturnsImmutableListWhenEmpty() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final List<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, Matchers.instanceOf(ImmutableList.class));
        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getElement() - populated cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsOneAccessorPerElement() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        final ElementDefinition firstElement = newElementDefinition("Patient.id", "Patient.id");
        final ElementDefinition secondElement = newElementDefinition("Patient.name", "Patient.name");

        Mockito.when(cache.getAccessor(Mockito.eq((Object) firstElement),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.eq((Object) secondElement),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(secondAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(firstElement);
        component.addElement(secondElement);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(2, elements.size());
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
    }

    @Test
    public void testGetElementPreservesElementOrder() {
        final IAccessorCache cache = newCacheAlwaysReturning(Mockito.mock(IElementDefinitionAccessor.class));

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(newElementDefinition("A", "A"));
        component.addElement(newElementDefinition("B", "B"));
        component.addElement(newElementDefinition("C", "C"));

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(3, elements.size());
        assertEquals(component.getElement().size(), elements.size());
        for (int i = 0; i < component.getElement().size(); i++) {
            assertNotNull(elements.get(i));
        }
    }

    @Test
    public void testGetElementRequestsElementDefinitionAccessorsFromCache() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.<Class<IElementDefinitionAccessor>>any())).thenReturn(elementAccessor);

        final ElementDefinition firstElement = newElementDefinition("Patient.id", "Patient.id");
        final ElementDefinition secondElement = newElementDefinition("Patient.name", "Patient.name");

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(firstElement);
        component.addElement(secondElement);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        accessor.getElement();

        Mockito.verify(cache).getAccessor(Mockito.eq((Object) firstElement),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.eq((Object) secondElement),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(Mockito.any(),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementReturnsSingleEntryForSingleElement() {
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = newCacheAlwaysReturning(elementAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(newElementDefinition("Patient.id", "Patient.id"));

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertSame(elementAccessor, elements.get(0));
        assertEquals(ImmutableList.of(elementAccessor), elements);
    }

    @Test
    public void testGetElementIsLiveViewOnUnderlyingComponent() {
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = newCacheAlwaysReturning(elementAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(newElementDefinition("Patient.id", "Patient.id"));

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertEquals(1, accessor.getElement().size());

        component.addElement(newElementDefinition("Patient.name", "Patient.name"));

        assertEquals(2, accessor.getElement().size());

        component.setElement(ImmutableList.of());

        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = newCacheAlwaysReturning(elementAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(newElementDefinition("Patient.id", "Patient.id"));

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final List<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, Matchers.instanceOf(ImmutableList.class));
        try {
            elements.add(elementAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementReturnsNewListInstanceOnEachCall() {
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = newCacheAlwaysReturning(elementAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(newElementDefinition("Patient.id", "Patient.id"));

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertEquals(first, second);
    }

    @Test
    public void testGetElementHandlesManyElements() {
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = newCacheAlwaysReturning(elementAccessor);

        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        for (int i = 0; i < 25; i++) {
            component.addElement(newElementDefinition("element-" + i, "path-" + i));
        }

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(25, elements.size());
        for (final IElementDefinitionAccessor current : elements) {
            assertSame(elementAccessor, current);
        }
    }

    @Test
    public void testGetElementCanBeCalledRepeatedlyWithoutSideEffects() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.<Class<IElementDefinitionAccessor>>any())).thenReturn(elementAccessor);

        final ElementDefinition element = newElementDefinition("Patient.id", "Patient.id");
        final StructureDefinition.StructureDefinitionSnapshotComponent component = newSnapshotComponent("Snapshot");
        component.addElement(element);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertEquals(1, accessor.getElement().size());
        assertEquals(1, accessor.getElement().size());
        assertEquals(1, accessor.getElement().size());

        Mockito.verify(cache, Mockito.times(3)).getAccessor(Mockito.eq((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class));
    }
}

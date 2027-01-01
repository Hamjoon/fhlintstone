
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.ElementDefinitionComponent;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    private IAccessorCache cache;

    private StructureDefinitionSnapshotComponent snapshotComponent;

    private StructureDefinitionSnapshotComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR5(this.cache, this.snapshotComponent);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(this.accessor);
        assertTrue(this.accessor instanceof StructureDefinitionSnapshotComponentAccessorR5);
    }

    @Test
    public void testConstructorCreatesInstanceOfAllInterfacesAndSuperClasses() {
        assertTrue(this.accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);

        assertTrue(this.accessor instanceof BackboneElementAccessorR5);
        assertTrue(this.accessor instanceof ElementAccessorR5);
        assertTrue(this.accessor instanceof BaseAccessorR5);
        assertTrue(this.accessor instanceof Accessor);
    }

    @Test
    public void testConstructorWrapsGivenComponent() {
        StructureDefinitionSnapshotComponent otherComponent = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR5 otherAccessor =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache, otherComponent);

        assertNotNull(otherAccessor);
        // the two accessors wrap different components, therefore they must not be equal
        assertNotEquals(this.accessor, otherAccessor);
        assertNotEquals(otherAccessor, this.accessor);
    }

    // ------------------------------------------------------------------
    // getElement() - empty cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementWithoutElementsReturnsEmptyList() {
        assertFalse(this.snapshotComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        assertThat(result, Matchers.empty());
    }

    @Test
    public void testGetElementWithInitializedButEmptyElementListReturnsEmptyList() {
        // forces the creation of an (empty) element list on the wrapped component
        this.snapshotComponent.getElement();
        this.snapshotComponent.getElement().clear();
        assertFalse(this.snapshotComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - mapping of the elements
    // ------------------------------------------------------------------

    @Test
    public void testGetElementWithSingleElementReturnsSingleAccessor() {
        ElementDefinitionComponent element = new ElementDefinitionComponent();
        element.setId("Patient.name");
        element.setPath("Patient.name");
        this.snapshotComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.hasSize(1));
        assertSame(elementAccessor, result.get(0));
        Mockito.verify(this.cache).getAccessor(element, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementReturnsAccessorsInOriginalOrder() {
        ElementDefinitionComponent first = new ElementDefinitionComponent();
        ElementDefinitionComponent second = new ElementDefinitionComponent();
        ElementDefinitionComponent third = new ElementDefinitionComponent();
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);
        this.snapshotComponent.addElement(third);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(this.cache.getAccessor(third, IElementDefinitionAccessor.class)).thenReturn(thirdAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.hasSize(3));
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertSame(thirdAccessor, result.get(2));

        Mockito.verify(this.cache).getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache).getAccessor(third, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementUsesCacheForEveryElement() {
        ElementDefinitionComponent element = new ElementDefinitionComponent();
        this.snapshotComponent.getElement().add(element);
        this.snapshotComponent.getElement().add(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.hasSize(2));
        assertSame(elementAccessor, result.get(0));
        assertSame(elementAccessor, result.get(1));
        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(element, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementIsRepeatableAndStable() {
        ElementDefinitionComponent element = new ElementDefinitionComponent();
        this.snapshotComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertEquals(firstCall, secondCall);
        assertSame(firstCall.get(0), secondCall.get(0));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterConstruction() {
        assertTrue(this.accessor.getElement().isEmpty());

        ElementDefinitionComponent element = new ElementDefinitionComponent();
        this.snapshotComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.hasSize(1));
        assertSame(elementAccessor, result.get(0));
    }

    @Test
    public void testGetElementReflectsRemovedElements() {
        ElementDefinitionComponent element = new ElementDefinitionComponent();
        this.snapshotComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);
        assertThat(this.accessor.getElement(), Matchers.hasSize(1));

        this.snapshotComponent.getElement().remove(element);

        assertTrue(this.accessor.getElement().isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - contract of the returned list
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsImmutableList() {
        ElementDefinitionComponent element = new ElementDefinitionComponent();
        this.snapshotComponent.addElement(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        assertNotNull(result);

        try {
            result.add(elementAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetElementOfEmptyComponentReturnsImmutableList() {
        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        assertNotNull(result);

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void testEqualsWithNullAndForeignObject() {
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, "element");
    }

    @Test
    public void testEqualsWithDifferentWrappedComponent() {
        StructureDefinitionSnapshotComponent otherComponent = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR5 otherAccessor =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache, otherComponent);

        assertNotEquals(this.accessor, otherAccessor);
        assertNotEquals(otherAccessor, this.accessor);
    }

    @Test
    public void testEqualsWithDifferentCache() {
        IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponentAccessorR5 otherAccessor =
                new StructureDefinitionSnapshotComponentAccessorR5(otherCache, this.snapshotComponent);

        assertNotNull(otherAccessor);
        assertNotEquals(this.accessor, otherAccessor);
    }

    // ------------------------------------------------------------------
    // inherited behaviour sanity checks
    // ------------------------------------------------------------------

    @Test
    public void testChildrenOfEmptyComponentIsNotNull() {
        assertNotNull(this.accessor.children());
    }

    @Test
    public void testGetChildByUnknownNameIsEmpty() {
        assertFalse(this.accessor.getChildByName("thisPropertyDoesNotExist").isPresent());
    }
}

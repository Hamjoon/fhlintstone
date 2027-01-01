/*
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

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 *
 * <p>The accessor itself is instantiated for real (it is {@code final} and therefore cannot be
 * spied or subclassed). Only the two library collaborators that have no public implementation in
 * the given API - the {@link IAccessorCache} and the {@link IElementDefinitionAccessor}s handed out
 * by that cache - are supplied as test doubles.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    private IAccessorCache cache;

    private StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent;

    private StructureDefinitionSnapshotComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinition.StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR5(this.cache, this.snapshotComponent);
    }

    // ------------------------------------------------------------------------
    // constructor: public StructureDefinitionSnapshotComponentAccessorR5(
    //                  IAccessorCache, StructureDefinition.StructureDefinitionSnapshotComponent)
    // ------------------------------------------------------------------------

    /**
     * The constructor must simply wrap the handed in snapshot component and expose the documented
     * type hierarchy - without touching the cache.
     */
    @Test
    public void testConstructorWrapsTheGivenSnapshotComponent() {
        StructureDefinitionSnapshotComponentAccessorR5 underTest =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache, this.snapshotComponent);

        assertNotNull(underTest);
        assertThat(underTest, instanceOf(StructureDefinitionSnapshotComponentAccessorR5.class));
        assertThat(underTest, instanceOf(BackboneElementAccessorR5.class));
        assertThat(underTest, instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Construction is side effect free: no element is looked up while wrapping.
     */
    @Test
    public void testConstructorDoesNotTouchTheCache() {
        this.snapshotComponent.getElement().add(new ElementDefinition());

        new StructureDefinitionSnapshotComponentAccessorR5(this.cache, this.snapshotComponent);

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------------
    // getElement(): public ImmutableList<IElementDefinitionAccessor> getElement()
    // ------------------------------------------------------------------------

    /**
     * Basic behaviour: a snapshot component without elements yields an empty (but never null) list
     * and the cache is not consulted at all.
     */
    @Test
    public void testGetElementReturnsEmptyListForComponentWithoutElements() {
        assertFalse(this.snapshotComponent.hasElement());

        List<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Basic behaviour: every snapshot element is wrapped and the original order is kept, always
     * requesting an {@link IElementDefinitionAccessor} from the cache.
     */
    @Test
    public void testGetElementWrapsEverySnapshotElementInOrder() {
        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setPath("StructureDefinition.id");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setPath("StructureDefinition.url");
        this.snapshotComponent.getElement().add(firstElement);
        this.snapshotComponent.getElement().add(secondElement);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        List<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
        Mockito.verify(this.cache)
                .getAccessor(Mockito.same(firstElement), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(this.cache)
                .getAccessor(Mockito.same(secondElement), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Edge case: elements that carry no content at all (no path, no id, ...) are still mapped -
     * the accessor never filters.
     */
    @Test
    public void testGetElementDoesNotFilterContentlessElements() {
        this.snapshotComponent.getElement().add(new ElementDefinition());
        this.snapshotComponent.getElement().add(new ElementDefinition());

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        List<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, hasSize(2));
        assertThat(elements, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Edge case / error scenario: the returned list is a Guava {@code ImmutableList} and therefore
     * must not be modifiable.
     */
    @Test
    public void testGetElementReturnsImmutableList() {
        this.snapshotComponent.getElement().add(new ElementDefinition());
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(Mockito.mock(IElementDefinitionAccessor.class));

        List<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThrows(UnsupportedOperationException.class, () -> elements.add(null));
        assertThrows(UnsupportedOperationException.class, elements::clear);
    }

    /**
     * Edge case: repeated calls deliver a stable result.
     */
    @Test
    public void testGetElementIsStableAcrossInvocations() {
        this.snapshotComponent.getElement().add(new ElementDefinition());
        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);

        List<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        List<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, contains(sameInstance(elementAccessor)));
    }

    /**
     * Edge case: the accessor keeps a live view on the wrapped component - elements that are added
     * after the first call are picked up by the next call.
     */
    @Test
    public void testGetElementPicksUpElementsAddedAfterFirstCall() {
        this.snapshotComponent.getElement().add(new ElementDefinition());

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        assertThat(this.accessor.getElement(), contains(sameInstance(firstAccessor)));

        this.snapshotComponent.getElement().add(new ElementDefinition());

        assertThat(this.accessor.getElement(),
                contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
    }

    // ------------------------------------------------------------------------
    // generated equals()/hashCode() (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowTheContract() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, "no accessor at all");
    }
}

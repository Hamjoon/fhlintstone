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
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 *
 * <p>The class under test has exactly two units of behaviour:</p>
 * <ul>
 *   <li>its constructor, which wires the wrapped
 *       {@link StructureDefinition.StructureDefinitionSnapshotComponent} into the
 *       {@code BackboneElement}/{@code Element}/{@code Base} accessor chain, and</li>
 *   <li>{@link StructureDefinitionSnapshotComponentAccessorR5#getElement()}, which maps every
 *       wrapped {@link ElementDefinition} through the {@link IAccessorCache} or short-circuits
 *       to an empty immutable list.</li>
 * </ul>
 *
 * <p>All FHIR model objects are created for real through their public no-arg constructors.
 * Only the two collaborators that cannot be instantiated from the published API
 * ({@link IAccessorCache}, which has no public implementation or factory, and the concrete
 * element definition accessor, which is not part of the public surface listed for this
 * package) are supplied as stand-ins, so that the delegation performed by
 * {@code getElement()} can be observed.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    /** The cache the accessor is managed by. */
    private IAccessorCache cache;

    /** The real FHIR R5 snapshot component wrapped by the accessor under test. */
    private StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent;

    /** The accessor under test, created over the (initially empty) component. */
    private StructureDefinitionSnapshotComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinition.StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR5(this.cache,
                this.snapshotComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a real {@link ElementDefinition}; an {@code id} of {@code null} yields a
     * completely bare element.
     */
    private static ElementDefinition newElement(String id) {
        ElementDefinition element = new ElementDefinition();
        if (id != null) {
            element.setId(id);
        }
        return element;
    }

    /** Stubs the cache so that {@code element} resolves to {@code stub}. */
    private void stubAccessorFor(ElementDefinition element, IElementDefinitionAccessor stub) {
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(stub);
    }

    /** Stubs the cache for <em>any</em> element definition lookup. */
    private void stubAnyElementDefinitionLookup(IElementDefinitionAccessor... stubs) {
        Mockito.when(
                this.cache.getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(stubs.length == 0 ? null : stubs[0], stubs);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    /**
     * Typical use case: the constructor accepts a cache and a snapshot component and produces
     * a wrapper that is usable through the most specific interface as well as through the whole
     * inheritance chain established by {@code BackboneElementAccessorR5}.
     */
    @Test
    public void constructorShouldCreateWrapperUsableThroughItsFullInterfaceHierarchy() {
        IStructureDefinitionSnapshotComponentAccessor typed =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache,
                        this.snapshotComponent);

        assertThat(typed, notNullValue());
        assertThat(typed, instanceOf(StructureDefinitionSnapshotComponentAccessorR5.class));
        assertThat(typed, instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertThat(typed, instanceOf(IBackboneElementAccessor.class));
        assertThat(typed, instanceOf(IElementAccessor.class));
        assertThat(typed, instanceOf(IBaseAccessor.class));
        assertThat(typed, instanceOf(IAccessor.class));
        assertThat(typed, instanceOf(BaseAccessorR5.class));
        assertThat(typed, instanceOf(BackboneElementAccessorR5.class));
    }

    /**
     * Edge case: the wrapper keeps working (and still reports its hierarchy) when the wrapped
     * component already carries elements at construction time - i.e. the wrapper must not take
     * a snapshot of the elements in the constructor.
     */
    @Test
    public void constructorShouldNotEagerlyResolveElementsThatAlreadyExist() {
        ElementDefinition existing = newElement("StructureDefinition.snapshot.element[0]");
        this.snapshotComponent.addElement(existing);

        StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache,
                        this.snapshotComponent);

        // Construction alone must not have produced anything observable through the cache yet.
        Mockito.clearInvocations(this.cache);
        assertThat(this.snapshotComponent.hasElement(), is(true));
        assertThat(wrapper.getElement(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // getElement() - empty branch
    // ------------------------------------------------------------------

    /**
     * Edge case: a freshly created component has no elements, so {@code hasElement()} is
     * {@code false} and the {@code else} branch must return an empty, non-null, immutable list.
     */
    @Test
    public void getElementShouldReturnEmptyImmutableListWhenComponentHasNoElements() {
        assertThat(this.snapshotComponent.hasElement(), is(false));

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, notNullValue());
        assertThat(result, is(empty()));
        assertThat(result, hasSize(0));
        assertThat(result, instanceOf(ImmutableList.class));
    }

    /**
     * Typical/edge combination: the empty branch must short-circuit, i.e. it must not perform a
     * single cache lookup. Interactions recorded during construction are discarded first, so the
     * assertion only covers what {@code getElement()} itself does.
     */
    @Test
    public void getElementShouldNotConsultCacheWhenComponentIsEmpty() {
        Mockito.clearInvocations(this.cache);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getElement() - populated branch
    // ------------------------------------------------------------------

    /**
     * Typical use case: every element of the snapshot component is handed to the cache exactly
     * once, with the accessor type {@link IElementDefinitionAccessor}, and the wrappers are
     * collected in the original document order.
     */
    @Test
    public void getElementShouldWrapEachElementExactlyOnceInOriginalOrder() {
        ElementDefinition first = newElement("first");
        ElementDefinition second = newElement("second");
        ElementDefinition third = newElement("third");
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);
        this.snapshotComponent.addElement(third);

        StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache,
                        this.snapshotComponent);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);
        stubAccessorFor(first, firstAccessor);
        stubAccessorFor(second, secondAccessor);
        stubAccessorFor(third, thirdAccessor);

        Mockito.clearInvocations(this.cache);
        ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        assertThat(result, hasSize(3));
        assertThat(result.get(0), is(sameInstance(firstAccessor)));
        assertThat(result.get(1), is(sameInstance(secondAccessor)));
        assertThat(result.get(2), is(sameInstance(thirdAccessor)));

        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(second, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(third, IElementDefinitionAccessor.class);
    }

    /**
     * Edge case: a completely bare {@link ElementDefinition} (no id, no path, no min/max) is
     * still delegated to the cache - the accessor performs no filtering whatsoever.
     */
    @Test
    public void getElementShouldAlsoWrapABareElementWithoutIdOrPath() {
        ElementDefinition bare = newElement(null);
        this.snapshotComponent.addElement(bare);

        IElementDefinitionAccessor bareAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        stubAccessorFor(bare, bareAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(this.snapshotComponent.getElement(), hasSize(1));
        assertThat(this.snapshotComponent.getElement().get(0), is(sameInstance(bare)));
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(bareAccessor)));
    }

    /**
     * Edge case: the wrapper delegates lazily. Elements added to the component <em>after</em>
     * the wrapper was created are visible on the next {@code getElement()} call.
     */
    @Test
    public void getElementShouldReflectElementsAddedAfterWrapperCreation() {
        assertThat(this.accessor.getElement(), is(empty()));

        ElementDefinition lateElement = newElement("late");
        this.snapshotComponent.addElement(lateElement);
        IElementDefinitionAccessor lateAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        stubAccessorFor(lateElement, lateAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(this.snapshotComponent.hasElement(), is(true));
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(lateAccessor)));
    }

    /**
     * The declared return type is {@link ImmutableList}, therefore callers must not be able to
     * modify the result: {@code add} and {@code set} both have to fail.
     */
    @Test
    public void getElementShouldReturnAnImmutableList() {
        ElementDefinition only = newElement("only");
        this.snapshotComponent.addElement(only);
        stubAccessorFor(only, Mockito.mock(IElementDefinitionAccessor.class));

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        assertThat(result, hasSize(1));

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected adding to the returned list to be rejected.");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list is immutable
        }

        try {
            result.set(0, Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected setting an entry of the returned list to be rejected.");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list is immutable
        }

        assertThat(result, hasSize(1));
    }

    /**
     * Repeatability: repeated calls return equivalent results and consult the cache again on
     * every call (the accessor never memoises its own result).
     */
    @Test
    public void getElementShouldReturnConsistentResultsOnRepeatedInvocation() {
        ElementDefinition first = newElement("first");
        ElementDefinition second = newElement("second");
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);

        IElementDefinitionAccessor sharedStub = Mockito.mock(IElementDefinitionAccessor.class);
        stubAnyElementDefinitionLookup(sharedStub);

        ImmutableList<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertThat(firstCall, hasSize(2));
        assertThat(secondCall, hasSize(2));
        assertThat(firstCall, equalTo(secondCall));
        assertThat(firstCall.get(0), is(sameInstance(sharedStub)));
        assertThat(firstCall.get(1), is(sameInstance(sharedStub)));

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(second, IElementDefinitionAccessor.class);
    }

    /**
     * Edge case: the very same {@link ElementDefinition} instance appearing twice in the list is
     * mapped once per occurrence, in order - the accessor must not de-duplicate.
     */
    @Test
    public void getElementShouldMapDuplicateElementOccurrencesSeparately() {
        ElementDefinition shared = newElement("shared");
        this.snapshotComponent.addElement(shared);
        this.snapshotComponent.addElement(shared);

        IElementDefinitionAccessor firstResult = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondResult = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(
                this.cache.getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstResult, secondResult);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, hasSize(2));
        assertThat(result.get(0), is(sameInstance(firstResult)));
        assertThat(result.get(1), is(sameInstance(secondResult)));
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(shared, IElementDefinitionAccessor.class);
    }

    // ------------------------------------------------------------------
    // getElement() - error scenarios
    // ------------------------------------------------------------------

    /**
     * Error scenario: a failing cache must not be swallowed or translated; the runtime exception
     * has to propagate unchanged to the caller of {@code getElement()}.
     */
    @Test
    public void getElementShouldPropagateCacheLookupFailures() {
        ElementDefinition broken = newElement("broken");
        this.snapshotComponent.addElement(broken);
        Mockito.when(this.cache.getAccessor(broken, IElementDefinitionAccessor.class))
                .thenThrow(new IllegalStateException("cache is broken"));

        try {
            this.accessor.getElement();
            fail("Expected the cache failure to propagate out of getElement().");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), is("cache is broken"));
        }
    }

    /**
     * Error scenario: a {@code NullPointerException} raised by the cache for a single element
     * aborts the whole collection step rather than yielding a partially filled list.
     */
    @Test
    public void getElementShouldAbortCompletelyWhenACacheLookupFails() {
        ElementDefinition good = newElement("good");
        ElementDefinition bad = newElement("bad");
        this.snapshotComponent.addElement(good);
        this.snapshotComponent.addElement(bad);

        IElementDefinitionAccessor goodAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        stubAccessorFor(good, goodAccessor);
        Mockito.when(this.cache.getAccessor(bad, IElementDefinitionAccessor.class))
                .thenThrow(new NullPointerException("no accessor for element"));

        try {
            ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
            fail("Expected the failing lookup to abort getElement(), but got " + result);
        } catch (NullPointerException expected) {
            assertThat(expected.getMessage(), is("no accessor for element"));
        }
    }

    // ------------------------------------------------------------------
    // generated equals()/hashCode() contract (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    /**
     * Sanity checks for the Lombok-generated {@code equals}/{@code hashCode}: only properties
     * that hold for <em>any</em> implementation are asserted (reflexivity, inequality against
     * {@code null}/foreign types, stable hash code, functional equivalence of two wrappers over
     * the same inputs). Value semantics across distinct instances are deliberately <em>not</em>
     * assumed, because {@code callSuper = true} delegates to {@code Accessor}, whose equality
     * behaviour is not part of the published API.
     */
    @Test
    public void wrapperShouldHonourTheBasicEqualityContract() {
        StructureDefinitionSnapshotComponentAccessorR5 sameInputsWrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(this.cache,
                        this.snapshotComponent);

        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, "not-an-accessor");

        // Two wrappers over identical inputs behave identically.
        assertThat(this.accessor.getElement(), equalTo(sameInputsWrapper.getElement()));
        assertThat(sameInputsWrapper.getElement(), is(empty()));
    }
}

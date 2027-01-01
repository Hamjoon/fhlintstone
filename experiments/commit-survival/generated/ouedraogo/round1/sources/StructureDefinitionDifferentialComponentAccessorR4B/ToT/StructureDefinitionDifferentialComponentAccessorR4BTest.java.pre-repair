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
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 *
 * <p>The unit under test has exactly two entry points: the constructor and {@code getElement()}.
 * Therefore the tests concentrate on
 * <ul>
 *   <li>the contracts the wrapper advertises,</li>
 *   <li>the lazy, delegating nature of the construction,</li>
 *   <li>the short circuit taken when the wrapped differential component carries no elements,</li>
 *   <li>the ordered, one-to-one mapping of model elements onto accessors,</li>
 *   <li>and the failure modes that originate in the {@link IAccessorCache}.</li>
 * </ul>
 *
 * <p>All FHIR objects are real HAPI R4B structures. The cache is a hand written double (no mocking
 * framework, no library sub-classing) so that expectations stay stable across dependency upgrades.
 * {@link IElementDefinitionAccessor} instances are only ever used as identity tokens, because the
 * library publishes no concrete implementation for them.
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    private RecordingAccessorCache cache;
    private StructureDefinition.StructureDefinitionDifferentialComponent differentialComponent;
    private StructureDefinitionDifferentialComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = new RecordingAccessorCache();
        this.differentialComponent = new StructureDefinition.StructureDefinitionDifferentialComponent();
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR4B(this.cache,
                this.differentialComponent);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructionAdvertisesTheFullDocumentedContract() {
        assertTrue("must be usable through the differential component contract",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue("must be usable through the backbone element contract",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must be usable through the element contract",
                accessor instanceof IElementAccessor);
        assertTrue("must be usable through the base accessor contract",
                accessor instanceof IBaseAccessor);
        assertTrue("must be usable through the generic accessor contract",
                accessor instanceof IAccessor);
    }

    @Test
    public void constructionResolvesNothingEagerly() {
        ElementDefinition element = new ElementDefinition();
        differentialComponent.addElement(element);

        StructureDefinitionDifferentialComponentAccessorR4B freshAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differentialComponent);

        assertNotNull(freshAccessor);
        assertTrue("the constructor must not touch the cache",
                cache.getRequestedModelObjects().isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - empty differential component
    // ------------------------------------------------------------------

    @Test
    public void getElementWithoutElementsReturnsEmptyImmutableListAndNeverTouchesTheCache() {
        // If the implementation were to consult the cache at all, this would blow up.
        cache.failWith(new IllegalStateException("the cache must not be consulted for an empty component"));

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull("an empty differential component must still yield a list", elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
        assertTrue("the result must be a Guava ImmutableList", elements instanceof ImmutableList<?>);
        assertTrue("no model object may have been resolved", cache.getRequestedModelObjects().isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getElementResultIsEmptyDifferentialIsImmutable() {
        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        elements.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    // ------------------------------------------------------------------
    // getElement() - populated differential component
    // ------------------------------------------------------------------

    @Test
    public void getElementMapsEachElementToItsOwnAccessorInDeclarationOrder() {
        ElementDefinition first = new ElementDefinition();
        ElementDefinition second = new ElementDefinition();
        ElementDefinition third = new ElementDefinition();
        differentialComponent.addElement(first);
        differentialComponent.addElement(second);
        differentialComponent.addElement(third);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        cache.register(first, firstAccessor);
        cache.register(second, secondAccessor);
        cache.register(third, thirdAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(3, elements.size());
        assertSame("the first declared element must be resolved first", firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
        assertSame(thirdAccessor, elements.get(2));

        // HAPI model objects use deep value equality, so order can only be proven by identity.
        List<Object> requested = cache.getRequestedModelObjects();
        assertEquals(3, requested.size());
        assertSame(first, requested.get(0));
        assertSame(second, requested.get(1));
        assertSame(third, requested.get(2));
    }

    @Test
    public void getElementResolvesASingleElementExactlyOnce() {
        ElementDefinition only = new ElementDefinition();
        differentialComponent.addElement(only);
        IElementDefinitionAccessor onlyAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        cache.register(only, onlyAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertSame(onlyAccessor, elements.get(0));
        assertEquals(1, cache.getRequestedModelObjects().size());
        assertSame(only, cache.getRequestedModelObjects().get(0));
    }

    @Test
    public void getElementKeepsRepeatedOccurrencesOfTheSameModelObject() {
        ElementDefinition shared = new ElementDefinition();
        differentialComponent.addElement(shared);
        differentialComponent.addElement(shared);
        IElementDefinitionAccessor sharedAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        cache.register(shared, sharedAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals("both occurrences must be represented", 2, elements.size());
        assertSame(sharedAccessor, elements.get(0));
        assertSame(sharedAccessor, elements.get(1));

        List<Object> requested = cache.getRequestedModelObjects();
        assertEquals(2, requested.size());
        assertSame(shared, requested.get(0));
        assertSame(shared, requested.get(1));
    }

    @Test
    public void getElementIsRepeatableAndYieldsStableResults() {
        ElementDefinition only = new ElementDefinition();
        differentialComponent.addElement(only);
        cache.register(only, Mockito.mock(IElementDefinitionAccessor.class));

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertEquals(1, firstCall.size());
        assertEquals("each call resolves the model again", 2, cache.getRequestedModelObjects().size());
    }

    @Test
    public void getElementResultIsImmutable() {
        ElementDefinition element = new ElementDefinition();
        differentialComponent.addElement(element);
        cache.register(element, Mockito.mock(IElementDefinitionAccessor.class));

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        try {
            elements.set(0, Mockito.mock(IElementDefinitionAccessor.class));
            fail("the returned list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getElementLeavesTheWrappedComponentUntouched() {
        ElementDefinition first = new ElementDefinition();
        ElementDefinition second = new ElementDefinition();
        differentialComponent.addElement(first);
        differentialComponent.addElement(second);
        cache.register(first, Mockito.mock(IElementDefinitionAccessor.class));
        cache.register(second, Mockito.mock(IElementDefinitionAccessor.class));

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(2, elements.size());
        assertEquals("reading must not change the wrapped component", 2,
                differentialComponent.getElement().size());
        assertSame(first, differentialComponent.getElement().get(0));
        assertSame(second, differentialComponent.getElement().get(1));
    }

    // ------------------------------------------------------------------
    // getElement() - error scenarios originating in the cache
    // ------------------------------------------------------------------

    @Test
    public void getElementPropagatesFailuresRaisedByTheCache() {
        ElementDefinition element = new ElementDefinition();
        differentialComponent.addElement(element);
        IllegalStateException boom = new IllegalStateException("accessor cache unavailable");
        cache.failWith(boom);

        try {
            accessor.getElement();
            fail("the cache failure must propagate to the caller");
        } catch (IllegalStateException e) {
            assertSame("the very failure raised by the cache must be handed back", boom, e);
        }

        assertEquals("the failing resolution must have been attempted", 1,
                cache.getRequestedModelObjects().size());
    }

    @Test
    public void getElementFailsWhenTheCacheKnowsNothingAboutAnElement() {
        ElementDefinition element = new ElementDefinition();
        differentialComponent.addElement(element);
        // Deliberately no accessor registered for 'element'.

        try {
            accessor.getElement();
            fail("an unresolvable element must not silently disappear");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("no accessor registered"));
        }
    }

    @Test
    public void getElementFailsWhenTheCacheResolvesToNull() {
        ElementDefinition element = new ElementDefinition();
        differentialComponent.addElement(element);
        cache.resolveUnregisteredObjectsToNull();

        try {
            accessor.getElement();
            fail("an ImmutableList cannot hold a null accessor");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }

    // ------------------------------------------------------------------
    // Equality (guarded: only the outcomes that are guaranteed)
    // ------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeAreConsistentAndRejectForeignOrDifferentComponents() {
        StructureDefinition.StructureDefinitionDifferentialComponent otherComponent =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        otherComponent.addElement(new ElementDefinition());
        StructureDefinitionDifferentialComponentAccessorR4B otherAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, otherComponent);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals("a wrapper around another component must not be equal", accessor, otherAccessor);
        assertNotEquals(otherAccessor, accessor);
    }

    // ------------------------------------------------------------------
    // Test double
    // ------------------------------------------------------------------

    /**
     * Framework free {@link IAccessorCache} double.
     *
     * <p>It records every resolution request (by identity), hands out pre-programmed accessors and can
     * be instructed either to fail or to hand out {@code null} for unknown model objects. Writing it by
     * hand keeps the expectations independent of any mocking framework version.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final Map<Object, IAccessor> registeredAccessors = new IdentityHashMap<>();

        private RuntimeException failure;
        private boolean unregisteredResolveYieldsNull;

        void register(Object modelObject, IAccessor accessor) {
            this.registeredAccessors.put(modelObject, accessor);
        }

        void failWith(RuntimeException failure) {
            this.failure = failure;
        }

        void resolveUnregisteredObjectsToNull() {
            this.unregisteredResolveYieldsNull = true;
        }

        List<Object> getRequestedModelObjects() {
            return Collections.unmodifiableList(this.requestedModelObjects);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.requestedModelObjects.add(modelObject);
            if (this.failure != null) {
                throw this.failure;
            }
            IAccessor accessor = this.registeredAccessors.get(modelObject);
            if (accessor == null && !this.unregisteredResolveYieldsNull) {
                throw new IllegalStateException("no accessor registered for " + modelObject);
            }
            return accessor;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = getAccessor(modelObject);
            if (accessor != null && !accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException("registered accessor is not a " + accessorType.getName());
            }
            return accessorType.cast(accessor);
        }
    }
}

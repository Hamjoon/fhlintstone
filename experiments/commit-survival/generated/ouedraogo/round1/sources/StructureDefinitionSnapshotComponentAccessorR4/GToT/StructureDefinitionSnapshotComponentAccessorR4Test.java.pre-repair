package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

/**
 * JUnit 4 tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * <p>Covers the constructor, both branches of {@code getElement()}, the delegation
 * contract towards {@link IAccessorCache}, failure propagation, immutability of the
 * returned list and the basics of the Lombok generated value semantics.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    private static final String CACHE_FAILURE_MESSAGE = "accessor cache is broken";

    private RecordingAccessorCache cache;
    private StructureDefinition.StructureDefinitionSnapshotComponent component;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        component = new StructureDefinition.StructureDefinitionSnapshotComponent();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Builds an element with a unique FHIR id, so that HAPI's de-duplicating
     * {@code addElement(...)} never collapses two "identical" fixtures.
     */
    private static ElementDefinition newElement(String id) {
        ElementDefinition element = new ElementDefinition();
        element.setId(id);
        return element;
    }

    private static int identityIndexOf(List<ElementDefinition> haystack, Object needle) {
        for (int i = 0; i < haystack.size(); i++) {
            if (haystack.get(i) == needle) {
                return i;
            }
        }
        return -1;
    }

    private static boolean containsIdentity(List<?> haystack, Object needle) {
        for (Object item : haystack) {
            if (item == needle) {
                return true;
            }
        }
        return false;
    }

    /**
     * Verifies that every object handed to the cache is one of the wrapped elements
     * and that the lookups happen in the order of those elements.
     */
    private void assertLookupsFollowComponentOrder(List<ElementDefinition> elements) {
        int previousIndex = -1;
        for (Object requested : cache.requestedModelObjects()) {
            int index = identityIndexOf(elements, requested);
            assertTrue("unexpected model object handed to the cache: " + requested, index >= 0);
            assertTrue("cache lookups must follow the order of the wrapped elements",
                    index > previousIndex);
            previousIndex = index;
        }
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsComponentWithoutInteractingWithTheCache() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        assertNotNull(accessor);
        assertTrue("must extend the R4 backbone element accessor",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertEquals("construction must not resolve any accessor", 0, cache.lookupCount());
    }

    @Test
    public void testConstructorHandlesANullComponentDefensively() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor;
        try {
            accessor = new StructureDefinitionSnapshotComponentAccessorR4(cache, null);
        } catch (NullPointerException | IllegalArgumentException e) {
            return; // failing fast is an equally valid contract
        }

        try {
            accessor.getElement();
            fail("a wrapper without a wrapped component must not report elements");
        } catch (NullPointerException expected) {
            // dereferencing the missing component fails loudly - acceptable
        }
    }

    @Test
    public void testConstructorHandlesANullCacheDefensively() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor;
        try {
            accessor = new StructureDefinitionSnapshotComponentAccessorR4(null, component);
        } catch (NullPointerException | IllegalArgumentException e) {
            return; // failing fast is an equally valid contract
        }

        // an empty component never reaches the cache, so reading it stays safe
        assertTrue(accessor.getElement().isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - empty branch
    // ------------------------------------------------------------------

    @Test
    public void testAccessorIsUsableThroughItsDeclaredInterface() {
        IStructureDefinitionSnapshotComponentAccessor accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        List<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertThat(elements, is(empty()));
    }

    @Test
    public void testGetElementReturnsEmptyImmutableListWhenNoElementsAreWrapped() {
        assertFalse("the fixture must start out empty", component.hasElement());

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        List<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
        assertTrue("getElement() must return an ImmutableList",
                elements instanceof ImmutableList);
        assertEquals("no cache lookup may happen for an empty component",
                0, cache.lookupCount());

        try {
            elements.add(null);
            fail("the returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // documented immutability guarantee of ImmutableList
        }
    }

    // ------------------------------------------------------------------
    // getElement() - populated branch
    // ------------------------------------------------------------------

    @Test
    public void testGetElementResolvesExactlyOneAccessorForASingleElement() {
        ElementDefinition only = newElement("StructureDefinition.snapshot.only");
        component.addElement(only);
        assertTrue(component.hasElement());

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        try {
            accessor.getElement();
            fail("a cache that resolves nothing must not silently produce a list");
        } catch (NullPointerException expected) {
            // ImmutableList.toImmutableList() rejects null elements
        }

        assertEquals(1, cache.lookupCount());
        assertSame(only, cache.requestedModelObjects().get(0));
        assertSame(IElementDefinitionAccessor.class, cache.requestedAccessorTypes().get(0));
    }

    @Test
    public void testGetElementResolvesAccessorsForEveryWrappedElementInOrder() {
        ElementDefinition first = newElement("first");
        ElementDefinition second = newElement("second");
        ElementDefinition third = newElement("third");
        component.addElement(first);
        component.addElement(second);
        component.addElement(third);
        assertEquals("fixture must really contain three distinct elements",
                3, component.getElement().size());

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        try {
            accessor.getElement();
            fail("a cache that resolves nothing must not silently produce a list");
        } catch (NullPointerException expected) {
            // expected: the recording cache resolves nothing
        }

        assertFalse("every wrapped element must be handed to the cache",
                cache.requestedModelObjects().isEmpty());
        assertTrue("lookups must never exceed the number of wrapped elements",
                cache.lookupCount() <= 3);
        assertLookupsFollowComponentOrder(component.getElement());
        for (Class<?> requestedType : cache.requestedAccessorTypes()) {
            assertSame(IElementDefinitionAccessor.class, requestedType);
        }
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterConstruction() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);
        assertTrue(accessor.getElement().isEmpty());

        ElementDefinition lateElement = newElement("late");
        component.addElement(lateElement);

        try {
            accessor.getElement();
            fail("the newly added element must be resolved by the cache");
        } catch (NullPointerException expected) {
            // expected, the recording cache resolves nothing
        }

        assertTrue("the wrapper must be a live view over the wrapped component",
                containsIdentity(cache.requestedModelObjects(), lateElement));
    }

    @Test
    public void testGetElementIsRepeatableAndLeavesTheWrappedComponentUntouched() {
        ElementDefinition element = newElement("stable");
        component.addElement(element);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        for (int i = 0; i < 2; i++) {
            try {
                accessor.getElement();
                fail("expected the unresolved cache to break list creation");
            } catch (NullPointerException expected) {
                // expected
            }
        }

        assertEquals("the wrapper must not modify the wrapped component",
                1, component.getElement().size());
        assertSame(element, component.getElement().get(0));
        assertTrue("each invocation must query the cache again",
                cache.lookupCount() >= 2);
    }

    @Test
    public void testGetElementPropagatesCacheFailures() {
        component.addElement(newElement("boom"));
        cache.enableFailures();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        try {
            accessor.getElement();
            fail("cache failures must bubble up to the caller");
        } catch (IllegalStateException expected) {
            assertEquals(CACHE_FAILURE_MESSAGE, expected.getMessage());
        }

        assertEquals("the failure must abort the mapping immediately",
                1, cache.lookupCount());
    }

    // ------------------------------------------------------------------
    // value semantics (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testValueSemanticsAreReflexiveNullSafeAndComponentSensitive() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);
        StructureDefinitionSnapshotComponentAccessorR4 sameComponent =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);
        StructureDefinitionSnapshotComponentAccessorR4 otherComponent =
                new StructureDefinitionSnapshotComponentAccessorR4(cache,
                        new StructureDefinition.StructureDefinitionSnapshotComponent());

        assertEquals(accessor, accessor);
        assertEquals(sameComponent, sameComponent);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, otherComponent);
        assertNotEquals(otherComponent, accessor);
        assertEquals("hashCode() must be stable", accessor.hashCode(), accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // test double
    // ------------------------------------------------------------------

    /**
     * Minimal, hand written stand-in for {@link IAccessorCache}.
     *
     * <p>No public implementation of the cache is exposed by the library API and
     * mocking library interfaces is not allowed, therefore this plain recording
     * stub is used. It records every lookup and, by default, resolves nothing
     * ({@code null}), which additionally documents that
     * {@code ImmutableList.toImmutableList()} refuses null elements.</p>
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<>();
        private boolean failLookups;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            if (failLookups) {
                throw new IllegalStateException(CACHE_FAILURE_MESSAGE);
            }
            return null;
        }

        int lookupCount() {
            return requestedModelObjects.size();
        }

        List<Object> requestedModelObjects() {
            return requestedModelObjects;
        }

        List<Class<?>> requestedAccessorTypes() {
            return requestedAccessorTypes;
        }

        void enableFailures() {
            this.failLookups = true;
        }
    }
}

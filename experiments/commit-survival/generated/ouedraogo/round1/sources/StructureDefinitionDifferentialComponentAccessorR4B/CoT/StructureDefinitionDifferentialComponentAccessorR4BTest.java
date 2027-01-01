/*
 * Fhlintstone FHIR implementation generator
 *
 * Tests for StructureDefinitionDifferentialComponentAccessorR4B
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
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    private IAccessorCache cache;
    private StructureDefinitionDifferentialComponent differential;

    /** Maps every model object to the (mocked) accessor instance handed out by the fake cache. */
    private Map<Object, IElementDefinitionAccessor> cachedAccessors;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        differential = new StructureDefinitionDifferentialComponent();
        cachedAccessors = new HashMap<>();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Makes the fake cache behave like the real one: every model object gets its own accessor instance.
     */
    private void stubCacheMappingModelObjectsToAccessors() {
        Mockito.doAnswer(invocation -> cachedAccessors.computeIfAbsent(
                        invocation.getArguments()[0],
                        key -> Mockito.mock(IElementDefinitionAccessor.class)))
                .when(cache).getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    private static ElementDefinition newElementDefinition(String id, String path) {
        ElementDefinition element = new ElementDefinition();
        if (id != null) {
            element.setId(id);
        }
        if (path != null) {
            element.setPath(path);
        }
        return element;
    }

    private static StructureDefinitionDifferentialComponentAccessorR4B newAccessor(
            IAccessorCache accessorCache, StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR4B(accessorCache, component);
    }

    // ------------------------------------------------------------------
    // constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorImplementingWholeHierarchy() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testAccessorIsUsableThroughItsInterface() {
        IStructureDefinitionDifferentialComponentAccessor polymorphic = newAccessor(cache, differential);

        assertNotNull(polymorphic.getElement());
        assertTrue(polymorphic.getElement().isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListIfComponentHasNoElements() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull("getElement() must never return null", elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
        assertThat(elements, Matchers.instanceOf(ImmutableList.class));
        // nothing must be requested from the cache if there are no elements
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetElementReturnsEmptyListForExplicitlyEmptyElementList() {
        differential.setElement(new ArrayList<ElementDefinition>());
        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetElementReturnsSingleAccessorForSingleElement() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition element = newElementDefinition("Patient.name", "Patient.name");
        differential.setElement(new ArrayList<>(Collections.singletonList(element)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertSame(cachedAccessors.get(element), elements.get(0));
        Mockito.verify(cache).getAccessor(element, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementPreservesOrderAndMapsEveryElementToItsOwnAccessor() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition first = newElementDefinition("Patient.id", "Patient.id");
        ElementDefinition second = newElementDefinition("Patient.name", "Patient.name");
        ElementDefinition third = newElementDefinition("Patient.gender", "Patient.gender");
        differential.setElement(new ArrayList<>(Arrays.asList(first, second, third)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(3, elements.size());
        assertSame(cachedAccessors.get(first), elements.get(0));
        assertSame(cachedAccessors.get(second), elements.get(1));
        assertSame(cachedAccessors.get(third), elements.get(2));

        Mockito.verify(cache).getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(third, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementHandlesManyElements() {
        stubCacheMappingModelObjectsToAccessors();
        List<ElementDefinition> elementDefinitions = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            elementDefinitions.add(newElementDefinition("Patient.elem" + i, "Patient.elem" + i));
        }
        differential.setElement(elementDefinitions);

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(25, elements.size());
        for (int i = 0; i < 25; i++) {
            assertSame(cachedAccessors.get(elementDefinitions.get(i)), elements.get(i));
        }
        Mockito.verify(cache, Mockito.times(25))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementIsRecomputedOnEveryCall() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition element = newElementDefinition("Patient.active", "Patient.active");
        differential.setElement(new ArrayList<>(Collections.singletonList(element)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall.size(), secondCall.size());
        assertEquals(1, secondCall.size());
        assertSame(firstCall.get(0), secondCall.get(0));
        assertNotSame("a new list instance is created on every call", firstCall, secondCall);
        // the cache is asked again for every invocation
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(element, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementReflectsChangesOfTheWrappedModel() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition first = newElementDefinition("Patient.id", "Patient.id");
        ElementDefinition second = newElementDefinition("Patient.name", "Patient.name");
        differential.setElement(new ArrayList<>(Arrays.asList(first, second)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);
        assertEquals(2, accessor.getElement().size());

        // remove all elements from the wrapped model
        differential.setElement(new ArrayList<ElementDefinition>());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        assertNotNull(elements);
        assertTrue("accessor must reflect the current state of the wrapped component", elements.isEmpty());
    }

    @Test
    public void testGetElementDoesNotModifyWrappedModel() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition element = newElementDefinition("Patient.birthDate", "Patient.birthDate");
        differential.setElement(new ArrayList<>(Collections.singletonList(element)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);
        accessor.getElement();

        List<ElementDefinition> remaining = differential.getElement();
        assertNotNull(remaining);
        assertEquals(1, remaining.size());
        assertSame(element, remaining.get(0));
    }

    // ------------------------------------------------------------------
    // edge cases / exceptions
    // ------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedEmptyListIsImmutable() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        elements.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedNonEmptyListIsImmutable() {
        stubCacheMappingModelObjectsToAccessors();
        differential.setElement(new ArrayList<>(
                Collections.singletonList(newElementDefinition("Patient.id", "Patient.id"))));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        elements.remove(0);
    }

    @Test
    public void testGetElementThrowsNullPointerExceptionIfCacheReturnsNull() {
        Mockito.doReturn(null).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
        differential.setElement(new ArrayList<>(
                Collections.singletonList(newElementDefinition("Patient.id", "Patient.id"))));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        try {
            accessor.getElement();
            fail("Expected a NullPointerException, because ImmutableList does not accept null elements");
        } catch (NullPointerException expected) {
            // documented behaviour of ImmutableList.toImmutableList()
        }
    }

    @Test
    public void testGetElementKeepsDuplicatesWhenSameModelObjectIsUsedTwice() {
        stubCacheMappingModelObjectsToAccessors();
        ElementDefinition duplicated = newElementDefinition("Patient.twice", "Patient.twice");
        differential.setElement(new ArrayList<>(Arrays.asList(duplicated, duplicated)));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(2, elements.size());
        assertSame(elements.get(0), elements.get(1));
        assertSame(cachedAccessors.get(duplicated), elements.get(0));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(duplicated, IElementDefinitionAccessor.class);
    }

    @Test
    public void testEqualsAndHashCodeFollowTheContract() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, differential);
        StructureDefinitionDifferentialComponentAccessorR4B sameWrapper = newAccessor(cache, differential);

        // reflexive
        assertEquals(accessor, accessor);
        // stable hash code
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
        // not equal to null and to foreign objects
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertNotEquals(accessor, "some string");
        // symmetry between two distinct wrappers
        assertEquals(Boolean.valueOf(accessor.equals(sameWrapper)),
                Boolean.valueOf(sameWrapper.equals(accessor)));
        if (accessor.equals(sameWrapper)) {
            assertEquals(accessor.hashCode(), sameWrapper.hashCode());
        }
    }
}

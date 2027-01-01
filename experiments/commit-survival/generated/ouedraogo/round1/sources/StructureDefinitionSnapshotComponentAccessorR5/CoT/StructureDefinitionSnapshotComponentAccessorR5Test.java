/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5
 *
 * Tested public members:
 *   - StructureDefinitionSnapshotComponentAccessorR5(IAccessorCache, StructureDefinition.StructureDefinitionSnapshotComponent)
 *   - ImmutableList<IElementDefinitionAccessor> getElement()
 *
 * Inherited contract (BackboneElementAccessorR5 / ElementAccessorR5 / BaseAccessorR5):
 *   - children(), getChildByName(String), toString()
 */
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

public class StructureDefinitionSnapshotComponentAccessorR5Test {

    private IAccessorCache cache;
    private StructureDefinitionSnapshotComponent snapshotComponent;
    private StructureDefinitionSnapshotComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        snapshotComponent = new StructureDefinitionSnapshotComponent();
        accessor = new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshotComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition newElementDefinition(String id, String path) {
        ElementDefinition element = new ElementDefinition();
        element.setId(id);
        element.setPath(path);
        return element;
    }

    /** Adds an element to the wrapped snapshot component. */
    private ElementDefinition addElement(String id, String path) {
        ElementDefinition element = newElementDefinition(id, path);
        snapshotComponent.getElement().add(element);
        return element;
    }

    /** Registers a dedicated {@link IElementDefinitionAccessor} mock for the given model element. */
    private IElementDefinitionAccessor stubAccessorFor(ElementDefinition element) {
        IElementDefinitionAccessor elementDefinitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(elementDefinitionAccessor);
        return elementDefinitionAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorInstance() {
        assertNotNull(accessor);
    }

    @Test
    public void testConstructorProvidesAllExpectedContracts() {
        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR5);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        // the wrapper is built upon the R5 backbone element accessor
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
    }

    @Test
    public void testConstructorWrapsTheGivenComponent() {
        StructureDefinitionSnapshotComponent otherComponent = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR5 otherAccessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, otherComponent);

        assertNotNull(otherAccessor);
        // a freshly created component carries no elements
        assertTrue(otherAccessor.getElement().isEmpty());
        // ... while the fixture component is still untouched
        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testConstructorToleratesNullCache() {
        try {
            StructureDefinitionSnapshotComponentAccessorR5 nullCacheAccessor =
                    new StructureDefinitionSnapshotComponentAccessorR5(null, snapshotComponent);
            // if construction succeeds, reading an empty component must not touch the (missing) cache
            assertNotNull(nullCacheAccessor.getElement());
            assertTrue(nullCacheAccessor.getElement().isEmpty());
        } catch (NullPointerException | IllegalArgumentException expected) {
            // construction rejecting a null cache is equally acceptable
        }
    }

    // ------------------------------------------------------------------
    // getElement() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListWhenNoElementsPresent() {
        assertFalse(snapshotComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
    }

    @Test
    public void testGetElementDoesNotQueryCacheWhenNoElementsPresent() {
        accessor.getElement();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.<Class<IElementDefinitionAccessor>> any());
    }

    @Test
    public void testGetElementReturnsSingleAccessor() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.id", "Patient.id");
        IElementDefinitionAccessor expected = stubAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertEquals(expected, elements.get(0));
    }

    @Test
    public void testGetElementReturnsOneAccessorPerElementInOriginalOrder() {
        ElementDefinition first = addElement("StructureDefinition.patient-snapshot.id", "Patient.id");
        ElementDefinition second = addElement("StructureDefinition.patient-snapshot.birthDate", "Patient.birthDate");
        ElementDefinition third = addElement("StructureDefinition.patient-snapshot.name", "Patient.name");

        IElementDefinitionAccessor firstAccessor = stubAccessorFor(first);
        IElementDefinitionAccessor secondAccessor = stubAccessorFor(second);
        IElementDefinitionAccessor thirdAccessor = stubAccessorFor(third);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(3, elements.size());
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor, thirdAccessor), elements);
        assertEquals(firstAccessor, elements.get(0));
        assertEquals(secondAccessor, elements.get(1));
        assertEquals(thirdAccessor, elements.get(2));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterConstruction() {
        // accessor is created while the component is still empty
        assertTrue(accessor.getElement().isEmpty());

        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.gender", "Patient.gender");
        IElementDefinitionAccessor expected = stubAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertEquals(expected, elements.get(0));
    }

    @Test
    public void testGetElementHandlesManyElements() {
        int count = 50;
        ImmutableList.Builder<IElementDefinitionAccessor> expected = ImmutableList.builder();
        for (int i = 0; i < count; i++) {
            ElementDefinition element = addElement("StructureDefinition.patient-snapshot.e" + i,
                    "Patient.field" + i);
            expected.add(stubAccessorFor(element));
        }

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(count, elements.size());
        assertEquals(expected.build(), elements);
    }

    @Test
    public void testGetElementIsRepeatable() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.active", "Patient.active");
        IElementDefinitionAccessor expected = stubAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertEquals(ImmutableList.of(expected), firstCall);
        assertEquals(ImmutableList.of(expected), secondCall);
    }

    @Test
    public void testGetElementReturnsDuplicatedEntriesForDuplicatedModelElements() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.duplicate", "Patient.duplicate");
        snapshotComponent.getElement().add(element); // same model object registered twice
        IElementDefinitionAccessor expected = stubAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(2, elements.size());
        assertEquals(ImmutableList.of(expected, expected), elements);
    }

    // ------------------------------------------------------------------
    // getElement() - edge cases / exceptions
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsImmutableList() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.immutable", "Patient.immutable");
        stubAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList does not support modification
        }
        assertEquals(1, elements.size());
    }

    @Test
    public void testGetElementFailsWhenCacheReturnsNull() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.nullAccessor",
                "Patient.nullAccessor");
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(null);

        try {
            accessor.getElement();
            fail("Expected an exception when the cache resolves a null accessor");
        } catch (NullPointerException | UnsupportedOperationException | IllegalStateException expected) {
            // Guava's ImmutableList.toImmutableList() rejects null elements
        }
    }

    @Test
    public void testGetElementPropagatesExceptionRaisedByCache() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.cacheFailure",
                "Patient.cacheFailure");
        Mockito.doThrow(new IllegalStateException("cache failure"))
                .when(cache).getAccessor(element, IElementDefinitionAccessor.class);

        try {
            accessor.getElement();
            fail("Expected the cache exception to be propagated");
        } catch (IllegalStateException expected) {
            assertEquals("cache failure", expected.getMessage());
        }
    }

    @Test
    public void testGetElementPropagatesRuntimeExceptionRaisedByCache() {
        ElementDefinition element = addElement("StructureDefinition.patient-snapshot.runtimeFailure",
                "Patient.runtimeFailure");
        Mockito.doThrow(new RuntimeException("boom"))
                .when(cache).getAccessor(element, IElementDefinitionAccessor.class);

        try {
            accessor.getElement();
            fail("Expected the cache runtime exception to be propagated");
        } catch (RuntimeException expected) {
            assertEquals("boom", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // inherited / generated Object contract
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowLombokContract() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void testToStringIsAvailable() {
        // String.valueOf() never returns null, this only guarantees that rendering works
        assertNotNull(String.valueOf(accessor));
    }
}

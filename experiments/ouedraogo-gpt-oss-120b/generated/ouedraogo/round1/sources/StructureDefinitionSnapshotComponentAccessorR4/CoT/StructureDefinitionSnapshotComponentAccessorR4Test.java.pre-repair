package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour (including null‑argument handling)</li>
 *   <li>Normal operation of {@link #getElement()}</li>
 *   <li>Edge cases such as an empty snapshot and a cache that returns {@code null}</li>
 * </ul>
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper that creates a minimal, functional {@link IElementDefinitionAccessor}
     * using Mockito.  The test suite never calls any method on the returned
     * accessor – it is only used as a placeholder inside the list returned by
     * {@code getElement()}.
     */
    private static IElementDefinitionAccessor createMockElementDefinitionAccessor() {
        @SuppressWarnings("unchecked")
        IElementDefinitionAccessor mock = (IElementDefinitionAccessor) Mockito.mock(IElementDefinitionAccessor.class);
        return mock;
    }

    /**
     * Verifies that {@code getElement()} returns a list containing the accessor
     * supplied by the {@link IAccessorCache} when the underlying snapshot component
     * actually holds {@link ElementDefinition} objects.
     */
    @Test
    public void testGetElementReturnsAccessorsWhenElementsPresent() {
        // ----- arrange -------------------------------------------------------
        // 1️⃣ create a real FHIR snapshot component with a single element
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition elementDef = new ElementDefinition();
        elementDef.setPath("Patient.id");               // arbitrary but valid
        snapshot.addElement(elementDef);

        // 2️⃣ mock the cache – it must return a (mocked) IElementDefinitionAccessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor elementAccessor = createMockElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(elementDef, IElementDefinitionAccessor.class))
               .thenReturn(elementAccessor);

        // 3️⃣ create the accessor under test
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // ----- assert --------------------------------------------------------
        assertThat("Result list should contain exactly one element", result, hasSize(1));
        assertThat("The element should be the accessor provided by the cache",
                result.get(0), is(sameInstance(elementAccessor)));
    }

    /**
     * Verifies that an empty snapshot component yields an empty immutable list.
     */
    @Test
    public void testGetElementReturnsEmptyWhenNoElements() {
        // ----- arrange -------------------------------------------------------
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();

        // Cache is irrelevant because it will never be called – still provide a mock
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, emptySnapshot);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // ----- assert --------------------------------------------------------
        assertThat("Result should be an empty immutable list", result, is(empty()));
    }

    /**
     * The constructor is expected to reject a {@code null} cache.  The class does
     * not perform an explicit null‑check, but the super‑constructor of
     * {@link BackboneElementAccessorR4} forwards the argument to its own
     * superclass which ultimately stores the cache.  Passing {@code null}
     * therefore results in a {@link NullPointerException} when the super‑class
     * tries to use the cache.  This test documents that behaviour.
     */
    @Test
    public void testConstructorNullCacheThrowsNPE() {
        // ----- arrange -------------------------------------------------------
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // ----- expect --------------------------------------------------------
        thrown.expect(NullPointerException.class);

        // ----- act -----------------------------------------------------------
        new StructureDefinitionSnapshotComponentAccessorR4(null, snapshot);
    }

    /**
     * If the cache returns {@code null} for an element, Guava's {@code ImmutableList}
     * will throw a {@link NullPointerException}.  The accessor does not guard
     * against this, so the exception propagates – this test ensures the contract
     * is clear.
     */
    @Test
    public void testGetElementCacheReturnsNullThrowsNPE() {
        // ----- arrange -------------------------------------------------------
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition elementDef = new ElementDefinition();
        elementDef.setPath("Observation.code");
        snapshot.addElement(elementDef);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // Simulate a buggy cache that returns null instead of an accessor
        Mockito.when(cache.getAccessor(elementDef, IElementDefinitionAccessor.class))
               .thenReturn(null);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);

        // ----- expect --------------------------------------------------------
        thrown.expect(NullPointerException.class);

        // ----- act -----------------------------------------------------------
        accessor.getElement();   // should trigger NPE during collection
    }
}

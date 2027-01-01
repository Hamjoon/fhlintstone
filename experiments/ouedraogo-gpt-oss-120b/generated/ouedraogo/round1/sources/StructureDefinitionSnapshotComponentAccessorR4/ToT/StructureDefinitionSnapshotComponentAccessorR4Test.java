package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.StructureDefinition.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Simple stub implementation of {@link IAccessorCache}. It only knows how to
     *  create an {@link IElementDefinitionAccessor} for a given
     *  {@link ElementDefinition} instance. All other calls return {@code null}
     *  because they are never used by the class under test.
     *  ----------------------------------------------------------------------- */
    private static class StubAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IElementDefinitionAccessor.class && modelObject instanceof ElementDefinition) {
                return (T) new StubElementDefinitionAccessor((ElementDefinition) modelObject);
            }
            // For the purpose of these tests we never request any other accessor type.
            return null;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in our tests.
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link IElementDefinitionAccessor} implementation that simply
     *  wraps an {@link ElementDefinition}. All query methods return empty
     *  {@link Optional}s or empty {@link ImmutableList}s because the tests
     *  only need the object identity, not its content.
     *  ----------------------------------------------------------------------- */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final ElementDefinition elementDefinition;

        StubElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // --------------------------------------------------------------------
        // The following methods are required by the interface but are irrelevant
        // for the behaviour we are testing. They therefore return empty values.
        // --------------------------------------------------------------------
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // --------------------------------------------------------------------
        // For debugging / test‑failure messages we provide a useful toString().
        // --------------------------------------------------------------------
        @Override public String toString() {
            return "StubElementDefinitionAccessor{" + elementDefinition + '}';
        }
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@code getElement()} returns an empty {@link ImmutableList}
     *  when the underlying {@link StructureDefinitionSnapshotComponent} contains
     *  no elements.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetElementReturnsEmptyWhenNoElements() {
        // Arrange: create an empty snapshot component
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();

        // The accessor cache does not need to be exercised for the empty case,
        // but we still provide a stub to satisfy the constructor.
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, emptySnapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when snapshot has no elements", result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@code getElement()} correctly maps each {@link ElementDefinition}
     *  present in the snapshot to an {@link IElementDefinitionAccessor} provided by
     *  the {@link IAccessorCache}.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetElementReturnsAccessorsForElements() {
        // Arrange: create a snapshot with two distinct ElementDefinition objects
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition element1 = new ElementDefinition();
        element1.setId("elem1");
        ElementDefinition element2 = new ElementDefinition();
        element2.setId("elem2");

        // The FHIR model exposes a mutable list via getElement(); we add directly.
        snapshot.getElement().add(element1);
        snapshot.getElement().add(element2);

        IAccessorCache cache = new StubAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert: we should receive exactly two accessors, in the same order
        assertNotNull(result);
        assertEquals("Exactly two accessors expected", 2, result.size());

        // Verify that each accessor wraps the original ElementDefinition instance.
        IElementDefinitionAccessor acc1 = result.get(0);
        IElementDefinitionAccessor acc2 = result.get(1);

        // The stub accessor stores the original ElementDefinition; we can check via reflection
        // because the field is private and there is no getter. Instead we rely on identity:
        // the stub accessor's toString contains the element's toString, which includes the id.
        assertTrue(acc1.toString().contains("elem1"));
        assertTrue(acc2.toString().contains("elem2"));
    }

    /** -----------------------------------------------------------------------
     *  Verify that the constructor throws a {@link NullPointerException} when
     *  either argument is {@code null}. The class does not perform explicit
     *  checks, but the super‑constructor (in {@link BackboneElementAccessorR4})
     *  will throw NPE when it tries to pass the null to {@link ElementAccessorR4},
     *  which ultimately requires a non‑null {@link IAccessorCache}.
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullCache() {
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        // Passing null as cache should result in NPE.
        new StructureDefinitionSnapshotComponentAccessorR4(null, snapshot);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullSnapshot() {
        IAccessorCache cache = new StubAccessorCache();
        // Passing null as snapshot component should result in NPE.
        new StructureDefinitionSnapshotComponentAccessorR4(cache, null);
    }
}

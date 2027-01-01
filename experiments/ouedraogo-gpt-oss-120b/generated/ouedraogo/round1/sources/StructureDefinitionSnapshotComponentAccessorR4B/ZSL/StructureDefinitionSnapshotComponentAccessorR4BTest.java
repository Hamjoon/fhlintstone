package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /**
     * Simple in‑memory cache that returns a freshly created {@link DummyElementDefinitionAccessor}
     * for every {@link ElementDefinition} it receives.  It also records the objects it was asked
     * to wrap so that the test can verify that the accessor returned by
     * {@link StructureDefinitionSnapshotComponentAccessorR4B#getElement()} is exactly the one
     * produced by the cache.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IElementDefinitionAccessor> elementAccessors = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not needed for the tests – return null to make the contract explicit.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IElementDefinitionAccessor.class && modelObject instanceof ElementDefinition) {
                // Return the same accessor instance for the same model object – this mimics a real cache.
                return (T) elementAccessors.computeIfAbsent(
                        modelObject,
                        el -> new DummyElementDefinitionAccessor((ElementDefinition) el));
            }
            // For any other type we simply return null – the production code never asks for them.
            return null;
        }
    }

    /**
     * Minimal implementation of {@link IElementDefinitionAccessor}.  All methods return empty
     * {@link Optional}s or empty {@link ImmutableList}s because the unit‑tests only need the
     * object identity – they never invoke the accessor’s domain‑specific behaviour.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition wrapped;

        DummyElementDefinitionAccessor(ElementDefinition wrapped) {
            this.wrapped = wrapped;
        }

        // ----------------------------------------------------------------------
        // IElementDefinitionAccessor contract – all methods return empty values.
        // ----------------------------------------------------------------------
        @Override
        public Optional<String> getId() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getPath() {
            return Optional.empty();
        }

        @Override
        public Optional<Integer> getMin() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getMax() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getDefinition() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getShort() {
            return Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() {
            return Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() {
            return Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.of();
        }

        // ----------------------------------------------------------------------
        // The remaining super‑interface methods are not required for the current tests.
        // They are provided as default/no‑op implementations to keep the compiler happy.
        // ----------------------------------------------------------------------
        @Override
        public String toString() {
            return "DummyElementDefinitionAccessor{" + wrapped + '}';
        }
    }

    /*** Test case 1 – snapshot without any elements returns an empty list. ***/
    @Test
    public void getElement_returnsEmptyWhenNoElementsPresent() {
        // Arrange: an empty snapshot component and a cache (the cache will never be consulted)
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, emptySnapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertThat("Result should be an empty ImmutableList", result, is(empty()));
    }

    /*** Test case 2 – snapshot with elements returns the accessors supplied by the cache ***/
    @Test
    public void getElement_returnsAccessorsInSameOrderAsUnderlyingElements() {
        // Arrange: create a snapshot with two distinct ElementDefinition instances.
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition element1 = new ElementDefinition();
        element1.setId("elem1");
        element1.setPath("Patient.name");

        ElementDefinition element2 = new ElementDefinition();
        element2.setId("elem2");
        element2.setPath("Patient.birthDate");

        // The R4B API provides an addElement method – we use it to populate the snapshot.
        snapshot.addElement(element1);
        snapshot.addElement(element2);

        // Use the simple cache that will wrap each ElementDefinition in a DummyElementDefinitionAccessor.
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – the list must contain exactly two elements, in the order they were added.
        assertThat("Result size should match the number of elements added", result, hasSize(2));

        // Retrieve the expected accessor instances directly from the cache for comparison.
        IElementDefinitionAccessor expectedFirst = cache.getAccessor(element1, IElementDefinitionAccessor.class);
        IElementDefinitionAccessor expectedSecond = cache.getAccessor(element2, IElementDefinitionAccessor.class);

        assertThat("First accessor should correspond to the first element", result.get(0), is(sameInstance(expectedFirst)));
        assertThat("Second accessor should correspond to the second element", result.get(1), is(sameInstance(expectedSecond)));
    }

    /*** Test case 3 – calling getElement multiple times yields equal (but not necessarily the same) lists ***/
    @Test
    public void getElement_isIdempotent() {
        // Arrange
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = new ElementDefinition();
        element.setId("single");
        element.setPath("Observation.value");
        snapshot.addElement(element);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        // Assert – both calls return lists that are equal in content.
        assertThat(firstCall, is(equalTo(secondCall)));
        // The individual accessor objects must be the same instances (cache returns the same object).
        assertThat(firstCall.get(0), is(sameInstance(secondCall.get(0))));
    }
}

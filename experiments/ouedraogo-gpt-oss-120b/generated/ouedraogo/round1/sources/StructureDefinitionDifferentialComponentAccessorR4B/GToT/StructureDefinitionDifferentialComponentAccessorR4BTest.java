package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /* ----------------------------------------------------------------------
     * Simple test double for IElementDefinitionAccessor – returns empty/absent
     * values for all accessor methods.  This is sufficient for the tests that
     * only verify that the cache is consulted and that the wrapper returns the
     * accessor instances it receives from the cache.
     * ---------------------------------------------------------------------- */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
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
    }

    /* ----------------------------------------------------------------------
     * Very small IAccessorCache implementation that records the arguments it
     * receives and always returns a DummyElementDefinitionAccessor for the
     * generic getAccessor(Object,Class) call.
     * ---------------------------------------------------------------------- */
    private static class RecordingAccessorCache implements IAccessorCache {
        final List<Object> accessedObjects = new ArrayList<>();

        @Override public IAccessor getAccessor(Object modelObject) {
            accessedObjects.add(modelObject);
            return null; // not used by the class under test
        }

        @Override @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            accessedObjects.add(modelObject);
            if (accessorType.isAssignableFrom(IElementDefinitionAccessor.class)) {
                return (T) new DummyElementDefinitionAccessor();
            }
            return null;
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a StructureDefinitionDifferentialComponent with a given
     * list of ElementDefinition objects.
     * ---------------------------------------------------------------------- */
    private static StructureDefinitionDifferentialComponent createDifferentialComponent(
            List<ElementDefinition> elements) {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        if (elements != null && !elements.isEmpty()) {
            diff.setElement(elements);
        }
        return diff;
    }

    @Test
    public void constructor_shouldCreateNonNullInstance() {
        RecordingAccessorCache cache = new RecordingAccessorCache();
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);
        assertNotNull("Accessor instance must not be null", accessor);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_shouldThrowNPE() {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        new StructureDefinitionDifferentialComponentAccessorR4B(null, diff);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullDifferentialComponent_shouldThrowNPE() {
        RecordingAccessorCache cache = new RecordingAccessorCache();
        new StructureDefinitionDifferentialComponentAccessorR4B(cache, null);
    }

    @Test
    public void getElement_whenNoElements_shouldReturnEmptyList() {
        RecordingAccessorCache cache = new RecordingAccessorCache();
        StructureDefinitionDifferentialComponent diff = createDifferentialComponent(null);
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat("Result must be an empty immutable list",
                result, is(empty()));
        // cache must not be consulted because hasElement() is false
        assertTrue("Cache should not be called for empty differential", cache.accessedObjects.isEmpty());
    }

    @Test
    public void getElement_whenElementsPresent_shouldDelegateToCacheAndReturnAccessors() {
        // Prepare a single ElementDefinition
        ElementDefinition elementDef = new ElementDefinition();
        elementDef.setPath("Patient.name");
        List<ElementDefinition> elements = new ArrayList<>();
        elements.add(elementDef);

        // Build differential component containing the element
        StructureDefinitionDifferentialComponent diff = createDifferentialComponent(elements);

        // Cache that records calls
        RecordingAccessorCache cache = new RecordingAccessorCache();

        // Create the accessor under test
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        // Execute method under test
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Verify that we got exactly one accessor back and that it is of the dummy type
        assertThat(result, hasSize(1));
        assertThat(result.get(0), instanceOf(DummyElementDefinitionAccessor.class));

        // Verify that the cache was called once with the original ElementDefinition instance
        assertThat("Cache should have been called exactly once",
                cache.accessedObjects, hasSize(1));
        assertSame("Cache should have received the original ElementDefinition",
                elementDef, cache.accessedObjects.get(0));
    }

    @Test
    public void getElement_multipleElements_shouldReturnCorrespondingAccessorsInOrder() {
        // Create three distinct ElementDefinition objects
        ElementDefinition e1 = new ElementDefinition().setPath("Patient.id");
        ElementDefinition e2 = new ElementDefinition().setPath("Patient.name");
        ElementDefinition e3 = new ElementDefinition().setPath("Patient.birthDate");
        List<ElementDefinition> elements = ImmutableList.of(e1, e2, e3);

        StructureDefinitionDifferentialComponent diff = createDifferentialComponent(elements);
        RecordingAccessorCache cache = new RecordingAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Verify size and order
        assertThat(result, hasSize(3));
        // All returned accessors are dummy instances
        for (IElementDefinitionAccessor a : result) {
            assertThat(a, instanceOf(DummyElementDefinitionAccessor.class));
        }

        // Verify cache was called three times with the exact same objects in order
        assertThat(cache.accessedObjects, contains(e1, e2, e3));
    }
}

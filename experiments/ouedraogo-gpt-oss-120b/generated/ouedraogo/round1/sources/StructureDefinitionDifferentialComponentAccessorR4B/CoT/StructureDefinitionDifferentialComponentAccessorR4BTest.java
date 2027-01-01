package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /**
     * Very small in‑memory implementation of {@link IAccessorCache}.
     * It simply stores a mapping from model objects to the accessor that should be
     * returned for them.  This avoids the need for a full‑blown cache implementation
     * while still exercising the real {@code getAccessor(..., Class)} call path.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** registers an accessor for a given model object */
        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException("Registered accessor is not of type " + accessorType);
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal stub implementation of {@link IElementDefinitionAccessor}.
     * Only the methods required by the test are implemented; everything else
     * returns empty {@link Optional} or empty {@link ImmutableList}.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {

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
        public Optional<ITypeAccessor> getFixed() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getPattern() {
            return Optional.empty();
        }

        @Override
        public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.of();
        }

        // The remaining methods belong to super‑interfaces (IBackboneTypeAccessor,
        // IBackboneElementAccessor, IElementAccessor, IBaseAccessor, IAccessor).
        // They are not used by the class under test, therefore a simple
        // implementation that returns empty/default values is sufficient.

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyElementDefinitionAccessor";
        }
    }

    /**
     * Helper that creates a {@link StructureDefinitionDifferentialComponent}
     * containing the supplied {@link ElementDefinition}s.
     */
    private StructureDefinitionDifferentialComponent createDifferential(ElementDefinition... elements) {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        for (ElementDefinition e : elements) {
            diff.addElement(e);
        }
        return diff;
    }

    /**
     * Basic test – when the differential component contains elements,
     * {@code getElement()} must return an {@link ImmutableList} whose size
     * matches the number of wrapped model objects and whose items are the
     * accessors supplied by the cache.
     */
    @Test
    public void testGetElement_WithElements() {
        // arrange ------------------------------------------------------------
        ElementDefinition element = new ElementDefinition(); // a real model object
        StructureDefinitionDifferentialComponent diff = createDifferential(element);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        DummyElementDefinitionAccessor dummyAccessor = new DummyElementDefinitionAccessor();
        cache.register(element, dummyAccessor);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        // act ----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert -------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertThat("Result list size must be 1", result, hasSize(1));
        assertSame("Returned accessor must be the one stored in the cache",
                dummyAccessor, result.get(0));
    }

    /**
     * When the differential component has no elements, {@code getElement()}
     * must return an empty immutable list.
     */
    @Test
    public void testGetElement_WithoutElements() {
        // arrange ------------------------------------------------------------
        StructureDefinitionDifferentialComponent diff = createDifferential(); // no elements
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        // act ----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert -------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertTrue("Result list must be empty", result.isEmpty());
    }

    /**
     * Edge case – the cache returns {@code null} for an element. The
     * implementation uses a stream mapping that will attempt to collect a
     * {@code null} value, which leads to a {@link NullPointerException}.
     * This test documents that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testGetElement_CacheReturnsNull_ThrowsNPE() {
        // arrange ------------------------------------------------------------
        ElementDefinition element = new ElementDefinition();
        StructureDefinitionDifferentialComponent diff = createDifferential(element);

        SimpleAccessorCache cache = new SimpleAccessorCache(); // deliberately do NOT register the element

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, diff);

        // act ----------------------------------------------------------------
        accessor.getElement(); // should throw NPE because cache.getAccessor returns null
    }

    /**
     * Constructor edge case – passing a {@code null} cache must result in a
     * {@link NullPointerException}.  The class does not guard against it, so
     * the NPE originates from the superclass constructor.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        // arrange ------------------------------------------------------------
        StructureDefinitionDifferentialComponent diff = createDifferential();

        // act ----------------------------------------------------------------
        new StructureDefinitionDifferentialComponentAccessorR4B(null, diff);
    }

    /**
     * Constructor edge case – passing a {@code null} differential component
     * must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullDifferentialComponent_ThrowsNPE() {
        // arrange ------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act ----------------------------------------------------------------
        new StructureDefinitionDifferentialComponentAccessorR4B(cache, null);
    }
}

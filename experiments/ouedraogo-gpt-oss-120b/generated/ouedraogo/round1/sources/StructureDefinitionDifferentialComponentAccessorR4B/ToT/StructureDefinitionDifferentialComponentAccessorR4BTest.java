package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the wrapped {@link StructureDefinitionDifferentialComponent}
 *       contains no {@code ElementDefinition}s.</li>
 *   <li>Correct transformation of a non‑empty list of {@code ElementDefinition}s
 *       into a list of {@link IElementDefinitionAccessor}s provided by the
 *       {@link IAccessorCache}.</li>
 *   <li>Edge‑case handling (null cache is not allowed – constructor guards are
 *       exercised implicitly by the test setup).</li>
 * </ul>
 *
 * No external mocking frameworks are used; a tiny concrete implementation of
 * {@link IAccessorCache} is provided locally, together with a minimal stub
 * for {@link IElementDefinitionAccessor}.  This satisfies the requirement to
 * construct real objects rather than mocking library interfaces.
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /**
     * A very small {@link IAccessorCache} implementation that creates a
     * {@link DummyElementDefinitionAccessor} on‑the‑fly for any requested
     * {@link IElementDefinitionAccessor}.  The cache stores the created
     * accessor so that repeated calls with the same model object return the
     * same instance – mimicking a realistic cache behaviour.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> store = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return store.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a cached instance if we already created one.
            if (store.containsKey(modelObject)) {
                return (T) store.get(modelObject);
            }

            // Only the test needs IElementDefinitionAccessor; any other type is
            // unsupported for this lightweight cache.
            if (accessorType == IElementDefinitionAccessor.class) {
                DummyElementDefinitionAccessor dummy = new DummyElementDefinitionAccessor((ElementDefinition) modelObject);
                store.put(modelObject, dummy);
                return (T) dummy;
            }

            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Minimal stub implementation of {@link IElementDefinitionAccessor}.
     *
     * All optional getters return {@link Optional#empty()}, and the {@code getType()}
     * list is empty – the test only cares about identity, not the content of
     * the accessor.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition elementDefinition;

        DummyElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // ----- IElementDefinitionAccessor methods (all return empty) -----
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

        // ----- Marker interfaces from the hierarchy have no additional methods,
        //       therefore no further implementation is required. -----
    }

    /**
     * Verify that {@code getElement()} returns an empty immutable list when the
     * wrapped {@link StructureDefinitionDifferentialComponent} does not contain
     * any {@code ElementDefinition}s.
     */
    @Test
    public void getElement_returnsEmptyList_whenNoElementsPresent() {
        // Arrange
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result list should be empty when no elements are present", result.isEmpty());
    }

    /**
     * Verify that {@code getElement()} correctly transforms each
     * {@link ElementDefinition} in the differential component into the
     * corresponding {@link IElementDefinitionAccessor} supplied by the cache.
     *
     * The test creates two distinct {@code ElementDefinition}s, adds them to
     * the differential component, and checks that:
     * <ul>
     *   <li>The returned list size matches the number of model elements.</li>
     *   <li>The accessor instances are exactly those produced by the cache
     *       (identity check).</li>
     *   <li>The order of accessors follows the order of model elements.</li>
     * </ul>
     */
    @Test
    public void getElement_returnsAccessors_forNonEmptyDifferential() {
        // Arrange: create a differential component with two element definitions
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();

        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        differential.addElement(ed1);
        differential.addElement(ed2);

        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert size
        assertNotNull("Result must never be null", result);
        assertEquals("Result list size must match number of element definitions", 2, result.size());

        // Retrieve the expected accessors directly from the cache for identity check
        IElementDefinitionAccessor expected1 = cache.getAccessor(ed1, IElementDefinitionAccessor.class);
        IElementDefinitionAccessor expected2 = cache.getAccessor(ed2, IElementDefinitionAccessor.class);

        // Verify order and identity
        assertSame("First accessor should correspond to first element definition", expected1, result.get(0));
        assertSame("Second accessor should correspond to second element definition", expected2, result.get(1));
    }

    /**
     * Edge‑case: the {@link StructureDefinitionDifferentialComponent} reports
     * {@code hasElement()} as {@code true} but returns an empty list
     * (a situation that can arise due to library bugs).  The accessor should
     * still return an empty immutable list without throwing.
     */
    @Test
    public void getElement_returnsEmpty_whenHasElementTrueButListEmpty() {
        // Arrange: subclass the differential component to force the edge case.
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent() {
            @Override
            public boolean hasElement() {
                return true; // pretend we have elements
            }

            @Override
            public java.util.List<ElementDefinition> getElement() {
                return java.util.Collections.emptyList(); // but actually none
            }
        };
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull(result);
        assertTrue("Result should be empty when underlying list is empty", result.isEmpty());
    }
}

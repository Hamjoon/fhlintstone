package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} used only for the tests.
     * It stores a mapping from model objects to their corresponding accessors.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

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
                throw new IllegalArgumentException(
                        "Registered accessor is not of requested type: " + accessorType);
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal concrete implementation of {@link IElementDefinitionAccessor}.
     * All methods return empty {@link Optional}s or empty {@link ImmutableList}s,
     * which is sufficient for the scope of the tests that only verify that the
     * wrapper forwards the raw model objects to the cache.
     */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final IAccessorCache cache;
        private final ElementDefinition elementDefinition;

        SimpleElementDefinitionAccessor(IAccessorCache cache, ElementDefinition elementDefinition) {
            this.cache = cache;
            this.elementDefinition = elementDefinition;
        }

        // ----- IElementDefinitionAccessor -------------------------------------------------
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

        // ----- IBackboneTypeAccessor (no additional methods) -----------------------------

        // ----- IBackboneElementAccessor (inherits from IElementAccessor) -----------------

        // ----- IElementAccessor -----------------------------------------------------------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }

        // ----- IBaseAccessor ---------------------------------------------------------------
        // (methods already provided by IElementAccessor)

        // ----- IAccessor -------------------------------------------------------------------
        // No methods to implement; this marker interface is satisfied automatically.
    }

    @Test
    public void getElement_returnsWrappedAccessorsWhenElementsExist() {
        // Arrange -------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // Create a differential component and add a single ElementDefinition.
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        ElementDefinition element = new ElementDefinition();
        element.setId("elem1");
        element.setPath("Patient.name");
        differential.addElement(element);

        // Register a concrete IElementDefinitionAccessor for the ElementDefinition.
        SimpleElementDefinitionAccessor elementAccessor =
                new SimpleElementDefinitionAccessor(cache, element);
        cache.register(element, elementAccessor);

        // Create the accessor under test.
        StructureDefinitionDifferentialComponentAccessorR4B accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act -----------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // Assert --------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one accessor should be returned", 1, result.size());
        assertSame("Returned accessor must be the one registered in the cache",
                elementAccessor, result.get(0));

        // Verify immutability – attempting to modify the list should fail.
        try {
            result.add(new SimpleElementDefinitionAccessor(cache, new ElementDefinition()));
            fail("ImmutableList should throw UnsupportedOperationException on modification");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void getElement_returnsEmptyImmutableListWhenNoElements() {
        // Arrange -------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // Differential component with no element definitions.
        StructureDefinitionDifferentialComponent emptyDifferential = new StructureDefinitionDifferentialComponent();

        StructureDefinitionDifferentialComponentAccessorR4B accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, emptyDifferential);

        // Act -----------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // Assert --------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertTrue("Result should be empty when differential has no elements", result.isEmpty());

        // The returned list must be the shared empty ImmutableList instance.
        assertSame("Empty result should be the Guava empty ImmutableList",
                ImmutableList.of(), result);
    }

    @Test
    public void getElement_handlesMultipleElementsInOrder() {
        // Arrange -------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();

        ElementDefinition elemA = new ElementDefinition();
        elemA.setId("a");
        elemA.setPath("Patient.id");
        differential.addElement(elemA);
        SimpleElementDefinitionAccessor accessorA = new SimpleElementDefinitionAccessor(cache, elemA);
        cache.register(elemA, accessorA);

        ElementDefinition elemB = new ElementDefinition();
        elemB.setId("b");
        elemB.setPath("Patient.birthDate");
        differential.addElement(elemB);
        SimpleElementDefinitionAccessor accessorB = new SimpleElementDefinitionAccessor(cache, elemB);
        cache.register(elemB, accessorB);

        StructureDefinitionDifferentialComponentAccessorR4B accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act -----------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // Assert --------------------------------------------------
        assertEquals("Two accessors should be returned", 2, result.size());
        assertSame("First accessor must correspond to first element", accessorA, result.get(0));
        assertSame("Second accessor must correspond to second element", accessorB, result.get(1));
    }
}

package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /**
     * Simple {@link IAccessorCache} implementation used only for the tests.
     * It returns a very small {@link IElementDefinitionAccessor} implementation
     * that wraps the supplied {@link ElementDefinition} instance.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IElementDefinitionAccessor.class && modelObject instanceof ElementDefinition) {
                return (T) new SimpleElementDefinitionAccessor((ElementDefinition) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor request: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Minimal {@link IElementDefinitionAccessor} implementation.
     * All optional values are empty and the type list is empty – the
     * test only cares that an instance is returned, not its content.
     */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final ElementDefinition elementDefinition;

        SimpleElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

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

        // The remaining methods belong to super‑interfaces.
        // All of them have default (or irrelevant) implementations in the library,
        // therefore they are not overridden here.
    }

    /**
     * Helper that builds a {@link StructureDefinitionDifferentialComponent}
     * containing the supplied {@link ElementDefinition}s.
     */
    private static StructureDefinitionDifferentialComponent createDifferentialComponent(ElementDefinition... elements) {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        for (ElementDefinition e : elements) {
            diff.addElement(e);
        }
        return diff;
    }

    @Test
    public void getElement_returnsWrappedAccessors_whenComponentHasElements() {
        // arrange – create two element definitions and a differential component that contains them
        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        StructureDefinitionDifferentialComponent diff = createDifferentialComponent(ed1, ed2);
        IAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – we should get exactly two accessors of the expected stub type
        assertEquals("Expected two wrapped element accessors", 2, result.size());
        assertTrue("First element should be a SimpleElementDefinitionAccessor",
                result.get(0) instanceof SimpleElementDefinitionAccessor);
        assertTrue("Second element should be a SimpleElementDefinitionAccessor",
                result.get(1) instanceof SimpleElementDefinitionAccessor);
    }

    @Test
    public void getElement_returnsEmptyList_whenComponentHasNoElements() {
        // arrange – a differential component with no elements
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        IAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert
        assertNotNull("Result should never be null", result);
        assertTrue("Result should be empty when no elements are present", result.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNullPointerException_whenCacheIsNull() {
        // arrange
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();

        // act – the superclass (BackboneElementAccessorR4) expects a non‑null cache,
        // so a NPE is the correct behaviour.
        new StructureDefinitionDifferentialComponentAccessorR4(null, diff);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNullPointerException_whenDifferentialComponentIsNull() {
        // arrange
        IAccessorCache cache = new SimpleAccessorCache();

        // act – the wrapper cannot be created with a null model object.
        new StructureDefinitionDifferentialComponentAccessorR4(cache, null);
    }
}

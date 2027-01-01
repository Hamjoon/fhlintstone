package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------- */

    /**
     * Minimal {@link IAccessorCache} implementation used only for the tests.
     * It knows how to create accessors for {@link ConceptDefinitionComponent}
     * and {@link ConceptPropertyComponent}. For any other type it returns
     * {@code null}.
     */
    private static class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof ConceptDefinitionComponent
                    && accessorType.isAssignableFrom(IConceptDefinitionComponentAccessor.class)) {
                return (T) new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (modelObject instanceof ConceptPropertyComponent
                    && accessorType.isAssignableFrom(IConceptPropertyComponentAccessor.class)) {
                return (T) new SimpleConceptPropertyAccessor(this,
                        (ConceptPropertyComponent) modelObject);
            }
            // For any unsupported type return null – the production code would never
            // call this path in our tests.
            return null;
        }
    }

    /**
     * Very small implementation of {@link IConceptPropertyComponentAccessor}
     * that simply wraps a {@link ConceptPropertyComponent}. All optional
     * values are delegated to the underlying FHIR model object.
     */
    private static class SimpleConceptPropertyAccessor implements IConceptPropertyComponentAccessor {

        private final IAccessorCache cache;
        private final ConceptPropertyComponent property;

        SimpleConceptPropertyAccessor(IAccessorCache cache, ConceptPropertyComponent property) {
            this.cache = cache;
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // The test does not need a concrete value accessor – return empty.
            return Optional.empty();
        }

        // The remaining methods are inherited from the super‑interfaces.
        // They are not required for the current test suite, so we delegate to
        // default behaviours (no‑op) or throw UnsupportedOperationException.

        @Override
        public Optional<String> getDisplay() { throw new UnsupportedOperationException(); }

        @Override
        public Optional<String> getCode() { return getCode(); }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { throw new UnsupportedOperationException(); }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { throw new UnsupportedOperationException(); }

        @Override
        public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }

        @Override
        public String toString() { return "SimpleConceptPropertyAccessor"; }
    }

    /** -----------------------------------------------------------------------
     *  Public constructor
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);
        assertNotNull(accessor);
    }

    /** -----------------------------------------------------------------------
     *  getDisplay()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetDisplayWhenPresent() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Heart rate");
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("Heart rate", display.get());
    }

    @Test
    public void testGetDisplayWhenAbsent() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertFalse(display.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  getCode()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetCodeWhenPresent() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("HR");
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("HR", code.get());
    }

    @Test
    public void testGetCodeWhenAbsent() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertFalse(code.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  getProperty()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetPropertyReturnsWrappedAccessors() {
        IAccessorCache cache = new TestAccessorCache();

        // Build a ConceptDefinitionComponent with a single property
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("system");
        property.setValue(new org.hl7.fhir.r4.model.CodeType("http://loinc.org"));
        concept.addProperty(property);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat(props, hasSize(1));

        IConceptPropertyComponentAccessor propAccessor = props.get(0);
        assertTrue(propAccessor.getCode().isPresent());
        assertEquals("system", propAccessor.getCode().get());
    }

    @Test
    public void testGetPropertyWhenEmpty() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertNotNull(props);
        assertTrue(props.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  getChildConcept()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetChildConceptReturnsWrappedAccessors() {
        IAccessorCache cache = new TestAccessorCache();

        // Parent concept
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        // Child concept with a code
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child01");
        parent.addConcept(child);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, hasSize(1));

        IConceptDefinitionComponentAccessor childAccessor = children.get(0);
        assertTrue(childAccessor.getCode().isPresent());
        assertEquals("child01", childAccessor.getCode().get());
    }

    @Test
    public void testGetChildConceptWhenEmpty() {
        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no child concepts
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull(children);
        assertTrue(children.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case: null cache supplied to constructor
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenCacheIsNull() {
        // The super‑class does not guard against a null cache, but the
        // implementation of BaseAccessorR4 will immediately dereference it,
        // leading to a NPE. This test documents that behaviour.
        new ConceptDefinitionComponentAccessorR4(null, new ConceptDefinitionComponent());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case: null concept supplied to constructor
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenConceptIsNull() {
        IAccessorCache cache = new TestAccessorCache();
        new ConceptDefinitionComponentAccessorR4(cache, null);
    }
}

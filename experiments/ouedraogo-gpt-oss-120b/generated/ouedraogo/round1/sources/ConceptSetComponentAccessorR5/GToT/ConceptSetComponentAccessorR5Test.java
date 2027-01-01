package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR5Test {

    /**
     * A very small stub implementation of {@link IAccessorCache}. It creates a
     * dummy accessor for each supported accessor type and simply stores the
     * wrapped model object. This is sufficient for the accessor‑wrapper tests
     * because the tests only verify that the wrapper forwards the underlying
     * model objects to the cache and that the returned list contains the
     * accessor instances produced by the cache.
     */
    private static class DummyAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used in the class under test
            throw new UnsupportedOperationException("Not required for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptReferenceComponentAccessor.class) {
                return (T) new DummyConceptReferenceAccessor((ConceptReferenceComponent) modelObject);
            }
            if (accessorType == IConceptSetFilterComponentAccessor.class) {
                return (T) new DummyConceptSetFilterAccessor((ConceptSetFilterComponent) modelObject);
            }
            if (accessorType == ICanonicalTypeAccessor.class) {
                return (T) new DummyCanonicalTypeAccessor((CanonicalType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal accessor for {@link ConceptReferenceComponent}. */
    private static class DummyConceptReferenceAccessor implements IConceptReferenceComponentAccessor {
        private final ConceptReferenceComponent wrapped;

        DummyConceptReferenceAccessor(ConceptReferenceComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.ofNullable(wrapped.getDisplay());
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(wrapped.getCode());
        }

        // The remaining methods required by the super‑interfaces are not used
        // in the test suite; they can be left with default (or empty) implementations.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /** Minimal accessor for {@link ConceptSetFilterComponent}. */
    private static class DummyConceptSetFilterAccessor implements IConceptSetFilterComponentAccessor {
        private final ConceptSetFilterComponent wrapped;

        DummyConceptSetFilterAccessor(ConceptSetFilterComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<FilterOperator> getOp() {
            return Optional.ofNullable(wrapped.getOp());
        }

        @Override
        public Optional<String> getProperty() {
            return Optional.ofNullable(wrapped.getProperty());
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(wrapped.getValue());
        }

        // Stub implementations for the remaining methods.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /** Minimal accessor for {@link CanonicalType}. */
    private static class DummyCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType wrapped;

        DummyCanonicalTypeAccessor(CanonicalType wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(wrapped.getValue());
        }

        // Stub implementations for the remaining methods.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /** Helper to create a fully initialised accessor under test. */
    private ConceptSetComponentAccessorR5 createAccessor(ConceptSetComponent component) {
        IAccessorCache cache = new DummyAccessorCache();
        return new ConceptSetComponentAccessorR5(cache, component);
    }

    /* --------------------------------------------------------------
     *  Tests for getSystem()
     * -------------------------------------------------------------- */

    @Test
    public void testGetSystem_Present() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/system");
        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        Optional<String> system = accessor.getSystem();

        assertTrue("System should be present", system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void testGetSystem_Absent() {
        ConceptSetComponent component = new ConceptSetComponent(); // no system set
        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        Optional<String> system = accessor.getSystem();

        assertFalse("System should be absent", system.isPresent());
    }

    /* --------------------------------------------------------------
     *  Tests for getConcept()
     * -------------------------------------------------------------- */

    @Test
    public void testGetConcept_NonEmptyList() {
        ConceptSetComponent component = new ConceptSetComponent();

        ConceptReferenceComponent c1 = new ConceptReferenceComponent();
        c1.setCode("code1");
        c1.setDisplay("First code");

        ConceptReferenceComponent c2 = new ConceptReferenceComponent();
        c2.setCode("code2");
        c2.setDisplay("Second code");

        component.addConcept(c1);
        component.addConcept(c2);

        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, hasSize(2));
        // verify that each accessor wraps the correct model object
        assertThat(result.get(0).getCode().orElse(null), is("code1"));
        assertThat(result.get(1).getCode().orElse(null), is("code2"));
    }

    @Test
    public void testGetConcept_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no concepts added
        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, is(empty()));
    }

    /* --------------------------------------------------------------
     *  Tests for getFilter()
     * -------------------------------------------------------------- */

    @Test
    public void testGetFilter_NonEmptyList() {
        ConceptSetComponent component = new ConceptSetComponent();

        ConceptSetFilterComponent f1 = new ConceptSetFilterComponent();
        f1.setProperty("status");
        f1.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        f1.setValue("active");

        component.addFilter(f1);

        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, hasSize(1));
        IConceptSetFilterComponentAccessor filterAcc = result.get(0);
        assertThat(filterAcc.getProperty().orElse(null), is("status"));
        assertThat(filterAcc.getOp().orElse(null), is(ConceptSetFilterComponent.FilterOperator.EQUAL));
        assertThat(filterAcc.getValue().orElse(null), is("active"));
    }

    @Test
    public void testGetFilter_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no filters added
        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, is(empty()));
    }

    /* --------------------------------------------------------------
     *  Tests for getValueSet()
     * -------------------------------------------------------------- */

    @Test
    public void testGetValueSet_NonEmptyList() {
        ConceptSetComponent component = new ConceptSetComponent();

        CanonicalType vt1 = new CanonicalType("http://example.org/valueset/1");
        CanonicalType vt2 = new CanonicalType("http://example.org/valueset/2");

        component.addValueSet(vt1);
        component.addValueSet(vt2);

        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, hasSize(2));
        assertThat(result.get(0).getValue().orElse(null), is("http://example.org/valueset/1"));
        assertThat(result.get(1).getValue().orElse(null), is("http://example.org/valueset/2"));
    }

    @Test
    public void testGetValueSet_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no valueSet entries
        ConceptSetComponentAccessorR5 accessor = createAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, is(empty()));
    }

    /* --------------------------------------------------------------
     *  Edge‑case / defensive tests
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        // The superclass does not guard against null, so a NPE is expected when
        // the cache is later used. This test confirms that the class does not
        // silently accept a null cache.
        new ConceptSetComponentAccessorR5(null, new ConceptSetComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullComponent() {
        // Passing a null component should lead to NPE when any method accesses it.
        IAccessorCache cache = new DummyAccessorCache();
        new ConceptSetComponentAccessorR5(cache, null);
    }
}

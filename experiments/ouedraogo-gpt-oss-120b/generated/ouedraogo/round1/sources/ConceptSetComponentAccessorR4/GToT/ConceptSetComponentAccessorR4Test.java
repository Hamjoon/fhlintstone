package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.FilterOperator;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4Test {

    /**
     * Minimal in‑memory implementation of {@link IAccessorCache} that returns simple
     * accessor stubs for the three accessor types used by {@code ConceptSetComponentAccessorR4}.
     * The stubs implement only the methods required by the interfaces; all return
     * empty {@link Optional}s or empty {@link ImmutableList}s because the behaviour
     * of the wrapped accessor is not under test here.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptReferenceComponentAccessor.class) {
                return (T) new IConceptReferenceComponentAccessor() {
                    @Override public Optional<String> getDisplay() { return Optional.empty(); }
                    @Override public Optional<String> getCode() { return Optional.empty(); }
                    @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
                    @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
                };
            }
            if (accessorType == IConceptSetFilterComponentAccessor.class) {
                return (T) new IConceptSetFilterComponentAccessor() {
                    @Override public Optional<FilterOperator> getOp() { return Optional.empty(); }
                    @Override public Optional<String> getProperty() { return Optional.empty(); }
                    @Override public Optional<String> getValue() { return Optional.empty(); }
                    @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
                    @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
                };
            }
            if (accessorType == ICanonicalTypeAccessor.class) {
                return (T) new ICanonicalTypeAccessor() {
                    @Override public Optional<String> getValue() { return Optional.empty(); }
                    @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
                    @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
                };
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Helper to create a fully‑initialised accessor instance for each test. */
    private ConceptSetComponentAccessorR4 createAccessor(ConceptSetComponent component) {
        return new ConceptSetComponentAccessorR4(new SimpleAccessorCache(), component);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getConcept()
     * ---------------------------------------------------------------------- */

    @Test
    public void getConcept_shouldReturnEmptyListWhenNoConceptsPresent() {
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, is(empty()));
    }

    @Test
    public void getConcept_shouldWrapAllConceptReferenceComponents() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.addConcept(new ConceptReferenceComponent().setCode("A"));
        component.addConcept(new ConceptReferenceComponent().setCode("B"));
        component.addConcept(new ConceptReferenceComponent().setCode("C"));

        ConceptSetComponentAccessorR4 accessor = createAccessor(component);
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, hasSize(3));
        // all elements must be instances of the accessor interface
        for (IConceptReferenceComponentAccessor a : result) {
            assertThat(a, instanceOf(IConceptReferenceComponentAccessor.class));
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for getFilter()
     * ---------------------------------------------------------------------- */

    @Test
    public void getFilter_shouldReturnEmptyListWhenNoFiltersPresent() {
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, is(empty()));
    }

    @Test
    public void getFilter_shouldWrapAllConceptSetFilterComponents() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.addFilter(new ConceptSetFilterComponent().setProperty("code").setOp(ConceptSetFilterComponent.FilterOperator.EQUAL).setValue("123"));
        component.addFilter(new ConceptSetFilterComponent().setProperty("system").setOp(ConceptSetFilterComponent.FilterOperator.IN).setValue("http://example.org"));

        ConceptSetComponentAccessorR4 accessor = createAccessor(component);
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, hasSize(2));
        for (IConceptSetFilterComponentAccessor a : result) {
            assertThat(a, instanceOf(IConceptSetFilterComponentAccessor.class));
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for getValueSet()
     * ---------------------------------------------------------------------- */

    @Test
    public void getValueSet_shouldReturnEmptyListWhenNoValueSetsPresent() {
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, is(empty()));
    }

    @Test
    public void getValueSet_shouldWrapAllValueSetUris() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet("http://example.org/vs1");
        component.addValueSet("http://example.org/vs2");

        ConceptSetComponentAccessorR4 accessor = createAccessor(component);
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, hasSize(2));
        for (ICanonicalTypeAccessor a : result) {
            assertThat(a, instanceOf(ICanonicalTypeAccessor.class));
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for getSystem()
     * ---------------------------------------------------------------------- */

    @Test
    public void getSystem_shouldReturnEmptyWhenSystemNotSet() {
        ConceptSetComponent component = new ConceptSetComponent(); // no system
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> system = accessor.getSystem();

        assertFalse(system.isPresent());
    }

    @Test
    public void getSystem_shouldReturnValueWhenSystemIsSet() {
        String uri = "http://example.org/system";
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(uri);
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> system = accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(uri, system.get());
    }

    @Test
    public void getSystem_shouldHandleEmptyStringAsPresentValue() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("");
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> system = accessor.getSystem();

        // According to the FHIR model, an empty string is still considered "set"
        assertTrue(system.isPresent());
        assertEquals("", system.get());
    }

    /* ----------------------------------------------------------------------
     *  Constructor edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowWhenCacheIsNull() {
        new ConceptSetComponentAccessorR4(null, new ConceptSetComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowWhenComponentIsNull() {
        new ConceptSetComponentAccessorR4(new SimpleAccessorCache(), null);
    }
}

package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.FilterOperator;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetComponentAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of the accessor interfaces.
     *  They only implement the methods used by the tests; the remaining methods
     *  required by the super‑interfaces return empty values.
     * ----------------------------------------------------------------------- */
    private static class SimpleConceptReferenceAccessor implements IConceptReferenceComponentAccessor {
        private final ValueSet.ConceptReferenceComponent delegate;

        SimpleConceptReferenceAccessor(ValueSet.ConceptReferenceComponent delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<String> getCode() {
            return delegate.hasCode() ? Optional.of(delegate.getCode()) : Optional.empty();
        }

        @Override
        public Optional<String> getDisplay() {
            return delegate.hasDisplay() ? Optional.of(delegate.getDisplay()) : Optional.empty();
        }

        // ---- IBackboneElementAccessor / IElementAccessor / IBaseAccessor methods ----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private static class SimpleConceptSetFilterAccessor implements IConceptSetFilterComponentAccessor {
        private final ValueSet.ConceptSetFilterComponent delegate;

        SimpleConceptSetFilterAccessor(ValueSet.ConceptSetFilterComponent delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<FilterOperator> getOp() {
            return delegate.hasOp() ? Optional.of(FilterOperator.fromCode(delegate.getOp().toCode())) : Optional.empty();
        }

        @Override
        public Optional<String> getProperty() {
            return delegate.hasProperty() ? Optional.of(delegate.getProperty()) : Optional.empty();
        }

        @Override
        public Optional<String> getValue() {
            return delegate.hasValue() ? Optional.of(delegate.getValue()) : Optional.empty();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private static class SimpleCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType delegate;

        SimpleCanonicalTypeAccessor(CanonicalType delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<String> getValue() {
            return delegate.hasValue() ? Optional.of(delegate.getValue()) : Optional.empty();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** -----------------------------------------------------------------------
     *  Stub cache that knows how to create the three simple accessors above.
     * ----------------------------------------------------------------------- */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tests.
            throw new UnsupportedOperationException("Not required for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptReferenceComponentAccessor.class) {
                return (T) new SimpleConceptReferenceAccessor((ValueSet.ConceptReferenceComponent) modelObject);
            }
            if (accessorType == IConceptSetFilterComponentAccessor.class) {
                return (T) new SimpleConceptSetFilterAccessor((ValueSet.ConceptSetFilterComponent) modelObject);
            }
            if (accessorType == ICanonicalTypeAccessor.class) {
                return (T) new SimpleCanonicalTypeAccessor((CanonicalType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** -----------------------------------------------------------------------
     *  Tests for getSystem()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetSystem_present() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://example.org/system");

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        Optional<String> system = accessor.getSystem();
        assertTrue("System should be present", system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void testGetSystem_absent() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        // No system set

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        Optional<String> system = accessor.getSystem();
        assertFalse("System should be absent", system.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConcept()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetConcept_empty() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
    }

    @Test
    public void testGetConcept_multiple() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // First concept
        ValueSet.ConceptReferenceComponent c1 = component.addConcept();
        c1.setCode("code1");
        c1.setDisplay("First");

        // Second concept
        ValueSet.ConceptReferenceComponent c2 = component.addConcept();
        c2.setCode("code2");
        // No display for second one

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());

        IConceptReferenceComponentAccessor acc1 = concepts.get(0);
        IConceptReferenceComponentAccessor acc2 = concepts.get(1);

        assertEquals(Optional.of("code1"), acc1.getCode());
        assertEquals(Optional.of("First"), acc1.getDisplay());

        assertEquals(Optional.of("code2"), acc2.getCode());
        assertEquals(Optional.empty(), acc2.getDisplay());
    }

    /** -----------------------------------------------------------------------
     *  Tests for getFilter()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetFilter_empty() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertNotNull(filters);
        assertTrue(filters.isEmpty());
    }

    @Test
    public void testGetFilter_multiple() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // First filter
        ValueSet.ConceptSetFilterComponent f1 = component.addFilter();
        f1.setProperty("status");
        f1.setOp(org.hl7.fhir.r5.model.ValueSet.FilterOperator.EQUAL);
        f1.setValue("active");

        // Second filter (partial)
        ValueSet.ConceptSetFilterComponent f2 = component.addFilter();
        f2.setProperty("category");
        // No op, no value

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertEquals(2, filters.size());

        IConceptSetFilterComponentAccessor acc1 = filters.get(0);
        IConceptSetFilterComponentAccessor acc2 = filters.get(1);

        assertEquals(Optional.of("status"), acc1.getProperty());
        assertTrue(acc1.getOp().isPresent());
        assertEquals(FilterOperator.EQUAL, acc1.getOp().get());
        assertEquals(Optional.of("active"), acc1.getValue());

        assertEquals(Optional.of("category"), acc2.getProperty());
        assertEquals(Optional.empty(), acc2.getOp());
        assertEquals(Optional.empty(), acc2.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Tests for getValueSet()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetValueSet_empty() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<ICanonicalTypeAccessor> values = accessor.getValueSet();
        assertNotNull(values);
        assertTrue(values.isEmpty());
    }

    @Test
    public void testGetValueSet_multiple() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // First canonical value
        component.addValueSet("http://example.org/vs1");

        // Second canonical value
        component.addValueSet("http://example.org/vs2");

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        ImmutableList<ICanonicalTypeAccessor> values = accessor.getValueSet();

        assertEquals(2, values.size());

        ICanonicalTypeAccessor v1 = values.get(0);
        ICanonicalTypeAccessor v2 = values.get(1);

        assertEquals(Optional.of("http://example.org/vs1"), v1.getValue());
        assertEquals(Optional.of("http://example.org/vs2"), v2.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Integration style test: verify that the accessor correctly delegates
     *  the full combination of fields.
     * ----------------------------------------------------------------------- */
    @Test
    public void testFullComponent() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("urn:system:test");

        // concepts
        component.addConcept().setCode("A");
        component.addConcept().setCode("B").setDisplay("Bee");

        // filters
        component.addFilter()
                .setProperty("type")
                .setOp(org.hl7.fhir.r5.model.ValueSet.FilterOperator.NOT_EQUAL)
                .setValue("excluded");

        // value sets
        component.addValueSet("urn:vs:one");
        component.addValueSet("urn:vs:two");

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(new StubAccessorCache(), component);

        // system
        assertEquals(Optional.of("urn:system:test"), accessor.getSystem());

        // concepts
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertEquals(2, concepts.size());
        assertEquals(Optional.of("A"), concepts.get(0).getCode());
        assertEquals(Optional.empty(), concepts.get(0).getDisplay());
        assertEquals(Optional.of("B"), concepts.get(1).getCode());
        assertEquals(Optional.of("Bee"), concepts.get(1).getDisplay());

        // filter
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertEquals(1, filters.size());
        IConceptSetFilterComponentAccessor filter = filters.get(0);
        assertEquals(Optional.of("type"), filter.getProperty());
        assertEquals(Optional.of(FilterOperator.NOT_EQUAL), filter.getOp());
        assertEquals(Optional.of("excluded"), filter.getValue());

        // valueSet
        ImmutableList<ICanonicalTypeAccessor> vs = accessor.getValueSet();
        assertEquals(2, vs.size());
        assertEquals(Optional.of("urn:vs:one"), vs.get(0).getValue());
        assertEquals(Optional.of("urn:vs:two"), vs.get(1).getValue());
    }
}

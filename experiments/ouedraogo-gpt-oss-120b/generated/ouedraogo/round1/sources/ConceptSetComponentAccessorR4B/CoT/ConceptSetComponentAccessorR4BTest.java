package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementations of the accessor interfaces required for the
     *  tests.  They implement only the methods needed for compilation; all other
     *  methods return empty values or throw UnsupportedOperationException.
     *  --------------------------------------------------------------------- */
    private static class StubConceptReferenceAccessor implements IConceptReferenceComponentAccessor {
        private final ConceptReferenceComponent model;

        StubConceptReferenceAccessor(ConceptReferenceComponent model) {
            this.model = model;
        }

        @Override
        public Optional<String> getCode() {
            return model.hasCode() ? Optional.of(model.getCode()) : Optional.empty();
        }

        @Override
        public Optional<String> getDisplay() {
            return model.hasDisplay() ? Optional.of(model.getDisplay()) : Optional.empty();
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

    private static class StubConceptSetFilterAccessor implements IConceptSetFilterComponentAccessor {
        private final ConceptSetFilterComponent model;

        StubConceptSetFilterAccessor(ConceptSetFilterComponent model) {
            this.model = model;
        }

        @Override
        public Optional<FilterOperator> getOp() {
            return model.hasOp() ? Optional.of(model.getOp()) : Optional.empty();
        }

        @Override
        public Optional<String> getProperty() {
            return model.hasProperty() ? Optional.of(model.getProperty()) : Optional.empty();
        }

        @Override
        public Optional<String> getValue() {
            return model.hasValue() ? Optional.of(model.getValue()) : Optional.empty();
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

    private static class StubCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonicalTypeAccessor(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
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
     *  Very small in‑memory cache that returns the accessor we have pre‑registered
     *  for a given model object.
     *  --------------------------------------------------------------------- */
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
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            return (T) accessor;
        }
    }

    // -------------------------------------------------------------------------
    //  Test fixtures
    // -------------------------------------------------------------------------
    private SimpleAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
        component = new ConceptSetComponent();
        accessor = new ConceptSetComponentAccessorR4B(cache, component);
    }

    // -------------------------------------------------------------------------
    //  Public methods extracted from ConceptSetComponentAccessorR4B
    // -------------------------------------------------------------------------
    //   ImmutableList<IConceptReferenceComponentAccessor> getConcept()
    //   ImmutableList<IConceptSetFilterComponentAccessor>    getFilter()
    //   ImmutableList<ICanonicalTypeAccessor>               getValueSet()
    //   Optional<String>                                    getSystem()
    // -------------------------------------------------------------------------

    // --------------------------- getSystem() --------------------------------

    @Test
    public void getSystem_returnsEmptyWhenNotSet() {
        // component has no system by default
        Optional<String> result = accessor.getSystem();
        assertFalse("Expected empty Optional when system is not set", result.isPresent());
    }

    @Test
    public void getSystem_returnsValueWhenSet() {
        String systemUrl = "http://example.org/system";
        component.setSystem(systemUrl);
        Optional<String> result = accessor.getSystem();
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals(systemUrl, result.get());
    }

    // --------------------------- getConcept() ------------------------------

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertTrue("Concept list should be empty", concepts.isEmpty());
    }

    @Test
    public void getConcept_returnsWrappedAccessors() {
        // create two concept reference components
        ConceptReferenceComponent cr1 = new ConceptReferenceComponent().setCode("code1").setDisplay("display1");
        ConceptReferenceComponent cr2 = new ConceptReferenceComponent().setCode("code2");
        component.addConcept(cr1);
        component.addConcept(cr2);

        // register stub accessors in the cache
        StubConceptReferenceAccessor acc1 = new StubConceptReferenceAccessor(cr1);
        StubConceptReferenceAccessor acc2 = new StubConceptReferenceAccessor(cr2);
        cache.register(cr1, acc1);
        cache.register(cr2, acc2);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result, containsInAnyOrder(acc1, acc2));

        // sanity check that the accessor returns the expected code/display
        assertEquals(Optional.of("code1"), result.stream()
                .filter(a -> a.getCode().orElse("").equals("code1"))
                .findFirst()
                .get()
                .getCode());
        assertEquals(Optional.of("display1"), result.stream()
                .filter(a -> a.getCode().orElse("").equals("code1"))
                .findFirst()
                .get()
                .getDisplay());
    }

    // --------------------------- getFilter() -------------------------------

    @Test
    public void getFilter_returnsEmptyListWhenNoFilters() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertTrue("Filter list should be empty", filters.isEmpty());
    }

    @Test
    public void getFilter_returnsWrappedAccessors() {
        ConceptSetFilterComponent f1 = new ConceptSetFilterComponent()
                .setProperty("prop1")
                .setOp(FilterOperator.EQUAL)
                .setValue("val1");
        component.addFilter(f1);

        StubConceptSetFilterAccessor filterAcc = new StubConceptSetFilterAccessor(f1);
        cache.register(f1, filterAcc);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result, contains(filterAcc));

        // verify a couple of fields via the stub accessor
        IConceptSetFilterComponentAccessor retrieved = result.get(0);
        assertEquals(Optional.of("prop1"), retrieved.getProperty());
        assertEquals(Optional.of(FilterOperator.EQUAL), retrieved.getOp());
        assertEquals(Optional.of("val1"), retrieved.getValue());
    }

    // --------------------------- getValueSet() -----------------------------

    @Test
    public void getValueSet_returnsEmptyListWhenNoValueSets() {
        ImmutableList<ICanonicalTypeAccessor> values = accessor.getValueSet();
        assertTrue("ValueSet list should be empty", values.isEmpty());
    }

    @Test
    public void getValueSet_returnsWrappedAccessors() {
        String vs1 = "http://example.org/vs1";
        String vs2 = "http://example.org/vs2";

        component.addValueSet(vs1);
        component.addValueSet(vs2);

        // The underlying model objects for valueSet entries are Strings.
        // Register stub canonical accessors for each String.
        StubCanonicalTypeAccessor accVs1 = new StubCanonicalTypeAccessor(vs1);
        StubCanonicalTypeAccessor accVs2 = new StubCanonicalTypeAccessor(vs2);
        cache.register(vs1, accVs1);
        cache.register(vs2, accVs2);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        assertThat(result, containsInAnyOrder(accVs1, accVs2));

        // Verify that the accessor returns the original canonical value
        assertThat(result.stream().map(ICanonicalTypeAccessor::getValue).map(Optional::get),
                containsInAnyOrder(vs1, vs2));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests – constructor arguments
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCacheIsNull() {
        new ConceptSetComponentAccessorR4B(null, new ConceptSetComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenComponentIsNull() {
        new ConceptSetComponentAccessorR4B(cache, null);
    }
}

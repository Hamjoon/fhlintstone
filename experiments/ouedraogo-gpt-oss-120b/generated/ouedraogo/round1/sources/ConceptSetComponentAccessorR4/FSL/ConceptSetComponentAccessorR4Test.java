package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.FilterOperator;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of the accessor interfaces required for the
     *  tests. They implement the methods declared in the concrete accessor
     *  interfaces as well as the methods inherited from the hierarchy
     *  (children()/getChildByName()) with harmless defaults.
     *  --------------------------------------------------------------------- **/
    private static class StubConceptReferenceAccessor implements IConceptReferenceComponentAccessor {
        private final ConceptReferenceComponent model;

        StubConceptReferenceAccessor(ConceptReferenceComponent model) {
            this.model = model;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(model.getCode());
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.ofNullable(model.getDisplay());
        }

        // ----- IBackboneElementAccessor / IElementAccessor / IBaseAccessor -----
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
            return Optional.ofNullable(model.getOp());
        }

        @Override
        public Optional<String> getProperty() {
            return Optional.ofNullable(model.getProperty());
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(model.getValue());
        }

        // ----- IBackboneElementAccessor / IElementAccessor / IBaseAccessor -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private static class StubCanonicalAccessor implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonicalAccessor(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }

        // ----- IBackboneElementAccessor / IElementAccessor / IBaseAccessor -----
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
     *  Simple in‑memory implementation of {@link IAccessorCache}. Test code
     *  registers the model objects together with the stub accessor instances
     *  that should be returned when the accessor under test calls
     *  {@code getCache().getAccessor(...)}.
     *  --------------------------------------------------------------------- **/
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return accessorType.cast(registry.get(modelObject));
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper to build a fully populated {@link ValueSet.ConceptSetComponent}
     *  together with the corresponding stub accessors registered in the cache.
     *  --------------------------------------------------------------------- **/
    private static class TestFixture {
        final StubAccessorCache cache = new StubAccessorCache();
        final ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // model objects
        final ConceptReferenceComponent conceptA = new ConceptReferenceComponent().setCode("codeA").setDisplay("displayA");
        final ConceptReferenceComponent conceptB = new ConceptReferenceComponent().setCode("codeB").setDisplay("displayB");
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent()
                .setOp(FilterOperator.EQUAL)
                .setProperty("prop")
                .setValue("val");
        final String valueSet1 = "http://example.org/vs1";
        final String valueSet2 = "http://example.org/vs2";

        TestFixture() {
            // populate the component
            component.setSystem("http://example.org/system");
            component.addConcept(conceptA);
            component.addConcept(conceptB);
            component.addFilter(filter);
            component.addValueSet(valueSet1);
            component.addValueSet(valueSet2);

            // register stub accessors
            cache.register(conceptA, new StubConceptReferenceAccessor(conceptA));
            cache.register(conceptB, new StubConceptReferenceAccessor(conceptB));
            cache.register(filter, new StubConceptSetFilterAccessor(filter));
            cache.register(valueSet1, new StubCanonicalAccessor(valueSet1));
            cache.register(valueSet2, new StubCanonicalAccessor(valueSet2));
        }

        ConceptSetComponentAccessorR4 createAccessor() {
            return new ConceptSetComponentAccessorR4(cache, component);
        }
    }

    @Test
    public void testGetSystemWhenPresent() {
        TestFixture f = new TestFixture();
        ConceptSetComponentAccessorR4 accessor = f.createAccessor();

        Optional<String> system = accessor.getSystem();
        assertTrue("system should be present", system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void testGetSystemWhenAbsent() {
        // component without a system
        StubAccessorCache cache = new StubAccessorCache();
        ValueSet.ConceptSetComponent comp = new ValueSet.ConceptSetComponent(); // no system set
        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, comp);

        Optional<String> system = accessor.getSystem();
        assertFalse("system should be empty when not set", system.isPresent());
    }

    @Test
    public void testGetConceptReturnsAllRegisteredAccessorsInOrder() {
        TestFixture f = new TestFixture();
        ConceptSetComponentAccessorR4 accessor = f.createAccessor();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, hasSize(2));

        // verify that the returned accessors wrap the correct model objects
        assertThat(concepts.get(0).getCode().orElse(null), is("codeA"));
        assertThat(concepts.get(0).getDisplay().orElse(null), is("displayA"));
        assertThat(concepts.get(1).getCode().orElse(null), is("codeB"));
        assertThat(concepts.get(1).getDisplay().orElse(null), is("displayB"));
    }

    @Test
    public void testGetFilterReturnsRegisteredFilterAccessors() {
        TestFixture f = new TestFixture();
        ConceptSetComponentAccessorR4 accessor = f.createAccessor();

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertThat(filters, hasSize(1));

        IConceptSetFilterComponentAccessor filterAcc = filters.get(0);
        assertThat(filterAcc.getOp().orElse(null), is(FilterOperator.EQUAL));
        assertThat(filterAcc.getProperty().orElse(null), is("prop"));
        assertThat(filterAcc.getValue().orElse(null), is("val"));
    }

    @Test
    public void testGetValueSetReturnsCanonicalAccessorsWithCorrectValues() {
        TestFixture f = new TestFixture();
        ConceptSetComponentAccessorR4 accessor = f.createAccessor();

        ImmutableList<ICanonicalTypeAccessor> vsAccessors = accessor.getValueSet();
        assertThat(vsAccessors, hasSize(2));

        // the order must match the order in which the values were added
        assertThat(vsAccessors.get(0).getValue().orElse(null), is("http://example.org/vs1"));
        assertThat(vsAccessors.get(1).getValue().orElse(null), is("http://example.org/vs2"));
    }

    @Test
    public void testEmptyListsWhenComponentHasNoEntries() {
        // component with no concepts, filters or valueSets
        StubAccessorCache cache = new StubAccessorCache();
        ValueSet.ConceptSetComponent comp = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, comp);

        assertThat(accessor.getConcept(), hasSize(0));
        assertThat(accessor.getFilter(), hasSize(0));
        assertThat(accessor.getValueSet(), hasSize(0));
    }
}

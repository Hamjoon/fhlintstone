package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.FilterOperator;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetComponentAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache} used by the tests.
     *  ----------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register a model object together with the accessor that should be returned. */
        void register(Object model, IAccessor accessor) {
            map.put(model, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            return accessor == null ? null : accessorType.cast(accessor);
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal accessor implementations for the three wrapped FHIR types.
     *  They only implement the methods required by the test suite.
     *  ----------------------------------------------------------------------- */
    private static class SimpleConceptReferenceAccessor extends Accessor
            implements IConceptReferenceComponentAccessor {

        private final ConceptReferenceComponent model;

        SimpleConceptReferenceAccessor(IAccessorCache cache,
                                       ConceptReferenceComponent model) {
            super(cache);
            this.model = model;
        }

        @Override
        public Optional<String> getDisplay() {
            return model.hasDisplay() ? Optional.of(model.getDisplay()) : Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return model.hasCode() ? Optional.of(model.getCode()) : Optional.empty();
        }

        // ----- methods from IBaseAccessor (via IBackboneElementAccessor) -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private static class SimpleConceptSetFilterAccessor extends Accessor
            implements IConceptSetFilterComponentAccessor {

        private final ConceptSetFilterComponent model;

        SimpleConceptSetFilterAccessor(IAccessorCache cache,
                                       ConceptSetFilterComponent model) {
            super(cache);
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

        // ----- methods from IBaseAccessor (via IBackboneElementAccessor) -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private static class SimpleCanonicalTypeAccessor extends Accessor
            implements ICanonicalTypeAccessor {

        private final CanonicalType model;

        SimpleCanonicalTypeAccessor(IAccessorCache cache, CanonicalType model) {
            super(cache);
            this.model = model;
        }

        @Override
        public Optional<String> getValue() {
            return model.hasValue() ? Optional.of(model.getValue()) : Optional.empty();
        }

        // ----- methods from IUriTypeAccessor (which extends IAccessor) -----
        // No additional methods are required for the current tests.

        // ----- methods from IBaseAccessor (via IBackboneElementAccessor) -----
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
     *  Test that {@link ConceptSetComponentAccessorR4#getSystem()} returns the
     *  correct Optional when the underlying component has a system.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetSystemPresent() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/system");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, component);

        Optional<String> system = accessor.getSystem();
        assertTrue("System should be present", system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    /** -----------------------------------------------------------------------
     *  Test that {@link ConceptSetComponentAccessorR4#getSystem()} returns an empty
     *  Optional when the component does not define a system.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetSystemAbsent() {
        ConceptSetComponent component = new ConceptSetComponent(); // no system set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, component);

        assertFalse("System should be absent", accessor.getSystem().isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@link ConceptSetComponentAccessorR4#getConcept()} returns a list
     *  of accessors provided by the cache, preserving order and identity.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetConcept() {
        // Prepare model objects
        ConceptReferenceComponent c1 = new ConceptReferenceComponent().setCode("code1").setDisplay("First");
        ConceptReferenceComponent c2 = new ConceptReferenceComponent().setCode("code2").setDisplay("Second");

        // Wrap them in a Component
        ConceptSetComponent component = new ConceptSetComponent();
        component.addConcept(c1);
        component.addConcept(c2);

        // Prepare cache and register the expected accessor instances
        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleConceptReferenceAccessor acc1 = new SimpleConceptReferenceAccessor(cache, c1);
        SimpleConceptReferenceAccessor acc2 = new SimpleConceptReferenceAccessor(cache, c2);
        cache.register(c1, acc1);
        cache.register(c2, acc2);

        // Create the accessor under test
        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, component);

        // Execute
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // Verify
        assertEquals(2, result.size());
        assertSame("First accessor should be returned as‑is", acc1, result.get(0));
        assertSame("Second accessor should be returned as‑is", acc2, result.get(1));
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@link ConceptSetComponentAccessorR4#getFilter()} returns the
     *  accessors supplied by the cache.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetFilter() {
        ConceptSetFilterComponent f1 = new ConceptSetFilterComponent()
                .setProperty("status")
                .setOp(FilterOperator.EQUAL)
                .setValue("active");
        ConceptSetFilterComponent f2 = new ConceptSetFilterComponent()
                .setProperty("type")
                .setOp(FilterOperator.IN)
                .setValue("A,B");

        ConceptSetComponent component = new ConceptSetComponent();
        component.addFilter(f1);
        component.addFilter(f2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleConceptSetFilterAccessor acc1 = new SimpleConceptSetFilterAccessor(cache, f1);
        SimpleConceptSetFilterAccessor acc2 = new SimpleConceptSetFilterAccessor(cache, f2);
        cache.register(f1, acc1);
        cache.register(f2, acc2);

        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertEquals(2, result.size());
        assertSame(acc1, result.get(0));
        assertSame(acc2, result.get(1));
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@link ConceptSetComponentAccessorR4#getValueSet()} returns the
     *  canonical type accessors supplied by the cache.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetValueSet() {
        CanonicalType v1 = new CanonicalType("http://vs.org/valueset1");
        CanonicalType v2 = new CanonicalType("http://vs.org/valueset2");

        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet(v1);
        component.addValueSet(v2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleCanonicalTypeAccessor acc1 = new SimpleCanonicalTypeAccessor(cache, v1);
        SimpleCanonicalTypeAccessor acc2 = new SimpleCanonicalTypeAccessor(cache, v2);
        cache.register(v1, acc1);
        cache.register(v2, acc2);

        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertEquals(2, result.size());
        assertSame(acc1, result.get(0));
        assertSame(acc2, result.get(1));
    }
}

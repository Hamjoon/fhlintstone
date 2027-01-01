package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConceptSetComponentAccessorR4B}.
 *
 * <p>
 * The suite covers:
 * <ul>
 *   <li>Typical usage – non‑empty lists and a defined system.</li>
 *   <li>Edge cases – empty concept / filter / valueSet lists and missing system.</li>
 *   <li>Error‑like scenario – a {@code null} cache (constructor should throw NPE).</li>
 * </ul>
 * </p>
 *
 * <p>
 * Real FHIR model objects are used (no mocking of FHIR classes).  The only
 * test‑double is a very small hand‑written implementation of {@link IAccessorCache}
 * that returns concrete stub accessor objects for the wrapped model objects.
 * </p>
 */
public class ConceptSetComponentAccessorR4BTest {

    /* --------------------------------------------------------------------- *
     *  Simple stub accessor implementations – they satisfy the accessor      *
     *  interfaces but provide no behaviour beyond the required methods.    *
     * --------------------------------------------------------------------- */
    private static class StubBaseAccessor implements IAccessor {
        // nothing to do – marker implementation
    }

    private static class StubConceptReferenceAccessor extends StubBaseAccessor
            implements IConceptReferenceComponentAccessor {

        @Override public Optional<String> getDisplay() { return Optional.empty(); }
        @Override public Optional<String> getCode()    { return Optional.empty(); }

        // IBackboneElementAccessor / IElementAccessor / IBaseAccessor members
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    private static class StubConceptSetFilterAccessor extends StubBaseAccessor
            implements IConceptSetFilterComponentAccessor {

        @Override public Optional<FilterOperator> getOp()     { return Optional.empty(); }
        @Override public Optional<String>       getProperty(){ return Optional.empty(); }
        @Override public Optional<String>       getValue()   { return Optional.empty(); }

        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    private static class StubCanonicalTypeAccessor extends StubBaseAccessor
            implements ICanonicalTypeAccessor {

        @Override public Optional<String> getValue() { return Optional.empty(); }

        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /* --------------------------------------------------------------------- *
     *  Very small in‑memory cache used by the tests.                        *
     * --------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void put(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return accessorType.cast(map.get(modelObject));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to build a fully populated ConceptSetComponent with one entry *
     *  of each collection.                                                   *
     * --------------------------------------------------------------------- */
    private static ConceptSetComponent buildPopulatedComponent() {
        ConceptSetComponent component = new ConceptSetComponent();

        // system
        component.setSystem("http://example.org/system");

        // one concept reference
        ConceptReferenceComponent concept = component.addConcept();
        concept.setCode("C001");
        concept.setDisplay("Test Concept");

        // one filter
        ConceptSetFilterComponent filter = component.addFilter();
        filter.setProperty("status");
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        filter.setValue("active");

        // one valueSet entry (CanonicalType)
        component.addValueSet("http://example.org/valueset");

        return component;
    }

    /* --------------------------------------------------------------------- *
     *  Test: typical (non‑empty) data flow                                    *
     * --------------------------------------------------------------------- */
    @Test
    public void testTypicalDataFlow() {
        // arrange ------------------------------------------------------------
        ConceptSetComponent component = buildPopulatedComponent();

        SimpleAccessorCache cache = new SimpleAccessorCache();
        // map each nested model object to a distinct stub accessor
        cache.put(component.getConcept().get(0), new StubConceptReferenceAccessor());
        cache.put(component.getFilter().get(0),   new StubConceptSetFilterAccessor());
        cache.put(component.getValueSet().get(0),new StubCanonicalTypeAccessor());

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(cache, component);

        // act ---------------------------------------------------------------
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters   = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor>                valueSets = accessor.getValueSet();
        Optional<String> system = accessor.getSystem();

        // assert -------------------------------------------------------------
        assertEquals("Exactly one concept expected", 1, concepts.size());
        assertTrue("Concept accessor must be the stub we registered",
                concepts.get(0) instanceof StubConceptReferenceAccessor);

        assertEquals("Exactly one filter expected", 1, filters.size());
        assertTrue("Filter accessor must be the stub we registered",
                filters.get(0) instanceof StubConceptSetFilterAccessor);

        assertEquals("Exactly one valueSet expected", 1, valueSets.size());
        assertTrue("ValueSet accessor must be the stub we registered",
                valueSets.get(0) instanceof StubCanonicalTypeAccessor);

        assertTrue("System should be present", system.isPresent());
        assertEquals("System value must match the one set on the component",
                "http://example.org/system", system.get());
    }

    /* --------------------------------------------------------------------- *
     *  Test: edge case – empty collections and missing system                *
     * --------------------------------------------------------------------- */
    @Test
    public void testEmptyCollectionsAndMissingSystem() {
        // arrange ------------------------------------------------------------
        ConceptSetComponent emptyComponent = new ConceptSetComponent(); // no data added
        SimpleAccessorCache cache = new SimpleAccessorCache(); // nothing to map

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(cache, emptyComponent);

        // act ---------------------------------------------------------------
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters   = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor>                valueSets = accessor.getValueSet();
        Optional<String> system = accessor.getSystem();

        // assert -------------------------------------------------------------
        assertTrue("Concept list must be empty", concepts.isEmpty());
        assertTrue("Filter list must be empty", filters.isEmpty());
        assertTrue("ValueSet list must be empty", valueSets.isEmpty());
        assertFalse("System must be absent when not set", system.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Test: error‑like scenario – null cache passed to constructor            *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullCache() {
        // arrange ------------------------------------------------------------
        ConceptSetComponent component = new ConceptSetComponent();

        // act ---------------------------------------------------------------
        // should throw NPE because the superclass (BaseAccessorR4B) expects a non‑null cache
        new ConceptSetComponentAccessorR4B(null, component);
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity test – verify that getSystem returns Optional.empty *
     *  when the underlying component reports hasSystem()==false even if   *
     *  getSystem() would return a non‑null string (defensive check).          *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetSystemWhenHasSystemFalse() {
        // arrange ------------------------------------------------------------
        ConceptSetComponent component = new ConceptSetComponent();
        // deliberately do NOT call setSystem()
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(cache, component);

        // act ---------------------------------------------------------------
        Optional<String> system = accessor.getSystem();

        // assert -------------------------------------------------------------
        assertFalse("System must be empty when component.hasSystem() is false", system.isPresent());
    }
}

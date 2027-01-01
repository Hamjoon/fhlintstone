package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4BTest {

    /**
     * Minimal implementation of {@link IAccessorCache} used for the tests.
     * It returns a new {@link DummyAccessor} for any requested accessor type.
     */
    private static class TestAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The dummy accessor implements all accessor interfaces we need.
            return (T) new DummyAccessor();
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the class under test.
            return new DummyAccessor();
        }
    }

    /**
     * Dummy accessor that implements every accessor interface required by the
     * {@link ConceptSetComponentAccessorR4B} methods.
     * All methods return empty/neutral values – the tests only verify that the
     * accessor objects are correctly produced and that the correct list size
     * is returned.
     */
    private static class DummyAccessor implements IConceptReferenceComponentAccessor,
            IConceptSetFilterComponentAccessor, ICanonicalTypeAccessor {

        // ----- IAccessor (no methods) -----
        // ----- IBaseAccessor -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // ----- IConceptReferenceComponentAccessor -----
        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        // ----- IConceptSetFilterComponentAccessor -----
        @Override
        public Optional<FilterOperator> getOp() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getProperty() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getValue() {
            return Optional.empty();
        }

        // ----- ICanonicalTypeAccessor (extends IUriTypeAccessor) -----
        @Override
        public Optional<String> getValue() {
            return Optional.empty();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. getSystem() – normal and edge cases                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSystemWhenSet() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/system");

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        Optional<String> system = accessor.getSystem();
        assertTrue("System should be present", system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void testGetSystemWhenNotSet() {
        ConceptSetComponent component = new ConceptSetComponent(); // no system set

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        Optional<String> system = accessor.getSystem();
        assertFalse("System should be absent", system.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /* 2. getConcept() – empty and non‑empty lists                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetConceptWhenEmpty() {
        ConceptSetComponent component = new ConceptSetComponent(); // empty concept list
        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
    }

    @Test
    public void testGetConceptWhenNonEmpty() {
        ConceptReferenceComponent c1 = new ConceptReferenceComponent().setCode("code1");
        ConceptReferenceComponent c2 = new ConceptReferenceComponent().setCode("code2");

        ConceptSetComponent component = new ConceptSetComponent();
        component.addConcept(c1);
        component.addConcept(c2);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertEquals(2, concepts.size());
        // Verify that each element is an instance of the dummy accessor
        for (IConceptReferenceComponentAccessor acc : concepts) {
            assertThat(acc, instanceOf(DummyAccessor.class));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 3. getFilter() – empty and non‑empty lists                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetFilterWhenEmpty() {
        ConceptSetComponent component = new ConceptSetComponent(); // no filters
        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertNotNull(filters);
        assertTrue(filters.isEmpty());
    }

    @Test
    public void testGetFilterWhenNonEmpty() {
        ConceptSetFilterComponent f1 = new ConceptSetFilterComponent()
                .setProperty("prop1")
                .setOp(ValueSet.FilterOperator.EQUAL)
                .setValue("val1");

        ConceptSetComponent component = new ConceptSetComponent();
        component.addFilter(f1);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertNotNull(filters);
        assertEquals(1, filters.size());
        assertThat(filters.get(0), instanceOf(DummyAccessor.class));
    }

    /* --------------------------------------------------------------------- */
    /* 4. getValueSet() – empty and non‑empty lists                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueSetWhenEmpty() {
        ConceptSetComponent component = new ConceptSetComponent(); // no valueSet entries
        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
    }

    @Test
    public void testGetValueSetWhenNonEmpty() {
        CanonicalType vt1 = new CanonicalType("http://example.org/valueset/1");
        CanonicalType vt2 = new CanonicalType("http://example.org/valueset/2");

        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet(vt1);
        component.addValueSet(vt2);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(new TestAccessorCache(), component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
        assertNotNull(valueSets);
        assertEquals(2, valueSets.size());
        for (ICanonicalTypeAccessor acc : valueSets) {
            assertThat(acc, instanceOf(DummyAccessor.class));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 5. Constructor edge cases                                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCache() {
        // Passing null cache should cause an NPE when the accessor later tries to use it.
        ConceptSetComponent component = new ConceptSetComponent();
        new ConceptSetComponentAccessorR4B(null, component);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullComponent() {
        // Passing null component leads to NPE when any method accesses the wrapped component.
        new ConceptSetComponentAccessorR4B(new TestAccessorCache(), null);
    }

    @Test
    public void testConstructorValidArguments() {
        ConceptSetComponent component = new ConceptSetComponent();
        IAccessorCache cache = new TestAccessorCache();
        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);
        assertNotNull(accessor);
        // Basic sanity check – getSystem should work (empty)
        assertFalse(accessor.getSystem().isPresent());
    }
}

package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4Test {

    /* ----------------------------------------------------------------------
     * Simple concrete accessor implementations used by the test cache.
     * They only expose the data that is needed for the assertions.
     * ---------------------------------------------------------------------- */

    private static class TestConceptReferenceAccessor implements IConceptReferenceComponentAccessor {
        private final ConceptReferenceComponent model;

        TestConceptReferenceAccessor(IAccessorCache cache, ConceptReferenceComponent model) {
            this.model = model;
        }

        @Override public Optional<String> getCode() {
            return model.hasCode() ? Optional.of(model.getCode()) : Optional.empty();
        }

        @Override public Optional<String> getDisplay() {
            return model.hasDisplay() ? Optional.of(model.getDisplay()) : Optional.empty();
        }

        // methods inherited from other interfaces are not needed for the tests
    }

    private static class TestConceptSetFilterAccessor implements IConceptSetFilterComponentAccessor {
        private final ConceptSetFilterComponent model;

        TestConceptSetFilterAccessor(IAccessorCache cache, ConceptSetFilterComponent model) {
            this.model = model;
        }

        @Override public Optional<FilterOperator> getOp() {
            return model.hasOp() ? Optional.of(model.getOp()) : Optional.empty();
        }

        @Override public Optional<String> getProperty() {
            return model.hasProperty() ? Optional.of(model.getProperty()) : Optional.empty();
        }

        @Override public Optional<String> getValue() {
            return model.hasValue() ? Optional.of(model.getValue()) : Optional.empty();
        }
    }

    private static class TestCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final String value;

        TestCanonicalTypeAccessor(IAccessorCache cache, String value) {
            this.value = value;
        }

        @Override public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }
    }

    /* ----------------------------------------------------------------------
     * Minimal cache that creates the concrete test accessors above.
     * ---------------------------------------------------------------------- */

    private static class TestAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used in the current test suite
            throw new UnsupportedOperationException("Not needed");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(IConceptReferenceComponentAccessor.class)) {
                return (T) new TestConceptReferenceAccessor(this, (ConceptReferenceComponent) modelObject);
            }
            if (accessorType.equals(IConceptSetFilterComponentAccessor.class)) {
                return (T) new TestConceptSetFilterAccessor(this, (ConceptSetFilterComponent) modelObject);
            }
            if (accessorType.equals(ICanonicalTypeAccessor.class)) {
                // In the real model a CanonicalType is a subclass of UriType – we just store the string.
                return (T) new TestCanonicalTypeAccessor(this, (String) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a fully‑populated ConceptSetComponent for the “happy‑path”
     * tests.
     * ---------------------------------------------------------------------- */

    private ConceptSetComponent createPopulatedComponent() {
        ConceptSetComponent comp = new ConceptSetComponent();

        // system
        comp.setSystem("http://example.org/system");

        // one concept
        ConceptReferenceComponent concept = comp.addConcept();
        concept.setCode("code-123");
        concept.setDisplay("Display 123");

        // one filter
        ConceptSetFilterComponent filter = comp.addFilter();
        filter.setProperty("propertyX");
        filter.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL);
        filter.setValue("valueY");

        // one valueSet (canonical URL as plain String)
        comp.addValueSet("http://example.org/vs/1");

        return comp;
    }

    /* ----------------------------------------------------------------------
     * 1️⃣ Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSystem_present() {
        ConceptSetComponent component = createPopulatedComponent();
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        Optional<String> sys = accessor.getSystem();
        assertTrue("System should be present", sys.isPresent());
        assertEquals("http://example.org/system", sys.get());
    }

    @Test
    public void testGetConcept_returnsWrappedElements() {
        ConceptSetComponent component = createPopulatedComponent();
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, hasSize(1));

        IConceptReferenceComponentAccessor wrapped = concepts.get(0);
        assertEquals(Optional.of("code-123"), wrapped.getCode());
        assertEquals(Optional.of("Display 123"), wrapped.getDisplay());
    }

    @Test
    public void testGetFilter_returnsWrappedElements() {
        ConceptSetComponent component = createPopulatedComponent();
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertThat(filters, hasSize(1));

        IConceptSetFilterComponentAccessor wrapped = filters.get(0);
        assertEquals(Optional.of("propertyX"), wrapped.getProperty());
        assertEquals(Optional.of(FilterOperator.EQUAL), wrapped.getOp());
        assertEquals(Optional.of("valueY"), wrapped.getValue());
    }

    @Test
    public void testGetValueSet_returnsWrappedElements() {
        ConceptSetComponent component = createPopulatedComponent();
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<ICanonicalTypeAccessor> vs = accessor.getValueSet();
        assertThat(vs, hasSize(1));

        ICanonicalTypeAccessor wrapped = vs.get(0);
        assertEquals(Optional.of("http://example.org/vs/1"), wrapped.getValue());
    }

    /* ----------------------------------------------------------------------
     * 2️⃣ Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSystem_absent() {
        ConceptSetComponent component = new ConceptSetComponent(); // no system set
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        assertFalse("System should be empty when not set", accessor.getSystem().isPresent());
    }

    @Test
    public void testEmptyListsReturnEmptyImmutableLists() {
        ConceptSetComponent component = new ConceptSetComponent(); // nothing added
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        assertThat(accessor.getConcept(), is(ImmutableList.of()));
        assertThat(accessor.getFilter(), is(ImmutableList.of()));
        assertThat(accessor.getValueSet(), is(ImmutableList.of()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCacheRejectsUnsupportedAccessorType() {
        // Build a cache that will be asked for an accessor type we do not support.
        IAccessorCache badCache = new IAccessorCache() {
            @Override public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                // Force the accessor to request an unsupported type
                if (accessorType.equals(String.class)) {
                    return null;
                }
                throw new IllegalArgumentException("Unsupported accessor type");
            }
        };

        ConceptSetComponent component = new ConceptSetComponent();
        component.addConcept(); // triggers a request for IConceptReferenceComponentAccessor

        // The constructor itself does not call the cache, the failure happens on the first call.
        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(badCache, component);

        // This call should provoke the IllegalArgumentException defined above.
        accessor.getConcept();
    }

    /* ----------------------------------------------------------------------
     * 3️⃣ Additional sanity checks (to ensure the wrapper does not expose
     *     internal mutable state)
     * ---------------------------------------------------------------------- */

    @Test
    public void testReturnedListsAreImmutable() {
        ConceptSetComponent component = createPopulatedComponent();
        IAccessorCache cache = new TestAccessorCache();

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        // The ImmutableList implementation throws UnsupportedOperationException on mutating ops
        try {
            concepts.add(null);
            fail("ImmutableList should not allow add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}

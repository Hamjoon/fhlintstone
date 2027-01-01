package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4BTest {

    /** --------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache} used only for
     *  the unit tests.  It creates a {@link DummyConceptDefinitionComponentAccessor}
     *  for every {@link CodeSystem.ConceptDefinitionComponent} it receives.
     *  ------------------------------------------------------------------- */
    private static class DummyAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> cache = new HashMap<>();

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                // reuse the same accessor instance for the same model object
                return (T) cache.computeIfAbsent(modelObject,
                        o -> new DummyConceptDefinitionComponentAccessor((CodeSystem.ConceptDefinitionComponent) o));
            }
            // For the purpose of these tests only the concept accessor is required.
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            throw new UnsupportedOperationException();
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal implementation of {@link IConceptDefinitionComponentAccessor}
     *  that only stores the wrapped FHIR component.  All optional data methods
     *  return empty values because they are irrelevant for the tests that
     *  focus on {@link CodeSystemAccessorR4B#getConcept()}.
     *  ------------------------------------------------------------------- */
    private static class DummyConceptDefinitionComponentAccessor implements IConceptDefinitionComponentAccessor {

        private final CodeSystem.ConceptDefinitionComponent wrapped;

        DummyConceptDefinitionComponentAccessor(CodeSystem.ConceptDefinitionComponent wrapped) {
            this.wrapped = wrapped;
        }

        CodeSystem.ConceptDefinitionComponent getWrapped() {
            return wrapped;
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.of();
        }
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new DummyAccessorCache();
    }

    /* --------------------------------------------------------------------
     *  getName() – present and absent
     * -------------------------------------------------------------------- */
    @Test
    public void testGetName_present() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        Optional<String> name = accessor.getName();

        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_absent() {
        CodeSystem cs = new CodeSystem(); // no name set

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    /* --------------------------------------------------------------------
     *  getUrl() – present and absent
     * -------------------------------------------------------------------- */
    @Test
    public void testGetUrl_present() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        CodeSystem cs = new CodeSystem(); // no URL set

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        assertFalse(accessor.getUrl().isPresent());
    }

    /* --------------------------------------------------------------------
     *  getDescription() – present and absent
     * -------------------------------------------------------------------- */
    @Test
    public void testGetDescription_present() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test CodeSystem used for unit testing.");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("A test CodeSystem used for unit testing.", desc.get());
    }

    @Test
    public void testGetDescription_absent() {
        CodeSystem cs = new CodeSystem(); // description not set

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        assertFalse(accessor.getDescription().isPresent());
    }

    /* --------------------------------------------------------------------
     *  getConcept() – empty list, populated list and immutability
     * -------------------------------------------------------------------- */
    @Test
    public void testGetConcept_empty() {
        CodeSystem cs = new CodeSystem(); // no concepts added

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue("Concept list should be empty", concepts.isEmpty());
    }

    @Test
    public void testGetConcept_populated() {
        CodeSystem cs = new CodeSystem();

        // create two concept definition components
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept()
                .setCode("code1")
                .setDisplay("First code");
        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept()
                .setCode("code2")
                .setDisplay("Second code");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals("There should be exactly two concept accessors", 2, concepts.size());

        // verify that each accessor is our dummy accessor and wraps the correct component
        IConceptDefinitionComponentAccessor acc1 = concepts.get(0);
        IConceptDefinitionComponentAccessor acc2 = concepts.get(1);

        assertTrue(acc1 instanceof DummyConceptDefinitionComponentAccessor);
        assertTrue(acc2 instanceof DummyConceptDefinitionComponentAccessor);

        CodeSystem.ConceptDefinitionComponent wrapped1 =
                ((DummyConceptDefinitionComponentAccessor) acc1).getWrapped();
        CodeSystem.ConceptDefinitionComponent wrapped2 =
                ((DummyConceptDefinitionComponentAccessor) acc2).getWrapped();

        // order is preserved
        assertSame("First accessor should wrap first component", c1, wrapped1);
        assertSame("Second accessor should wrap second component", c2, wrapped2);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConcept_immutableList() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept().setCode("c");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // attempt to modify the list must fail
        concepts.add(new DummyConceptDefinitionComponentAccessor(null));
    }

    /* --------------------------------------------------------------------
     *  Constructor edge case – null cache (should throw NPE)
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache() {
        CodeSystem cs = new CodeSystem();
        // The class does not explicitly check for null, but the super‑constructor
        // (BaseAccessorR4B) will dereference the cache, leading to NPE.
        new CodeSystemAccessorR4B(null, cs);
    }

    /* --------------------------------------------------------------------
     *  Constructor edge case – null CodeSystem (should throw NPE)
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCodeSystem() {
        new CodeSystemAccessorR4B(cache, null);
    }
}

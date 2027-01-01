package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR5Test {

    /* ----------------------------------------------------------------------
     * Helper stub implementations
     * ---------------------------------------------------------------------- */

    /** Simple stub cache that returns a dummy accessor for concept definition components. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new DummyConceptDefinitionComponentAccessor(
                        (CodeSystem.ConceptDefinitionComponent) modelObject);
            }
            // For any other type we simply return null – the tests never request them.
            return null;
        }
    }

    /** Very small implementation of IConceptDefinitionComponentAccessor that mirrors the
     * underlying FHIR component. */
    private static class DummyConceptDefinitionComponentAccessor implements IConceptDefinitionComponentAccessor {

        private final CodeSystem.ConceptDefinitionComponent component;

        DummyConceptDefinitionComponentAccessor(CodeSystem.ConceptDefinitionComponent component) {
            this.component = component;
        }

        @Override
        public Optional<String> getDisplay() {
            return component.hasDisplay() ? Optional.of(component.getDisplay()) : Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return component.hasCode() ? Optional.of(component.getCode()) : Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            // Property handling is out of scope for these tests – return an empty list.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // Child concepts are out of scope – return an empty list.
            return ImmutableList.of();
        }
    }

    /* ----------------------------------------------------------------------
     * Public methods of CodeSystemAccessorR5 (extracted)
     *
     *  public CodeSystemAccessorR5(IAccessorCache cache, CodeSystem codeSystem)
     *  public Optional<String> getName()
     *  public Optional<String> getUrl()
     *  public Optional<String> getDescription()
     *  public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
     * ---------------------------------------------------------------------- */

    private final IAccessorCache cache = new SimpleAccessorCache();

    /* --------------------------- Basic functionality --------------------------- */

    @Test
    public void testGetName_present() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertTrue("Name should be present", accessor.getName().isPresent());
        assertEquals("TestName", accessor.getName().get());
    }

    @Test
    public void testGetName_absent() {
        CodeSystem cs = new CodeSystem(); // no name set

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertTrue(accessor.getUrl().isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", accessor.getUrl().get());
    }

    @Test
    public void testGetUrl_absent() {
        CodeSystem cs = new CodeSystem(); // url not set

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test code system");

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertTrue(accessor.getDescription().isPresent());
        assertEquals("A test code system", accessor.getDescription().get());
    }

    @Test
    public void testGetDescription_absent() {
        CodeSystem cs = new CodeSystem(); // description not set

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        assertFalse(accessor.getDescription().isPresent());
    }

    /* --------------------------- Edge‑case & collection tests --------------------------- */

    @Test
    public void testGetConcept_emptyList() {
        CodeSystem cs = new CodeSystem(); // no concepts added

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, is(empty()));
    }

    @Test
    public void testGetConcept_multipleElements() {
        CodeSystem cs = new CodeSystem();

        // First concept with both code and display
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept()
                .setCode("code1")
                .setDisplay("Display One");

        // Second concept with only code
        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept()
                .setCode("code2");

        // Third concept with neither code nor display (edge case)
        CodeSystem.ConceptDefinitionComponent c3 = cs.addConcept(); // empty component

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        // Verify list size
        assertThat(result, hasSize(3));

        // Verify first element
        IConceptDefinitionComponentAccessor a1 = result.get(0);
        assertTrue(a1.getCode().isPresent());
        assertEquals("code1", a1.getCode().get());
        assertTrue(a1.getDisplay().isPresent());
        assertEquals("Display One", a1.getDisplay().get());

        // Verify second element
        IConceptDefinitionComponentAccessor a2 = result.get(1);
        assertTrue(a2.getCode().isPresent());
        assertEquals("code2", a2.getCode().get());
        assertFalse(a2.getDisplay().isPresent());

        // Verify third element – both optionals empty
        IConceptDefinitionComponentAccessor a3 = result.get(2);
        assertFalse(a3.getCode().isPresent());
        assertFalse(a3.getDisplay().isPresent());
    }

    /* --------------------------- Constructor edge cases --------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        // The super‑constructor does not explicitly guard against null,
        // but a NullPointerException is expected when the cache is used later.
        new CodeSystemAccessorR5(null, new CodeSystem());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCodeSystem_throwsNPE() {
        new CodeSystemAccessorR5(cache, null);
    }
}

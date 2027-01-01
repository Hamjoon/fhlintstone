package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR4Test {

    /* -------------------------------------------------------------
     *  Helper classes – simple concrete implementations of the
     *  library interfaces that are needed for the tests.
     * ------------------------------------------------------------- */

    /** Minimal stub for {@link IBackboneElementAccessor}. */
    private static class StubBackboneElementAccessor implements IBackboneElementAccessor {
        // No methods to implement for the purpose of these tests.
    }

    /** Stub accessor for {@link ConceptDefinitionComponent}. */
    private static class StubConceptDefinitionAccessor extends StubBackboneElementAccessor
            implements IConceptDefinitionComponentAccessor {

        private final ConceptDefinitionComponent component;

        StubConceptDefinitionAccessor(ConceptDefinitionComponent component) {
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
            // For simplicity, return an empty list – property handling is not under test.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // Return empty – child‑concept handling is not under test.
            return ImmutableList.of();
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that creates a
     * {@link StubConceptDefinitionAccessor} for every {@link ConceptDefinitionComponent}
     * request and records how many times it has been invoked.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        private int conceptAccessorCalls = 0;

        int getConceptAccessorCalls() {
            return conceptAccessorCalls;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class
                    && modelObject instanceof ConceptDefinitionComponent) {
                conceptAccessorCalls++;
                return (T) new StubConceptDefinitionAccessor((ConceptDefinitionComponent) modelObject);
            }
            // For any other type we simply return null – the class under test never asks for them.
            return null;
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public method signatures of CodeSystemAccessorR4
     * ------------------------------------------------------------- */
    //    public CodeSystemAccessorR4(IAccessorCache cache, CodeSystem codeSystem)
    //    public Optional<String> getName()
    //    public Optional<String> getUrl()
    //    public Optional<String> getDescription()
    //    public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()

    /* -------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void constructor_NullCache_throwsNullPointerException() {
        CodeSystem cs = new CodeSystem();
        try {
            new CodeSystemAccessorR4(null, cs);
            fail("Expected NullPointerException when cache is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void constructor_NullCodeSystem_throwsNullPointerException() {
        IAccessorCache cache = new RecordingAccessorCache();
        try {
            new CodeSystemAccessorR4(cache, null);
            fail("Expected NullPointerException when codeSystem is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getName_whenNameIsSet_returnsOptionalWithValue() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestCodeSystem");
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals("TestCodeSystem", name.get());
    }

    @Test
    public void getName_whenNameIsNotSet_returnsEmptyOptional() {
        CodeSystem cs = new CodeSystem(); // name not set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void getUrl_whenUrlIsSet_returnsOptionalWithValue() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void getUrl_whenUrlIsNotSet_returnsEmptyOptional() {
        CodeSystem cs = new CodeSystem(); // url not set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void getDescription_whenDescriptionIsSet_returnsOptionalWithValue() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test description");
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void getDescription_whenDescriptionIsNotSet_returnsEmptyOptional() {
        CodeSystem cs = new CodeSystem(); // description not set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void getConcept_whenNoConcepts_returnsEmptyList() {
        CodeSystem cs = new CodeSystem(); // no concepts added
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, is(empty()));
        assertEquals(0, cache.getConceptAccessorCalls());
    }

    @Test
    public void getConcept_whenMultipleConcepts_returnsCorrespondingAccessors() {
        CodeSystem cs = new CodeSystem();
        ConceptDefinitionComponent c1 = cs.addConcept()
                .setCode("A")
                .setDisplay("Alpha");
        ConceptDefinitionComponent c2 = cs.addConcept()
                .setCode("B")
                .setDisplay("Beta");
        ConceptDefinitionComponent c3 = cs.addConcept()
                .setCode("C")
                .setDisplay("Gamma");

        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // Verify size and order
        assertThat(concepts, hasSize(3));
        assertEquals("A", concepts.get(0).getCode().orElse(null));
        assertEquals("B", concepts.get(1).getCode().orElse(null));
        assertEquals("C", concepts.get(2).getCode().orElse(null));

        // Ensure the cache was consulted once per concept
        assertEquals(3, cache.getConceptAccessorCalls());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case tests (empty strings, duplicate concepts, etc.)
     * ------------------------------------------------------------- */

    @Test
    public void getName_whenNameIsEmptyString_returnsOptionalPresentWithEmptyString() {
        CodeSystem cs = new CodeSystem();
        cs.setName(""); // empty but set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void getUrl_whenUrlIsEmptyString_returnsOptionalPresentWithEmptyString() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl(""); // empty but set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void getDescription_whenDescriptionIsEmptyString_returnsOptionalPresentWithEmptyString() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription(""); // empty but set
        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("", desc.get());
    }

    @Test
    public void getConcept_withDuplicateCodes_returnsAllAccessors() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept().setCode("dup").setDisplay("First");
        cs.addConcept().setCode("dup").setDisplay("Second"); // duplicate code allowed by FHIR

        RecordingAccessorCache cache = new RecordingAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertThat(concepts.get(0).getCode().orElse(""), is("dup"));
        assertThat(concepts.get(1).getCode().orElse(""), is("dup"));
        assertEquals(2, cache.getConceptAccessorCalls());
    }

    /* -------------------------------------------------------------
     *  4.  Exception / defensive‑programming tests
     * ------------------------------------------------------------- */

    @Test
    public void getConcept_whenCacheReturnsNull_throwsNullPointerException() {
        // Cache that deliberately returns null for the accessor – this mimics a mis‑behaving cache.
        IAccessorCache badCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // return null on purpose
            }
        };

        CodeSystem cs = new CodeSystem();
        cs.addConcept().setCode("X"); // at least one concept

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(badCache, cs);
        try {
            accessor.getConcept();
            fail("Expected NullPointerException because cache returned null accessor");
        } catch (NullPointerException expected) {
            // Expected – the stream collector cannot handle null elements.
        }
    }
}

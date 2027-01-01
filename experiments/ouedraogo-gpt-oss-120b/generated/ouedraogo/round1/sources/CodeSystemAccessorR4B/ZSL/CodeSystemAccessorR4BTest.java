package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class CodeSystemAccessorR4BTest {

    /**
     * Minimal stub implementation of {@link IConceptDefinitionComponentAccessor}.
     * It simply wraps a {@link CodeSystem.ConceptDefinitionComponent} and returns
     * empty optionals / lists for all other methods – enough for the tests that
     * only verify that the accessor is returned by the cache.
     */
    private static class DummyConceptAccessor implements IConceptDefinitionComponentAccessor {

        private final CodeSystem.ConceptDefinitionComponent component;

        DummyConceptAccessor(CodeSystem.ConceptDefinitionComponent component) {
            this.component = component;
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

    /**
     * Very small {@link IAccessorCache} implementation that returns a
     * {@link DummyConceptAccessor} for every {@link CodeSystem.ConceptDefinitionComponent}
     * it sees. All other calls return {@code null} because they are not exercised
     * by the current test suite.
     */
    private static class TestAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> cache = new ConcurrentHashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests.
            return cache.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof CodeSystem.ConceptDefinitionComponent &&
                accessorType.isAssignableFrom(IConceptDefinitionComponentAccessor.class)) {
                // Return (or create) a DummyConceptAccessor for the component.
                return (T) cache.computeIfAbsent(modelObject,
                        o -> new DummyConceptAccessor((CodeSystem.ConceptDefinitionComponent) o));
            }
            // For any other type we simply return null – the test never asks for it.
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Helper to build a CodeSystem with optional fields.
    // -------------------------------------------------------------------------
    private CodeSystem createCodeSystem(boolean withName,
                                        boolean withUrl,
                                        boolean withDescription,
                                        int conceptCount) {
        CodeSystem cs = new CodeSystem();
        if (withName) {
            cs.setName("TestCodeSystem");
        }
        if (withUrl) {
            cs.setUrl("http://example.org/fhir/CodeSystem/Test");
        }
        if (withDescription) {
            cs.setDescription("A test CodeSystem used for unit testing.");
        }
        for (int i = 1; i <= conceptCount; i++) {
            CodeSystem.ConceptDefinitionComponent concept = cs.addConcept();
            concept.setCode("code" + i);
            concept.setDisplay("Display " + i);
        }
        return cs;
    }

    // -------------------------------------------------------------------------
    // Tests for getName()
    // -------------------------------------------------------------------------
    @Test
    public void getName_returnsNameWhenPresent() {
        CodeSystem cs = createCodeSystem(true, false, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestCodeSystem", result.get());
    }

    @Test
    public void getName_returnsEmptyWhenAbsent() {
        CodeSystem cs = createCodeSystem(false, false, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getName();

        assertFalse("Name should be absent", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getUrl()
    // -------------------------------------------------------------------------
    @Test
    public void getUrl_returnsUrlWhenPresent() {
        CodeSystem cs = createCodeSystem(false, true, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/Test", result.get());
    }

    @Test
    public void getUrl_returnsEmptyWhenAbsent() {
        CodeSystem cs = createCodeSystem(false, false, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getDescription()
    // -------------------------------------------------------------------------
    @Test
    public void getDescription_returnsDescriptionWhenPresent() {
        CodeSystem cs = createCodeSystem(false, false, true, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A test CodeSystem used for unit testing.", result.get());
    }

    @Test
    public void getDescription_returnsEmptyWhenAbsent() {
        CodeSystem cs = createCodeSystem(false, false, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getConcept()
    // -------------------------------------------------------------------------
    @Test
    public void getConcept_returnsAccessorsForAllConceptsInOrder() {
        final int conceptCount = 3;
        CodeSystem cs = createCodeSystem(false, false, false, conceptCount);
        TestAccessorCache cache = new TestAccessorCache();

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // Verify size matches the number of concept definitions added.
        assertThat(concepts, hasSize(conceptCount));

        // Verify that each returned accessor is our DummyConceptAccessor and that
        // it wraps the exact component from the CodeSystem (order is preserved).
        for (int i = 0; i < conceptCount; i++) {
            IConceptDefinitionComponentAccessor acc = concepts.get(i);
            assertThat(acc, instanceOf(DummyConceptAccessor.class));

            // The underlying component should have the expected code.
            CodeSystem.ConceptDefinitionComponent originalComponent = cs.getConcept().get(i);
            DummyConceptAccessor dummy = (DummyConceptAccessor) acc;
            assertSame("Accessor should wrap the original component", originalComponent, dummy.component);
            assertEquals("code" + (i + 1), originalComponent.getCode());
        }
    }

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        CodeSystem cs = createCodeSystem(false, false, false, 0);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new TestAccessorCache(), cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, is(empty()));
    }
}

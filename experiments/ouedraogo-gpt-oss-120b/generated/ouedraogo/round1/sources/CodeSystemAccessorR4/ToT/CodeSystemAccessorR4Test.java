package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CodeSystemAccessorR4}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Typical values for {@code name}, {@code url} and {@code description}.</li>
 *   <li>Edge cases where those elements are absent.</li>
 *   <li>Concept handling – empty list, single element, multiple elements.</li>
 *   <li>Immutability of the returned {@link ImmutableList}.</li>
 *   <li>Correct interaction with {@link IAccessorCache} (no mocking, a tiny concrete
 *       implementation is used).</li>
 * </ul>
 *
 * <p>Only public APIs listed in the prompt are used; no external mocking frameworks
 * are employed for library interfaces.
 */
public class CodeSystemAccessorR4Test {

    /**
     * Minimal concrete implementation of {@link IConceptDefinitionComponentAccessor}
     * used only for the purpose of the {@code getConcept()} tests.
     */
    private static class StubConceptAccessor implements IConceptDefinitionComponentAccessor {

        private final CodeSystem.ConceptDefinitionComponent component;

        StubConceptAccessor(CodeSystem.ConceptDefinitionComponent component) {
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
            // Not needed for these tests – return empty immutable list.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // Not needed for these tests – return empty immutable list.
            return ImmutableList.of();
        }

        // The following methods come from the super‑interfaces of IConceptDefinitionComponentAccessor.
        // They are not used in the current test suite, so we provide trivial implementations.

        @Override
        public Optional<String> getId() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "StubConceptAccessor{" + component.getCode() + '}';
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that returns a {@link StubConceptAccessor}
     * for every {@link CodeSystem.ConceptDefinitionComponent} it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> map = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // For the tests we only ever request IConceptDefinitionComponentAccessor.
            if (accessorType == IConceptDefinitionComponentAccessor.class
                    && modelObject instanceof CodeSystem.ConceptDefinitionComponent) {
                return (T) map.computeIfAbsent(modelObject,
                        key -> new StubConceptAccessor((CodeSystem.ConceptDefinitionComponent) key));
            }
            throw new IllegalArgumentException("Unsupported accessor request for type: " + accessorType);
        }
    }

    /** Helper to create a {@link CodeSystemAccessorR4} with a fresh cache. */
    private CodeSystemAccessorR4 createAccessor(CodeSystem cs) {
        return new CodeSystemAccessorR4(new SimpleAccessorCache(), cs);
    }

    /* ---------------------------------------------------------------------- */
    /*                           getName() tests                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getName_returnsOptionalWhenNameIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestCodeSystem");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestCodeSystem", name.get());
    }

    @Test
    public void getName_returnsEmptyOptionalWhenNameIsMissing() {
        CodeSystem cs = new CodeSystem(); // no name set

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*                           getUrl() tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getUrl_returnsOptionalWhenUrlIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void getUrl_returnsEmptyOptionalWhenUrlIsMissing() {
        CodeSystem cs = new CodeSystem(); // url not set

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        assertFalse(accessor.getUrl().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*                       getDescription() tests                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDescription_returnsOptionalWhenDescriptionIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A sample code system for unit testing.");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A sample code system for unit testing.", desc.get());
    }

    @Test
    public void getDescription_returnsEmptyOptionalWhenMissing() {
        CodeSystem cs = new CodeSystem(); // description not set

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        assertFalse(accessor.getDescription().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*                         getConcept() tests                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        CodeSystem cs = new CodeSystem(); // no concepts added

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, is(empty()));
    }

    @Test
    public void getConcept_returnsOneAccessorPerConceptComponent() {
        CodeSystem cs = new CodeSystem();

        // create three concept components
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept()
                .setCode("A")
                .setDisplay("Alpha");
        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept()
                .setCode("B")
                .setDisplay("Beta");
        CodeSystem.ConceptDefinitionComponent c3 = cs.addConcept()
                .setCode("C")
                .setDisplay("Gamma");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        // Verify size
        assertThat(result, hasSize(3));

        // Verify each accessor wraps the corresponding component (by code)
        assertThat(result.stream()
                .map(IConceptDefinitionComponentAccessor::getCode)
                .map(Optional::orElse), containsInAnyOrder("A", "B", "C"));
    }

    @Test
    public void getConcept_returnsImmutableList() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept().setCode("X");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // The returned list must be immutable – attempts to modify should throw.
        try {
            concepts.add(null);
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // success
        }
    }

    /* ---------------------------------------------------------------------- */
    /*               Integration test of all getters together                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void allGettersWorkTogetherOnFullyPopulatedCodeSystem() {
        CodeSystem cs = new CodeSystem();
        cs.setName("FullCS")
                .setUrl("http://example.org/FullCS")
                .setDescription("Fully populated CodeSystem for integration test.");

        // Add two concepts
        cs.addConcept().setCode("C1").setDisplay("Concept1");
        cs.addConcept().setCode("C2").setDisplay("Concept2");

        CodeSystemAccessorR4 accessor = createAccessor(cs);

        // name
        assertThat(accessor.getName(), is(Optional.of("FullCS")));

        // url
        assertThat(accessor.getUrl(), is(Optional.of("http://example.org/FullCS")));

        // description
        assertThat(accessor.getDescription(),
                is(Optional.of("Fully populated CodeSystem for integration test.")));

        // concepts
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, hasSize(2));
        assertThat(concepts.stream()
                .map(IConceptDefinitionComponentAccessor::getCode)
                .map(Optional::orElse), containsInAnyOrder("C1", "C2"));
    }
}

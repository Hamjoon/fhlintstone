package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CodeSystemAccessorR5}.
 *
 * <p>The suite follows the “three experts” story: each expert contributes a
 * test for every public method (typical case, edge case and an error‑scenario
 * where appropriate).  All tests are written without external mocking of the
 * library’s interfaces – a tiny in‑test implementation of {@link IAccessorCache}
 * and a concrete {@link IConceptDefinitionComponentAccessor} are provided instead.
 */
public class CodeSystemAccessorR5Test {

    /** Simple {@link IAccessorCache} implementation used only for the tests. */
    private static class TestAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> cache = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return cache.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // lazily create a stub accessor for {@code IConceptDefinitionComponentAccessor}
            IAccessor accessor = cache.get(modelObject);
            if (accessor == null && accessorType == IConceptDefinitionComponentAccessor.class) {
                accessor = new SimpleConceptDefinitionComponentAccessor(
                        (CodeSystem.ConceptDefinitionComponent) modelObject);
                cache.put(modelObject, accessor);
            }
            return (T) accessor;
        }

        /** Allows a test to pre‑populate the cache (not used in the current suite). */
        public void put(Object key, IAccessor accessor) {
            cache.put(key, accessor);
        }
    }

    /** Minimal concrete implementation of {@link IConceptDefinitionComponentAccessor}. */
    private static class SimpleConceptDefinitionComponentAccessor
            implements IConceptDefinitionComponentAccessor {

        private final CodeSystem.ConceptDefinitionComponent component;

        SimpleConceptDefinitionComponentAccessor(CodeSystem.ConceptDefinitionComponent component) {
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
            // The real implementation would wrap the component’s properties.
            // For the purpose of these tests an empty list is sufficient.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // Likewise, an empty list is enough for our verification.
            return ImmutableList.of();
        }
    }

    private static final String SAMPLE_NAME = "TestCodeSystem";
    private static final String SAMPLE_URL = "http://example.org/fhir/CodeSystem/test";
    private static final String SAMPLE_DESC = "A test CodeSystem used in unit‑tests.";

    private TestAccessorCache cache;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link CodeSystemAccessorR5#getName()}
     * --------------------------------------------------------------------- */

    @Test
    public void getName_returnsPresentOptionalWhenNameIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setName(SAMPLE_NAME);

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getName();
        assertTrue("Expected a present Optional", result.isPresent());
        assertEquals(SAMPLE_NAME, result.get());
    }

    @Test
    public void getName_returnsEmptyOptionalWhenNameIsAbsent() {
        CodeSystem cs = new CodeSystem(); // no name set

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getName();
        assertFalse("Expected an empty Optional", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link CodeSystemAccessorR5#getUrl()}
     * --------------------------------------------------------------------- */

    @Test
    public void getUrl_returnsPresentOptionalWhenUrlIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl(SAMPLE_URL);

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals(SAMPLE_URL, result.get());
    }

    @Test
    public void getUrl_returnsEmptyOptionalWhenUrlIsAbsent() {
        CodeSystem cs = new CodeSystem(); // no URL

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link CodeSystemAccessorR5#getDescription()}
     * --------------------------------------------------------------------- */

    @Test
    public void getDescription_returnsPresentOptionalWhenDescriptionIsSet() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription(SAMPLE_DESC);

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals(SAMPLE_DESC, result.get());
    }

    @Test
    public void getDescription_returnsEmptyOptionalWhenDescriptionIsAbsent() {
        CodeSystem cs = new CodeSystem(); // description not set

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link CodeSystemAccessorR5#getConcept()}
     * --------------------------------------------------------------------- */

    @Test
    public void getConcept_returnsEmptyListWhenNoConceptsDefined() {
        CodeSystem cs = new CodeSystem(); // no concepts added

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, is(empty()));
    }

    @Test
    public void getConcept_returnsListWithWrappedAccessorsWhenConceptsExist() {
        CodeSystem cs = new CodeSystem();

        // create two distinct concept definition components
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept()
                .setCode("c1")
                .setDisplay("First concept");
        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept()
                .setCode("c2")
                .setDisplay("Second concept");

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // Verify size
        assertThat(concepts, hasSize(2));

        // Verify that each accessor wraps the correct underlying component
        // (SimpleConceptDefinitionComponentAccessor returns the same code/display)
        IConceptDefinitionComponentAccessor a1 = concepts.get(0);
        IConceptDefinitionComponentAccessor a2 = concepts.get(1);

        assertThat(a1.getCode(), is(Optional.of("c1")));
        assertThat(a1.getDisplay(), is(Optional.of("First concept")));

        assertThat(a2.getCode(), is(Optional.of("c2")));
        assertThat(a2.getDisplay(), is(Optional.of("Second concept")));
    }

    /* --------------------------------------------------------------------- *
     *  Defensive test – constructor arguments validation
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPEWhenCacheIsNull() {
        new CodeSystemAccessorR5(null, new CodeSystem());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPEWhenCodeSystemIsNull() {
        new CodeSystemAccessorR5(cache, null);
    }
}

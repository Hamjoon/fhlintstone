package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetComposeComponentAccessorR4BTest {

    /**
     * Minimal {@link IAccessorCache} implementation used only for the tests.
     * It knows how to create a {@link IConceptSetComponentAccessor} for a
     * {@link ValueSet.ConceptSetComponent}. All other {@code getAccessor}
     * calls return {@code null} because the class under test never invokes them.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class && modelObject instanceof ValueSet.ConceptSetComponent) {
                return (T) new TestConceptSetComponentAccessor(this,
                        (ValueSet.ConceptSetComponent) modelObject);
            }
            // not needed for the current test suite
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite
            return null;
        }
    }

    /**
     * Simple concrete implementation of {@link IConceptSetComponentAccessor}
     * that delegates to the wrapped {@link ValueSet.ConceptSetComponent}
     * for the {@code getSystem()} method and returns empty immutable lists for
     * the other accessor methods.  This is sufficient to verify that the
     * {@code ValueSetComposeComponentAccessorR4B} correctly forwards the
     * underlying FHIR objects through the cache.
     */
    private static class TestConceptSetComponentAccessor
            extends BackboneElementAccessorR4B implements IConceptSetComponentAccessor {

        private final ValueSet.ConceptSetComponent delegate;

        TestConceptSetComponentAccessor(IAccessorCache cache,
                                         ValueSet.ConceptSetComponent delegate) {
            super(cache, delegate);
            this.delegate = delegate;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.ofNullable(delegate.getSystem());
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            // For the purpose of these tests we do not need real CanonicalType accessors.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
        }
    }

    @Test
    public void testGetIncludeSingleElement() {
        // Arrange
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSet valueSet = new ValueSet();
        ValueSetComposeComponent compose = valueSet.getCompose();

        // Create a single include component with a distinct system URI.
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://example.org/system");
        compose.addInclude(include);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert
        assertNotNull("Include list must not be null", includes);
        assertEquals("Include list should contain exactly one element", 1, includes.size());

        IConceptSetComponentAccessor includeAccessor = includes.get(0);
        assertNotNull("Returned accessor must not be null", includeAccessor);
        assertTrue("Returned accessor must be instance of IConceptSetComponentAccessor",
                includeAccessor instanceof IConceptSetComponentAccessor);

        // Verify that the system value is correctly propagated.
        assertEquals("System URI should match the one set on the underlying component",
                "http://example.org/system", includeAccessor.getSystem().orElse(null));
    }

    @Test
    public void testGetExcludeMultipleElements() {
        // Arrange
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSet valueSet = new ValueSet();
        ValueSetComposeComponent compose = valueSet.getCompose();

        // First exclude component
        ValueSet.ConceptSetComponent exclude1 = new ValueSet.ConceptSetComponent();
        exclude1.setSystem("urn:system:one");
        compose.addExclude(exclude1);

        // Second exclude component
        ValueSet.ConceptSetComponent exclude2 = new ValueSet.ConceptSetComponent();
        exclude2.setSystem("urn:system:two");
        compose.addExclude(exclude2);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert
        assertNotNull("Exclude list must not be null", excludes);
        assertEquals("Exclude list should contain exactly two elements", 2, excludes.size());

        // Verify ordering is preserved (stream order -> list order)
        IConceptSetComponentAccessor first = excludes.get(0);
        IConceptSetComponentAccessor second = excludes.get(1);

        assertEquals("First exclude system mismatch",
                "urn:system:one", first.getSystem().orElse(null));
        assertEquals("Second exclude system mismatch",
                "urn:system:two", second.getSystem().orElse(null));
    }

    @Test
    public void testEmptyIncludeAndExclude() {
        // Arrange: a compose component with no includes or excludes
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSet valueSet = new ValueSet();
        ValueSetComposeComponent compose = valueSet.getCompose(); // empty by default

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert
        assertNotNull("Include list must not be null even when empty", includes);
        assertNotNull("Exclude list must not be null even when empty", excludes);
        assertTrue("Include list should be empty", includes.isEmpty());
        assertTrue("Exclude list should be empty", excludes.isEmpty());
    }
}

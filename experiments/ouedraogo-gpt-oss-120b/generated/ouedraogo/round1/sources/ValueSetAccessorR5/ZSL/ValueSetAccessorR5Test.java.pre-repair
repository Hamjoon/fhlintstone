package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ValueSetAccessorR5}.
 *
 * The tests use a lightweight concrete implementation of {@link IAccessorCache}
 * and a dummy {@link IValueSetComposeComponentAccessor} so that no external
 * mocking frameworks are required for the library interfaces.
 */
public class ValueSetAccessorR5Test {

    /** Simple {@link IAccessorCache} implementation used in the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof ValueSet.ComposeComponent && accessorType == IValueSetComposeComponentAccessor.class) {
                return (T) new DummyComposeAccessor((ValueSet.ComposeComponent) modelObject);
            }
            // For any other request we return null – the accessor under test never asks for those.
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by ValueSetAccessorR5; return null to satisfy the interface.
            return null;
        }
    }

    /** Minimal dummy implementation of {@link IValueSetComposeComponentAccessor}. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {

        private final ValueSet.ComposeComponent compose;

        DummyComposeAccessor(ValueSet.ComposeComponent compose) {
            this.compose = compose;
        }

        @Override
        public ImmutableList<de.fhlintstone.accessors.model.IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<de.fhlintstone.accessors.model.IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }

        // The remaining methods come from the super‑interfaces (IBackboneElementAccessor, IAccessor, etc.).
        // They are not required for the behaviour under test, so we provide no‑op implementations.

        @Override
        public java.util.Optional<String> getId() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getExtension() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getModifierExtension() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getFhirVersion() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getUrl() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getVersion() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getName() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getTitle() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getStatus() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getExperimental() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getDate() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getPublisher() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getContact() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getDescription() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getPurpose() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getCopyright() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getKind() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getCodeSystem() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getValueSet() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getVersionAlgorithm() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getParameter() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getMapping() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getExtensionUrl() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Optional<String> getModifierExtensionUrl() {
            return java.util.Optional.empty();
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /** Helper to create a fresh {@link ValueSet} with the supplied fields. */
    private ValueSet createValueSet(String name, String url, String description, boolean withCompose) {
        ValueSet vs = new ValueSet();
        if (name != null) {
            vs.setName(name);
        }
        if (url != null) {
            vs.setUrl(url);
        }
        if (description != null) {
            vs.setDescription(description);
        }
        if (withCompose) {
            vs.setCompose(new ValueSet.ComposeComponent());
        }
        return vs;
    }

    @Test
    public void testGetName_whenNameIsPresent_returnsOptionalWithValue() {
        ValueSet vs = createValueSet("TestName", null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void testGetName_whenNameIsAbsent_returnsEmptyOptional() {
        ValueSet vs = createValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getName();

        assertFalse("Name should be empty", result.isPresent());
    }

    @Test
    public void testGetUrl_whenUrlIsPresent_returnsOptionalWithValue() {
        ValueSet vs = createValueSet(null, "http://example.org/ValueSet", null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/ValueSet", result.get());
    }

    @Test
    public void testGetUrl_whenUrlIsAbsent_returnsEmptyOptional() {
        ValueSet vs = createValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDescription_whenDescriptionIsPresent_returnsOptionalWithValue() {
        ValueSet vs = createValueSet(null, null, "A sample description", false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A sample description", result.get());
    }

    @Test
    public void testGetDescription_whenDescriptionIsAbsent_returnsEmptyOptional() {
        ValueSet vs = createValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCompose_whenComposeIsPresent_returnsAccessorFromCache() {
        ValueSet vs = createValueSet(null, null, null, true);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue("Compose accessor should be present", result.isPresent());
        // Verify that the returned accessor is the dummy one created by the cache.
        assertTrue("Returned accessor should be instance of DummyComposeAccessor",
                result.get() instanceof DummyComposeAccessor);
    }

    @Test
    public void testGetCompose_whenComposeIsAbsent_returnsEmptyOptional() {
        ValueSet vs = createValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse("Compose accessor should be empty", result.isPresent());
    }

    @Test
    public void testAllOptionalMethodsTogether() {
        ValueSet vs = createValueSet("FullName", "http://example.org/full", "Full description", true);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        assertEquals(Optional.of("FullName"), accessor.getName());
        assertEquals(Optional.of("http://example.org/full"), accessor.getUrl());
        assertEquals(Optional.of("Full description"), accessor.getDescription());

        Optional<IValueSetComposeComponentAccessor> composeOpt = accessor.getCompose();
        assertTrue(composeOpt.isPresent());
        assertTrue(composeOpt.get() instanceof DummyComposeAccessor);
    }
}

package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR4BTest {

    /**
     * Simple {@link IAccessorCache} implementation used only for the tests.
     * It creates a {@link SimpleCanonicalAccessor} for every {@link CanonicalType}
     * that is requested.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new SimpleCanonicalAccessor((CanonicalType) modelObject);
            }
            // not needed for the current test suite
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by the code under test
            return null;
        }
    }

    /**
     * Minimal concrete implementation of {@link ICanonicalTypeAccessor}.
     * It simply wraps a {@link CanonicalType} and exposes its string value.
     */
    private static class SimpleCanonicalAccessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        SimpleCanonicalAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        // The {@link IUriTypeAccessor} super‑interface does not define any
        // additional abstract methods that are required for this test.
        // If later versions add methods, they can be safely ignored here
        // because the test suite only uses {@link #getValue()}.
    }

    /*** Tests for {@link ElementTypeRefComponentAccessorR4B#getCode()} ***/

    @Test
    public void getCode_returnsPresentOptionalWhenCodeIsSet() {
        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("Patient");
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("Patient", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsNotSet() {
        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // no code set
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    /*** Tests for {@link ElementTypeRefComponentAccessorR4B#getProfile()} ***/

    @Test
    public void getProfile_returnsEmptyListWhenNoProfiles() {
        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // no profiles added
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertThat(profiles, is(empty()));
    }

    @Test
    public void getProfile_returnsWrappedAccessorsForEachProfile() {
        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        CanonicalType profile1 = new CanonicalType("http://example.org/fhir/StructureDefinition/ProfileA");
        CanonicalType profile2 = new CanonicalType("http://example.org/fhir/StructureDefinition/ProfileB");
        typeRef.addProfile(profile1);
        typeRef.addProfile(profile2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // Assert
        assertThat(result, hasSize(2));

        // Verify that each accessor returns the original canonical string value
        assertThat(result.get(0).getValue().orElse(""), is(equalTo("http://example.org/fhir/StructureDefinition/ProfileA")));
        assertThat(result.get(1).getValue().orElse(""), is(equalTo("http://example.org/fhir/StructureDefinition/ProfileB")));
    }

    @Test
    public void getProfile_usesCacheToCreateAccessors() {
        // This test ensures that the cache's getAccessor method is actually
        // invoked for each profile element. We achieve this by using a cache
        // implementation that records the objects it receives.

        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        CanonicalType profile = new CanonicalType("http://example.org/fhir/StructureDefinition/Recorded");
        typeRef.addProfile(profile);

        RecordingAccessorCache cache = new RecordingAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // Assert
        assertThat(result, hasSize(1));
        assertThat(cache.recordedObjects, contains(profile));
    }

    /**
     * Cache that records every model object it receives via
     * {@link #getAccessor(Object, Class)}.
     */
    private static class RecordingAccessorCache implements IAccessorCache {

        final java.util.List<Object> recordedObjects = new java.util.ArrayList<>();

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            recordedObjects.add(modelObject);
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new SimpleCanonicalAccessor((CanonicalType) modelObject);
            }
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            return null;
        }
    }
}

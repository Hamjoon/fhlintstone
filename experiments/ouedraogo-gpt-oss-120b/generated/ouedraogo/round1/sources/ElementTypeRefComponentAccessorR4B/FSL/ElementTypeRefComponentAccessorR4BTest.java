package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4BTest {

    /**
     * Minimal {@link IAccessorCache} implementation used only for the
     * {@link ElementTypeRefComponentAccessorR4B} tests. It creates a simple
     * {@link ICanonicalTypeAccessor} for {@link CanonicalType} instances.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new SimpleCanonicalTypeAccessor((CanonicalType) modelObject);
            }
            // For the purpose of these tests we never request any other accessor type.
            throw new IllegalArgumentException("Unsupported accessor request: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Very small {@link ICanonicalTypeAccessor} implementation that simply
     * returns the string value stored in the wrapped {@link CanonicalType}.
     */
    private static class SimpleCanonicalTypeAccessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        SimpleCanonicalTypeAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        // The {@link IUriTypeAccessor} super‑interface does not define any additional
        // methods required for the tests, so we leave them unimplemented.
    }

    @Test
    public void testGetCode_present() {
        // Arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("Observation"); // set a non‑null code
        IAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        Optional<String> code = accessor.getCode();

        // Assert
        assertTrue("Code should be present", code.isPresent());
        assertEquals("Observation", code.get());
    }

    @Test
    public void testGetCode_absent() {
        // Arrange – do not set a code (defaults to null)
        TypeRefComponent typeRef = new TypeRefComponent();
        IAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        Optional<String> code = accessor.getCode();

        // Assert
        assertFalse("Code should be absent when not set", code.isPresent());
    }

    @Test
    public void testGetProfile_empty() {
        // Arrange – no profiles added
        TypeRefComponent typeRef = new TypeRefComponent();
        IAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertNotNull(profiles);
        assertTrue("Profile list should be empty", profiles.isEmpty());
    }

    @Test
    public void testGetProfile_multiple() {
        // Arrange – add two canonical profiles
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile("http://hl7.org/fhir/StructureDefinition/Observation");
        typeRef.addProfile("http://hl7.org/fhir/StructureDefinition/QuestionnaireResponse");

        IAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertNotNull(profiles);
        assertEquals("Should contain exactly two profiles", 2, profiles.size());

        // Verify the values returned by the accessors
        assertEquals("http://hl7.org/fhir/StructureDefinition/Observation",
                profiles.get(0).getValue().orElse(null));
        assertEquals("http://hl7.org/fhir/StructureDefinition/QuestionnaireResponse",
                profiles.get(1).getValue().orElse(null));
    }

    @Test
    public void testGetProfile_reflectsChangesAfterConstruction() {
        // Arrange – start with a single profile
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile("http://example.org/First");

        IAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRef);

        // Act – add another profile after the accessor has been created
        typeRef.addProfile("http://example.org/Second");
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert – the accessor sees the newly added profile because it reads the
        // underlying component each time getProfile() is called.
        assertEquals(2, profiles.size());
        assertEquals("http://example.org/First", profiles.get(0).getValue().orElse(null));
        assertEquals("http://example.org/Second", profiles.get(1).getValue().orElse(null));
    }
}

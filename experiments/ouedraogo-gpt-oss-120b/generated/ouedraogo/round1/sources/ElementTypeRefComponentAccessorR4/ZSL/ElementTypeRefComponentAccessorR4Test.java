package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR4Test {

    /**
     * Simple {@link ICanonicalTypeAccessor} implementation used by the test cache.
     */
    private static class TestCanonicalTypeAccessor implements ICanonicalTypeAccessor {

        private final String value;

        TestCanonicalTypeAccessor(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }

        // The parent interface {@link IUriTypeAccessor} does not declare any methods that are
        // required for these tests, therefore no further implementation is needed.
    }

    /**
     * Minimal {@link IAccessorCache} implementation that knows how to create a
     * {@link TestCanonicalTypeAccessor} for {@link CanonicalType} objects.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class) {
                if (modelObject instanceof CanonicalType) {
                    CanonicalType ct = (CanonicalType) modelObject;
                    // CanonicalType#getValue returns the underlying string representation.
                    String val = ct.getValue();
                    return (T) new TestCanonicalTypeAccessor(val);
                }
                throw new IllegalArgumentException("Unsupported model object for ICanonicalTypeAccessor: " + modelObject);
            }
            // Fallback – not needed for the current test suite.
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            throw new UnsupportedOperationException("Not required for this test");
        }
    }

    /** Helper to build the accessor under test with a fresh cache instance. */
    private ElementTypeRefComponentAccessorR4 buildAccessor(TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR4(new SimpleAccessorCache(), component);
    }

    @Test
    public void testGetCodeWhenPresent() {
        // Arrange
        TypeRefComponent component = new TypeRefComponent();
        component.setCode("Observation"); // hasCode will be true
        ElementTypeRefComponentAccessorR4 accessor = buildAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetCodeWhenAbsent() {
        // Arrange
        TypeRefComponent component = new TypeRefComponent(); // no code set
        ElementTypeRefComponentAccessorR4 accessor = buildAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Code should be absent", result.isPresent());
    }

    @Test
    public void testGetProfileWhenPresent() {
        // Arrange
        TypeRefComponent component = new TypeRefComponent();
        component.addProfile("http://example.org/fhir/StructureDefinition/ProfileA");
        component.addProfile("http://example.org/fhir/StructureDefinition/ProfileB");

        ElementTypeRefComponentAccessorR4 accessor = buildAccessor(component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profileAccessors = accessor.getProfile();

        // Assert size & immutability
        assertThat(profileAccessors, hasSize(2));
        assertThat(profileAccessors, is(instanceOf(ImmutableList.class)));

        // Verify that the values correspond to the strings we added
        assertThat(profileAccessors.get(0).getValue(), is(Optional.of("http://example.org/fhir/StructureDefinition/ProfileA")));
        assertThat(profileAccessors.get(1).getValue(), is(Optional.of("http://example.org/fhir/StructureDefinition/ProfileB")));

        // The list should be immutable – attempting to modify must throw UnsupportedOperationException
        try {
            profileAccessors.add(new TestCanonicalTypeAccessor("dummy"));
            fail("Expected UnsupportedOperationException when modifying the immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void testGetProfileWhenAbsent() {
        // Arrange
        TypeRefComponent component = new TypeRefComponent(); // no profiles added
        ElementTypeRefComponentAccessorR4 accessor = buildAccessor(component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profileAccessors = accessor.getProfile();

        // Assert
        assertThat(profileAccessors, is(empty()));
        // Ensure the returned list is the exact immutable empty instance from Guava
        assertSame(ImmutableList.of(), profileAccessors);
    }
}

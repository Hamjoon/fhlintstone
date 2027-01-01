package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ResourceAccessorR4BTest {

    private IAccessorCache mockCache;

    @Before
    public void setUp() {
        // A simple mock is sufficient – the accessor under test does not call any cache methods
        mockCache = mock(IAccessorCache.class);
    }

    /**
     * Helper that creates a {@link ResourceAccessorR4B} wrapping the supplied {@link Resource}.
     */
    private ResourceAccessorR4B createAccessor(Resource resource) {
        return new ResourceAccessorR4B(mockCache, resource);
    }

    @Test
    public void getId_ShouldReturnEmpty_WhenResourceHasNoId() {
        // Arrange: a Patient without an id
        Patient patient = new Patient(); // no id set
        ResourceAccessorR4B accessor = createAccessor(patient);

        // Act
        Optional<String> idOpt = accessor.getId();

        // Assert
        assertThat("Optional should be empty when the resource has no id", idOpt, is(Optional.empty()));
    }

    @Test
    public void getId_ShouldReturnId_WhenResourceHasId() {
        // Arrange
        String expectedId = "patient-123";
        Patient patient = new Patient();
        patient.setId(expectedId); // sets the id on the underlying Resource
        ResourceAccessorR4B accessor = createAccessor(patient);

        // Act
        Optional<String> idOpt = accessor.getId();

        // Assert
        assertTrue("Optional should be present when the resource has an id", idOpt.isPresent());
        assertEquals("Returned id should match the id set on the resource", expectedId, idOpt.get());
    }

    @Test
    public void getId_ShouldReturnOptionalContainingEmptyString_WhenIdIsEmpty() {
        // Some FHIR implementations treat an empty string as a set id.
        // Verify that the accessor returns the empty string wrapped in Optional.
        Patient patient = new Patient();
        patient.setId(""); // explicitly set empty string
        ResourceAccessorR4B accessor = createAccessor(patient);

        Optional<String> idOpt = accessor.getId();

        assertTrue("Optional should be present even if the id is an empty string", idOpt.isPresent());
        assertEquals("Id should be the empty string", "", idOpt.get());
    }

    @Test
    public void toString_ShouldReturnNonNullStringContainingResourceClassName() {
        // Arrange
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        // Act
        String description = accessor.toString();

        // Assert
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the wrapped resource's class name",
                description, containsString(Patient.class.getSimpleName()));
    }

    @Test
    public void children_ShouldNeverReturnNull_AndInitiallyBeEmpty() {
        // Arrange
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        // Act
        com.google.common.collect.ImmutableList<IPropertyAccessor> children = accessor.children();

        // Assert
        assertNotNull("children() must never return null", children);
        assertTrue("A freshly created accessor should have no children", children.isEmpty());
    }

    @Test
    public void getChildByName_ShouldReturnEmpty_ForUnknownProperty() {
        // Arrange
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        // Act
        Optional<IPropertyAccessor> child = accessor.getChildByName("nonExistingProperty");

        // Assert
        assertThat("getChildByName should return empty when the property does not exist",
                child, is(Optional.empty()));
    }
}

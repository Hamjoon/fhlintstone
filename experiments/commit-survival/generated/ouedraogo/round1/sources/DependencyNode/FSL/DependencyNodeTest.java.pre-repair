package de.fhlintstone.fhir.dependencies;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyNode}.
 */
public class DependencyNodeTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI VALUESET_URI = URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    private static DependencyNode node(final URI uri,
            final Optional<IBaseResource> resource,
            final Optional<FhirResourceType> resourceType,
            final Optional<TypeName> frameworkType) {
        return DependencyNode.builder()
                .withResourceURI(uri)
                .withResource(resource)
                .withResourceType(resourceType)
                .withFrameworkType(frameworkType)
                .build();
    }

    @Test
    public void testIsAnIdDependencyNode() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);

        IDependencyNode underTest = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(Optional.of(typeName))
                .build();

        assertSame(PATIENT_URI, underTest.getResourceURI());
        assertEquals(Optional.of(resource), underTest.getResource());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), underTest.getResourceType());
        assertEquals(Optional.of(typeName), underTest.getFrameworkType());
    }

    @Test
    public void testBuilderDefaultsAreEmpty() {
        DependencyNode underTest = DependencyNode.builder().build();

        assertNull(underTest.getResourceURI());
        assertFalse(underTest.getResource().isPresent());
        assertEquals(Optional.empty(), underTest.getResource());
        assertFalse(underTest.getResourceType().isPresent());
        assertEquals(Optional.empty(), underTest.getResourceType());
        assertFalse(underTest.getFrameworkType().isPresent());
        assertEquals(Optional.empty(), underTest.getFrameworkType());
    }

    @Test
    public void testExplicitEmptyOptionalsEqualDefaults() {
        DependencyNode underTest = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.<FhirResourceType>empty(),
                Optional.<TypeName>empty());

        assertEquals(DependencyNode.builder().build().getResource(), underTest.getResource());
        assertEquals(DependencyNode.builder().build().getResourceType(), underTest.getResourceType());
        assertEquals(DependencyNode.builder().build().getFrameworkType(), underTest.getFrameworkType());
    }

    @Test
    public void testResourceUriIsStoredAsIs() {
        DependencyNode underTest = DependencyNode.builder().withResourceURI(VALUESET_URI).build();

        assertSame(VALUESET_URI, underTest.getResourceURI());
    }

    @Test
    public void testResourceIsWrappedInOptional() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        DependencyNode underTest = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .build();

        assertTrue(underTest.getResource().isPresent());
        assertSame(resource, underTest.getResource().get());
        assertEquals(Optional.of(resource), underTest.getResource());
    }

    @Test
    public void testResourceTypeIsWrappedInOptional() {
        DependencyNode capabilityStatement = DependencyNode.builder()
                .withResourceType(FhirResourceType.CAPABILITY_STATEMENT)
                .build();
        DependencyNode codeSystem = DependencyNode.builder()
                .withResourceType(FhirResourceType.CODE_SYSTEM)
                .build();
        DependencyNode structureMap = DependencyNode.builder()
                .withResourceType(FhirResourceType.STRUCTURE_MAP)
                .build();

        assertEquals(Optional.of(FhirResourceType.CAPABILITY_STATEMENT), capabilityStatement.getResourceType());
        assertEquals(Optional.of(FhirResourceType.CODE_SYSTEM), codeSystem.getResourceType());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_MAP), structureMap.getResourceType());
        assertNotEquals(capabilityStatement.getResourceType(), codeSystem.getResourceType());
    }

    @Test
    public void testFrameworkTypeIsWrappedInOptional() {
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode underTest = DependencyNode.builder()
                .withFrameworkType(Optional.of(typeName))
                .build();

        assertTrue(underTest.getFrameworkType().isPresent());
        assertSame(typeName, underTest.getFrameworkType().get());
        assertEquals(Optional.of(typeName), underTest.getFrameworkType());
    }

    @Test
    public void testToStringWithoutFrameworkType() {
        DependencyNode underTest = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertEquals("DependencyNode [resourceURI=" + PATIENT_URI + "]", underTest.toString());
    }

    @Test
    public void testToStringIgnoresResourceAndResourceTypeWhenNoFrameworkType() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        DependencyNode underTest = DependencyNode.builder()
                .withResourceURI(VALUESET_URI)
                .withResource(Optional.of(resource))
                .withResourceType(FhirResourceType.VALUE_SET)
                .build();

        assertEquals("DependencyNode [resourceURI=" + VALUESET_URI + "]", underTest.toString());
    }

    @Test
    public void testToStringWithoutResourceUri() {
        DependencyNode underTest = DependencyNode.builder().build();

        assertEquals("DependencyNode [resourceURI=null]", underTest.toString());
    }

    @Test
    public void testToStringWithFrameworkType() {
        TypeName typeName = Mockito.mock(TypeName.class);
        Mockito.when(typeName.toString()).thenReturn("Patient");

        DependencyNode underTest = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(Optional.of(typeName))
                .build();

        // Note: no separator between "frameworkType" and the type name in the implementation
        assertEquals("DependencyNode [resourceURI=" + PATIENT_URI + ", frameworkTypePatient]", underTest.toString());
    }

    @Test
    public void testToStringWithFrameworkTypeAndNullResourceUri() {
        TypeName typeName = Mockito.mock(TypeName.class);
        Mockito.when(typeName.toString()).thenReturn("int");

        DependencyNode underTest = DependencyNode.builder()
                .withFrameworkType(Optional.of(typeName))
                .build();

        assertEquals("DependencyNode [resourceURI=null, frameworkTypeint]", underTest.toString());
    }

    @Test
    public void testEqualsAndHashCodeForFullyPopulatedNodes() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode one = node(
                PATIENT_URI,
                Optional.of(resource),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.of(typeName));
        DependencyNode other = node(
                PATIENT_URI,
                Optional.of(resource),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.of(typeName));

        assertEquals(one, other);
        assertEquals(other, one);
        assertEquals(one, one);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeForEmptyNodes() {
        DependencyNode one = DependencyNode.builder().build();
        DependencyNode other = DependencyNode.builder().build();

        assertEquals(one, other);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testNotEqualsWhenResourceUriDiffers() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode underTest = node(
                PATIENT_URI,
                Optional.of(resource),
                Optional.of(FhirResourceType.VALUE_SET),
                Optional.of(typeName));
        DependencyNode differingUri = node(
                VALUESET_URI,
                Optional.of(resource),
                Optional.of(FhirResourceType.VALUE_SET),
                Optional.of(typeName));

        assertNotEquals(underTest, differingUri);
        assertNotEquals(differingUri, underTest);
    }

    @Test
    public void testNotEqualsWhenResourceDiffers() {
        IBaseResource first = Mockito.mock(IBaseResource.class);
        IBaseResource second = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode underTest = node(
                PATIENT_URI,
                Optional.of(first),
                Optional.of(FhirResourceType.CODE_SYSTEM),
                Optional.of(typeName));
        DependencyNode otherResource = node(
                PATIENT_URI,
                Optional.of(second),
                Optional.of(FhirResourceType.CODE_SYSTEM),
                Optional.of(typeName));
        DependencyNode noResource = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.CODE_SYSTEM),
                Optional.of(typeName));

        assertNotEquals(underTest, otherResource);
        assertNotEquals(underTest, noResource);
    }

    @Test
    public void testNotEqualsWhenResourceTypeDiffers() {
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode underTest = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.NAMING_SYSTEM),
                Optional.of(typeName));
        DependencyNode otherType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.SEARCH_PARAMETER),
                Optional.of(typeName));
        DependencyNode noType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.<FhirResourceType>empty(),
                Optional.of(typeName));

        assertNotEquals(underTest, otherType);
        assertNotEquals(underTest, noType);
    }

    @Test
    public void testNotEqualsWhenFrameworkTypeDiffers() {
        TypeName first = Mockito.mock(TypeName.class);
        TypeName second = Mockito.mock(TypeName.class);

        DependencyNode underTest = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.IMPLEMENTATION_GUIDE),
                Optional.of(first));
        DependencyNode otherFrameworkType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.IMPLEMENTATION_GUIDE),
                Optional.of(second));
        DependencyNode noFrameworkType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.IMPLEMENTATION_GUIDE),
                Optional.<TypeName>empty());

        assertNotEquals(underTest, otherFrameworkType);
        assertNotEquals(underTest, noFrameworkType);
    }

    @Test
    public void testNotEqualsAgainstNullAndOtherTypes() {
        DependencyNode underTest = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertNotEquals(null, underTest);
        assertFalse(underTest.equals(null));
        assertFalse(underTest.equals(new Object()));
        assertFalse(underTest.equals(PATIENT_URI.toString()));
    }

    @Test
    public void testHashCodeDiffersForDifferentContent() {
        TypeName typeName = Mockito.mock(TypeName.class);

        DependencyNode withFrameworkType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.<FhirResourceType>empty(),
                Optional.of(typeName));
        DependencyNode withoutFrameworkType = node(
                PATIENT_URI,
                Optional.<IBaseResource>empty(),
                Optional.<FhirResourceType>empty(),
                Optional.<TypeName>empty());

        assertNotEquals(withFrameworkType, withoutFrameworkType);
        assertNotEquals(withFrameworkType.hashCode(), withoutFrameworkType.hashCode());
    }
}

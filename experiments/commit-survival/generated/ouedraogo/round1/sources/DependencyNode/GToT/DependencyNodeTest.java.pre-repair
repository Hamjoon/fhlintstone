package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link DependencyNode}.
 *
 * <p>Covers the Lombok generated builder API, the {@code @Getter} accessors,
 * the hand written {@code toString()} and the {@code @EqualsAndHashCode} contract,
 * including null / default / exception scenarios.</p>
 */
public class DependencyNodeTest {

    private static final URI PATIENT_SD_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI GENDER_VS_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    /** Third party HAPI type - no public factory is part of the API under test. */
    private static IBaseResource newResource() {
        return Mockito.mock(IBaseResource.class);
    }

    /** Third party JavaPoet type - no public factory is part of the API under test. */
    private static TypeName newFrameworkType() {
        return Mockito.mock(TypeName.class);
    }

    private static DependencyNode node(URI uri) {
        return DependencyNode.builder()
                .withResourceURI(uri)
                .build();
    }

    /* ================================================================== */
    /* 1. builder()                                                       */
    /* ================================================================== */

    @Test
    public void builderReturnsFreshBuilderInstance() {
        DependencyNode.DependencyNodeBuilder first = DependencyNode.builder();
        DependencyNode.DependencyNodeBuilder second = DependencyNode.builder();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("every builder() call must return a new builder", first, second);
    }

    /* ================================================================== */
    /* 2./3./4./5. withResourceURI / withResource / withResourceType /     */
    /*            withFrameworkType                                       */
    /* ================================================================== */

    @Test
    public void builderSettersReturnTheSameBuilderInstance() {
        DependencyNode.DependencyNodeBuilder builder = DependencyNode.builder();

        assertSame(builder, builder.withResourceURI(PATIENT_SD_URI));
        assertSame(builder, builder.withResource(Optional.of(newResource())));
        assertSame(builder, builder.withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION)));
        assertSame(builder, builder.withFrameworkType(Optional.of(newFrameworkType())));
    }

    @Test
    public void lastValueWrittenWins() {
        URI first = PATIENT_SD_URI;
        URI second = GENDER_VS_URI;

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(first)
                .withResourceURI(second)
                .build();

        assertEquals(second, node.getResourceURI());
    }

    /* ================================================================== */
    /* 6. build()                                                         */
    /* ================================================================== */

    @Test
    public void buildWithOnlyResourceUriSetsUriAndDefaults() {
        IDependencyNode node = node(PATIENT_SD_URI);

        assertEquals(PATIENT_SD_URI, node.getResourceURI());
        assertEquals(Optional.empty(), node.getResource());
        assertEquals(Optional.empty(), node.getResourceType());
        assertEquals(Optional.empty(), node.getFrameworkType());
    }

    @Test
    public void buildWithAllValuesPopulatesEveryField() {
        IBaseResource resource = newResource();
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(GENDER_VS_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(GENDER_VS_URI, node.getResourceURI());
        assertEquals(Optional.of(resource), node.getResource());
        assertEquals(Optional.of(FhirResourceType.VALUE_SET), node.getResourceType());
        assertEquals(Optional.of(frameworkType), node.getFrameworkType());
    }

    @Test
    public void builderCanBeReusedToCreateIndependentNodes() {
        DependencyNode.DependencyNodeBuilder builder = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI);

        DependencyNode first = builder.build();
        DependencyNode second = builder.withResourceURI(GENDER_VS_URI).build();

        assertEquals(PATIENT_SD_URI, first.getResourceURI());
        assertEquals(GENDER_VS_URI, second.getResourceURI());
        assertNotEquals(first, second);
    }

    /* ================================================================== */
    /* 7. getResourceURI()                                                */
    /* ================================================================== */

    @Test
    public void getResourceUriReturnsTheUriProvidedToTheBuilder() {
        assertEquals(GENDER_VS_URI, node(GENDER_VS_URI).getResourceURI());
    }

    @Test
    public void getResourceUriIsAccessibleThroughTheInterface() {
        IDependencyNode node = node(PATIENT_SD_URI);

        assertTrue(node instanceof DependencyNode);
        assertEquals(PATIENT_SD_URI, node.getResourceURI());
    }

    /* ================================================================== */
    /* 8. getResource()                                                   */
    /* ================================================================== */

    @Test
    public void getResourceIsEmptyByDefault() {
        IDependencyNode node = node(PATIENT_SD_URI);

        assertFalse(node.getResource().isPresent());
        assertEquals(Optional.empty(), node.getResource());
    }

    @Test
    public void getResourceReturnsTheProvidedResource() {
        IBaseResource resource = newResource();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(Optional.of(resource))
                .build();

        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
    }

    /* ================================================================== */
    /* 9. getResourceType()                                               */
    /* ================================================================== */

    @Test
    public void getResourceTypeIsEmptyByDefault() {
        IDependencyNode node = node(PATIENT_SD_URI);

        assertFalse(node.getResourceType().isPresent());
        assertEquals(Optional.empty(), node.getResourceType());
    }

    @Test
    public void getResourceTypeReturnsTheProvidedType() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .build();

        assertTrue(node.getResourceType().isPresent());
        assertSame(FhirResourceType.STRUCTURE_DEFINITION, node.getResourceType().get());
    }

    /* ================================================================== */
    /* 10. getFrameworkType()                                             */
    /* ================================================================== */

    @Test
    public void getFrameworkTypeIsEmptyByDefault() {
        IDependencyNode node = node(PATIENT_SD_URI);

        assertFalse(node.getFrameworkType().isPresent());
        assertEquals(Optional.empty(), node.getFrameworkType());
    }

    @Test
    public void getFrameworkTypeReturnsTheProvidedType() {
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertTrue(node.getFrameworkType().isPresent());
        assertSame(frameworkType, node.getFrameworkType().get());
    }

    /* ================================================================== */
    /* getter stability / immutability                                    */
    /* ================================================================== */

    @Test
    public void gettersAlwaysReturnTheSameImmutableInstances() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(Optional.of(newResource()))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withFrameworkType(Optional.of(newFrameworkType()))
                .build();

        assertSame(PATIENT_SD_URI, node.getResourceURI());
        assertSame(node.getResource(), node.getResource());
        assertSame(node.getResourceType(), node.getResourceType());
        assertSame(node.getFrameworkType(), node.getFrameworkType());
    }

    /* ================================================================== */
    /* 11. toString()                                                     */
    /* ================================================================== */

    @Test
    public void toStringWithoutFrameworkTypeContainsOnlyTheResourceUri() {
        assertEquals("DependencyNode [resourceURI=" + PATIENT_SD_URI + "]",
                node(PATIENT_SD_URI).toString());
    }

    @Test
    public void toStringWithFrameworkTypeContainsUriAndFrameworkType() {
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        String text = node.toString();

        assertThat(text, Matchers.startsWith(
                "DependencyNode [resourceURI=" + PATIENT_SD_URI + ", frameworkType"));
        assertThat(text, Matchers.endsWith("]"));
        assertThat(text, Matchers.containsString(frameworkType.toString()));
    }

    @Test
    public void toStringIgnoresResourceAndResourceType() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(GENDER_VS_URI)
                .withResource(Optional.of(newResource()))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .build();

        assertEquals("DependencyNode [resourceURI=" + GENDER_VS_URI + "]", node.toString());
    }

    @Test
    public void toStringHandlesNullResourceUri() {
        DependencyNode node = DependencyNode.builder().build();

        assertNull(node.getResourceURI());
        assertThat(node.toString(), Matchers.is("DependencyNode [resourceURI=null]"));
    }

    /* ================================================================== */
    /* 12. equals() / hashCode()                                          */
    /* ================================================================== */

    @Test
    public void equalsIsReflexive() {
        DependencyNode node = node(PATIENT_SD_URI);

        assertEquals(node, node);
    }

    @Test
    public void nodesWithTheSameStateAreEqualAndShareAHashCode() {
        IBaseResource resource = newResource();
        TypeName frameworkType = newFrameworkType();

        DependencyNode left = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        DependencyNode right = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
        assertEquals(left.hashCode(), left.hashCode());
    }

    @Test
    public void nodesDifferingOnlyInResourceUriAreNotEqual() {
        assertNotEquals(node(PATIENT_SD_URI), node(GENDER_VS_URI));
    }

    @Test
    public void nodesDifferingOnlyInResourceAreNotEqual() {
        IBaseResource resource = newResource();

        DependencyNode withResource = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(Optional.of(resource))
                .build();
        DependencyNode withoutResource = node(PATIENT_SD_URI);

        assertNotEquals(withResource, withoutResource);
        assertNotEquals(withoutResource, withResource);
    }

    @Test
    public void nodesDifferingOnlyInResourceTypeAreNotEqual() {
        DependencyNode structureDefinition = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .build();
        DependencyNode valueSet = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .build();

        assertNotEquals(structureDefinition, valueSet);
    }

    @Test
    public void nodesDifferingOnlyInFrameworkTypeAreNotEqual() {
        DependencyNode withType = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withFrameworkType(Optional.of(newFrameworkType()))
                .build();
        DependencyNode withoutType = node(PATIENT_SD_URI);

        assertNotEquals(withType, withoutType);
        assertNotEquals(withoutType, withType);
    }

    @Test
    public void equalsReturnsFalseForNull() {
        assertFalse(node(PATIENT_SD_URI).equals(null));
    }

    @Test
    public void equalsReturnsFalseForForeignTypes() {
        DependencyNode node = node(PATIENT_SD_URI);

        assertFalse(node.equals(new Object()));
        assertFalse(node.equals("DependencyNode [resourceURI=" + PATIENT_SD_URI + "]"));
        assertFalse(node.equals(PATIENT_SD_URI));
    }

    /* ================================================================== */
    /* edge cases & exception handling                                    */
    /* ================================================================== */

    @Test
    public void builderWithoutAnySetterProducesAnEmptyNode() {
        DependencyNode node = DependencyNode.builder().build();

        assertNull(node.getResourceURI());
        assertEquals(Optional.empty(), node.getResource());
        assertEquals(Optional.empty(), node.getResourceType());
        assertEquals(Optional.empty(), node.getFrameworkType());
    }

    @Test
    public void builderSetterDoesNotValidateNullOptional() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_SD_URI)
                .withResource(null)
                .withResourceType(null)
                .withFrameworkType(null)
                .build();

        assertNull("the generated setters perform no validation", node.getResource());
        assertNull(node.getResourceType());
        assertNull(node.getFrameworkType());
    }

    @Test
    public void wrappingANullResourceInAnOptionalFailsImmediately() {
        IBaseResource resource = null;

        assertThrows("Optional.of(null) must fail fast",
                NullPointerException.class,
                () -> Optional.of(resource));
    }

    @Test
    public void toStringWithNullUriAndFrameworkTypeStillRenders() {
        DependencyNode node = DependencyNode.builder()
                .withFrameworkType(Optional.of(newFrameworkType()))
                .build();

        String text = node.toString();

        assertThat(text, Matchers.startsWith("DependencyNode [resourceURI=null, frameworkType"));
        assertThat(text, Matchers.endsWith("]"));
    }
}

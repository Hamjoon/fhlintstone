/*
 * Tests for {@link DependencyNode}.
 *
 * Covers the builder (including the @Builder.Default properties), the four
 * IDependencyNode accessors, the hand written toString() and the generated
 * equals()/hashCode() contract.
 */
package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

public class DependencyNodeTest {

    private static final URI PATIENT_PROFILE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI PATIENT_EXTENSION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient-gender");
    private static final URI CODE_SYSTEM_URI =
            URI.create("http://terminology.hl7.org/CodeSystem/v2-0001");

    // ------------------------------------------------------------------ //
    // helpers                                                            //
    // ------------------------------------------------------------------ //

    /**
     * The builder setters mirror the FIELD types, therefore they all take
     * {@code Optional<...>} values - no unwrapping happens here.
     */
    private static DependencyNode.DependencyNodeBuilder minimalBuilder() {
        return DependencyNode.builder().withResourceURI(PATIENT_PROFILE_URI);
    }

    private static DependencyNode minimalNode() {
        return minimalBuilder().build();
    }

    private static DependencyNode completeNode(final IBaseResource resource,
                                               final FhirResourceType resourceType,
                                               final TypeName frameworkType) {
        return DependencyNode.builder()
                .withResourceURI(PATIENT_PROFILE_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(resourceType))
                .withFrameworkType(Optional.of(frameworkType))
                .build();
    }

    /** Third party SPIs are mocked; everything owned by this library is built for real. */
    private static IBaseResource mockResource() {
        return Mockito.mock(IBaseResource.class);
    }

    private static TypeName mockTypeName() {
        return Mockito.mock(TypeName.class);
    }

    // ------------------------------------------------------------------ //
    // getResourceURI                                                     //
    // ------------------------------------------------------------------ //

    @Test
    public void getResourceURIReturnsExactlyWhatTheBuilderReceived() {
        final DependencyNode node = minimalNode();

        assertEquals(PATIENT_PROFILE_URI, node.getResourceURI());
        assertSame("the URI instance must be kept as-is", PATIENT_PROFILE_URI, node.getResourceURI());
    }

    @Test
    public void getResourceURIIsNullWhenTheBuilderWasNeverToldAboutIt() {
        // resourceURI carries NO @Builder.Default -> the builder field keeps its JVM default
        final DependencyNode node = DependencyNode.builder().build();

        assertNull("resourceURI has no @Builder.Default, so it stays null", node.getResourceURI());
    }

    // ------------------------------------------------------------------ //
    // getResource / getResourceType / getFrameworkType                   //
    // ------------------------------------------------------------------ //

    @Test
    public void theThreeOptionalPropertiesDefaultToEmptyOptionals() {
        final DependencyNode node = minimalNode();

        assertEquals(Optional.empty(), node.getResource());
        assertEquals(Optional.empty(), node.getResourceType());
        assertEquals(Optional.empty(), node.getFrameworkType());

        assertFalse(node.getResource().isPresent());
        assertFalse(node.getResourceType().isPresent());
        assertFalse(node.getFrameworkType().isPresent());
    }

    @Test
    public void everyGetterReturnsTheValueThatWasSuppliedToTheBuilder() {
        final IBaseResource resource = mockResource();
        final TypeName frameworkType = mockTypeName();

        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(CODE_SYSTEM_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.CODE_SYSTEM))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(CODE_SYSTEM_URI, node.getResourceURI());

        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
        assertEquals(Optional.of(resource), node.getResource());

        assertEquals(Optional.of(FhirResourceType.CODE_SYSTEM), node.getResourceType());
        assertEquals(FhirResourceType.CODE_SYSTEM, node.getResourceType().get());

        assertTrue(node.getFrameworkType().isPresent());
        assertSame(frameworkType, node.getFrameworkType().get());
        assertEquals(Optional.of(frameworkType), node.getFrameworkType());
    }

    @Test
    public void theNodeIsFullyUsableThroughItsInterface() {
        final IDependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_PROFILE_URI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .build();

        assertTrue(node instanceof DependencyNode);
        assertEquals(PATIENT_PROFILE_URI, node.getResourceURI());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), node.getResourceType());
        assertEquals(Optional.empty(), node.getResource());
        assertEquals(Optional.empty(), node.getFrameworkType());
    }

    @Test
    public void theBuilderIsMutableButAlreadyBuiltNodesKeepTheirSnapshot() {
        final DependencyNode.DependencyNodeBuilder builder = DependencyNode.builder()
                .withResourceURI(PATIENT_PROFILE_URI);

        final DependencyNode first = builder.build();
        builder.withResourceURI(PATIENT_EXTENSION_URI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final DependencyNode second = builder.build();

        assertNotSame(first, second);

        assertEquals(PATIENT_PROFILE_URI, first.getResourceURI());
        assertEquals(Optional.empty(), first.getResourceType());

        assertEquals(PATIENT_EXTENSION_URI, second.getResourceURI());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), second.getResourceType());
    }

    // ------------------------------------------------------------------ //
    // toString                                                           //
    // ------------------------------------------------------------------ //

    @Test
    public void toStringOmitsTheFrameworkTypeKeyCompletelyWhenItIsEmpty() {
        final DependencyNode node = minimalNode();
        final String text = node.toString();

        assertEquals("DependencyNode [resourceURI=" + PATIENT_PROFILE_URI + "]", text);
        assertThat(text, startsWith("DependencyNode [resourceURI="));
        assertThat(text, endsWith("]"));
        assertThat(text, not(containsString("frameworkType")));
        assertThat(text, not(containsString("resourceType")));
    }

    @Test
    public void toStringAppendsTheFrameworkTypeWithoutAnEqualsSign() {
        final TypeName frameworkType = mockTypeName();

        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_PROFILE_URI)
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        // NB: the production code writes ", frameworkType" + value - there is deliberately no '='
        final String expected = "DependencyNode [resourceURI=" + PATIENT_PROFILE_URI
                + ", frameworkType" + frameworkType + "]";

        assertEquals(expected, node.toString());
        assertThat(node.toString(), containsString(PATIENT_PROFILE_URI.toString()));
        assertThat(node.toString(), containsString(frameworkType.toString()));
    }

    @Test
    public void toStringPrintsALiteralNullForAMissingResourceURI() {
        final DependencyNode node = DependencyNode.builder()
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .build();

        assertEquals("DependencyNode [resourceURI=null]", node.toString());
    }

    // ------------------------------------------------------------------ //
    // equals / hashCode                                                  //
    // ------------------------------------------------------------------ //

    @Test
    public void structurallyIdenticalNodesAreEqualAndShareAHashCode() {
        final IBaseResource resource = mockResource();
        final TypeName frameworkType = mockTypeName();

        final DependencyNode first = completeNode(resource, FhirResourceType.STRUCTURE_MAP, frameworkType);
        final DependencyNode second = completeNode(resource, FhirResourceType.STRUCTURE_MAP, frameworkType);

        assertNotSame("two independent instances", first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("hashCode must be stable across calls", first.hashCode(), first.hashCode());
    }

    @Test
    public void everySinglePropertyParticipatesInEquality() {
        final IBaseResource resource = mockResource();
        final IBaseResource otherResource = mockResource();
        final TypeName frameworkType = mockTypeName();
        final TypeName otherFrameworkType = mockTypeName();

        final DependencyNode reference =
                completeNode(resource, FhirResourceType.STRUCTURE_MAP, frameworkType);

        assertEquals(reference, completeNode(resource, FhirResourceType.STRUCTURE_MAP, frameworkType));

        assertNotEquals(reference, completeNode(otherResource, FhirResourceType.STRUCTURE_MAP, frameworkType));
        assertNotEquals(reference, completeNode(resource, FhirResourceType.VALUE_SET, frameworkType));
        assertNotEquals(reference, completeNode(resource, FhirResourceType.STRUCTURE_MAP, otherFrameworkType));

        final DependencyNode withoutUri = DependencyNode.builder()
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_MAP))
                .withFrameworkType(Optional.of(frameworkType))
                .build();
        assertNotEquals("null resourceURI != PATIENT_PROFILE_URI", reference, withoutUri);

        final DependencyNode bare = minimalNode();
        assertNotEquals("populated node != node with empty optionals", reference, bare);
        assertNotEquals(bare, reference);
    }

    @Test
    public void equalityIsReflexiveSymmetricAndRejectsForeignObjects() {
        final DependencyNode node = minimalNode();
        final DependencyNode twin = minimalNode();

        assertEquals(node, node);                 // reflexive
        assertTrue(node.equals(twin));            // symmetric
        assertTrue(twin.equals(node));
        assertEquals(node.hashCode(), twin.hashCode());

        assertNotEquals(node, null);
        assertNotEquals(node, new Object());
        assertFalse("a String is never equal to a DependencyNode",
                node.equals("DependencyNode [resourceURI=" + PATIENT_PROFILE_URI + "]"));
    }

    // ------------------------------------------------------------------ //
    // error / hostile input                                              //
    // ------------------------------------------------------------------ //

    @Test
    public void explicitlyPassingNullOverridesTheDefaultAndBreaksToString() {
        // the generated builder setter is a plain assignment: @Builder.Default does not protect us
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_PROFILE_URI)
                .withFrameworkType(null)
                .build();

        assertNull(node.getFrameworkType());

        try {
            node.toString();
            fail("toString() dereferences frameworkType, an explicit null must raise an NPE");
        } catch (final NullPointerException expected) {
            // documented behaviour of the current implementation
        }
    }
}

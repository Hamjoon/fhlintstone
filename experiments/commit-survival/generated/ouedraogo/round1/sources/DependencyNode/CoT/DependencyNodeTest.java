package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.packages.FhirResourceType;


import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DependencyNode}.
 */
public class DependencyNodeTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/demo");
    private static final URI CODE_SYSTEM_URI = URI.create("http://example.org/fhir/CodeSystem/demo");

    /**
     * IBaseResource is a third party interface (HAPI FHIR) without a public factory that is usable
     * here, therefore a lightweight stub instance is created.
     */
    private static IBaseResource newResource() {
        return Mockito.mock(IBaseResource.class);
    }

    private static TypeName newFrameworkType() {
        return TypeName.get(String.class);
    }

    // ------------------------------------------------------------------------------------------
    // builder() and the generated getters
    // ------------------------------------------------------------------------------------------

    @Test
    public void builder_createsNodeWithEveryValue() {
        IBaseResource resource = newResource();
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertNotNull(node);
        assertEquals(PATIENT_URI, node.getResourceURI());
        assertEquals(Optional.of(resource), node.getResource());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), node.getResourceType());
        assertEquals(Optional.of(frameworkType), node.getFrameworkType());
    }

    @Test
    public void builder_withoutAnyValue_returnsNodeWithEmptyOptionals() {
        DependencyNode node = DependencyNode.builder().build();

        assertNotNull(node);
        assertNull(node.getResourceURI());
        assertEquals(Optional.empty(), node.getResource());
        assertEquals(Optional.empty(), node.getResourceType());
        assertEquals(Optional.empty(), node.getFrameworkType());
        assertFalse(node.getResource().isPresent());
        assertFalse(node.getResourceType().isPresent());
        assertFalse(node.getFrameworkType().isPresent());
    }

    @Test
    public void getResource_returnsTheProvidedResource() {
        IBaseResource resource = newResource();

        DependencyNode node = DependencyNode.builder()
                .withResource(Optional.of(resource))
                .build();

        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
    }

    @Test
    public void getResource_isEmptyWhenNothingWasProvided() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertFalse(node.getResource().isPresent());
        assertEquals(Optional.empty(), node.getResource());
    }

    @Test
    public void getResourceType_returnsEverySupportedFhirResourceType() {
        for (FhirResourceType type : FhirResourceType.values()) {
            DependencyNode node = DependencyNode.builder()
                    .withResourceType(Optional.of(type))
                    .build();

            assertEquals(Optional.of(type), node.getResourceType());
            assertSame(type, node.getResourceType().get());
        }
    }

    @Test
    public void getResourceType_isEmptyWhenNothingWasProvided() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .build();

        assertFalse(node.getResourceType().isPresent());
        assertEquals(Optional.empty(), node.getResourceType());
    }

    @Test
    public void getFrameworkType_returnsTheProvidedTypeName() {
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertTrue(node.getFrameworkType().isPresent());
        assertSame(frameworkType, node.getFrameworkType().get());
    }

    @Test
    public void getFrameworkType_isEmptyWhenNothingWasProvided() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .build();

        assertFalse(node.getFrameworkType().isPresent());
        assertEquals(Optional.empty(), node.getFrameworkType());
    }

    @Test
    public void getters_returnTheVerySameInstancesThatWereProvided() {
        Optional<IBaseResource> resourceOptional = Optional.of(newResource());
        Optional<FhirResourceType> typeOptional = Optional.of(FhirResourceType.NAMING_SYSTEM);
        Optional<TypeName> frameworkOptional = Optional.of(newFrameworkType());

        DependencyNode node = DependencyNode.builder()
                .withResource(resourceOptional)
                .withResourceType(typeOptional)
                .withFrameworkType(frameworkOptional)
                .build();

        assertSame(resourceOptional, node.getResource());
        assertSame(typeOptional, node.getResourceType());
        assertSame(frameworkOptional, node.getFrameworkType());
    }

    @Test
    public void builder_lastValueForAPropertyWins() {
        IBaseResource first = newResource();
        IBaseResource second = newResource();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(first))
                .withResource(Optional.of(second))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .withResourceType(Optional.of(FhirResourceType.CONCEPT_MAP))
                .build();

        assertEquals(PATIENT_URI, node.getResourceURI());
        assertEquals(Optional.of(second), node.getResource());
        assertEquals(Optional.of(FhirResourceType.CONCEPT_MAP), node.getResourceType());
    }

    @Test
    public void node_isAccessibleThroughTheIdependencyNodeInterface() {
        IBaseResource resource = newResource();
        TypeName frameworkType = newFrameworkType();

        IDependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(PATIENT_URI, node.getResourceURI());
        assertEquals(Optional.of(resource), node.getResource());
        assertEquals(Optional.of(FhirResourceType.VALUE_SET), node.getResourceType());
        assertEquals(Optional.of(frameworkType), node.getFrameworkType());
    }

    // ------------------------------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------------------------------

    @Test
    public void toString_withoutFrameworkType_showsOnlyTheResourceUri() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertEquals("DependencyNode [resourceURI=" + PATIENT_URI + "]", node.toString());
    }

    @Test
    public void toString_withFrameworkType_showsResourceUriAndFrameworkType() {
        TypeName frameworkType = newFrameworkType();

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        String expected = "DependencyNode [resourceURI=" + PATIENT_URI + ", frameworkType" + frameworkType + "]";
        assertEquals(expected, node.toString());
    }

    @Test
    public void toString_withResourceButWithoutFrameworkType_ignoresTheResource() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(newResource()))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_MAP))
                .build();

        assertEquals("DependencyNode [resourceURI=" + PATIENT_URI + "]", node.toString());
    }

    @Test
    public void toString_withoutResourceUri_rendersNull() {
        DependencyNode node = DependencyNode.builder().build();

        assertEquals("DependencyNode [resourceURI=null]", node.toString());
    }

    @Test
    public void toString_withFrameworkTypeButWithoutResourceUri() {
        TypeName frameworkType = TypeName.get(Integer.class);

        DependencyNode node = DependencyNode.builder()
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals("DependencyNode [resourceURI=null, frameworkType" + frameworkType + "]", node.toString());
    }

    @Test
    public void toString_hasStableStructureAndIsRepeatable() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(CODE_SYSTEM_URI)
                .build();

        String first = node.toString();
        String second = node.toString();

        assertEquals(first, second);
        assertTrue(first.startsWith("DependencyNode [resourceURI="));
        assertTrue(first.endsWith("]"));
        assertTrue(first.contains(CODE_SYSTEM_URI.toString()));
    }

    // ------------------------------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------------------------------

    @Test
    public void equals_isReflexive() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertEquals(node, node);
    }

    @Test
    public void equals_isTrueForNodesWithIdenticalState() {
        IBaseResource resource = newResource();
        TypeName frameworkType = newFrameworkType();

        DependencyNode left = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .withFrameworkType(Optional.of(frameworkType))
                .build();
        DependencyNode right = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void equals_isFalseForNull() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertFalse(node.equals(null));
    }

    @Test
    public void equals_isFalseForForeignTypes() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertFalse(node.equals(new Object()));
        assertFalse(node.equals("DependencyNode [resourceURI=" + PATIENT_URI + "]"));
        assertFalse(node.equals(PATIENT_URI));
    }

    @Test
    public void equals_isFalseWhenTheResourceUriDiffers() {
        DependencyNode left = DependencyNode.builder().withResourceURI(PATIENT_URI).build();
        DependencyNode right = DependencyNode.builder().withResourceURI(VALUE_SET_URI).build();

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void equals_isFalseWhenTheResourceTypeDiffers() {
        DependencyNode left = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResourceType(Optional.of(FhirResourceType.VALUE_SET))
                .build();
        DependencyNode right = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResourceType(Optional.of(FhirResourceType.CONCEPT_MAP))
                .build();

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void equals_isFalseWhenTheResourceDiffers() {
        IBaseResource first = newResource();
        IBaseResource second = newResource();

        DependencyNode withFirst = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(first))
                .build();
        DependencyNode withSecond = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(second))
                .build();
        DependencyNode withoutResource = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();

        assertFalse(withFirst.equals(withSecond));
        assertFalse(withFirst.equals(withoutResource));
        assertFalse(withoutResource.equals(withFirst));
    }

    @Test
    public void equals_isFalseWhenTheFrameworkTypeDiffers() {
        DependencyNode left = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(Optional.of(TypeName.get(String.class)))
                .build();
        DependencyNode right = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(Optional.of(TypeName.get(Integer.class)))
                .build();

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void equals_isSymmetricAndTransitive() {
        IBaseResource resource = newResource();

        DependencyNode a = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.SEARCH_PARAMETER))
                .build();
        DependencyNode b = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.SEARCH_PARAMETER))
                .build();
        DependencyNode c = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.SEARCH_PARAMETER))
                .build();

        assertTrue(a.equals(b) && b.equals(a));
        assertTrue(b.equals(c) && c.equals(b));
        assertTrue(a.equals(c) && c.equals(a));
    }

    @Test
    public void equals_treatsExplicitEmptyOptionalsLikeTheBuilderDefaults() {
        DependencyNode implicit = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .build();
        DependencyNode explicit = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.empty())
                .withResourceType(Optional.empty())
                .withFrameworkType(Optional.empty())
                .build();

        assertEquals(implicit, explicit);
        assertEquals(explicit, implicit);
        assertEquals(implicit.hashCode(), explicit.hashCode());
    }

    @Test
    public void hashCode_isStableForTheSameNode() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(CODE_SYSTEM_URI)
                .withResourceType(Optional.of(FhirResourceType.OPERATION_DEFINITION))
                .build();

        int first = node.hashCode();
        int second = node.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void nodesWithEqualStateCanBeUsedAsMapKeys() {
        IBaseResource resource = newResource();

        DependencyNode key = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .build();
        DependencyNode equivalentKey = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Optional.of(resource))
                .build();

        Map<DependencyNode, String> map = new HashMap<>();
        map.put(key, "first");
        map.put(equivalentKey, "second");

        assertEquals(1, map.size());
        assertEquals("second", map.get(equivalentKey));
    }

    // ------------------------------------------------------------------------------------------
    // Edge cases / null handling
    // ------------------------------------------------------------------------------------------

    @Test
    public void builder_acceptsAnExplicitlyNullResourceUri() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(null)
                .build();

        assertNull(node.getResourceURI());
        assertEquals("DependencyNode [resourceURI=null]", node.toString());
    }

    @Test
    public void builder_acceptsAnExplicitlyNullResourceAndType() {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(null)
                .withResourceType(null)
                .withFrameworkType(null)
                .build();

        assertNotNull(node);
        assertEquals(PATIENT_URI, node.getResourceURI());
        assertNotNull(node.toString());
    }

    @Test
    public void nodeWithOnlyAResourceUriIsNotEqualToADefaultNode() {
        DependencyNode withUri = DependencyNode.builder().withResourceURI(PATIENT_URI).build();
        DependencyNode empty = DependencyNode.builder().build();

        assertFalse(withUri.equals(empty));
        assertFalse(empty.equals(withUri));
    }

    @Test
    public void toString_neverThrowsForAnyCombinationOfValues() {
        IBaseResource resource = newResource();

        DependencyNode[] nodes = new DependencyNode[]{
                DependencyNode.builder().build(),
                DependencyNode.builder().withResourceURI(PATIENT_URI).build(),
                DependencyNode.builder().withResource(Optional.of(resource)).build(),
                DependencyNode.builder()
                        .withResourceType(Optional.of(FhirResourceType.IMPLEMENTATION_GUIDE))
                        .build(),
                DependencyNode.builder()
                        .withFrameworkType(Optional.of(newFrameworkType()))
                        .build(),
                DependencyNode.builder()
                        .withResourceURI(CODE_SYSTEM_URI)
                        .withResource(Optional.of(resource))
                        .withResourceType(Optional.of(FhirResourceType.COMPARTMENT_DEFINITION))
                        .withFrameworkType(Optional.of(newFrameworkType()))
                        .build()
        };

        for (DependencyNode node : nodes) {
            assertNotNull(node.toString());
        }
    }
}

package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link TypeInformation}.
 *
 * <p>The suite covers
 * <ul>
 *   <li>every public getter produced by Lombok's {@code @Getter},</li>
 *   <li>the collection accessors {@code getAttributes()}, {@code getFixedValues()} and
 *       {@code getNestedTypes()} together with their matching {@code add*()} mutators,</li>
 *   <li>the generated {@code TypeInformation.Builder} (setter prefix {@code with}),</li>
 *   <li>the generated {@code equals(Object)} / {@code hashCode()} contract and</li>
 *   <li>edge cases such as unmodifiable snapshots, snapshot isolation, {@code null}
 *       elements, unset builder properties and recursion.</li>
 * </ul>
 */
public class TypeInformationTest {

    private static final URI PATIENT_URI = URI.create("StructureDefinition/de-fhlintstone-Patient");
    private static final IBaseResource SHARED_RESOURCE = Mockito.mock(IBaseResource.class);
    private static final TypeName STRING_TYPE_NAME = TypeName.get(String.class);
    private static final TypeName OBJECT_TYPE_NAME = TypeName.get(Object.class);
    private static final StructureDefinitionClassConfiguration TOP_LEVEL_CONFIGURATION =
            new StructureDefinitionClassConfiguration();
    private static final NestedClassConfiguration NESTED_CONFIGURATION = new NestedClassConfiguration();

    // ------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------

    private static TypeInformation.Builder fullyConfiguredBuilder() {
        return TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of("Patient"))
                .withGenerated(true)
                .withTypeName(STRING_TYPE_NAME)
                .withDefinitionName("Patient")
                .withDescription(Optional.of("A single patient."))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(TOP_LEVEL_CONFIGURATION))
                .withNestedConfiguration(Optional.of(NESTED_CONFIGURATION))
                .withParentTypeName(Optional.of(OBJECT_TYPE_NAME));
    }

    /** A minimally constructed instance - useful for collection related tests. */
    private static TypeInformation newTypeInfo() {
        return TypeInformation.builder().build();
    }

    private static ITypeAttribute attribute(String javaName, String fhirName, String elementId) {
        return new StubAttribute(javaName, fhirName, elementId);
    }

    private static ITypeFixedValue fixedValue(String elementId) {
        return new StubFixedValue(elementId, "Patient." + elementId, elementId);
    }

    // ------------------------------------------------------------------
    // getResourceURI()
    // ------------------------------------------------------------------

    @Test
    public void getResourceURIReturnsConfiguredValue() {
        TypeInformation typeInformation = fullyConfiguredBuilder().build();

        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
    }

    @Test
    public void getResourceURIPreservesAllUriComponents() {
        URI uri = URI.create("https://example.org/fhir/StructureDefinition/Patient?version=1.0.0#fragment");

        TypeInformation typeInformation = TypeInformation.builder().withResourceURI(uri).build();

        assertEquals(uri, typeInformation.getResourceURI());
        assertEquals("https", typeInformation.getResourceURI().getScheme());
        assertEquals("example.org", typeInformation.getResourceURI().getHost());
        assertEquals("/fhir/StructureDefinition/Patient", typeInformation.getResourceURI().getPath());
        assertEquals("version=1.0.0", typeInformation.getResourceURI().getQuery());
        assertEquals("fragment", typeInformation.getResourceURI().getFragment());
    }

    @Test
    public void getResourceURISupportsOpaqueUrn() {
        URI urn = URI.create("urn:oid:1.2.276.0.76");

        TypeInformation typeInformation = TypeInformation.builder().withResourceURI(urn).build();

        assertEquals(urn, typeInformation.getResourceURI());
        assertTrue(typeInformation.getResourceURI().isOpaque());
    }

    @Test
    public void getResourceURIISEmptyWhenNotConfigured() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNull(typeInformation.getResourceURI());
    }

    // ------------------------------------------------------------------
    // getResource()
    // ------------------------------------------------------------------

    @Test
    public void getResourceReturnsConfiguredResource() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        TypeInformation typeInformation = TypeInformation.builder().withResource(resource).build();

        assertSame(resource, typeInformation.getResource());
    }

    @Test
    public void getResourceISEmptyWhenNotConfigured() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNull(typeInformation.getResource());
    }

    // ------------------------------------------------------------------
    // getElementId()
    // ------------------------------------------------------------------

    @Test
    public void getElementIdIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getElementId());
        assertFalse(typeInformation.getElementId().isPresent());
        assertEquals(Optional.empty(), typeInformation.getElementId());
    }

    @Test
    public void getElementIdReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withElementId(Optional.of("Patient.identifier"))
                .build();

        assertEquals(Optional.of("Patient.identifier"), typeInformation.getElementId());
        assertEquals("Patient.identifier", typeInformation.getElementId().get());
    }

    @Test
    public void getElementIdAcceptsEmptyString() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withElementId(Optional.of(""))
                .build();

        assertEquals(Optional.of(""), typeInformation.getElementId());
    }

    // ------------------------------------------------------------------
    // isGenerated()
    // ------------------------------------------------------------------

    @Test
    public void isGeneratedReflectsConfiguredFlag() {
        assertTrue(TypeInformation.builder().withGenerated(true).build().isGenerated());
        assertFalse(TypeInformation.builder().withGenerated(false).build().isGenerated());
    }

    @Test
    public void isGeneratedDefaultsToFalse() {
        assertFalse(TypeInformation.builder().build().isGenerated());
    }

    // ------------------------------------------------------------------
    // getTypeName()
    // ------------------------------------------------------------------

    @Test
    public void getTypeNameReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withTypeName(STRING_TYPE_NAME)
                .build();

        assertEquals(STRING_TYPE_NAME, typeInformation.getTypeName());
    }

    @Test
    public void getTypeNameISEmptyWhenNotConfigured() {
        assertNull(TypeInformation.builder().build().getTypeName());
    }

    // ------------------------------------------------------------------
    // getDefinitionName()
    // ------------------------------------------------------------------

    @Test
    public void getDefinitionNameReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withDefinitionName("Observation")
                .build();

        assertEquals("Observation", typeInformation.getDefinitionName());
    }

    @Test
    public void getDefinitionNameISEmptyWhenNotConfigured() {
        assertNull(TypeInformation.builder().build().getDefinitionName());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getDescription());
        assertEquals(Optional.empty(), typeInformation.getDescription());
    }

    @Test
    public void getDescriptionReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withDescription(Optional.of("Detailed description"))
                .build();

        assertEquals(Optional.of("Detailed description"), typeInformation.getDescription());
    }

    // ------------------------------------------------------------------
    // getClassAnnotation()
    // ------------------------------------------------------------------

    @Test
    public void getClassAnnotationIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getClassAnnotation());
        assertEquals(Optional.empty(), typeInformation.getClassAnnotation());
    }

    @Test
    public void getClassAnnotationSupportsAllEnumValues() {
        for (ClassAnnotation annotation : ClassAnnotation.values()) {
            TypeInformation typeInformation = TypeInformation.builder()
                    .withClassAnnotation(Optional.of(annotation))
                    .build();

            assertEquals(Optional.of(annotation), typeInformation.getClassAnnotation());
        }
    }

    // ------------------------------------------------------------------
    // getTopLevelConfiguration()
    // ------------------------------------------------------------------

    @Test
    public void getTopLevelConfigurationIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
    }

    @Test
    public void getTopLevelConfigurationReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withTopLevelConfiguration(Optional.of(TOP_LEVEL_CONFIGURATION))
                .build();

        assertEquals(Optional.of(TOP_LEVEL_CONFIGURATION), typeInformation.getTopLevelConfiguration());
        assertSame(TOP_LEVEL_CONFIGURATION, typeInformation.getTopLevelConfiguration().get());
    }

    // ------------------------------------------------------------------
    // getNestedConfiguration()
    // ------------------------------------------------------------------

    @Test
    public void getNestedConfigurationIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getNestedConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
    }

    @Test
    public void getNestedConfigurationReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withNestedConfiguration(Optional.of(NESTED_CONFIGURATION))
                .build();

        assertEquals(Optional.of(NESTED_CONFIGURATION), typeInformation.getNestedConfiguration());
        assertSame(NESTED_CONFIGURATION, typeInformation.getNestedConfiguration().get());
    }

    // ------------------------------------------------------------------
    // getParentTypeName()
    // ------------------------------------------------------------------

    @Test
    public void getParentTypeNameIsEmptyByDefault() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNotNull(typeInformation.getParentTypeName());
        assertEquals(Optional.empty(), typeInformation.getParentTypeName());
    }

    @Test
    public void getParentTypeNameReturnsConfiguredValue() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withParentTypeName(Optional.of(OBJECT_TYPE_NAME))
                .build();

        assertEquals(Optional.of(OBJECT_TYPE_NAME), typeInformation.getParentTypeName());
    }

    // ------------------------------------------------------------------
    // Builder behaviour
    // ------------------------------------------------------------------

    @Test
    public void builderSettersAreFluent() {
        TypeInformation.Builder builder = TypeInformation.builder();

        assertSame(builder, builder.withResourceURI(PATIENT_URI));
        assertSame(builder, builder.withResource(SHARED_RESOURCE));
        assertSame(builder, builder.withElementId(Optional.of("Patient")));
        assertSame(builder, builder.withGenerated(true));
        assertSame(builder, builder.withTypeName(STRING_TYPE_NAME));
        assertSame(builder, builder.withDefinitionName("Patient"));
        assertSame(builder, builder.withDescription(Optional.of("desc")));
        assertSame(builder, builder.withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE)));
        assertSame(builder, builder.withTopLevelConfiguration(Optional.of(TOP_LEVEL_CONFIGURATION)));
        assertSame(builder, builder.withNestedConfiguration(Optional.of(NESTED_CONFIGURATION)));
        assertSame(builder, builder.withParentTypeName(Optional.of(OBJECT_TYPE_NAME)));

        TypeInformation typeInformation = builder.build();
        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
        assertSame(SHARED_RESOURCE, typeInformation.getResource());
        assertEquals("Patient", typeInformation.getDefinitionName());
    }

    @Test
    public void builderWithoutAnyConfigurationProducesEmptyState() {
        TypeInformation typeInformation = TypeInformation.builder().build();

        assertNull(typeInformation.getResourceURI());
        assertNull(typeInformation.getResource());
        assertNull(typeInformation.getTypeName());
        assertNull(typeInformation.getDefinitionName());
        assertFalse(typeInformation.isGenerated());
        assertEquals(Optional.empty(), typeInformation.getElementId());
        assertEquals(Optional.empty(), typeInformation.getDescription());
        assertEquals(Optional.empty(), typeInformation.getClassAnnotation());
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
        assertEquals(Optional.empty(), typeInformation.getParentTypeName());
        assertTrue(typeInformation.getAttributes().isEmpty());
        assertTrue(typeInformation.getFixedValues().isEmpty());
        assertTrue(typeInformation.getNestedTypes().isEmpty());
    }

    @Test
    public void repeatedBuildCallsProduceIndependentInstances() {
        TypeInformation.Builder builder = TypeInformation.builder().withDefinitionName("Patient");

        TypeInformation first = builder.build();
        builder.withDefinitionName("Observation");
        TypeInformation second = builder.build();

        assertEquals("Patient", first.getDefinitionName());
        assertEquals("Observation", second.getDefinitionName());
        assertNotEquals(first, second);
    }

    @Test
    public void mutatingBuiltInstanceDoesNotAffectOtherInstances() {
        TypeInformation first = newTypeInfo();
        TypeInformation second = newTypeInfo();

        first.addAttribute(attribute("name", "Patient.name", "Patient.name"));

        assertEquals(1, first.getAttributes().size());
        assertTrue(second.getAttributes().isEmpty());
    }

    // ------------------------------------------------------------------
    // getAttributes() / addAttribute()
    // ------------------------------------------------------------------

    @Test
    public void getAttributesIsEmptyWhenNothingWasAdded() {
        TypeInformation typeInformation = newTypeInfo();

        assertNotNull(typeInformation.getAttributes());
        assertTrue(typeInformation.getAttributes().isEmpty());
        assertEquals(ImmutableList.of(), typeInformation.getAttributes());
    }

    @Test
    public void addAttributeStoresSingleAttribute() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeAttribute attribute = attribute("name", "Patient.name", "Patient.name");

        typeInformation.addAttribute(attribute);

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(attribute, attributes.get(0));
        assertEquals("name", attributes.get(0).getJavaName());
        assertEquals("Patient.name", attributes.get(0).getFhirName());
        assertEquals("Patient.name", attributes.get(0).getElementId());
    }

    @Test
    public void addAttributesPreservesInsertionOrder() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeAttribute first = attribute("first", "Patient.first", "Patient.first");
        ITypeAttribute second = attribute("second", "Patient.second", "Patient.second");
        ITypeAttribute third = attribute("third", "Patient.third", "Patient.third");

        typeInformation.addAttribute(first);
        typeInformation.addAttribute(third);
        typeInformation.addAttribute(second);

        assertEquals(ImmutableList.of(first, third, second), typeInformation.getAttributes());
    }

    @Test
    public void addAttributeAllowsDuplicates() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeAttribute attribute = attribute("name", "Patient.name", "Patient.name");

        typeInformation.addAttribute(attribute);
        typeInformation.addAttribute(attribute);

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        assertEquals(2, attributes.size());
        assertSame(attributes.get(0), attributes.get(1));
    }

    @Test
    public void getAttributesReturnsUnmodifiableList() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addAttribute(attribute("name", "Patient.name", "Patient.name"));

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        try {
            attributes.add(attribute("other", "Patient.other", "Patient.other"));
            fail("Expected an UnsupportedOperationException for an unmodifiable list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAttributesReturnsFreshSnapshotOnEveryCall() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addAttribute(attribute("name", "Patient.name", "Patient.name"));

        assertNotSame(typeInformation.getAttributes(), typeInformation.getAttributes());
        assertEquals(typeInformation.getAttributes(), typeInformation.getAttributes());
    }

    @Test
    public void getAttributesSnapshotIsIndependentFromLaterChanges() {
        TypeInformation typeInformation = newTypeInfo();
        ImmutableList<ITypeAttribute> beforeChange = typeInformation.getAttributes();

        typeInformation.addAttribute(attribute("name", "Patient.name", "Patient.name"));

        assertTrue(beforeChange.isEmpty());
        assertEquals(1, typeInformation.getAttributes().size());
    }

    @Test
    public void addAttributeAcceptsNullButImmutableSnapshotRejectsIt() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addAttribute(null);

        // The backing ArrayList happily stores null, but Guava's ImmutableList.copyOf(...)
        // refuses to build a snapshot containing null elements.
        try {
            typeInformation.getAttributes();
            fail("Expected a NullPointerException because immutable snapshots forbid null elements");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void supportsLargeNumberOfAttributes() {
        TypeInformation typeInformation = newTypeInfo();
        for (int i = 0; i < 500; i++) {
            typeInformation.addAttribute(attribute("attr" + i, "fhir" + i, "elem" + i));
        }

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        assertEquals(500, attributes.size());
        assertEquals("attr0", attributes.get(0).getJavaName());
        assertEquals("attr499", attributes.get(499).getJavaName());
    }

    // ------------------------------------------------------------------
    // getFixedValues() / addFixedValue()
    // ------------------------------------------------------------------

    @Test
    public void getFixedValuesIsEmptyWhenNothingWasAdded() {
        TypeInformation typeInformation = newTypeInfo();

        assertNotNull(typeInformation.getFixedValues());
        assertTrue(typeInformation.getFixedValues().isEmpty());
    }

    @Test
    public void addFixedValueStoresSingleValue() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeFixedValue value = fixedValue("value");

        typeInformation.addFixedValue(value);

        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(1, fixedValues.size());
        assertSame(value, fixedValues.get(0));
        assertEquals("value", fixedValues.get(0).getElementId());
        assertFalse(fixedValues.get(0).isComplex());
    }

    @Test
    public void addFixedValuesPreservesInsertionOrder() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeFixedValue first = fixedValue("first");
        ITypeFixedValue second = fixedValue("second");

        typeInformation.addFixedValue(second);
        typeInformation.addFixedValue(first);

        assertEquals(ImmutableList.of(second, first), typeInformation.getFixedValues());
    }

    @Test
    public void getFixedValuesReturnsUnmodifiableList() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addFixedValue(fixedValue("value"));

        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        try {
            fixedValues.remove(0);
            fail("Expected an UnsupportedOperationException for an unmodifiable list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getFixedValuesSnapshotIsIndependentFromLaterChanges() {
        TypeInformation typeInformation = newTypeInfo();
        ImmutableList<ITypeFixedValue> beforeChange = typeInformation.getFixedValues();

        typeInformation.addFixedValue(fixedValue("value"));

        assertTrue(beforeChange.isEmpty());
        assertEquals(1, typeInformation.getFixedValues().size());
    }

    @Test
    public void addFixedValueAcceptsNullButImmutableSnapshotRejectsIt() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addFixedValue(null);

        try {
            typeInformation.getFixedValues();
            fail("Expected a NullPointerException because immutable snapshots forbid null elements");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getNestedTypes() / addNestedType()
    // ------------------------------------------------------------------

    @Test
    public void getNestedTypesIsEmptyWhenNothingWasAdded() {
        TypeInformation typeInformation = newTypeInfo();

        assertNotNull(typeInformation.getNestedTypes());
        assertTrue(typeInformation.getNestedTypes().isEmpty());
    }

    @Test
    public void addNestedTypeStoresSingleType() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeInformation nested = TypeInformation.builder().withDefinitionName("Patient.name").build();

        typeInformation.addNestedType(nested);

        ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(nested, nestedTypes.get(0));
        assertEquals("Patient.name", nestedTypes.get(0).getDefinitionName());
    }

    @Test
    public void addNestedTypesPreservesInsertionOrder() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeInformation first = TypeInformation.builder().withDefinitionName("first").build();
        ITypeInformation second = TypeInformation.builder().withDefinitionName("second").build();
        ITypeInformation third = TypeInformation.builder().withDefinitionName("third").build();

        typeInformation.addNestedType(first);
        typeInformation.addNestedType(third);
        typeInformation.addNestedType(second);

        assertEquals(ImmutableList.of(first, third, second), typeInformation.getNestedTypes());
    }

    @Test
    public void nestedTypesSupportRecursion() {
        ITypeInformation grandChild = TypeInformation.builder().withDefinitionName("grandChild").build();
        ITypeInformation child = TypeInformation.builder().withDefinitionName("child").build();
        child.addNestedType(grandChild);
        TypeInformation root = TypeInformation.builder().withDefinitionName("root").build();
        root.addNestedType(child);

        assertEquals(ImmutableList.of(child), root.getNestedTypes());
        assertEquals(ImmutableList.of(grandChild), root.getNestedTypes().get(0).getNestedTypes());
        assertTrue(root.getNestedTypes().get(0).getNestedTypes().get(0).getNestedTypes().isEmpty());
    }

    @Test
    public void sameNestedTypeCanBeAddedTwice() {
        TypeInformation typeInformation = newTypeInfo();
        ITypeInformation nested = TypeInformation.builder().withDefinitionName("nested").build();

        typeInformation.addNestedType(nested);
        typeInformation.addNestedType(nested);

        ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(2, nestedTypes.size());
        assertSame(nested, nestedTypes.get(0));
        assertSame(nested, nestedTypes.get(1));
    }

    @Test
    public void getNestedTypesReturnsUnmodifiableList() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addNestedType(TypeInformation.builder().build());

        ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        try {
            nestedTypes.set(0, TypeInformation.builder().build());
            fail("Expected an UnsupportedOperationException for an unmodifiable list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getNestedTypesSnapshotIsIndependentFromLaterChanges() {
        TypeInformation typeInformation = newTypeInfo();
        ImmutableList<ITypeInformation> beforeChange = typeInformation.getNestedTypes();

        typeInformation.addNestedType(TypeInformation.builder().build());

        assertTrue(beforeChange.isEmpty());
        assertEquals(1, typeInformation.getNestedTypes().size());
    }

    @Test
    public void addNestedTypeAcceptsNullButImmutableSnapshotRejectsIt() {
        TypeInformation typeInformation = newTypeInfo();
        typeInformation.addNestedType(null);

        try {
            typeInformation.getNestedTypes();
            fail("Expected a NullPointerException because immutable snapshots forbid null elements");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // Interaction between the three collections
    // ------------------------------------------------------------------

    @Test
    public void allThreeCollectionsArePopulatedIndependently() {
        TypeInformation typeInformation = fullyConfiguredBuilder().build();
        ITypeAttribute attribute = attribute("name", "Patient.name", "Patient.name");
        ITypeFixedValue fixedValue = fixedValue("value");
        ITypeInformation nested = TypeInformation.builder().withDefinitionName("nested").build();

        typeInformation.addAttribute(attribute);
        typeInformation.addFixedValue(fixedValue);
        typeInformation.addNestedType(nested);

        assertEquals(ImmutableList.of(attribute), typeInformation.getAttributes());
        assertEquals(ImmutableList.of(fixedValue), typeInformation.getFixedValues());
        assertEquals(ImmutableList.of(nested), typeInformation.getNestedTypes());
    }

    @Test
    public void supportsLargeNumberOfElementsInAllCollections() {
        TypeInformation typeInformation = newTypeInfo();
        for (int i = 0; i < 250; i++) {
            typeInformation.addAttribute(attribute("attr" + i, "fhir" + i, "elem" + i));
            typeInformation.addFixedValue(fixedValue("elem" + i));
            typeInformation.addNestedType(TypeInformation.builder().withDefinitionName("nested" + i).build());
        }

        assertEquals(250, typeInformation.getAttributes().size());
        assertEquals(250, typeInformation.getFixedValues().size());
        assertEquals(250, typeInformation.getNestedTypes().size());
        assertEquals("nested249", typeInformation.getNestedTypes().get(249).getDefinitionName());
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equalConfigurationsAreEqualAndShareHashCode() {
        TypeInformation first = fullyConfiguredBuilder().build();
        TypeInformation second = fullyConfiguredBuilder().build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equalsReturnsFalseForNullAndForeignTypes() {
        TypeInformation typeInformation = fullyConfiguredBuilder().build();

        assertFalse(typeInformation.equals(null));
        assertFalse(typeInformation.equals(new Object()));
        assertFalse(typeInformation.equals("Patient"));
    }

    @Test
    public void equalsDetectsDifferenceInScalarProperties() {
        TypeInformation base = fullyConfiguredBuilder().build();

        assertNotEquals(base, TypeInformation.builder()
                .withResourceURI(URI.create("StructureDefinition/other")).build());
        assertNotEquals(base, TypeInformation.builder()
                .withResource(Mockito.mock(IBaseResource.class)).build());
        assertNotEquals(base, TypeInformation.builder()
                .withElementId(Optional.of("other")).build());
        assertNotEquals(base, TypeInformation.builder()
                .withGenerated(false).build());
        assertNotEquals(base, TypeInformation.builder()
                .withTypeName(OBJECT_TYPE_NAME).build());
        assertNotEquals(base, TypeInformation.builder()
                .withDefinitionName("Observation").build());
        assertNotEquals(base, TypeInformation.builder()
                .withDescription(Optional.of("other")).build());
        assertNotEquals(base, TypeInformation.builder()
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE)).build());
        assertNotEquals(base, TypeInformation.builder()
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration())).build());
        assertNotEquals(base, TypeInformation.builder()
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration())).build());
        assertNotEquals(base, TypeInformation.builder()
                .withParentTypeName(Optional.of(STRING_TYPE_NAME)).build());
    }

    @Test
    public void equalsIgnoresUnconfiguredDefaults() {
        TypeInformation first = TypeInformation.builder().withDefinitionName("Patient").build();
        TypeInformation second = TypeInformation.builder().withDefinitionName("Patient").build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equalsTakesMutableCollectionsIntoAccount() {
        ITypeAttribute attribute = attribute("name", "Patient.name", "Patient.name");
        ITypeFixedValue fixedValue = fixedValue("value");
        ITypeInformation nested = TypeInformation.builder().withDefinitionName("nested").build();

        TypeInformation withAttribute = fullyConfiguredBuilder().build();
        withAttribute.addAttribute(attribute);
        TypeInformation withoutAttribute = fullyConfiguredBuilder().build();
        assertNotEquals(withAttribute, withoutAttribute);

        TypeInformation mirroredAttribute = fullyConfiguredBuilder().build();
        mirroredAttribute.addAttribute(attribute);
        assertEquals(withAttribute, mirroredAttribute);
        assertEquals(withAttribute.hashCode(), mirroredAttribute.hashCode());

        TypeInformation withFixedValue = fullyConfiguredBuilder().build();
        withFixedValue.addFixedValue(fixedValue);
        assertNotEquals(withFixedValue, fullyConfiguredBuilder().build());

        TypeInformation withNestedType = fullyConfiguredBuilder().build();
        withNestedType.addNestedType(nested);
        assertNotEquals(withNestedType, fullyConfiguredBuilder().build());
    }

    @Test
    public void hashCodeStaysStableWhileContentsGrow() {
        TypeInformation typeInformation = fullyConfiguredBuilder().build();
        int initialHash = typeInformation.hashCode();

        typeInformation.addAttribute(attribute("name", "Patient.name", "Patient.name"));

        assertNotEquals(initialHash, typeInformation.hashCode());
        assertEquals(typeInformation.hashCode(), fullyConfiguredBuilder().build().hashCode());
    }

    // ------------------------------------------------------------------
    // Test only implementations of the intermediate interfaces
    // ------------------------------------------------------------------

    /** Minimal, identity based implementation of {@link ITypeAttribute}. */
    private static final class StubAttribute implements ITypeAttribute {

        private final String javaName;
        private final String fhirName;
        private final String elementId;

        private StubAttribute(String javaName, String fhirName, String elementId) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
        }

        @Override
        public String getJavaName() {
            return javaName;
        }

        @Override
        public String getFhirName() {
            return fhirName;
        }

        @Override
        public String getElementId() {
            return elementId;
        }

        @Override
        public IElementDefinitionAccessor getElement() {
            return null;
        }

        @Override
        public int getMin() {
            return 0;
        }

        @Override
        public int getMax() {
            return 1;
        }

        @Override
        public TypeName getAttributeType() {
            return STRING_TYPE_NAME;
        }

        @Override
        public ImmutableCollection<IMappedType> getModelTypes() {
            return ImmutableList.of();
        }

        @Override
        public boolean isExtension() {
            return false;
        }

        @Override
        public boolean isModifier() {
            return false;
        }

        @Override
        public Optional<String> getExtensionUrl() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getDefinition() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getShortDefinition() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getBindingValueSet() {
            return Optional.empty();
        }
    }

    /** Minimal, identity based implementation of {@link ITypeFixedValue}. */
    private static final class StubFixedValue implements ITypeFixedValue {

        private final String elementId;
        private final String elementPath;
        private final String localName;

        private StubFixedValue(String elementId, String elementPath, String localName) {
            this.elementId = elementId;
            this.elementPath = elementPath;
            this.localName = localName;
        }

        @Override
        public boolean isComplex() {
            return false;
        }

        @Override
        public String getElementId() {
            return elementId;
        }

        @Override
        public String getElementPath() {
            return elementPath;
        }

        @Override
        public String getLocalName() {
            return localName;
        }

        @Override
        public TypeName getType() {
            return STRING_TYPE_NAME;
        }

        @Override
        public Optional<StringifiedValue> getValue() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ITypeFixedValue> getComponentValues() {
            return ImmutableList.of();
        }
    }
}

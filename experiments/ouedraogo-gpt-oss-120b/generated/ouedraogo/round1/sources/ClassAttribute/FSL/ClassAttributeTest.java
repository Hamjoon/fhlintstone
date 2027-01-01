package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;
import ca.uhn.fhir.model.api.annotation.Child;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassAttributeTest {

    /** Simple concrete implementation of {@link IMappedType} used for testing. */
    private static class SimpleMappedType implements IMappedType {
        private final Optional<String> profile;
        private final Optional<URI> profileURI;
        private final Optional<String> typeCode;
        private final Optional<URI> typeCodeURI;
        private final Optional<TypeName> preferredType;
        private final Optional<TypeName> frameworkType;
        private final Optional<TypeName> type;

        SimpleMappedType(Optional<String> profile,
                         Optional<URI> profileURI,
                         Optional<String> typeCode,
                         Optional<URI> typeCodeURI,
                         Optional<TypeName> preferredType,
                         Optional<TypeName> frameworkType,
                         Optional<TypeName> type) {
            this.profile = profile;
            this.profileURI = profileURI;
            this.typeCode = typeCode;
            this.typeCodeURI = typeCodeURI;
            this.preferredType = preferredType;
            this.frameworkType = frameworkType;
            this.type = type;
        }

        @Override public Optional<String> getProfile() { return profile; }
        @Override public Optional<URI> getProfileURI() { return profileURI; }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return typeCodeURI; }
        @Override public Optional<TypeName> getPreferredType() { return preferredType; }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
        @Override public Optional<TypeName> getType() { return type; }
    }

    /** Simple concrete implementation of {@link IClassAttributeAnnotation} used for testing. */
    private static class SimpleAnnotation implements IClassAttributeAnnotation {
        private final com.squareup.javapoet.ClassName annotation;
        private final ImmutableMap<String, Object> parameters;

        SimpleAnnotation(com.squareup.javapoet.ClassName annotation,
                         ImmutableMap<String, Object> parameters) {
            this.annotation = annotation;
            this.parameters = parameters;
        }

        @Override public com.squareup.javapoet.ClassName getAnnotation() { return annotation; }
        @Override public ImmutableMap<String, Object> getParameters() { return parameters; }
    }

    @Test
    public void testAllGettersAndToString() {
        // Build two distinct IMappedType instances
        IMappedType mapped1 = new SimpleMappedType(
                Optional.of("profile1"),
                Optional.empty(),
                Optional.of("typeCode1"),
                Optional.empty(),
                Optional.of(TypeName.INT),
                Optional.empty(),
                Optional.empty());

        IMappedType mapped2 = new SimpleMappedType(
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.of(TypeName.get(String.class)),
                Optional.of(TypeName.get(Object.class)));

        // Build a dummy annotation
        IClassAttributeAnnotation annotation = new SimpleAnnotation(
                com.squareup.javapoet.ClassName.get(Deprecated.class),
                ImmutableMap.of("since", "1.0")
        );

        ClassAttribute attr = ClassAttribute.builder()
                .withName("myName")
                .withFhirName("myFhir")
                .withElementId("elemId")
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withExtension(true)
                .withModifierExtension(false)
                .withDescription(Optional.of("A description"))
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.get(String.class))
                .withPrimitiveType(Optional.of(TypeName.BOOLEAN))
                .withModelTypes(mapped1)
                .withModelTypes(mapped2)
                .withPropertyTypes("propA")
                .withPropertyTypes("propB")
                .withBaseCastingMethod(Optional.of("castMethod"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withDefinition(Optional.of("definition text"))
                .withAnnotations(annotation)
                .build();

        // Verify getters
        assertEquals("myName", attr.getName());
        assertEquals("myFhir", attr.getFhirName());
        assertEquals("elemId", attr.getElementId());
        assertEquals(Optional.of("http://example.org/ext"), attr.getExtensionUrl());
        assertTrue(attr.isExtension());
        assertFalse(attr.isModifierExtension());
        assertEquals(Optional.of("A description"), attr.getDescription());
        assertEquals(TypeName.get(Object.class), attr.getAttributeType());
        assertEquals(TypeName.INT, attr.getActualType());
        assertEquals(TypeName.get(String.class), attr.getCreationType());
        assertEquals(Optional.of(TypeName.BOOLEAN), attr.getPrimitiveType());
        assertThat(attr.getModelTypes(), containsInAnyOrder(mapped1, mapped2));
        assertThat(attr.getPropertyTypes(), containsInAnyOrder("propA", "propB"));
        assertEquals(Optional.of("castMethod"), attr.getBaseCastingMethod());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                attr.getAccessorGenerationMode());
        assertEquals(0, attr.getMin());
        assertEquals(1, attr.getMax());
        assertFalse(attr.isDerivedFromPrimitiveType());
        assertEquals(Optional.of("definition text"), attr.getDefinition());
        assertThat(attr.getAnnotations(), contains(annotation));

        // Verify toString contains the three key fields
        String s = attr.toString();
        assertThat(s, allOf(
                containsString("myName"),
                containsString("elemId"),
                containsString(TypeName.get(Object.class).toString())
        ));
    }

    @Test
    public void testIsRepeating() {
        // max = 0  -> not repeating
        ClassAttribute notRepeating = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes()
                .withPropertyTypes()
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(0)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()
                .build();

        assertFalse(notRepeating.isRepeating());

        // max = 2  -> repeating
        ClassAttribute repeating = ClassAttribute.builder()
                .withName("r")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes()
                .withPropertyTypes()
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(2)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()
                .build();

        assertTrue(repeating.isRepeating());

        // max = Child.MAX_UNLIMITED  -> repeating
        ClassAttribute unlimited = ClassAttribute.builder()
                .withName("u")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes()
                .withPropertyTypes()
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()
                .build();

        assertTrue(unlimited.isRepeating());
    }

    @Test
    public void testIsMultiType() {
        // Single model type -> not multi‑type
        IMappedType single = new SimpleMappedType(
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ClassAttribute singleType = ClassAttribute.builder()
                .withName("single")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes(single)
                .withPropertyTypes()
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()
                .build();

        assertFalse(singleType.isMultiType());

        // Two model types -> multi‑type
        IMappedType second = new SimpleMappedType(
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ClassAttribute multiType = ClassAttribute.builder()
                .withName("multi")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes(single)
                .withModelTypes(second)
                .withPropertyTypes()
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()
                .build();

        assertTrue(multiType.isMultiType());
    }

    @Test
    public void testDefaultOptionalsAndCollections() {
        // Build with only the mandatory fields; all Optional fields should be empty,
        // and collections should be empty.
        ClassAttribute minimal = ClassAttribute.builder()
                .withName("min")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT)
                .withCreationType(TypeName.INT)
                .withModelTypes()               // no model types
                .withPropertyTypes()            // no property types
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withAnnotations()               // no annotations
                .build();

        assertEquals(Optional.empty(), minimal.getExtensionUrl());
        assertEquals(Optional.empty(), minimal.getDescription());
        assertEquals(Optional.empty(), minimal.getPrimitiveType());
        assertEquals(Optional.empty(), minimal.getBaseCastingMethod());
        assertEquals(Optional.empty(), minimal.getDefinition());

        assertTrue(minimal.getModelTypes().isEmpty());
        assertTrue(minimal.getPropertyTypes().isEmpty());
        assertTrue(minimal.getAnnotations().isEmpty());
    }
}

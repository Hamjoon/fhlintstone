package de.fhlintstone.generator.structuredefinition.code;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import de.fhlintstone.accessors.implementations.IMappedType;


import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;
import com.squareup.javapoet.ClassName;
import ca.uhn.fhir.model.api.annotation.Child;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ClassAttribute}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Builder defaults (optional fields, empty collections)</li>
 *   <li>{@link ClassAttribute#toString()}</li>
 *   <li>{@link ClassAttribute#isRepeating()}</li>
 *   <li>{@link ClassAttribute#isMultiType()}</li>
 *   <li>All getters for a typical instance</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; concrete helper implementations of the
 * {@link IMappedType} and {@link IClassAttributeAnnotation} interfaces are provided
 * inside the test class.
 */
public class ClassAttributeTest {

    /** Minimal {@link IMappedType} implementation returning empty optionals. */
    private static final class SimpleMappedType implements IMappedType {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    /** Minimal {@link IClassAttributeAnnotation} implementation. */
    private static final class SimpleAnnotation implements IClassAttributeAnnotation {
        private final ClassName annotation;
        private final ImmutableMap<String, Object> parameters;

        SimpleAnnotation(ClassName annotation, ImmutableMap<String, Object> parameters) {
            this.annotation = annotation;
            this.parameters = parameters;
        }

        @Override public ClassName getAnnotation() { return annotation; }
        @Override public ImmutableMap<String, Object> getParameters() { return parameters; }
    }

    /** Helper to create a {@link ClassAttribute} with the most common arguments. */
    private static ClassAttribute buildAttribute(
            int max,
            ImmutableCollection<IMappedType> modelTypes) {

        return ClassAttribute.builder()
                .withName("myName")
                .withFhirName("myFhir")
                .withElementId("elemId")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                // singular collections
                .modelTypes(modelTypes)
                .propertyTypes(ImmutableList.of("prop"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(max)
                .withDerivedFromPrimitiveType(false)
                .baseCastingMethod(Optional.empty())
                .annotations(ImmutableList.of())
                .build();
    }

    /** --------------------------------------------------------------------- */
    /** Test that the builder supplies the correct default values. */
    @Test
    public void builderSuppliesDefaults() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Integer.class))
                .withActualType(TypeName.get(Integer.class))
                .withCreationType(TypeName.get(Integer.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE)
                .withMin(1)
                .withMax(1)
                .withDerivedFromPrimitiveType(true)
                .baseCastingMethod(Optional.empty())
                .build();

        // Optional fields should be empty
        assertFalse(attr.getPrimitiveType().isPresent());
        assertFalse(attr.getDefinition().isPresent());

        // Collections created by @Singular should be empty, never null
        assertTrue(attr.getModelTypes().isEmpty());
        assertTrue(attr.getPropertyTypes().isEmpty());
        assertTrue(attr.getAnnotations().isEmpty());
    }

    /** --------------------------------------------------------------------- */
    /** Tests for {@link ClassAttribute#isRepeating()}. */
    @Test
    public void isRepeating_whenMaxGreaterThanOne_returnsTrue() {
        ClassAttribute attr = buildAttribute(5, ImmutableList.of());
        assertTrue(attr.isRepeating());
    }

    @Test
    public void isRepeating_whenMaxEqualsUnlimited_returnsTrue() {
        ClassAttribute attr = buildAttribute(Child.MAX_UNLIMITED, ImmutableList.of());
        assertTrue(attr.isRepeating());
    }

    @Test
    public void isRepeating_whenMaxIsOne_returnsFalse() {
        ClassAttribute attr = buildAttribute(1, ImmutableList.of());
        assertFalse(attr.isRepeating());
    }

    @Test
    public void isRepeating_whenMaxIsZero_returnsFalse() {
        ClassAttribute attr = buildAttribute(0, ImmutableList.of());
        assertFalse(attr.isRepeating());
    }

    /** --------------------------------------------------------------------- */
    /** Tests for {@link ClassAttribute#isMultiType()}. */
    @Test
    public void isMultiType_whenSingleModelType_returnsFalse() {
        ClassAttribute attr = buildAttribute(1, ImmutableList.of(new SimpleMappedType()));
        assertFalse(attr.isMultiType());
    }

    @Test
    public void isMultiType_whenNoModelTypes_returnsFalse() {
        ClassAttribute attr = buildAttribute(1, ImmutableList.of());
        assertFalse(attr.isMultiType());
    }

    @Test
    public void isMultiType_whenTwoModelTypes_returnsTrue() {
        ClassAttribute attr = buildAttribute(1,
                ImmutableList.of(new SimpleMappedType(), new SimpleMappedType()));
        assertTrue(attr.isMultiType());
    }

    /** --------------------------------------------------------------------- */
    /** Tests for {@link ClassAttribute#toString()}. */
    @Test
    public void toString_containsNameElementIdAndAttributeType() {
        TypeName attrType = TypeName.get(java.time.LocalDate.class);
        ClassAttribute attr = ClassAttribute.builder()
                .withName("birthDate")
                .withFhirName("birthDate")
                .withElementId("Patient.birthDate")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(attrType)
                .withActualType(attrType)
                .withCreationType(attrType)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .baseCastingMethod(Optional.empty())
                .build();

        String result = attr.toString();

        // Expected pattern: ClassAttribute [name=..., element=..., attributeType=...]
        assertThat(result, startsWith("ClassAttribute [name=birthDate, element=Patient.birthDate, attributeType="));
        assertThat(result, containsString(attrType.toString()));
        assertThat(result, endsWith("]"));
    }

    /** --------------------------------------------------------------------- */
    /** Verify that all getters return the values supplied to the builder. */
    @Test
    public void gettersReturnSuppliedValues() {
        TypeName attrType = TypeName.get(Double.class);
        SimpleMappedType mapped = new SimpleMappedType();
        SimpleAnnotation annotation = new SimpleAnnotation(
                ClassName.get("com.example", "MyAnno"),
                ImmutableMap.of("value", "test"));

        ClassAttribute attr = ClassAttribute.builder()
                .withName("weight")
                .withFhirName("weight")
                .withElementId("Observation.weight")
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withExtension(true)
                .withModifierExtension(true)
                .withDescription(Optional.of("Patient weight"))
                .withAttributeType(attrType)
                .withActualType(attrType)
                .withCreationType(attrType)
                .modelType(mapped)
                .propertyTypes(ImmutableList.of("prop1", "prop2"))
                .annotations(annotation)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)
                .withDerivedFromPrimitiveType(true)
                .baseCastingMethod(Optional.of("asDouble"))
                .withPrimitiveType(Optional.of(TypeName.get(double.class)))
                .definition(Optional.of("Definition text"))
                .build();

        assertEquals("weight", attr.getName());
        assertEquals("weight", attr.getFhirName());
        assertEquals("Observation.weight", attr.getElementId());
        assertEquals(Optional.of("http://example.org/ext"), attr.getExtensionUrl());
        assertTrue(attr.isExtension());
        assertTrue(attr.isModifierExtension());
        assertEquals(Optional.of("Patient weight"), attr.getDescription());
        assertEquals(attrType, attr.getAttributeType());
        assertEquals(attrType, attr.getActualType());
        assertEquals(attrType, attr.getCreationType());
        assertEquals(Optional.of(TypeName.get(double.class)), attr.getPrimitiveType());
        assertThat(attr.getModelTypes(), contains(mapped));
        assertThat(attr.getPropertyTypes(), containsInAnyOrder("prop1", "prop2"));
        assertEquals(Optional.of("asDouble"), attr.getBaseCastingMethod());
        assertTrue(attr.isMultiType() == false); // only one model type
        assertTrue(attr.isRepeating()); // max == MAX_UNLIMITED
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, attr.getAccessorGenerationMode());
        assertEquals(0, attr.getMin());
        assertEquals(Child.MAX_UNLIMITED, attr.getMax());
        assertTrue(attr.isDerivedFromPrimitiveType());
        assertEquals(Optional.of("Definition text"), attr.getDefinition());
        assertThat(attr.getAnnotations(), contains(annotation));
    }
}

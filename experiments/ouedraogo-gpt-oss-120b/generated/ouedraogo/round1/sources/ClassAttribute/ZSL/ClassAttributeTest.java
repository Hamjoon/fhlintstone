package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.TypeName;
import ca.uhn.fhir.model.api.annotation.Child;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassAttributeTest {

    /** Simple stub for {@link IMappedType}. All methods return empty Optional. */
    private static final IMappedType SIMPLE_MAPPED_TYPE = new IMappedType() {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    };

    /** Simple stub for {@link IClassAttributeAnnotation}. */
    private static final IClassAttributeAnnotation SIMPLE_ANNOTATION = new IClassAttributeAnnotation() {
        @Override public com.squareup.javapoet.ClassName getAnnotation() {
            return com.squareup.javapoet.ClassName.get(String.class);
        }
        @Override public com.google.common.collect.ImmutableMap<String, Object> getParameters() {
            return com.google.common.collect.ImmutableMap.of();
        }
    };

    /** Helper to build a baseline ClassAttribute with mandatory fields. */
    private ClassAttribute.Builder baseBuilder() {
        return ClassAttribute.builder()
                .withName("myName")
                .withFhirName("myFhir")
                .withElementId("element123")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.of("A description"))
                .withAttributeType(TypeName.INT)
                .withActualType(TypeName.INT.box())
                .withCreationType(TypeName.INT.box())
                .withPrimitiveType(Optional.of(TypeName.INT))
                .withBaseCastingMethod(Optional.of("castMethod"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withDefinition(Optional.of("def"))
                .withAnnotations(ImmutableList.of(SIMPLE_ANNOTATION));
    }

    @Test
    public void testGettersAndToString() {
        ClassAttribute attr = baseBuilder()
                .withModelTypes(ImmutableSet.of(SIMPLE_MAPPED_TYPE))
                .withPropertyTypes(ImmutableSet.of("String"))
                .build();

        // Verify all getters return the values we set
        assertEquals("myName", attr.getName());
        assertEquals("myFhir", attr.getFhirName());
        assertEquals("element123", attr.getElementId());
        assertFalse(attr.getExtensionUrl().isPresent());
        assertFalse(attr.isExtension());
        assertFalse(attr.isModifierExtension());
        assertTrue(attr.getDescription().isPresent());
        assertEquals("A description", attr.getDescription().get());
        assertEquals(TypeName.INT, attr.getAttributeType());
        assertEquals(TypeName.INT.box(), attr.getActualType());
        assertEquals(TypeName.INT.box(), attr.getCreationType());
        assertTrue(attr.getPrimitiveType().isPresent());
        assertEquals(TypeName.INT, attr.getPrimitiveType().get());
        assertTrue(attr.getBaseCastingMethod().isPresent());
        assertEquals("castMethod", attr.getBaseCastingMethod().get());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT, attr.getAccessorGenerationMode());
        assertEquals(0, attr.getMin());
        assertEquals(1, attr.getMax());
        assertFalse(attr.isDerivedFromPrimitiveType());
        assertTrue(attr.getDefinition().isPresent());
        assertEquals("def", attr.getDefinition().get());
        assertThat(attr.getAnnotations(), contains(SIMPLE_ANNOTATION));
        assertThat(attr.getModelTypes(), contains(SIMPLE_MAPPED_TYPE));
        assertThat(attr.getPropertyTypes(), contains("String"));

        // toString must contain the three key fields
        String toString = attr.toString();
        assertThat(toString, allOf(
                containsString("myName"),
                containsString("element123"),
                containsString(TypeName.INT.toString())
        ));
    }

    @Test
    public void testIsRepeatingWhenMaxGreaterThanOne() {
        ClassAttribute attr = baseBuilder()
                .withMax(5)               // > 1
                .withModelTypes(ImmutableSet.of())
                .withPropertyTypes(ImmutableSet.of())
                .build();

        assertTrue("max > 1 should be repeating", attr.isRepeating());
    }

    @Test
    public void testIsRepeatingWhenMaxIsUnlimited() {
        ClassAttribute attr = baseBuilder()
                .withMax(Child.MAX_UNLIMITED) // constant for unlimited
                .withModelTypes(ImmutableSet.of())
                .withPropertyTypes(ImmutableSet.of())
                .build();

        assertTrue("max == Child.MAX_UNLIMITED should be repeating", attr.isRepeating());
    }

    @Test
    public void testIsRepeatingWhenMaxIsOne() {
        ClassAttribute attr = baseBuilder()
                .withMax(1)               // exactly one => not repeating
                .withModelTypes(ImmutableSet.of())
                .withPropertyTypes(ImmutableSet.of())
                .build();

        assertFalse("max == 1 should not be repeating", attr.isRepeating());
    }

    @Test
    public void testIsMultiTypeTrueWhenMultipleModelTypes() {
        ClassAttribute attr = baseBuilder()
                .withModelTypes(ImmutableSet.of(SIMPLE_MAPPED_TYPE, SIMPLE_MAPPED_TYPE))
                .withPropertyTypes(ImmutableSet.of())
                .build();

        assertTrue("More than one model type should be multi‑type", attr.isMultiType());
    }

    @Test
    public void testIsMultiTypeFalseWhenZeroOrOneModelTypes() {
        // zero model types
        ClassAttribute attrZero = baseBuilder()
                .withModelTypes(ImmutableSet.of())
                .withPropertyTypes(ImmutableSet.of())
                .build();
        assertFalse("Zero model types should not be multi‑type", attrZero.isMultiType());

        // exactly one model type
        ClassAttribute attrOne = baseBuilder()
                .withModelTypes(ImmutableSet.of(SIMPLE_MAPPED_TYPE))
                .withPropertyTypes(ImmutableSet.of())
                .build();
        assertFalse("One model type should not be multi‑type", attrOne.isMultiType());
    }

    @Test
    public void testOptionalFieldsWhenEmpty() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(true)
                .withModifierExtension(true)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.BOOLEAN)
                .withActualType(TypeName.BOOLEAN.box())
                .withCreationType(TypeName.BOOLEAN.box())
                .withModelTypes(ImmutableSet.of())
                .withPropertyTypes(ImmutableSet.of())
                .withPrimitiveType(Optional.empty())
                .withBaseCastingMethod(Optional.empty())
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE)
                .withMin(2)
                .withMax(Child.MAX_UNLIMITED)
                .withDerivedFromPrimitiveType(true)
                .withDefinition(Optional.empty())
                .withAnnotations(ImmutableList.of())
                .build();

        assertFalse(attr.getExtensionUrl().isPresent());
        assertFalse(attr.getDescription().isPresent());
        assertFalse(attr.getPrimitiveType().isPresent());
        assertFalse(attr.getBaseCastingMethod().isPresent());
        assertFalse(attr.getDefinition().isPresent());
        assertTrue(attr.isRepeating()); // max is unlimited
        assertFalse(attr.isMultiType()); // no model types
    }
}

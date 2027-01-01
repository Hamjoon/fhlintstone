package de.fhlintstone.generator.structuredefinition.code;
import org.junit.jupiter.api.ClassOrderer.ClassName;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;
import com.squareup.javapoet.ClassName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import org.hl7.fhir.instance.model.api.IBase; // only for Child.MAX_UNLIMITED import
import org.hl7.fhir.instance.model.api.Child;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassAttributeTest {

    /** -----------------------------------------------------------------------
     *  Simple concrete implementations for the two interfaces that are required
     *  as builder arguments.  They deliberately return empty optionals because the
     *  tests focus on the behaviour of {@link ClassAttribute}, not on the
     *  implementations of those interfaces.
     * ----------------------------------------------------------------------- */
    private static final class SimpleMappedType implements IMappedType {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    private static final class SimpleAnnotation implements IClassAttributeAnnotation {
        @Override public ClassName getAnnotation() {
            return ClassName.get("dummy", "Dummy");
        }
        @Override public ImmutableMap<String, Object> getParameters() {
            return ImmutableMap.of();
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper method that builds a “standard” ClassAttribute instance used by many
     *  of the basic tests.
     * ----------------------------------------------------------------------- */
    private ClassAttribute buildStandardAttribute() {
        return ClassAttribute.builder()
                .withName("testName")
                .withFhirName("testFhir")
                .withElementId("elem123")
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withExtension(true)
                .withModifierExtension(false)
                .withDescription(Optional.of("A description"))
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(Integer.class))
                .withCreationType(TypeName.get(Long.class))
                .withModelTypes(new SimpleMappedType())
                .withPropertyTypes("propA")
                .withPrimitiveType(Optional.of(TypeName.get(Boolean.class)))
                .withBaseCastingMethod(Optional.of("castMethod"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withDefinition(Optional.of("def"))
                .withAnnotations(new SimpleAnnotation())
                .build();
    }

    /** --------------------------  BASIC GETTER TESTS  -------------------------- */
    @Test
    public void testGettersReturnProvidedValues() {
        ClassAttribute attr = buildStandardAttribute();

        assertEquals("testName", attr.getName());
        assertEquals("testFhir", attr.getFhirName());
        assertEquals("elem123", attr.getElementId());

        assertThat(attr.getExtensionUrl(), is(Optional.of("http://example.org/ext")));
        assertTrue(attr.isExtension());
        assertFalse(attr.isModifierExtension());

        assertThat(attr.getDescription(), is(Optional.of("A description")));

        assertEquals(TypeName.get(String.class), attr.getAttributeType());
        assertEquals(TypeName.get(Integer.class), attr.getActualType());
        assertEquals(TypeName.get(Long.class), attr.getCreationType());

        assertThat(attr.getModelTypes(), hasSize(1));
        assertThat(attr.getPropertyTypes(), hasSize(1));
        assertThat(attr.getPropertyTypes(), contains("propA"));

        assertThat(attr.getPrimitiveType(), is(Optional.of(TypeName.get(Boolean.class))));
        assertThat(attr.getBaseCastingMethod(), is(Optional.of("castMethod")));

        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                attr.getAccessorGenerationMode());

        assertEquals(0, attr.getMin());
        assertEquals(1, attr.getMax());

        assertFalse(attr.isDerivedFromPrimitiveType());

        assertThat(attr.getDefinition(), is(Optional.of("def")));

        assertThat(attr.getAnnotations(), hasSize(1));
    }

    @Test
    public void testOptionalFieldsAbsentWhenNotProvided() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withModelTypes()
                .withPropertyTypes()
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(0)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertThat(attr.getExtensionUrl(), is(Optional.empty()));
        assertThat(attr.getDescription(), is(Optional.empty()));
        assertThat(attr.getPrimitiveType(), is(Optional.empty()));
        assertThat(attr.getBaseCastingMethod(), is(Optional.empty()));
        assertThat(attr.getDefinition(), is(Optional.empty()));
    }

    /** --------------------------  toString() TEST  -------------------------- */
    @Test
    public void testToStringContainsKeyFields() {
        ClassAttribute attr = buildStandardAttribute();
        String s = attr.toString();

        assertThat(s, allOf(
                containsString("ClassAttribute"),
                containsString("name=testName"),
                containsString("element=elem123"),
                containsString("attributeType=" + attr.getAttributeType())
        ));
    }

    /** --------------------------  isRepeating() TESTS  -------------------------- */
    @Test
    public void testIsRepeatingFalseWhenMaxIsOneOrZero() {
        ClassAttribute attrZero = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(0)
                .withDerivedFromPrimitiveType(false)
                .build();

        ClassAttribute attrOne = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertFalse(attrZero.isRepeating());
        assertFalse(attrOne.isRepeating());
    }

    @Test
    public void testIsRepeatingTrueWhenMaxGreaterThanOne() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(5)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertTrue(attr.isRepeating());
    }

    @Test
    public void testIsRepeatingTrueWhenMaxIsUnlimited() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)   // unlimited = -1 in HAPI‑FHIR
                .withDerivedFromPrimitiveType(false)
                .build();

        assertTrue(attr.isRepeating());
    }

    /** --------------------------  isMultiType() TESTS  -------------------------- */
    @Test
    public void testIsMultiTypeFalseWhenSingleModelType() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withModelTypes(new SimpleMappedType())   // one element
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertFalse(attr.isMultiType());
    }

    @Test
    public void testIsMultiTypeTrueWhenMultipleModelTypes() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("e")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withModelTypes(new SimpleMappedType())
                .withModelTypes(new SimpleMappedType())   // second element -> size = 2
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertTrue(attr.isMultiType());
    }

    /** --------------------------  Edge‑case: negative min / max -------------------------- */
    @Test
    public void testBuilderAcceptsNegativeMinAndMaxValues() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("neg")
                .withFhirName("negFhir")
                .withElementId("negId")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(false)
                .withDescription(Optional.empty())
                .withAttributeType(TypeName.get(Object.class))
                .withActualType(TypeName.get(Object.class))
                .withCreationType(TypeName.get(Object.class))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(-5)
                .withMax(-1)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertEquals(-5, attr.getMin());
        assertEquals(-1, attr.getMax());
        // According to the implementation, max <= 1 is *not* repeating
        assertFalse(attr.isRepeating());
    }

    /** --------------------------  Collection immutability sanity check -------------------------- */
    @Test
    public void testCollectionsReturnedByGettersAreImmutable() {
        ClassAttribute attr = buildStandardAttribute();

        // The returned collections are Guava immutable collections – attempts to modify
        // should throw UnsupportedOperationException.
        try {
            attr.getModelTypes().add(new SimpleMappedType());
            fail("Expected UnsupportedOperationException when mutating modelTypes");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        try {
            attr.getPropertyTypes().add("newProp");
            fail("Expected UnsupportedOperationException when mutating propertyTypes");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        try {
            attr.getAnnotations().add(new SimpleAnnotation());
            fail("Expected UnsupportedOperationException when mutating annotations");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }
}

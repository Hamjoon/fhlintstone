package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableCollection;
import de.fhlintstone.accessors.implementations.IMappedType;
import java.util.Optional;
import org.junit.Test;

/**
 * Tests for {@link TypeAttribute}.
 */
public class TypeAttributeTest {

    /**
     * Builds a "fully configured" attribute. Used as baseline for equality checks.
     */
    private static TypeAttribute base() {
        return TypeAttribute.builder()
                .withJavaName("identifier")
                .withFhirName("Patient.identifier")
                .withElementId("Patient.identifier")
                .withMin(0)
                .withMax(1)
                .withExtension(false)
                .withModifier(false)
                .withExtensionUrl(Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"))
                .withDefinition(Optional.of("the identifier definition"))
                .withShortDefinition(Optional.of("id definition"))
                .withBindingValueSet(Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))
                .build();
    }

    @Test
    public void testBuilderDefaults() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertNull(attribute.getJavaName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getElement());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());
        assertNull(attribute.getAttributeType());
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifier());
        assertEquals(Optional.empty(), attribute.getExtensionUrl());
        assertEquals(Optional.empty(), attribute.getDefinition());
        assertEquals(Optional.empty(), attribute.getShortDefinition());
        assertEquals(Optional.empty(), attribute.getBindingValueSet());

        assertNotNull(attribute.getModelTypes());
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void testGettersReturnConfiguredValues() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("birthdate")
                .withFhirName("Patient.birthDate")
                .withElementId("Patient.birthDate")
                .withMin(1)
                .withMax(1)
                .withExtension(true)
                .withModifier(true)
                .withExtensionUrl(Optional.of("http://example.org/StructureDefinition/ext"))
                .withDefinition(Optional.of("date of birth"))
                .withShortDefinition(Optional.of("birth date"))
                .withBindingValueSet(Optional.of("http://example.org/ValueSet/vs"))
                .build();

        assertEquals("birthdate", attribute.getJavaName());
        assertEquals("Patient.birthDate", attribute.getFhirName());
        assertEquals("Patient.birthDate", attribute.getElementId());
        assertEquals(1, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isExtension());
        assertTrue(attribute.isModifier());
        assertEquals(Optional.of("http://example.org/StructureDefinition/ext"), attribute.getExtensionUrl());
        assertEquals(Optional.of("date of birth"), attribute.getDefinition());
        assertEquals(Optional.of("birth date"), attribute.getShortDefinition());
        assertEquals(Optional.of("http://example.org/ValueSet/vs"), attribute.getBindingValueSet());
    }

    @Test
    public void testCardinalityIsNotRestricted() {
        TypeAttribute zeroToOne = TypeAttribute.builder()
                .withMin(0)
                .withMax(1)
                .build();
        assertEquals(0, zeroToOne.getMin());
        assertEquals(1, zeroToOne.getMax());

        TypeAttribute many = TypeAttribute.builder()
                .withMin(3)
                .withMax(Integer.MAX_VALUE)
                .build();
        assertEquals(3, many.getMin());
        assertEquals(Integer.MAX_VALUE, many.getMax());

        TypeAttribute extreme = TypeAttribute.builder()
                .withMin(Integer.MIN_VALUE)
                .withMax(-1)
                .build();
        assertEquals(Integer.MIN_VALUE, extreme.getMin());
        assertEquals(-1, extreme.getMax());
    }

    @Test
    public void testLastSetterWins() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("first")
                .withJavaName("second")
                .withFhirName("A.b")
                .withFhirName("C.d")
                .withMin(5)
                .withMin(7)
                .withDefinition(Optional.of("old"))
                .withDefinition(Optional.of("new"))
                .build();

        assertEquals("second", attribute.getJavaName());
        assertEquals("C.d", attribute.getFhirName());
        assertEquals(7, attribute.getMin());
        assertEquals(Optional.of("new"), attribute.getDefinition());
    }

    @Test
    public void testOptionalFieldsCanBeExplicitlyEmpty() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("name")
                .withExtensionUrl(Optional.empty())
                .withDefinition(Optional.empty())
                .withShortDefinition(Optional.empty())
                .withBindingValueSet(Optional.empty())
                .build();

        assertEquals(Optional.empty(), attribute.getExtensionUrl());
        assertEquals(Optional.empty(), attribute.getDefinition());
        assertEquals(Optional.empty(), attribute.getShortDefinition());
        assertEquals(Optional.empty(), attribute.getBindingValueSet());
        assertTrue(attribute.getDefinition().isPresent() == false);
    }

    @Test
    public void testOptionalFieldsMayContainEmptyStrings() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("")
                .withFhirName("")
                .withElementId("")
                .withDefinition(Optional.of(""))
                .withShortDefinition(Optional.of(""))
                .withExtensionUrl(Optional.of(""))
                .withBindingValueSet(Optional.of(""))
                .build();

        assertEquals("", attribute.getJavaName());
        assertEquals("", attribute.getFhirName());
        assertEquals("", attribute.getElementId());
        assertEquals(Optional.of(""), attribute.getDefinition());
        assertEquals(Optional.of(""), attribute.getShortDefinition());
        assertEquals(Optional.of(""), attribute.getExtensionUrl());
        assertEquals(Optional.of(""), attribute.getBindingValueSet());
    }

    @Test
    public void testModelTypesIsAnEmptyImmutableCollection() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("value")
                .build();

        ImmutableCollection<IMappedType> modelTypes = attribute.getModelTypes();
        assertNotNull(modelTypes);
        assertThat(modelTypes, instanceOf(ImmutableCollection.class));
        assertTrue(modelTypes.isEmpty());
        assertEquals(0, modelTypes.size());

        // every build exposes an equivalent (and independently created) collection
        TypeAttribute other = TypeAttribute.builder().withJavaName("value").build();
        assertEquals(modelTypes, other.getModelTypes());
        assertEquals(modelTypes.hashCode(), other.getModelTypes().hashCode());
    }

    @Test
    public void testTypeAttributeIsAnITypeAttribute() {
        ITypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("active")
                .withFhirName("Patient.active")
                .withElementId("Patient.active")
                .withMin(1)
                .withMax(1)
                .withExtension(true)
                .withModifier(false)
                .withDefinition(Optional.of("whether the patient record is active"))
                .build();

        assertTrue(attribute instanceof TypeAttribute);
        assertEquals("active", attribute.getJavaName());
        assertEquals("Patient.active", attribute.getFhirName());
        assertEquals("Patient.active", attribute.getElementId());
        assertEquals(1, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isExtension());
        assertFalse(attribute.isModifier());
        assertEquals(Optional.of("whether the patient record is active"), attribute.getDefinition());
        assertEquals(Optional.empty(), attribute.getShortDefinition());
        assertEquals(Optional.empty(), attribute.getExtensionUrl());
        assertEquals(Optional.empty(), attribute.getBindingValueSet());
        assertNull(attribute.getElement());
        assertNull(attribute.getAttributeType());
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void testEqualsAndHashCode() {
        TypeAttribute first = base();
        TypeAttribute second = base();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());

        assertFalse(first.equals(null));
        assertFalse(first.equals("TypeAttribute [javaName=identifier, fhirName=Patient.identifier, definition=Optional[the identifier definition]]"));
    }

    @Test
    public void testEqualsIsSensitiveOnEveryField() {
        TypeAttribute reference = base();

        // javaName
        assertFalse(reference.equals(base2("other", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // fhirName
        assertFalse(reference.equals(base2("identifier", "Other.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // elementId
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Other.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // min
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 1, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // max
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 2,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // extension
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                true, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // modifier
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, true, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // extensionUrl
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://example.org/other"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // definition
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("another definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // shortDefinition
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("another short"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"))));

        // bindingValueSet
        assertFalse(reference.equals(base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://example.org/other-value-set"))));

        // sanity: identical parameters are still equal
        assertEquals(reference, base2("identifier", "Patient.identifier", "Patient.identifier", 0, 1,
                false, false, Optional.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm"),
                Optional.of("the identifier definition"), Optional.of("id definition"),
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender")));
    }

    private static TypeAttribute base2(String javaName, String fhirName, String elementId, int min, int max,
            boolean extension, boolean modifier, Optional<String> extensionUrl, Optional<String> definition,
            Optional<String> shortDefinition, Optional<String> bindingValueSet) {
        return TypeAttribute.builder()
                .withJavaName(javaName)
                .withFhirName(fhirName)
                .withElementId(elementId)
                .withMin(min)
                .withMax(max)
                .withExtension(extension)
                .withModifier(modifier)
                .withExtensionUrl(extensionUrl)
                .withDefinition(definition)
                .withShortDefinition(shortDefinition)
                .withBindingValueSet(bindingValueSet)
                .build();
    }

    @Test
    public void testToString() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("value")
                .withFhirName("Observation.value[x]")
                .withDefinition(Optional.of("Quantity simplifie"))
                .build();

        assertEquals("TypeAttribute [javaName=value, fhirName=Observation.value[x], definition=Optional[Quantity simplifie]]",
                attribute.toString());
        assertTrue(attribute.toString().contains("javaName=value"));
        assertTrue(attribute.toString().startsWith("TypeAttribute ["));
        assertTrue(attribute.toString().endsWith("]"));
    }

    @Test
    public void testToStringWithDefaults() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertEquals("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]",
                attribute.toString());
    }

    @Test
    public void testToStringUsesOptionalRepresentationOfNullFields() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("text")
                .withDefinition(Optional.empty())
                .build();

        assertEquals("TypeAttribute [javaName=text, fhirName=null, definition=Optional.empty]",
                attribute.toString());
    }
}

package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link TypeAttribute}.
 */
public class TypeAttributeTest {

    private static final String JAVA_NAME = "family";
    private static final String FHIR_NAME = "family";
    private static final String ELEMENT_ID = "HumanName.family";
    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/humanname-family";
    private static final String DEFINITION = "A human's family name (also called surname).";
    private static final String SHORT_DEFINITION = "A family name of a human.";
    private static final String BINDING_VALUE_SET = "http://hl7.org/fhir/ValueSet/name-use";

    // ----------------------------------------------------------------- helpers

    /** Builds a fully populated builder around the given element accessor. */
    private static TypeAttribute.TypeAttributeBuilder fullBuilder(IElementDefinitionAccessor element) {
        return TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .withElementId(ELEMENT_ID)
                .withElement(element)
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(String.class))
                .withExtension(true)
                .withModifier(false)
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withDefinition(Optional.of(DEFINITION))
                .withShortDefinition(Optional.of(SHORT_DEFINITION))
                .withBindingValueSet(Optional.of(BINDING_VALUE_SET));
    }

    private static IElementDefinitionAccessor newElement() {
        return Mockito.mock(IElementDefinitionAccessor.class);
    }

    private static TypeAttribute fullAttribute() {
        return fullBuilder(newElement()).build();
    }

    // ---------------------------------------------- basic functionality tests

    @Test
    public void testTypeAttributeImplementsITypeAttribute() {
        ITypeAttribute attribute = fullAttribute();
        assertThat(attribute, Matchers.instanceOf(TypeAttribute.class));
        assertThat(attribute.getJavaName(), Matchers.equalTo(JAVA_NAME));
    }

    @Test
    public void testGetJavaNameReturnsConfiguredValue() {
        assertEquals(JAVA_NAME, fullAttribute().getJavaName());
    }

    @Test
    public void testGetFhirNameReturnsConfiguredValue() {
        assertEquals(FHIR_NAME, fullAttribute().getFhirName());
    }

    @Test
    public void testGetElementIdReturnsConfiguredValue() {
        assertEquals(ELEMENT_ID, fullAttribute().getElementId());
    }

    @Test
    public void testGetElementReturnsTheConfiguredElementInstance() {
        IElementDefinitionAccessor element = newElement();
        TypeAttribute attribute = fullBuilder(element).build();

        assertSame(element, attribute.getElement());
    }

    @Test
    public void testGetMinAndMaxReturnConfiguredCardinality() {
        TypeAttribute attribute = fullBuilder(newElement()).withMin(2).withMax(5).build();

        assertEquals(2, attribute.getMin());
        assertEquals(5, attribute.getMax());
    }

    @Test
    public void testGetAttributeTypeReturnsConfiguredTypeName() {
        TypeName expected = TypeName.get(String.class);
        TypeAttribute attribute = fullBuilder(newElement()).withAttributeType(expected).build();

        assertSame(expected, attribute.getAttributeType());
        assertEquals(TypeName.get(String.class), attribute.getAttributeType());
    }

    @Test
    public void testGetModelTypesIsEmptyWhenNoModelTypesWereConfigured() {
        ImmutableCollection<IMappedType> modelTypes = fullAttribute().getModelTypes();

        assertNotNull(modelTypes);
        assertTrue(modelTypes.isEmpty());
    }

    @Test
    public void testIsExtensionReflectsConfiguredFlag() {
        assertTrue(fullBuilder(newElement()).withExtension(true).build().isExtension());
        assertFalse(fullBuilder(newElement()).withExtension(false).build().isExtension());
    }

    @Test
    public void testIsModifierReflectsConfiguredFlag() {
        assertTrue(fullBuilder(newElement()).withModifier(true).build().isModifier());
        assertFalse(fullBuilder(newElement()).withModifier(false).build().isModifier());
    }

    @Test
    public void testGetExtensionUrlReturnsConfiguredValue() {
        assertEquals(Optional.of(EXTENSION_URL), fullAttribute().getExtensionUrl());
    }

    @Test
    public void testGetDefinitionReturnsConfiguredValue() {
        assertEquals(Optional.of(DEFINITION), fullAttribute().getDefinition());
    }

    @Test
    public void testGetShortDefinitionReturnsConfiguredValue() {
        assertEquals(Optional.of(SHORT_DEFINITION), fullAttribute().getShortDefinition());
    }

    @Test
    public void testGetBindingValueSetReturnsConfiguredValue() {
        assertEquals(Optional.of(BINDING_VALUE_SET), fullAttribute().getBindingValueSet());
    }

    @Test
    public void testGettersAreRepeatable() {
        TypeAttribute attribute = fullAttribute();

        for (int i = 0; i < 3; i++) {
            assertEquals(JAVA_NAME, attribute.getJavaName());
            assertEquals(FHIR_NAME, attribute.getFhirName());
            assertEquals(ELEMENT_ID, attribute.getElementId());
            assertEquals(0, attribute.getMin());
            assertEquals(1, attribute.getMax());
            assertTrue(attribute.isExtension());
            assertFalse(attribute.isModifier());
            assertEquals(Optional.of(DEFINITION), attribute.getDefinition());
            assertEquals(Optional.of(SHORT_DEFINITION), attribute.getShortDefinition());
            assertEquals(Optional.of(BINDING_VALUE_SET), attribute.getBindingValueSet());
            assertEquals(Optional.of(EXTENSION_URL), attribute.getExtensionUrl());
        }
    }

    @Test
    public void testToStringContainsJavaNameFhirNameAndDefinition() {
        TypeAttribute attribute = fullAttribute();

        String expected = "TypeAttribute [javaName=" + JAVA_NAME
                + ", fhirName=" + FHIR_NAME
                + ", definition=Optional[" + DEFINITION + "]]";

        assertEquals(expected, attribute.toString());
        assertThat(attribute.toString(), Matchers.containsString("TypeAttribute"));
    }

    @Test
    public void testToStringRendersMissingDefinitionAsOptionalEmpty() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("x")
                .withFhirName("y")
                .build();

        assertEquals("TypeAttribute [javaName=x, fhirName=y, definition=Optional.empty]",
                attribute.toString());
    }

    @Test
    public void testEqualsAndHashCodeForEquivalentInstances() {
        IElementDefinitionAccessor element = newElement();

        TypeAttribute first = fullBuilder(element).build();
        TypeAttribute second = fullBuilder(element).build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // ------------------------------------------------- edge case / exception

    @Test
    public void testBuilderDefaultsWhenNothingIsConfigured() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertNull(attribute.getJavaName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getElement());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());
        assertNull(attribute.getAttributeType());
        assertNotNull(attribute.getModelTypes());
        assertTrue(attribute.getModelTypes().isEmpty());
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifier());
        assertEquals(Optional.empty(), attribute.getExtensionUrl());
        assertEquals(Optional.empty(), attribute.getDefinition());
        assertEquals(Optional.empty(), attribute.getShortDefinition());
        assertEquals(Optional.empty(), attribute.getBindingValueSet());
    }

    @Test
    public void testNullStringsAreAcceptedWithoutValidation() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(null)
                .withFhirName(null)
                .withElementId(null)
                .build();

        assertNull(attribute.getJavaName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
    }

    @Test
    public void testNullElementAndNullTypeNameAreAccepted() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withElement(null)
                .withAttributeType(null)
                .build();

        assertNull(attribute.getElement());
        assertNull(attribute.getAttributeType());
    }

    @Test
    public void testExplicitlyNullOptionalValueIsStoredAsNull() {
        TypeAttribute attribute = fullBuilder(newElement()).withDefinition(null).build();

        assertNull(attribute.getDefinition());
        assertFalse(attribute.toString().contains("Optional.empty"));
    }

    @Test
    public void testEmptyStringsArePreserved() {
        TypeAttribute attribute = fullBuilder(newElement())
                .withJavaName("")
                .withFhirName("")
                .withElementId("")
                .withDefinition(Optional.of(""))
                .build();

        assertEquals("", attribute.getJavaName());
        assertEquals("", attribute.getFhirName());
        assertEquals("", attribute.getElementId());
        assertEquals(Optional.of(""), attribute.getDefinition());
    }

    @Test
    public void testEmptyOptionalDiffersFromPresentBlankOptional() {
        TypeAttribute absent = fullBuilder(newElement()).withDefinition(Optional.empty()).build();
        TypeAttribute blank = fullBuilder(newElement()).withDefinition(Optional.of("")).build();

        assertEquals(Optional.empty(), absent.getDefinition());
        assertEquals(Optional.of(""), blank.getDefinition());
        assertFalse(absent.equals(blank));
        assertTrue(blank.toString().contains("Optional[]"));
    }

    @Test
    public void testNegativeCardinalityIsAccepted() {
        TypeAttribute attribute = fullBuilder(newElement()).withMin(-3).withMax(-1).build();

        assertEquals(-3, attribute.getMin());
        assertEquals(-1, attribute.getMax());
    }

    @Test
    public void testExtremeCardinalityValuesAreAccepted() {
        TypeAttribute attribute = fullBuilder(newElement())
                .withMin(Integer.MIN_VALUE)
                .withMax(Integer.MAX_VALUE)
                .build();

        assertEquals(Integer.MIN_VALUE, attribute.getMin());
        assertEquals(Integer.MAX_VALUE, attribute.getMax());
    }

    @Test
    public void testMinGreaterThanMaxIsNotRejected() {
        TypeAttribute attribute = fullBuilder(newElement()).withMin(10).withMax(1).build();

        assertEquals(10, attribute.getMin());
        assertEquals(1, attribute.getMax());
    }

    @Test
    public void testUnicodeAndSpecialCharactersArePreserved() {
        String exotic = "Pr\u00e9nom\u00b7\u00d1o\u00f1o \"quoted\" \\backslash\\ \n\t";

        TypeAttribute attribute = fullBuilder(newElement())
                .withJavaName(exotic)
                .withFhirName(exotic)
                .withDefinition(Optional.of(exotic))
                .build();

        assertEquals(exotic, attribute.getJavaName());
        assertEquals(exotic, attribute.getFhirName());
        assertEquals(Optional.of(exotic), attribute.getDefinition());
        assertTrue(attribute.toString().contains(exotic));
    }

    @Test
    public void testVeryLongNamesAreSupported() {
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            buffer.append('a');
        }
        String longName = buffer.toString();

        TypeAttribute attribute = fullBuilder(newElement())
                .withJavaName(longName)
                .withElementId(longName)
                .build();

        assertEquals(longName, attribute.getJavaName());
        assertEquals(longName, attribute.getElementId());
    }

    @Test
    public void testToStringHandlesCompletelyUnsetAttribute() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertEquals("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]",
                attribute.toString());
    }

    @Test
    public void testModelTypesCollectionIsUnmodifiable() {
        ImmutableCollection<IMappedType> modelTypes = fullAttribute().getModelTypes();

        try {
            modelTypes.add(Mockito.mock(IMappedType.class));
            fail("Expected an UnsupportedOperationException when modifying the model types");
        } catch (UnsupportedOperationException expected) {
            // the collection handed out by the getter must stay immutable
        }

        assertTrue(modelTypes.isEmpty());
    }

    @Test
    public void testRepeatedModelTypesCallsReturnEquivalentCollections() {
        TypeAttribute attribute = fullAttribute();

        assertEquals(attribute.getModelTypes(), attribute.getModelTypes());
        assertEquals(attribute.getModelTypes().hashCode(), attribute.getModelTypes().hashCode());
    }

    @Test
    public void testEqualsIsReflexive() {
        TypeAttribute attribute = fullAttribute();

        assertEquals(attribute, attribute);
    }

    @Test
    public void testEqualsIsFalseForNullAndForeignObjects() {
        TypeAttribute attribute = fullAttribute();

        assertFalse(attribute.equals(null));
        assertFalse(attribute.equals(new Object()));
        assertFalse(attribute.equals(JAVA_NAME));
    }

    @Test
    public void testEqualsIsTransitive() {
        IElementDefinitionAccessor element = newElement();

        TypeAttribute a = fullBuilder(element).build();
        TypeAttribute b = fullBuilder(element).build();
        TypeAttribute c = fullBuilder(element).build();

        assertEquals(a, b);
        assertEquals(b, c);
        assertEquals(a, c);
    }

    @Test
    public void testEveryPropertyContributesToEquality() {
        IElementDefinitionAccessor element = newElement();
        TypeAttribute base = fullBuilder(element).build();

        assertEquals(base, fullBuilder(element).build());

        assertFalse(base.equals(fullBuilder(element).withJavaName("other").build()));
        assertFalse(base.equals(fullBuilder(element).withFhirName("other").build()));
        assertFalse(base.equals(fullBuilder(element).withElementId("other").build()));
        assertFalse(base.equals(fullBuilder(newElement()).build()));
        assertFalse(base.equals(fullBuilder(element).withMin(1).build()));
        assertFalse(base.equals(fullBuilder(element).withMax(2).build()));
        assertFalse(base.equals(fullBuilder(element).withAttributeType(TypeName.get(Integer.class)).build()));
        assertFalse(base.equals(fullBuilder(element).withExtension(false).build()));
        assertFalse(base.equals(fullBuilder(element).withModifier(true).build()));
        assertFalse(base.equals(fullBuilder(element).withExtensionUrl(Optional.of("http://example.org")).build()));
        assertFalse(base.equals(fullBuilder(element).withDefinition(Optional.of("other")).build()));
        assertFalse(base.equals(fullBuilder(element).withShortDefinition(Optional.of("other")).build()));
        assertFalse(base.equals(fullBuilder(element).withBindingValueSet(Optional.of("other")).build()));
    }

    @Test
    public void testAttributesWithDifferentElementReferencesAreNotEqual() {
        TypeAttribute first = fullBuilder(newElement()).build();
        TypeAttribute second = fullBuilder(newElement()).build();

        assertFalse(first.equals(second));
    }

    @Test
    public void testHashCodeIsStableForUnmodifiedInstances() {
        TypeAttribute attribute = fullAttribute();
        int expected = attribute.hashCode();

        for (int i = 0; i < 5; i++) {
            assertEquals(expected, attribute.hashCode());
        }
    }

    @Test
    public void testRepeatedBuildsFromTheSameBuilderProduceEqualInstances() {
        TypeAttribute.TypeAttributeBuilder builder = fullBuilder(newElement());

        TypeAttribute first = builder.build();
        TypeAttribute second = builder.build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testBuiltInstancesAreNotAffectedByLaterBuilderChanges() {
        TypeAttribute.TypeAttributeBuilder builder = fullBuilder(newElement());
        TypeAttribute first = builder.build();

        builder.withJavaName("changed").withMin(9).withExtension(false);
        TypeAttribute second = builder.build();

        assertEquals(JAVA_NAME, first.getJavaName());
        assertEquals(0, first.getMin());
        assertTrue(first.isExtension());

        assertEquals("changed", second.getJavaName());
        assertEquals(9, second.getMin());
        assertFalse(second.isExtension());
    }
}

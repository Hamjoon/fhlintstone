
/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import java.util.Optional;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link TypeAttribute}.
 */
public class TypeAttributeTest {

    private static final String JAVA_NAME = "PatientAdministrativeGender";

    private static final String FHIR_NAME = "Patient.administrativeGender";

    private static final String ELEMENT_ID = "Patient.administrativeGender";

    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/example";

    private static final String DEFINITION = "The gender of a patient.";

    private static final String SHORT_DEFINITION = "gender";

    private static final String BINDING_VALUE_SET = "http://hl7.org/fhir/ValueSet/administrative-gender";

    private static final TypeName ATTRIBUTE_TYPE = TypeName.get(Object.class);

    /**
     * Returns a builder that has every scalar and optional attribute populated.
     */
    private static TypeAttribute.Builder populatedBuilder() {
        return TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .withElementId(ELEMENT_ID)
                .withElement((IElementDefinitionAccessor) null)
                .withMin(0)
                .withMax(1)
                .withAttributeType(ATTRIBUTE_TYPE)
                .withExtension(false)
                .withModifier(true)
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withDefinition(Optional.of(DEFINITION))
                .withShortDefinition(Optional.of(SHORT_DEFINITION))
                .withBindingValueSet(Optional.of(BINDING_VALUE_SET));
    }

    private static TypeAttribute populatedAttribute() {
        return populatedBuilder().build();
    }

    private static void assertDiffers(TypeAttribute base, TypeAttribute variant) {
        assertThat(base, not(equalTo(variant)));
        assertThat(variant, not(equalTo(base)));
        assertNotEquals(base, variant);
        assertFalse(base.equals(variant));
        assertFalse(variant.equals(base));
    }

    @Test
    public void testImplementsITypeAttribute() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute, instanceOf(TypeAttribute.class));
        assertThat((ITypeAttribute) attribute, instanceOf(ITypeAttribute.class));
    }

    @Test
    public void testBuilderPopulatesAllScalarAttributes() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute.getJavaName(), equalTo(JAVA_NAME));
        assertThat(attribute.getFhirName(), equalTo(FHIR_NAME));
        assertThat(attribute.getElementId(), equalTo(ELEMENT_ID));
        assertThat(attribute.getMin(), equalTo(0));
        assertThat(attribute.getMax(), equalTo(1));
        assertThat(attribute.getAttributeType(), sameInstance(ATTRIBUTE_TYPE));
        assertThat(attribute.isExtension(), is(false));
        assertThat(attribute.isModifier(), is(true));
    }

    @Test
    public void testBuilderPopulatesAllOptionalAttributes() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute.getExtensionUrl(), equalTo(Optional.of(EXTENSION_URL)));
        assertThat(attribute.getDefinition(), equalTo(Optional.of(DEFINITION)));
        assertThat(attribute.getShortDefinition(), equalTo(Optional.of(SHORT_DEFINITION)));
        assertThat(attribute.getBindingValueSet(), equalTo(Optional.of(BINDING_VALUE_SET)));
    }

    @Test
    public void testElementIsNullWhenNotSet() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute.getElement(), nullValue());
    }

    @Test
    public void testDefaultsAreEmptyOrNull() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertThat(attribute.getJavaName(), nullValue());
        assertThat(attribute.getFhirName(), nullValue());
        assertThat(attribute.getElementId(), nullValue());
        assertThat(attribute.getElement(), nullValue());
        assertThat(attribute.getAttributeType(), nullValue());
        assertThat(attribute.getMin(), equalTo(0));
        assertThat(attribute.getMax(), equalTo(0));
        assertThat(attribute.isExtension(), is(false));
        assertThat(attribute.isModifier(), is(false));
        assertThat(attribute.getExtensionUrl(), equalTo(Optional.empty()));
        assertThat(attribute.getDefinition(), equalTo(Optional.empty()));
        assertThat(attribute.getShortDefinition(), equalTo(Optional.empty()));
        assertThat(attribute.getBindingValueSet(), equalTo(Optional.empty()));
    }

    @Test
    public void testModelTypesIsEmptyImmutableCollectionByDefault() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        ImmutableCollection<IMappedType> modelTypes = attribute.getModelTypes();

        assertThat(modelTypes, notNullValue());
        assertTrue(modelTypes.isEmpty());
        assertEquals(0, modelTypes.size());
    }

    @Test
    public void testWithModelTypesAcceptsEmptyCollection() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withModelTypes(ImmutableList.<IMappedType>of())
                .build();

        assertThat(attribute.getModelTypes(), notNullValue());
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void testClearModelTypesProducesEmptyCollection() {
        TypeAttribute attribute = TypeAttribute.builder()
                .clearModelTypes()
                .withJavaName(JAVA_NAME)
                .build();

        assertTrue(attribute.getModelTypes().isEmpty());
        assertThat(attribute.getJavaName(), equalTo(JAVA_NAME));
    }

    @Test
    public void testGettersReturnStableValuesOnRepeatedInvocation() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute.getJavaName(), equalTo(attribute.getJavaName()));
        assertThat(attribute.getFhirName(), equalTo(attribute.getFhirName()));
        assertThat(attribute.getElementId(), equalTo(attribute.getElementId()));
        assertThat(attribute.getAttributeType(), sameInstance(attribute.getAttributeType()));
        assertThat(attribute.getModelTypes(), sameInstance(attribute.getModelTypes()));
        assertThat(attribute.getDefinition(), equalTo(attribute.getDefinition()));
        assertThat(attribute.getExtensionUrl(), equalTo(attribute.getExtensionUrl()));
        assertThat(attribute.getShortDefinition(), equalTo(attribute.getShortDefinition()));
        assertThat(attribute.getBindingValueSet(), equalTo(attribute.getBindingValueSet()));
        assertThat(attribute.getMin(), equalTo(attribute.getMin()));
        assertThat(attribute.getMax(), equalTo(attribute.getMax()));
    }

    @Test
    public void testLastSetterWinsForOptionalAttributes() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withDefinition(Optional.of("first"))
                .withDefinition(Optional.of("second"))
                .withExtensionUrl(Optional.of("http://example.org/first"))
                .withExtensionUrl(Optional.of("http://example.org/second"))
                .build();

        assertThat(attribute.getDefinition(), equalTo(Optional.of("second")));
        assertThat(attribute.getExtensionUrl(), equalTo(Optional.of("http://example.org/second")));
    }

    @Test
    public void testOptionalCanBeResetToEmptyAfterBeingSet() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withShortDefinition(Optional.of(SHORT_DEFINITION))
                .withShortDefinition(Optional.<String>empty())
                .withBindingValueSet(Optional.of(BINDING_VALUE_SET))
                .withBindingValueSet(Optional.<String>empty())
                .build();

        assertThat(attribute.getShortDefinition(), equalTo(Optional.empty()));
        assertThat(attribute.getBindingValueSet(), equalTo(Optional.empty()));
    }

    @Test
    public void testBuiltObjectsAreIndependentSnapshots() {
        TypeAttribute.Builder builder = TypeAttribute.builder()
                .withJavaName("First")
                .withMin(1)
                .withMax(2);

        TypeAttribute first = builder.build();

        TypeAttribute second = builder
                .withJavaName("Second")
                .withMin(3)
                .withMax(4)
                .withDefinition(Optional.of(DEFINITION))
                .build();

        assertThat(first.getJavaName(), equalTo("First"));
        assertThat(first.getMin(), equalTo(1));
        assertThat(first.getMax(), equalTo(2));
        assertThat(first.getDefinition(), equalTo(Optional.empty()));

        assertThat(second.getJavaName(), equalTo("Second"));
        assertThat(second.getMin(), equalTo(3));
        assertThat(second.getMax(), equalTo(4));
        assertThat(second.getDefinition(), equalTo(Optional.of(DEFINITION)));

        assertNotEquals(first, second);
    }

    @Test
    public void testSubsequentBuildCallsDoNotMutateEarlierInstances() {
        TypeAttribute.Builder builder = TypeAttribute.builder().withJavaName(JAVA_NAME);
        TypeAttribute first = builder.build();
        TypeAttribute again = builder.build();

        assertThat(first, equalTo(again));
        assertThat(first.getJavaName(), equalTo(JAVA_NAME));
        assertThat(builder.build(), equalTo(first));
    }

    @Test
    public void testToStringContainsJavaNameFhirNameAndDefinition() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .withDefinition(Optional.of(DEFINITION))
                .build();

        String representation = attribute.toString();

        assertThat(representation,
                equalTo("TypeAttribute [javaName=" + JAVA_NAME
                        + ", fhirName=" + FHIR_NAME
                        + ", definition=Optional[" + DEFINITION + "]]"));
        assertThat(representation, containsString("javaName=" + JAVA_NAME));
        assertThat(representation, containsString("fhirName=" + FHIR_NAME));
        assertThat(representation, containsString("definition=Optional[" + DEFINITION + "]"));
    }

    @Test
    public void testToStringUsesEmptyOptionalWhenDefinitionIsAbsent() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .build();

        assertThat(attribute.toString(),
                equalTo("TypeAttribute [javaName=" + JAVA_NAME
                        + ", fhirName=" + FHIR_NAME
                        + ", definition=Optional.empty]"));
    }

    @Test
    public void testToStringRendersNullNamesAsStringNull() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertThat(attribute.toString(),
                equalTo("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]"));
    }

    @Test
    public void testToStringIgnoresOtherAttributes() {
        TypeAttribute attribute = populatedAttribute();

        String representation = attribute.toString();

        assertThat(representation, containsString(JAVA_NAME));
        assertThat(representation, containsString(FHIR_NAME));
        assertThat(representation, containsString(DEFINITION));
        assertThat(representation, not(containsString(SHORT_DEFINITION)));
        assertThat(representation, not(containsString(BINDING_VALUE_SET)));
        assertThat(representation, not(containsString(EXTENSION_URL)));
        assertThat(representation, not(containsString(ELEMENT_ID)));
    }

    @Test
    public void testEqualsIsReflexive() {
        TypeAttribute attribute = populatedAttribute();

        assertThat(attribute, equalTo(attribute));
        assertEquals(attribute, attribute);
        assertThat(attribute.hashCode(), equalTo(attribute.hashCode()));
    }

    @Test
    public void testEqualsIdenticallyPopulatedInstances() {
        TypeAttribute first = populatedAttribute();
        TypeAttribute second = populatedAttribute();

        assertThat(first, equalTo(second));
        assertThat(second, equalTo(first));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        ITypeAttribute firstAsInterface = first;
        ITypeAttribute secondAsInterface = second;
        assertEquals(firstAsInterface, secondAsInterface);
    }

    @Test
    public void testEqualsTwoEmptyInstances() {
        TypeAttribute first = TypeAttribute.builder().build();
        TypeAttribute second = TypeAttribute.builder().build();

        assertThat(first, equalTo(second));
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualsReturnsFalseForNull() {
        TypeAttribute attribute = populatedAttribute();

        assertFalse(attribute.equals(null));
        assertThat(attribute, not(equalTo(null)));
    }

    @Test
    public void testEqualsReturnsFalseForForeignObjects() {
        TypeAttribute attribute = populatedAttribute();

        assertFalse(attribute.equals(new Object()));
        assertFalse(attribute.equals(JAVA_NAME));
        assertFalse(attribute.equals(Integer.valueOf(1)));
    }

    @Test
    public void testEqualsRespectsJavaName() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withJavaName("OtherName").build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsFhirName() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withFhirName("Other.other").build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsElementId() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withElementId("Other.element").build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsMin() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withMin(1).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsMax() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withMax(2).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsAttributeType() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withAttributeType(TypeName.get(String.class)).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsExtensionFlag() {
        TypeAttribute base = populatedBuilder().withExtension(false).build();
        TypeAttribute variant = populatedBuilder().withExtension(true).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsModifierFlag() {
        TypeAttribute base = populatedBuilder().withModifier(false).build();
        TypeAttribute variant = populatedBuilder().withModifier(true).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsExtensionUrl() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withExtensionUrl(Optional.of("http://example.org/other")).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsDistinguishesEmptyAndPresentOptional() {
        TypeAttribute base = populatedBuilder().withDefinition(Optional.empty()).build();
        TypeAttribute variant = populatedBuilder().withDefinition(Optional.of(DEFINITION)).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsDefinition() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withDefinition(Optional.of("Other definition.")).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsShortDefinition() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder().withShortDefinition(Optional.of("other")).build();

        assertDiffers(base, variant);
    }

    @Test
    public void testEqualsRespectsBindingValueSet() {
        TypeAttribute base = populatedAttribute();
        TypeAttribute variant = populatedBuilder()
                .withBindingValueSet(Optional.of("http://example.org/ValueSet/other"))
                .build();

        assertDiffers(base, variant);
    }

    @Test
    public void testHashCodeIsConsistentForEqualInstances() {
        TypeAttribute first = populatedAttribute();
        TypeAttribute second = populatedAttribute();

        int firstHash = first.hashCode();
        int secondHash = second.hashCode();

        assertEquals(firstHash, first.hashCode());
        assertEquals(secondHash, second.hashCode());
        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testSupportsBoundaryCardinalityValues() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withMin(Integer.MIN_VALUE)
                .withMax(Integer.MAX_VALUE)
                .build();

        assertThat(attribute.getMin(), equalTo(Integer.MIN_VALUE));
        assertThat(attribute.getMax(), equalTo(Integer.MAX_VALUE));
        assertThat(attribute, equalTo(TypeAttribute.builder()
                .withMin(Integer.MIN_VALUE)
                .withMax(Integer.MAX_VALUE)
                .build()));
    }

    @Test
    public void testSupportsEmptyStringsForNames() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("")
                .withFhirName("")
                .withElementId("")
                .build();

        assertThat(attribute.getJavaName(), equalTo(""));
        assertThat(attribute.getFhirName(), equalTo(""));
        assertThat(attribute.getElementId(), equalTo(""));
        assertThat(attribute.toString(),
                equalTo("TypeAttribute [javaName=, fhirName=, definition=Optional.empty]"));
    }
}


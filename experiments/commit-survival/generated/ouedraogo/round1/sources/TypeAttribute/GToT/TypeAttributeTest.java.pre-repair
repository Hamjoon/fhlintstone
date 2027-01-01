/*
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
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link TypeAttribute}.
 *
 * <p>The class under test is a pure Lombok value object: a {@code @Builder} with
 * {@code setterPrefix = "with"}, {@code @Getter} accessors, {@code @EqualsAndHashCode}
 * and one hand written {@code toString()}. Instances are therefore created exclusively
 * through {@code TypeAttribute.builder()}; no library interface is mocked or subclassed,
 * so {@link IElementDefinitionAccessor} and {@link IMappedType} are only exercised in
 * their "absent" states ({@code null} respectively an empty collection).</p>
 */
public class TypeAttributeTest {

    private static final String JAVA_NAME = "Patient";
    private static final String FHIR_NAME = "Patient";
    private static final String ELEMENT_ID = "Patient.name.family";

    // ---------------------------------------------------------------------------------------------
    // Fixtures
    // ---------------------------------------------------------------------------------------------

    /**
     * Canonical fixture: every scalar field configured, everything else left at its default.
     */
    private static TypeAttribute sample() {
        return configure(JAVA_NAME, FHIR_NAME, ELEMENT_ID, 0, 7, false, true);
    }

    private static TypeAttribute configure(String javaName, String fhirName, String elementId,
            int min, int max, boolean extension, boolean modifier) {
        return TypeAttribute.builder()
                .withJavaName(javaName)
                .withFhirName(fhirName)
                .withElementId(elementId)
                .withMin(min)
                .withMax(max)
                .withExtension(extension)
                .withModifier(modifier)
                .build();
    }

    // ---------------------------------------------------------------------------------------------
    // Step 2 - basic functionality of every public member
    // ---------------------------------------------------------------------------------------------

    @Test
    public void exposesTheITypeAttributeContract() {
        TypeAttribute attribute = sample();
        assertThat(attribute, Matchers.instanceOf(ITypeAttribute.class));
    }

    @Test
    public void getJavaNameReturnsTheConfiguredJavaName() {
        assertThat(sample().getJavaName(), Matchers.is(JAVA_NAME));
    }

    @Test
    public void getFhirNameReturnsTheConfiguredFhirName() {
        assertThat(sample().getFhirName(), Matchers.is(FHIR_NAME));
    }

    @Test
    public void getElementIdReturnsTheConfiguredElementId() {
        assertThat(sample().getElementId(), Matchers.is(ELEMENT_ID));
    }

    @Test
    public void getElementReturnsTheConfiguredElementOrNull() {
        // Nothing was configured -> the getter must report "nothing" rather than blow up.
        assertNull(sample().getElement());

        // An explicit null is stored verbatim, too.
        TypeAttribute explicitNull = TypeAttribute.builder()
                .withElement((IElementDefinitionAccessor) null)
                .build();
        assertNull(explicitNull.getElement());
    }

    @Test
    public void getMinAndGetMaxReturnTheConfiguredCardinality() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withMin(1)
                .withMax(4)
                .build();

        assertThat(attribute.getMin(), Matchers.is(1));
        assertThat(attribute.getMax(), Matchers.is(4));
    }

    @Test
    public void getAttributeTypeIsNullUntilATypeIsSupplied() {
        assertNull(sample().getAttributeType());
    }

    @Test
    public void getModelTypesIsEmptyUntilTypesAreAdded() {
        TypeAttribute attribute = sample();

        assertThat(attribute.getModelTypes().size(), Matchers.is(0));
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void isExtensionReflectsTheConfiguredFlag() {
        assertFalse(sample().isExtension());
        assertTrue(TypeAttribute.builder().withExtension(true).build().isExtension());
    }

    @Test
    public void isModifierReflectsTheConfiguredFlag() {
        assertTrue(sample().isModifier());
        assertFalse(TypeAttribute.builder().withModifier(false).build().isModifier());
    }

    @Test
    public void getExtensionUrlIsEmptyByDefault() {
        Optional<String> expected = Optional.empty();
        Optional<String> actual = sample().getExtensionUrl();

        assertThat(actual, Matchers.is(expected));
        assertFalse(actual.isPresent());
    }

    @Test
    public void getDefinitionIsEmptyByDefault() {
        Optional<String> expected = Optional.empty();

        assertThat(sample().getDefinition(), Matchers.is(expected));
        assertFalse(sample().getDefinition().isPresent());
    }

    @Test
    public void getShortDefinitionIsEmptyByDefault() {
        Optional<String> expected = Optional.empty();

        assertThat(sample().getShortDefinition(), Matchers.is(expected));
        assertFalse(sample().getShortDefinition().isPresent());
    }

    @Test
    public void getBindingValueSetIsEmptyByDefault() {
        Optional<String> expected = Optional.empty();

        assertThat(sample().getBindingValueSet(), Matchers.is(expected));
        assertFalse(sample().getBindingValueSet().isPresent());
    }

    @Test
    public void toStringRendersJavaNameFhirNameAndDefinition() {
        assertThat(sample().toString(),
                Matchers.is("TypeAttribute [javaName=Patient, fhirName=Patient, definition=Optional.empty]"));
    }

    @Test
    public void equalsAndHashCodeTreatIdenticalConfigurationsAsEqual() {
        TypeAttribute first = sample();
        TypeAttribute second = sample();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void builderCanBeReusedWithoutMutatingEarlierResults() {
        TypeAttribute original = TypeAttribute.builder().withJavaName("Observation").build();
        TypeAttribute reused = TypeAttribute.builder()
                .withJavaName("Observation")
                .withMax(9)
                .build();

        assertNotSame(original, reused);
        assertThat(original.getMax(), Matchers.is(0));
        assertThat(reused.getMax(), Matchers.is(9));
        assertThat(original.getJavaName(), Matchers.is("Observation"));
    }

    // ---------------------------------------------------------------------------------------------
    // Step 4 - edge cases and error scenarios
    // ---------------------------------------------------------------------------------------------

    @Test
    public void everyUnsetFieldFallsBackToItsDefault() {
        TypeAttribute empty = TypeAttribute.builder().build();

        assertNull(empty.getJavaName());
        assertNull(empty.getFhirName());
        assertNull(empty.getElementId());
        assertNull(empty.getElement());
        assertNull(empty.getAttributeType());
        assertThat(empty.getMin(), Matchers.is(0));
        assertThat(empty.getMax(), Matchers.is(0));
        assertFalse(empty.isExtension());
        assertFalse(empty.isModifier());
        assertThat(empty.getModelTypes().size(), Matchers.is(0));
        assertTrue(empty.getModelTypes().isEmpty());
    }

    @Test
    public void optionalGettersNeverReturnNull() {
        TypeAttribute empty = TypeAttribute.builder().build();

        assertThat(empty.getExtensionUrl(), Matchers.notNullValue());
        assertThat(empty.getDefinition(), Matchers.notNullValue());
        assertThat(empty.getShortDefinition(), Matchers.notNullValue());
        assertThat(empty.getBindingValueSet(), Matchers.notNullValue());
        assertThat(empty.getExtensionUrl(), Matchers.is(Optional.<String>empty()));
        assertThat(empty.getDefinition(), Matchers.is(Optional.<String>empty()));
        assertThat(empty.getShortDefinition(), Matchers.is(Optional.<String>empty()));
        assertThat(empty.getBindingValueSet(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void nullStringsAreAcceptedAndRenderedAsNull() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(null)
                .withFhirName(null)
                .withElementId(null)
                .build();

        assertNull(attribute.getJavaName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertThat(attribute.toString(),
                Matchers.is("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]"));
    }

    @Test
    public void emptyStringsAreNotNormalized() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName("")
                .withFhirName("")
                .withElementId("")
                .build();

        assertEquals("", attribute.getJavaName());
        assertEquals("", attribute.getFhirName());
        assertEquals("", attribute.getElementId());
    }

    @Test
    public void negativeCardinalityIsNotRejected() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withMin(-1)
                .withMax(-5)
                .build();

        assertThat(attribute.getMin(), Matchers.is(-1));
        assertThat(attribute.getMax(), Matchers.is(-5));
    }

    @Test
    public void maxBelowMinIsStillAValidInstance() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withMin(3)
                .withMax(0)
                .build();

        assertTrue("max must be reported even though it is below min",
                attribute.getMax() < attribute.getMin());
    }

    @Test
    public void cardinalitySpansTheWholeIntRange() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withMin(Integer.MIN_VALUE)
                .withMax(Integer.MAX_VALUE)
                .build();

        assertThat(attribute.getMin(), Matchers.is(Integer.MIN_VALUE));
        assertThat(attribute.getMax(), Matchers.is(Integer.MAX_VALUE));
    }

    @Test
    public void unicodeTabsAndNewlinesArePreserved() {
        String exotic = "Patient\tname\nfür Kinder \uD83E\uDD12";

        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(exotic)
                .withElementId(exotic)
                .build();

        assertEquals(exotic, attribute.getJavaName());
        assertEquals(exotic, attribute.getElementId());
    }

    @Test
    public void extensionAndModifierMayBeCombined() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withExtension(true)
                .withModifier(true)
                .build();

        assertTrue(attribute.isExtension());
        assertTrue(attribute.isModifier());
    }

    @Test
    public void singularModelTypesRejectNullElements() {
        // @Singular delegates to Guava's ImmutableCollection.Builder, which forbids nulls.
        try {
            TypeAttribute.builder().modelTypes((IMappedType) null);
            fail("Adding a null IMappedType must be rejected by the immutable builder");
        } catch (NullPointerException expected) {
            // expected: the offending element is never stored
        }
    }

    @Test
    public void clearModelTypesLeavesTheCollectionEmpty() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .clearModelTypes()
                .build();

        assertThat(attribute.getModelTypes().size(), Matchers.is(0));
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void equalsIsFalseForNullAndForeignObjects() {
        TypeAttribute attribute = sample();

        assertFalse(attribute.equals(null));
        assertFalse(attribute.equals(new Object()));
        assertFalse(attribute.equals(JAVA_NAME));
    }

    @Test
    public void equalsDistinguishesEveryConfiguredField() {
        TypeAttribute base = sample();

        assertFalse(base.equals(configure("Other", FHIR_NAME, ELEMENT_ID, 0, 7, false, true)));
        assertFalse(base.equals(configure(JAVA_NAME, "Observation", ELEMENT_ID, 0, 7, false, true)));
        assertFalse(base.equals(configure(JAVA_NAME, FHIR_NAME, "Patient.name", 0, 7, false, true)));
        assertFalse(base.equals(configure(JAVA_NAME, FHIR_NAME, ELEMENT_ID, 1, 7, false, true)));
        assertFalse(base.equals(configure(JAVA_NAME, FHIR_NAME, ELEMENT_ID, 0, 8, false, true)));
        assertFalse(base.equals(configure(JAVA_NAME, FHIR_NAME, ELEMENT_ID, 0, 7, true, true)));
        assertFalse(base.equals(configure(JAVA_NAME, FHIR_NAME, ELEMENT_ID, 0, 7, false, false)));
    }

    @Test
    public void equalsIsAnEquivalenceRelation() {
        TypeAttribute a = sample();
        TypeAttribute b = sample();
        TypeAttribute c = sample();

        assertEquals(a, a);          // reflexive
        assertEquals(a, b);          // symmetric
        assertEquals(b, a);
        assertEquals(b, c);          // transitive
        assertEquals(a, c);
    }

    @Test
    public void hashCodeIsStableAcrossInvocations() {
        TypeAttribute attribute = sample();
        int expected = attribute.hashCode();

        assertThat(attribute.hashCode(), Matchers.is(expected));
        assertThat(sample().hashCode(), Matchers.is(expected));
    }

    @Test
    public void gettersAreIdempotent() {
        TypeAttribute attribute = sample();

        assertThat(attribute.getJavaName(), Matchers.is(attribute.getJavaName()));
        assertThat(attribute.getFhirName(), Matchers.is(attribute.getFhirName()));
        assertThat(attribute.getElementId(), Matchers.is(attribute.getElementId()));
        assertThat(attribute.getMin(), Matchers.is(attribute.getMin()));
        assertThat(attribute.getMax(), Matchers.is(attribute.getMax()));
        assertThat(attribute.isExtension(), Matchers.is(attribute.isExtension()));
        assertThat(attribute.isModifier(), Matchers.is(attribute.isModifier()));
        assertEquals(attribute.getModelTypes(), attribute.getModelTypes());
        assertEquals(attribute.getDefinition(), attribute.getDefinition());
    }

    @Test
    public void builderFactoryHandsOutIndependentBuilders() {
        TypeAttribute first = TypeAttribute.builder().withJavaName("A").build();
        TypeAttribute second = TypeAttribute.builder().withJavaName("B").build();

        assertThat(first.getJavaName(), Matchers.is("A"));
        assertThat(second.getJavaName(), Matchers.is("B"));
        assertFalse(first.equals(second));
    }

    @Test
    public void toStringIsDeterministicForEqualInstances() {
        TypeAttribute first = sample();
        TypeAttribute second = sample();

        assertEquals(first.toString(), second.toString());
        assertThat(first.toString(), Matchers.startsWith("TypeAttribute [javaName="));
        assertThat(first.toString(), Matchers.endsWith(", definition=Optional.empty]"));
    }
}

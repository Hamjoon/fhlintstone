
/*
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
 */
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Tests for {@link ClassAttributeAnnotation}.
 *
 * <p>The class is a small immutable value object created through the Lombok generated
 * {@code builder()} (with {@code setterPrefix = "with"}) and it exposes the accessors declared
 * by {@link IClassAttributeAnnotation}, plus the generated {@code equals}/{@code hashCode}
 * implementations and the hand written {@code toString()}.</p>
 */
public class ClassAttributeAnnotationTest {

    private static final ClassName OBSERVATION = ClassName.get("org.hl7.fhir.r4.model", "Observation");
    private static final ClassName PATIENT = ClassName.get("org.hl7.fhir.r4.model", "Patient");
    private static final ClassName STRING_CLASS = ClassName.get("java.lang", "String");

    /**
     * @return a fully populated sample instance used by several tests.
     */
    private static ClassAttributeAnnotation sample() {
        return ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("name", "Observation.name")
                .parameter("maxLength", Integer.valueOf(1024))
                .build();
    }

    // ------------------------------------------------------------------
    // builder() / setters
    // ------------------------------------------------------------------

    @Test
    public void builderStoresTheGivenAnnotation() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertSame(PATIENT, underTest.getAnnotation());
        assertEquals(PATIENT, underTest.getAnnotation());
    }

    @Test
    public void builderWithoutAnyValuesStillProducesAnInstance() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder().build();

        assertNull(underTest.getAnnotation());
        assertNotNull(underTest.getParameters());
        assertTrue(underTest.getParameters().isEmpty());
    }

    @Test
    public void builderExplicitlyAllowsANullAnnotation() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(null)
                .build();

        assertNull(underTest.getAnnotation());
        assertTrue(underTest.getParameters().isEmpty());
    }

    @Test
    public void builderWithoutParametersYieldsAnEmptyImmutableMap() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .build();

        assertThat(underTest.getParameters(), Matchers.instanceOf(ImmutableMap.class));
        assertTrue(underTest.getParameters().isEmpty());
    }

    @Test
    public void builderReusesItsStateAndAlwaysProducesEquivalentInstances() {
        ClassAttributeAnnotation.ClassAttributeAnnotationBuilder builder = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("id", "Observation.id");

        ClassAttributeAnnotation first = builder.build();
        ClassAttributeAnnotation second = builder.build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // ------------------------------------------------------------------
    // getParameters()
    // ------------------------------------------------------------------

    @Test
    public void singularParametersAreExposedByTheGetter() {
        ClassAttributeAnnotation underTest = sample();

        ImmutableMap<String, Object> expected =
                ImmutableMap.<String, Object>of("name", "Observation.name", "maxLength", Integer.valueOf(1024));

        assertEquals(expected, underTest.getParameters());
        assertEquals(2, underTest.getParameters().size());
    }

    @Test
    public void parametersKeepTheirInsertionOrder() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("zeta", "z")
                .parameter("alpha", "a")
                .parameter("middle", "m")
                .build();

        assertThat(underTest.getParameters().keySet(), Matchers.contains("zeta", "alpha", "middle"));
    }

    @Test
    public void repeatingAParameterKeyOverwritesThePreviousValue() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("severity", "warning")
                .parameter("severity", "error")
                .build();

        assertEquals(1, underTest.getParameters().size());
        assertEquals("error", underTest.getParameters().get("severity"));
    }

    @Test
    public void pluralBuilderMethodAddsAllEntriesOfTheGivenMap() {
        Map<String, Object> source = new LinkedHashMap<String, Object>();
        source.put("first", Integer.valueOf(1));
        source.put("second", "two");

        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameters(source)
                .build();

        assertEquals(source, underTest.getParameters());
        assertEquals(Integer.valueOf(1), underTest.getParameters().get("first"));
        assertEquals("two", underTest.getParameters().get("second"));
    }

    @Test
    public void pluralBuilderMethodCanFollowSingularParameters() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("first", "one")
                .parameters(ImmutableMap.<String, Object>of("second", "two"))
                .build();

        assertEquals(ImmutableMap.<String, Object>of("first", "one", "second", "two"), underTest.getParameters());
    }

    @Test
    public void pluralBuilderMethodCopiesTheGivenMap() {
        Map<String, Object> source = new HashMap<String, Object>();
        source.put("stable", "value");

        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameters(source)
                .build();

        source.put("addedLater", "value");
        source.remove("stable");

        assertEquals(1, underTest.getParameters().size());
        assertEquals("value", underTest.getParameters().get("stable"));
    }

    @Test
    public void getterReturnsTheVerySameMapInstanceOnEveryCall() {
        ClassAttributeAnnotation underTest = sample();

        assertSame(underTest.getParameters(), underTest.getParameters());
    }

    @Test
    public void returnedParametersMapIsUnmodifiable() {
        ClassAttributeAnnotation underTest = sample();

        try {
            underTest.getParameters().put("extra", "value");
            fail("Expected the returned parameters map to be unmodifiable.");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(2, underTest.getParameters().size());
    }

    // ------------------------------------------------------------------
    // Interface contract
    // ------------------------------------------------------------------

    @Test
    public void instanceIsUsableAsAnIClassAttributeAnnotation() {
        IClassAttributeAnnotation underTest = sample();

        assertEquals(OBSERVATION, underTest.getAnnotation());
        assertThat(underTest.getParameters(), Matchers.hasEntry(Matchers.equalTo("name"), Matchers.equalTo("Observation.name")));
        assertThat(underTest.getParameters(), Matchers.hasEntry(Matchers.equalTo("maxLength"), Matchers.equalTo(Integer.valueOf(1024))));
        assertThat(underTest.getParameters(), Matchers.not(Matchers.hasKey("unknown")));
    }

    @Test
    public void annotationOfTypeClassNameIsStoredUnchanged() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(STRING_CLASS)
                .build();

        assertEquals("java.lang.String", underTest.getAnnotation().toString());
        assertEquals(STRING_CLASS, underTest.getAnnotation());
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equallyBuiltInstancesAreEqualAndShareTheirHashCode() {
        ClassAttributeAnnotation one = sample();
        ClassAttributeAnnotation two = sample();

        assertEquals(one, one);
        assertEquals(one, two);
        assertEquals(two, one);
        assertEquals(one.hashCode(), two.hashCode());
    }

    @Test
    public void hashCodeIsStableBetweenCalls() {
        ClassAttributeAnnotation underTest = sample();

        assertEquals(underTest.hashCode(), underTest.hashCode());
    }

    @Test
    public void instancesWithDifferentAnnotationsAreNotEqual() {
        ClassAttributeAnnotation one = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation two = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();

        assertNotEquals(one, two);
    }

    @Test
    public void instancesWithDifferentParametersAreNotEqual() {
        ClassAttributeAnnotation one = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation two = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("key", "otherValue")
                .build();
        ClassAttributeAnnotation three = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .build();

        assertNotEquals(one, two);
        assertNotEquals(one, three);
        assertNotEquals(three, one);
    }

    @Test
    public void missingAnnotationDiffersFromPresentAnnotation() {
        ClassAttributeAnnotation withoutAnnotation = ClassAttributeAnnotation.builder()
                .parameter("key", "value")
                .build();

        assertNotEquals(withoutAnnotation, sample());
    }

    @Test
    public void parameterOrderDoesNotInfluenceEquality() {
        ClassAttributeAnnotation one = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("a", Integer.valueOf(1))
                .parameter("b", Integer.valueOf(2))
                .build();
        ClassAttributeAnnotation two = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("b", Integer.valueOf(2))
                .parameter("a", Integer.valueOf(1))
                .build();

        assertEquals(one, two);
        assertEquals(one.hashCode(), two.hashCode());
    }

    @Test
    public void instanceIsNotEqualToNullAndNotEqualToForeignObjects() {
        ClassAttributeAnnotation underTest = sample();

        assertFalse(underTest.equals(null));
        assertFalse(underTest.equals("ClassAttributeAnnotation"));
        assertFalse(underTest.equals(new Object()));
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringMentionsAnnotationAndParameters() {
        ClassAttributeAnnotation underTest = sample();

        String text = underTest.toString();

        assertThat(text, Matchers.startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(text, Matchers.endsWith("]"));
        assertThat(text, Matchers.containsString("annotation=" + OBSERVATION));
        assertThat(text, Matchers.containsString("parameters="));
        assertThat(text, Matchers.containsString("name=Observation.name"));
        assertThat(text, Matchers.containsString("maxLength=1024"));
    }

    @Test
    public void toStringMatchesTheExpectedFormat() {
        ClassAttributeAnnotation underTest = sample();

        assertEquals("ClassAttributeAnnotation [annotation=" + OBSERVATION
                + ", parameters={name=Observation.name, maxLength=1024}]", underTest.toString());
    }

    @Test
    public void toStringOfInstanceWithoutParametersShowsEmptyMap() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertEquals("ClassAttributeAnnotation [annotation=" + PATIENT + ", parameters={}]", underTest.toString());
    }

    @Test
    public void toStringOfCompletelyEmptyInstanceUsesNullForTheAnnotation() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder().build();

        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={}]", underTest.toString());
    }

    @Test
    public void toStringIsStableForEquivalentInstances() {
        assertEquals(sample().toString(), sample().toString());
    }
}


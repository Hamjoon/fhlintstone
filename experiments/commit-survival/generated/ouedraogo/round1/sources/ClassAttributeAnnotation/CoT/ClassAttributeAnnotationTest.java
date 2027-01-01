/*
 * Tests for de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation
 */
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link ClassAttributeAnnotation}.
 *
 * Covered members:
 * <ul>
 *     <li>{@code builder()} / builder methods {@code withAnnotation}, {@code parameter},
 *         {@code parameters}, {@code clearParameters}, {@code build}</li>
 *     <li>{@code getAnnotation()}</li>
 *     <li>{@code getParameters()}</li>
 *     <li>{@code toString()}</li>
 *     <li>{@code equals(Object)} / {@code hashCode()}</li>
 * </ul>
 */
public class ClassAttributeAnnotationTest {

    private static final ClassName PATIENT = ClassName.get("de.fhlintstone.fhir.r4", "Patient");
    private static final ClassName OBSERVATION = ClassName.get("de.fhlintstone.fhir.r4", "Observation");

    /**
     * A typical instance: one annotation plus a single parameter.
     */
    private static ClassAttributeAnnotation sample() {
        return ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("label", "Patient")
                .build();
    }

    // --------------------------------------------------------------------------------
    // Basic functionality
    // --------------------------------------------------------------------------------

    @Test
    public void builderCreatesInstanceWithAnnotationOnly() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertNotNull(attribute);
        assertEquals(PATIENT, attribute.getAnnotation());
        assertNotNull("Parameters must never be null", attribute.getParameters());
        assertTrue(attribute.getParameters().isEmpty());
    }

    @Test
    public void getAnnotationReturnsTheConfiguredAnnotation() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .build();

        assertSame(OBSERVATION, attribute.getAnnotation());
        assertEquals(OBSERVATION, attribute.getAnnotation());
    }

    @Test
    public void lastAnnotationConfigurationWins() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .withAnnotation(OBSERVATION)
                .build();

        assertEquals(OBSERVATION, attribute.getAnnotation());
    }

    @Test
    public void getParametersReturnsEmptyMapWhenNothingIsConfigured() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        Map<String, Object> parameters = attribute.getParameters();

        assertNotNull(parameters);
        assertThat(parameters, Matchers.anEmptyMap());
    }

    @Test
    public void singularParametersAreExposedViaGetParameters() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("name", "Patient")
                .parameter("count", 3)
                .parameter("active", Boolean.TRUE)
                .build();

        Map<String, Object> parameters = attribute.getParameters();

        assertEquals(3, parameters.size());
        assertEquals("Patient", parameters.get("name"));
        assertEquals(Integer.valueOf(3), parameters.get("count"));
        assertEquals(Boolean.TRUE, parameters.get("active"));
        assertEquals(ImmutableMap.of("name", "Patient", "count", 3, "active", Boolean.TRUE), parameters);
    }

    @Test
    public void parametersProvidedAsMapAreExposed() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("first", "1");
        source.put("second", 2);

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(source)
                .build();

        Map<String, Object> parameters = attribute.getParameters();

        assertEquals(source, parameters);
        assertEquals(2, parameters.size());
        assertEquals("1", parameters.get("first"));
        assertEquals(Integer.valueOf(2), parameters.get("second"));
    }

    @Test
    public void emptyMapProducedViaParametersLeavesParametersEmpty() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(ImmutableMap.<String, Object>of())
                .build();

        Map<String, Object> parameters = attribute.getParameters();

        assertNotNull(parameters);
        assertThat(parameters, Matchers.anEmptyMap());
    }

    @Test
    public void toStringRendersAnnotationAndParameters() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("label", "Patient")
                .build();

        assertEquals("ClassAttributeAnnotation [annotation=de.fhlintstone.fhir.r4.Patient, parameters={label=Patient}]",
                attribute.toString());
    }

    @Test
    public void toStringRendersSeveralParameters() {
        Map<String, Object> parameters = ImmutableMap.of("a", 1, "b", "two");

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(parameters)
                .build();

        String expected = "ClassAttributeAnnotation [annotation=" + PATIENT
                + ", parameters=" + parameters + "]";
        assertEquals(expected, attribute.toString());
        assertTrue(attribute.toString().startsWith("ClassAttributeAnnotation [annotation="));
        assertTrue(attribute.toString().endsWith("]"));
    }

    @Test
    public void toStringRendersEmptyParameters() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertEquals("ClassAttributeAnnotation [annotation=de.fhlintstone.fhir.r4.Patient, parameters={}]",
                attribute.toString());
    }

    @Test
    public void instanceCanBeUsedThroughTheInterface() {
        IClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();

        assertTrue(attribute instanceof ClassAttributeAnnotation);
        assertEquals(PATIENT, attribute.getAnnotation());
        assertEquals(ImmutableMap.of("key", "value"), attribute.getParameters());
    }

    @Test
    public void gettersAlwaysReturnTheSameResult() {
        ClassAttributeAnnotation attribute = sample();

        assertSame(attribute.getAnnotation(), attribute.getAnnotation());
        assertSame(attribute.getParameters(), attribute.getParameters());
        assertEquals(attribute.getParameters(), sample().getParameters());
    }

    // --------------------------------------------------------------------------------
    // equals / hashCode
    // --------------------------------------------------------------------------------

    @Test
    public void instanceIsEqualToItself() {
        ClassAttributeAnnotation attribute = sample();

        assertEquals(attribute, attribute);
    }

    @Test
    public void equalInstancesAreEqualAndShareTheirHashCode() {
        ClassAttributeAnnotation left = sample();
        ClassAttributeAnnotation right = sample();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
        assertEquals(left.hashCode(), left.hashCode());
    }

    @Test
    public void equalsIsTransitive() {
        ClassAttributeAnnotation a = sample();
        ClassAttributeAnnotation b = sample();
        ClassAttributeAnnotation c = sample();

        assertEquals(a, b);
        assertEquals(b, c);
        assertEquals(a, c);
    }

    @Test
    public void equalsReturnsFalseForNull() {
        assertFalse(sample().equals(null));
    }

    @Test
    public void equalsReturnsFalseForForeignObjects() {
        ClassAttributeAnnotation attribute = sample();

        assertFalse(attribute.equals("ClassAttributeAnnotation"));
        assertFalse(attribute.equals(new Object()));
    }

    @Test
    public void equalsDetectsADifferentAnnotation() {
        ClassAttributeAnnotation patient = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation observation = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("key", "value")
                .build();

        assertFalse(patient.equals(observation));
        assertFalse(observation.equals(patient));
    }

    @Test
    public void equalsDetectsADifferentParameterKey() {
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("otherKey", "value")
                .build();

        assertFalse(left.equals(right));
    }

    @Test
    public void equalsDetectsADifferentParameterValue() {
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "otherValue")
                .build();

        assertFalse(left.equals(right));
    }

    @Test
    public void equalsDetectsAnAdditionalParameter() {
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .parameter("extra", "more")
                .build();

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void equalsDistinguishesNumbersOfDifferentTypes() {
        ClassAttributeAnnotation integerBased = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("count", 1)
                .build();
        ClassAttributeAnnotation longBased = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("count", 1L)
                .build();

        assertFalse(integerBased.equals(longBased));
    }

    @Test
    public void parameterInsertionOrderDoesNotAffectEquality() {
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("a", 1)
                .parameter("b", 2)
                .build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("b", 2)
                .parameter("a", 1)
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void instancesWithoutAnnotationCompareCorrectly() {
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder().build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder().build();

        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertFalse(left.equals(sample()));
        assertFalse(sample().equals(left));
    }

    // --------------------------------------------------------------------------------
    // Edge cases and exception handling
    // --------------------------------------------------------------------------------

    @Test
    public void returnedParametersMapIsUnmodifiable() {
        Map<String, Object> parameters = sample().getParameters();

        try {
            parameters.put("extra", "value");
            fail("Expected UnsupportedOperationException when putting into the returned parameters");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            parameters.remove("label");
            fail("Expected UnsupportedOperationException when removing from the returned parameters");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            parameters.clear();
            fail("Expected UnsupportedOperationException when clearing the returned parameters");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, parameters.size());
    }

    @Test
    public void changingTheSourceMapAfterBuildDoesNotAffectTheInstance() {
        Map<String, Object> source = new HashMap<>();
        source.put("key", "value");

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(source)
                .build();

        assertNotSame(source, attribute.getParameters());

        source.put("another", "value");
        source.remove("key");

        assertEquals(ImmutableMap.of("key", "value"), attribute.getParameters());
    }

    @Test
    public void nullAnnotationIsAllowed() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(null)
                .parameter("key", "value")
                .build();

        assertNull(attribute.getAnnotation());
        assertEquals(ImmutableMap.of("key", "value"), attribute.getParameters());
    }

    @Test
    public void toStringHandlesNullAnnotation() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder().build();

        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={}]", attribute.toString());
    }

    @Test
    public void nullParameterKeyThrowsNullPointerException() {
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(PATIENT)
                    .parameter(null, "value")
                    .build();
            fail("Expected a NullPointerException for a null parameter key");
        } catch (NullPointerException expected) {
            // expected - immutable maps reject null keys
        }
    }

    @Test
    public void nullParameterValueThrowsNullPointerException() {
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(PATIENT)
                    .parameter("key", null)
                    .build();
            fail("Expected a NullPointerException for a null parameter value");
        } catch (NullPointerException expected) {
            // expected - immutable maps reject null values
        }
    }

    @Test
    public void nullValueInsideParametersMapThrowsNullPointerException() {
        Map<String, Object> source = new HashMap<>();
        source.put("key", null);

        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(PATIENT)
                    .parameters(source)
                    .build();
            fail("Expected a NullPointerException for a map holding a null value");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void duplicateParameterKeysKeepTheLastValue() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "first")
                .parameter("key", "second")
                .build();

        assertEquals(1, attribute.getParameters().size());
        assertEquals("second", attribute.getParameters().get("key"));
    }

    @Test
    public void clearParametersRemovesPreviouslyCollectedEntries() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("first", 1)
                .clearParameters()
                .parameter("second", 2)
                .build();

        assertEquals(ImmutableMap.of("second", 2), attribute.getParameters());
        assertEquals(1, attribute.getParameters().size());
    }

    @Test
    public void clearParametersOnEmptyBuilderKeepsTheMapEmpty() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .clearParameters()
                .build();

        Map<String, Object> parameters = attribute.getParameters();

        assertNotNull(parameters);
        assertThat(parameters, Matchers.anEmptyMap());
    }

    @Test
    public void emptyStringKeyAndValueAreSupported() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("", "")
                .build();

        assertEquals(ImmutableMap.of("", ""), attribute.getParameters());
        assertEquals(1, attribute.getParameters().size());
    }

    @Test
    public void specialCharactersInKeysAndValuesAreSupported() {
        String key = "some key with spaces & \"quotes\"";
        String value = "value\nwith\ttabs";

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter(key, value)
                .build();

        assertEquals(1, attribute.getParameters().size());
        assertEquals(value, attribute.getParameters().get(key));
    }

    @Test
    public void complexObjectValuesAreRetained() {
        List<String> tags = Arrays.asList("alpha", "beta");
        Map<String, Object> nested = ImmutableMap.of("inner", "value");

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("tags", tags)
                .parameter("nested", nested)
                .build();

        assertEquals(tags, attribute.getParameters().get("tags"));
        assertEquals(nested, attribute.getParameters().get("nested"));
        assertEquals(2, attribute.getParameters().size());
    }

    @Test
    public void largeNumberOfParametersIsFullyRetained() {
        Map<String, Object> source = new LinkedHashMap<>();
        for (int i = 0; i < 100; i++) {
            source.put("key" + i, i);
        }

        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(source)
                .build();

        Map<String, Object> parameters = attribute.getParameters();
        assertEquals(100, parameters.size());
        for (int i = 0; i < 100; i++) {
            assertEquals(Integer.valueOf(i), parameters.get("key" + i));
        }
    }

    @Test
    public void parametersAreNotAffectedByLaterBuilderUsage() {
        ClassAttributeAnnotation first = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("key", "value")
                .build();

        // build another, independent instance
        ClassAttributeAnnotation second = ClassAttributeAnnotation.builder()
                .withAnnotation(OBSERVATION)
                .parameter("other", "value")
                .build();

        assertEquals(ImmutableMap.of("key", "value"), first.getParameters());
        assertEquals(ImmutableMap.of("other", "value"), second.getParameters());
        assertNotSame(first, second);
        assertFalse(first.equals(second));
    }
}

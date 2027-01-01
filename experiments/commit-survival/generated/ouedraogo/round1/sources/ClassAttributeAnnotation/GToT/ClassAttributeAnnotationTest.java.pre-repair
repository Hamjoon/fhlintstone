package de.fhlintstone.generator.structuredefinition.code;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;

import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 tests for {@link ClassAttributeAnnotation}.
 *
 * <p>The class is final and is instantiated exclusively through the Lombok generated
 * builder ({@code @Builder(setterPrefix = "with")}, {@code @Getter}, {@code @Singular},
 * {@code @EqualsAndHashCode}), therefore no mocks or subclasses are used.</p>
 */
public class ClassAttributeAnnotationTest {

    private static final ClassName PATIENT = ClassName.get("com.example.fhir", "Patient");
    private static final ClassName OBSERVATION = ClassName.get("com.example.fhir", "Observation");
    private static final ClassName HUMAN_NAME = ClassName.get("com.example.fhir", "HumanName");

    private static ClassAttributeAnnotation annotationWith(ClassName annotation, String key, Object value) {
        return ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .parameter(key, value)
                .build();
    }

    // ------------------------------------------------------------------
    // builder(): withAnnotation(...) / parameter(...) / parameters(...) / clearParameters() / build()
    // ------------------------------------------------------------------

    @Test
    public void builderExposesTheAnnotationGivenToWithAnnotation() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertThat(annotation.getAnnotation(), Matchers.equalTo(PATIENT));
    }

    @Test
    public void builderExposesTheParameterAddedWithTheSingularMethod() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("name", "Patient.name")
                .build();

        assertEquals("Patient.name", annotation.getParameters().get("name"));
        assertEquals(1, annotation.getParameters().size());
    }

    @Test
    public void builderExposesAllParametersAddedWithTheBulkMethod() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(ImmutableMap.of("name", "Patient.name", "id", "Patient.id"))
                .build();

        assertEquals(2, annotation.getParameters().size());
        assertEquals("Patient.name", annotation.getParameters().get("name"));
        assertEquals("Patient.id", annotation.getParameters().get("id"));
    }

    @Test
    public void builderDropsAllParametersWhenTheyAreCleared() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("name", "Patient.name")
                .clearParameters()
                .build();

        assertTrue(annotation.getParameters().isEmpty());
    }

    @Test
    public void clearingParametersKeepsTheAnnotationAndAllowsNewOnes() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("name", "Patient.name")
                .clearParameters()
                .parameter("id", "Patient.id")
                .build();

        assertThat(annotation.getAnnotation(), Matchers.equalTo(PATIENT));
        assertEquals(ImmutableMap.of("id", "Patient.id"), annotation.getParameters());
    }

    @Test
    public void lastCallToWithAnnotationWins() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .withAnnotation(OBSERVATION)
                .build();

        assertThat(annotation.getAnnotation(), Matchers.equalTo(OBSERVATION));
    }

    // ------------------------------------------------------------------
    // getAnnotation()
    // ------------------------------------------------------------------

    @Test
    public void getAnnotationReturnsTheVeryInstanceThatWasSupplied() {
        ClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        assertSame(PATIENT, annotation.getAnnotation());
    }

    @Test
    public void getAnnotationIsNullWhenItWasNeverSet() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .parameter("name", "Patient.name")
                .build();

        assertNull(annotation.getAnnotation());
    }

    // ------------------------------------------------------------------
    // getParameters()
    // ------------------------------------------------------------------

    @Test
    public void getParametersIsEmptyButNotNullWhenNothingWasAdded() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertNotNull(annotation.getParameters());
        assertTrue(annotation.getParameters().isEmpty());
    }

    @Test
    public void getParametersAlwaysReturnsTheSameMapInstance() {
        ClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        assertSame(annotation.getParameters(), annotation.getParameters());
    }

    @Test
    public void getParametersReturnsAnUnmodifiableMap() {
        final ClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        try {
            annotation.getParameters().put("id", "Patient.id");
            fail("Expected the returned parameter map to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Guava's ImmutableMap rejects every mutation attempt.
        }
    }

    @Test
    public void getParametersAcceptsArbitraryObjectValues() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("type", HUMAN_NAME)
                .parameter("isStatic", Boolean.TRUE)
                .parameter("maxLength", 42)
                .build();

        assertEquals(
                ImmutableMap.of("type", HUMAN_NAME, "isStatic", Boolean.TRUE, "maxLength", 42),
                annotation.getParameters());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringRendersAnnotationAndParameters() {
        ClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        assertThat(annotation.toString(),
                Matchers.is("ClassAttributeAnnotation [annotation=" + PATIENT + ", parameters={name=Patient.name}]"));
    }

    @Test
    public void toStringRendersEmptyParametersAsEmptyBraces() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();

        assertThat(annotation.toString(),
                Matchers.is("ClassAttributeAnnotation [annotation=" + PATIENT + ", parameters={}]"));
    }

    @Test
    public void toStringRendersUnsetAnnotationAsTheLiteralNull() {
        ClassAttributeAnnotation annotation = ClassAttributeAnnotation.builder().build();

        assertThat(annotation.toString(),
                Matchers.is("ClassAttributeAnnotation [annotation=null, parameters={}]"));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()  (generated by @EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void equalInstancesAreEqualAndShareTheirHashCode() {
        ClassAttributeAnnotation first = annotationWith(PATIENT, "name", "Patient.name");
        ClassAttributeAnnotation second = annotationWith(PATIENT, "name", "Patient.name");

        assertThat(first, Matchers.equalTo(second));
        assertThat(second, Matchers.equalTo(first));
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void instancesDifferingOnlyInAnnotationAreNotEqual() {
        ClassAttributeAnnotation patient = annotationWith(PATIENT, "name", "Patient.name");
        ClassAttributeAnnotation observation = annotationWith(OBSERVATION, "name", "Patient.name");

        assertNotEquals(patient, observation);
    }

    @Test
    public void instancesDifferingOnlyInParametersAreNotEqual() {
        ClassAttributeAnnotation first = annotationWith(PATIENT, "name", "Patient.name");
        ClassAttributeAnnotation second = annotationWith(PATIENT, "name", "Patient.id");

        assertNotEquals(first, second);
    }

    @Test
    public void instancesWithMissingAndPresentParametersAreNotEqual() {
        ClassAttributeAnnotation withoutParameters = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .build();
        ClassAttributeAnnotation withParameters = annotationWith(PATIENT, "name", "Patient.name");

        assertNotEquals(withoutParameters, withParameters);
    }

    @Test
    public void equalsIsReflexiveAndRejectsNullAndForeignObjects() {
        ClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        assertThat(annotation, Matchers.equalTo(annotation));
        assertFalse(annotation.equals(null));
        assertFalse(annotation.equals(new Object()));
        assertFalse(annotation.equals(annotation.toString()));
    }

    @Test
    public void parameterInsertionOrderDoesNotAffectEquality() {
        Map<String, Object> nameFirst = new LinkedHashMap<>();
        nameFirst.put("name", "Patient.name");
        nameFirst.put("id", "Patient.id");

        Map<String, Object> idFirst = new LinkedHashMap<>();
        idFirst.put("id", "Patient.id");
        idFirst.put("name", "Patient.name");

        ClassAttributeAnnotation first = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(nameFirst)
                .build();
        ClassAttributeAnnotation second = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(idFirst)
                .build();

        assertThat(first, Matchers.equalTo(second));
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void singularAndBulkParametersProduceEqualInstances() {
        ClassAttributeAnnotation singular = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameter("name", "Patient.name")
                .build();
        ClassAttributeAnnotation bulk = ClassAttributeAnnotation.builder()
                .withAnnotation(PATIENT)
                .parameters(ImmutableMap.of("name", "Patient.name"))
                .build();

        assertThat(singular, Matchers.equalTo(bulk));
    }

    // ------------------------------------------------------------------
    // Interface contract + error scenarios
    // ------------------------------------------------------------------

    @Test
    public void instanceIsUsableThroughTheInterface() {
        IClassAttributeAnnotation annotation = annotationWith(PATIENT, "name", "Patient.name");

        assertTrue(annotation instanceof ClassAttributeAnnotation);
        assertThat(annotation.getAnnotation(), Matchers.equalTo(PATIENT));
        assertEquals("Patient.name", annotation.getParameters().get("name"));
    }

    @Test
    public void nullParameterValuesAreRejected() {
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(PATIENT)
                    .parameter("name", null)
                    .build();
            fail("Expected a NullPointerException, ImmutableMap does not accept null values");
        } catch (NullPointerException expected) {
            // Raised by the singular accumulator or by the ImmutableMap conversion in build().
        }
    }

    @Test
    public void nullParameterKeysAreRejected() {
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(PATIENT)
                    .parameter(null, "Patient.name")
                    .build();
            fail("Expected a NullPointerException, ImmutableMap does not accept null keys");
        } catch (NullPointerException expected) {
            // Raised by the singular accumulator or by the ImmutableMap conversion in build().
        }
    }
}

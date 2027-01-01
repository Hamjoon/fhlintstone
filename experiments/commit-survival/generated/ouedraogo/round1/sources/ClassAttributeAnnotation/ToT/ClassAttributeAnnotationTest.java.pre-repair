package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Tests for {@link ClassAttributeAnnotation}, covering the generated builder surface
 * (plain setter + {@code @Singular} methods), both getters, {@code toString()} and the
 * {@code @EqualsAndHashCode} contract.
 *
 * <p>No mocking is used: the class under test is a concrete value object that is built
 * through its own {@code builder()} factory.</p>
 */
public class ClassAttributeAnnotationTest {

    private static final ClassName LENGTH_ANNOTATION = ClassName.get("de.fhlintstone.fhir", "Length");
    private static final ClassName SHORT_ANNOTATION = ClassName.get("de.fhlintstone.fhir", "Short");

    /** Convenience: a builder that already knows which annotation it decorates with. */
    private static ClassAttributeAnnotation.Builder annotatedBuilder() {
        return ClassAttributeAnnotation.builder().withAnnotation(LENGTH_ANNOTATION);
    }

    // ------------------------------------------------------------------
    // builder() / build()
    // ------------------------------------------------------------------

    @Test
    public void builderProducesAnInstanceImplementingThePublicInterface() {
        ClassAttributeAnnotation underTest = annotatedBuilder().build();

        assertNotNull(underTest);
        assertTrue("The value object must expose the interface contract",
                underTest instanceof IClassAttributeAnnotation);
        assertTrue(IClassAttributeAnnotation.class.isAssignableFrom(ClassAttributeAnnotation.class));
    }

    @Test
    public void buildWithoutAnyConfigurationDoesNotFail() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder().build();

        assertNotNull(underTest);
        assertNull(underTest.getAnnotation());
        assertNotNull(underTest.getParameters());
        assertTrue(underTest.getParameters().isEmpty());
    }

    @Test
    public void everyBuilderSetterIsFluent() {
        ClassAttributeAnnotation.Builder builder = ClassAttributeAnnotation.builder();

        assertSame(builder, builder.withAnnotation(LENGTH_ANNOTATION));
        assertSame(builder, builder.parameter("minLength", 0));
        assertSame(builder, builder.parameters(ImmutableMap.<String, Object>of("maxLength", 42)));
        assertSame(builder, builder.clearParameter());
        assertSame(builder, builder.parameter("onlyOne", "entry"));

        assertEquals(ImmutableMap.<String, Object>of("onlyOne", "entry"), builder.build().getParameters());
    }

    @Test
    public void everyBuildSnapshotsTheCurrentParameters() {
        ClassAttributeAnnotation.Builder builder = annotatedBuilder();

        builder.parameter("minLength", 0);
        ClassAttributeAnnotation first = builder.build();

        builder.parameter("maxLength", 42);
        ClassAttributeAnnotation second = builder.build();

        assertEquals(ImmutableMap.<String, Object>of("minLength", 0), first.getParameters());
        assertEquals(ImmutableMap.<String, Object>of("minLength", 0, "maxLength", 42), second.getParameters());
        assertEquals("The first build must not be affected by later mutations of the builder",
                1, first.getParameters().size());
    }

    // ------------------------------------------------------------------
    // getAnnotation()
    // ------------------------------------------------------------------

    @Test
    public void getAnnotationReturnsExactlyTheConfiguredClassName() {
        ClassAttributeAnnotation underTest = annotatedBuilder().build();

        assertSame(LENGTH_ANNOTATION, underTest.getAnnotation());
        assertEquals("de.fhlintstone.fhir.Length", underTest.getAnnotation().toString());
    }

    @Test
    public void getAnnotationStaysNullWhenTheBuilderWasNeverToldAboutOne() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder().build();

        assertNull("The class performs no validation, so an unset annotation stays null",
                underTest.getAnnotation());
    }

    @Test
    public void getAnnotationIsVisibleThroughTheInterfaceReference() {
        IClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("minLength", 0)
                .build();

        assertSame(LENGTH_ANNOTATION, underTest.getAnnotation());
        assertEquals(ImmutableMap.<String, Object>of("minLength", 0), underTest.getParameters());
    }

    // ------------------------------------------------------------------
    // getParameters()
    // ------------------------------------------------------------------

    @Test
    public void getParametersIsEmptyImmutableMapByDefault() {
        ClassAttributeAnnotation underTest = annotatedBuilder().build();

        assertNotNull("@Singular never yields null", underTest.getParameters());
        assertTrue(underTest.getParameters().isEmpty());
        assertTrue(underTest.getParameters() instanceof ImmutableMap);
        assertThat(underTest.getParameters().keySet(), Matchers.empty());
    }

    @Test
    public void getParametersExposesASingleSingularEntry() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("minLength", 1)
                .build();

        assertEquals(1, underTest.getParameters().size());
        assertEquals(ImmutableMap.<String, Object>of("minLength", 1), underTest.getParameters());
        assertEquals(1, underTest.getParameters().get("minLength"));
    }

    @Test
    public void getParametersAccumulatesEverySingularEntry() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("minLength", 0)
                .parameter("maxLength", 2147483647)
                .parameter("description", "bounded integer")
                .build();

        ImmutableMap<String, Object> parameters = underTest.getParameters();

        assertEquals(3, parameters.size());
        assertThat(parameters.keySet(),
                Matchers.containsInAnyOrder("minLength", "maxLength", "description"));
        assertEquals(0, parameters.get("minLength"));
        assertEquals(2147483647, parameters.get("maxLength"));
        assertEquals("bounded integer", parameters.get("description"));
    }

    @Test
    public void bulkParametersMethodSeedsAndExtendsTheMap() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("minLength", 0)
                .parameters(ImmutableMap.<String, Object>of("maxLength", 42, "system", false))
                .build();

        assertEquals(ImmutableMap.<String, Object>of("minLength", 0, "maxLength", 42, "system", false),
                underTest.getParameters());
    }

    @Test
    public void bulkParametersMethodAcceptsAnEmptyMap() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameters(ImmutableMap.<String, Object>of())
                .build();

        assertTrue(underTest.getParameters().isEmpty());
    }

    @Test
    public void clearParameterRemovesEverythingAddedSoFar() {
        ClassAttributeAnnotation.Builder builder = annotatedBuilder()
                .parameter("minLength", 0)
                .parameter("maxLength", 42);

        ClassAttributeAnnotation cleared = builder.clearParameter().build();

        assertTrue(cleared.getParameters().isEmpty());
    }

    @Test
    public void laterSingularCallWinsForADuplicateKey() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("version", "draft")
                .parameter("version", "final")
                .build();

        assertEquals(1, underTest.getParameters().size());
        assertEquals(ImmutableMap.<String, Object>of("version", "final"), underTest.getParameters());
    }

    @Test
    public void theReturnedParameterMapIsUnmodifiable() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("readOnly", Boolean.TRUE)
                .build();

        ImmutableMap<String, Object> parameters = underTest.getParameters();

        try {
            parameters.put("readOnly", Boolean.FALSE);
            fail("Expected the parameter map handed out by the getter to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            parameters.remove("readOnly");
            fail("Expected removal to be rejected as well");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertEquals("The failed mutations must not have touched the state",
                ImmutableMap.<String, Object>of("readOnly", Boolean.TRUE), underTest.getParameters());
    }

    @Test
    public void repeatedCallsToGetParametersReturnEquivalentMaps() {
        ClassAttributeAnnotation underTest = annotatedBuilder().parameter("minLength", 0).build();

        assertEquals(underTest.getParameters(), underTest.getParameters());
        assertEquals(underTest.getParameters().hashCode(), underTest.getParameters().hashCode());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringUsesTheDocumentedLayout() {
        ClassAttributeAnnotation underTest = annotatedBuilder()
                .parameter("minLength", 0)
                .parameter("maxLength", 42)
                .build();

        String expected = "ClassAttributeAnnotation [annotation="
                + LENGTH_ANNOTATION
                + ", parameters="
                + underTest.getParameters()
                + "]";

        assertEquals(expected, underTest.toString());
        assertTrue(underTest.toString().startsWith("ClassAttributeAnnotation [annotation="));
        assertTrue(underTest.toString().contains("minLength=0"));
        assertTrue(underTest.toString().contains("maxLength=42"));
        assertTrue(underTest.toString().endsWith("]"));
        assertEquals("toString() must be stable", underTest.toString(), underTest.toString());
    }

    @Test
    public void toStringRendersTheEmptyParameterMapAsCurlyBraces() {
        ClassAttributeAnnotation underTest = annotatedBuilder().build();

        assertEquals("ClassAttributeAnnotation [annotation=" + LENGTH_ANNOTATION + ", parameters={}]",
                underTest.toString());
        assertThat(underTest.toString(), Matchers.containsString("parameters={}"));
    }

    @Test
    public void toStringToleratesAMissingAnnotation() {
        ClassAttributeAnnotation underTest = ClassAttributeAnnotation.builder().build();

        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={}]", underTest.toString());
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveSymmetricAndTransitive() {
        ClassAttributeAnnotation original = annotatedBuilder().parameter("minLength", 0).build();
        ClassAttributeAnnotation twin = annotatedBuilder().parameter("minLength", 0).build();
        ClassAttributeAnnotation third = annotatedBuilder().parameter("minLength", 0).build();

        assertEquals(original, original);
        assertEquals(original, twin);
        assertEquals(twin, original);
        assertEquals(original, third);
        assertEquals(third, twin);
        assertEquals(original.hashCode(), twin.hashCode());
    }

    @Test
    public void equalsIgnoresTheInsertionOrderOfTheParameters() {
        ClassAttributeAnnotation one = annotatedBuilder()
                .parameter("a", 1)
                .parameter("b", 2)
                .build();
        ClassAttributeAnnotation two = annotatedBuilder()
                .parameter("b", 2)
                .parameter("a", 1)
                .build();

        assertEquals(one, two);
        assertEquals(one.hashCode(), two.hashCode());
    }

    @Test
    public void equalsRejectsADifferentAnnotation() {
        ClassAttributeAnnotation underTest = annotatedBuilder().parameter("minLength", 0).build();
        ClassAttributeAnnotation other = ClassAttributeAnnotation.builder()
                .withAnnotation(SHORT_ANNOTATION)
                .parameter("minLength", 0)
                .build();

        assertFalse(underTest.equals(other));
        assertFalse(other.equals(underTest));
    }

    @Test
    public void equalsRejectsADifferentOrExtraParameter() {
        ClassAttributeAnnotation underTest = annotatedBuilder().parameter("minLength", 0).build();
        ClassAttributeAnnotation differentValue = annotatedBuilder().parameter("minLength", 1).build();
        ClassAttributeAnnotation additionalEntry = annotatedBuilder()
                .parameter("minLength", 0)
                .parameter("maxLength", 42)
                .build();
        ClassAttributeAnnotation noParameters = annotatedBuilder().build();

        assertFalse(underTest.equals(differentValue));
        assertFalse(underTest.equals(additionalEntry));
        assertFalse(underTest.equals(noParameters));
        assertFalse(additionalEntry.equals(underTest));
    }

    @Test
    public void equalsRejectsNullAndForeignTypes() {
        ClassAttributeAnnotation underTest = annotatedBuilder().build();

        assertFalse(underTest.equals(null));
        assertFalse(underTest.equals("ClassAttributeAnnotation [annotation=null, parameters={}]"));
        assertFalse(underTest.equals(new Object()));
    }

    @Test
    public void hashCodeIsStableForEqualInstances() {
        ClassAttributeAnnotation one = annotatedBuilder().parameter("minLength", 0).build();
        ClassAttributeAnnotation twin = annotatedBuilder().parameter("minLength", 0).build();

        assertEquals(one.hashCode(), twin.hashCode());
        assertEquals(one.hashCode(), one.hashCode());
        assertEquals(twin.hashCode(), twin.hashCode());
    }
}

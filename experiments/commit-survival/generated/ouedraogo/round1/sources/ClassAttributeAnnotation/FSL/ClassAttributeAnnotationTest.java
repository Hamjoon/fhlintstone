/*
 * Tests for {@link ClassAttributeAnnotation}.
 */
package de.fhlintstone.generator.structuredefinition.code;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Map;

import org.junit.Test;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;

import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;

public class ClassAttributeAnnotationTest {

    private static final String PACKAGE_NAME = "de.fhlintstone.generator.structuredefinition.code";

    private static final ClassName ANNOTATION = ClassName.get(PACKAGE_NAME, "SampleAnnotation");
    private static final ClassName OTHER_ANNOTATION = ClassName.get(PACKAGE_NAME, "OtherAnnotation");

    private static ClassAttributeAnnotation newAnnotation(final ClassName annotation) {
        return ClassAttributeAnnotation.builder().withAnnotation(annotation).build();
    }

    // ------------------------------------------------------------------
    // builder / getter behaviour
    // ------------------------------------------------------------------

    @Test
    public void testBuilderProducesImplementationOfInterface() {
        IClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertThat(attribute, is(notNullValue()));
        assertThat(attribute, instanceOf(ClassAttributeAnnotation.class));
    }

    @Test
    public void testGetAnnotationReturnsConfiguredAnnotation() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertThat(attribute.getAnnotation(), is(sameInstance(ANNOTATION)));
    }

    @Test
    public void testGetAnnotationThroughInterface() {
        IClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertThat(attribute.getAnnotation(), is(equalTo(ANNOTATION)));
    }

    @Test
    public void testBuilderWithoutAnnotationResultsInNullAnnotation() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder().build();

        assertThat(attribute.getAnnotation(), is(nullValue()));
        assertThat(attribute.getParameters(), is(notNullValue()));
    }

    @Test
    public void testGetParametersIsEmptyWhenNothingWasAdded() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        ImmutableMap<String, Object> parameters = attribute.getParameters();

        assertThat(parameters, is(notNullValue()));
        assertTrue("Parameters should be empty by default", parameters.isEmpty());
    }

    @Test
    public void testGetParametersReturnsStableInstance() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertThat(attribute.getParameters(), is(sameInstance(attribute.getParameters())));
    }

    @Test
    public void testParametersCannotBeModified() {
        final Map<String, Object> parameters = newAnnotation(ANNOTATION).getParameters();

        expectUnsupportedOperation(new Runnable() {
            @Override
            public void run() {
                parameters.put("key", "value");
            }
        });
        expectUnsupportedOperation(new Runnable() {
            @Override
            public void run() {
                parameters.remove("key");
            }
        });
        expectUnsupportedOperation(new Runnable() {
            @Override
            public void run() {
                parameters.clear();
            }
        });
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringFormatsAnnotationAndParameters() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        String expected = "ClassAttributeAnnotation [annotation=" + ANNOTATION + ", parameters={}]";

        assertEquals(expected, attribute.toString());
        assertThat(attribute.toString(), startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(attribute.toString(), containsString(", parameters={}"));
    }

    @Test
    public void testToStringHandlesNullAnnotation() {
        ClassAttributeAnnotation attribute = ClassAttributeAnnotation.builder().build();

        assertThat(attribute.toString(), is("ClassAttributeAnnotation [annotation=null, parameters={}]"));
    }

    @Test
    public void testToStringUsesAnnotationAndParametersRepresentations() {
        ClassAttributeAnnotation attribute = newAnnotation(OTHER_ANNOTATION);

        String description = attribute.toString();

        assertThat(description, containsString(String.valueOf(OTHER_ANNOTATION)));
        assertThat(description, containsString("parameters="));
        assertThat(description, containsString("]"));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertEquals(attribute, attribute);
        assertThat(attribute, equalTo(attribute));
    }

    @Test
    public void testEquivalentInstancesAreEqual() {
        ClassAttributeAnnotation first = newAnnotation(ClassName.get(PACKAGE_NAME, "SampleAnnotation"));
        ClassAttributeAnnotation second = newAnnotation(ClassName.get(PACKAGE_NAME, "SampleAnnotation"));

        assertEquals(first, second);
        assertEquals(second, first);
        assertThat(first, equalTo(second));
        assertThat(second, equalTo(first));
    }

    @Test
    public void testInstancesWithDifferentAnnotationsAreNotEqual() {
        ClassAttributeAnnotation first = newAnnotation(ANNOTATION);
        ClassAttributeAnnotation second = newAnnotation(OTHER_ANNOTATION);

        assertNotEquals(first, second);
        assertNotEquals(second, first);
        assertThat(first, not(equalTo(second)));
    }

    @Test
    public void testEqualityAgainstNullAndForeignTypes() {
        ClassAttributeAnnotation attribute = newAnnotation(ANNOTATION);

        assertNotEquals(attribute, null);
        assertNotEquals(attribute, "ClassAttributeAnnotation [annotation=" + ANNOTATION + "]");
        assertThat(attribute, not(equalTo(null)));
    }

    @Test
    public void testHashCodeIsConsistentForEqualInstances() {
        ClassAttributeAnnotation first = newAnnotation(ANNOTATION);
        ClassAttributeAnnotation second = newAnnotation(ANNOTATION);

        int firstHash = first.hashCode();

        assertEquals(firstHash, first.hashCode());
        assertEquals(firstHash, second.hashCode());
    }

    @Test
    public void testHashCodeDiffersForDifferentAnnotations() {
        ClassAttributeAnnotation first = newAnnotation(ANNOTATION);
        ClassAttributeAnnotation second = newAnnotation(OTHER_ANNOTATION);

        assertNotEquals(first.hashCode(), second.hashCode());
    }

    private static void expectUnsupportedOperation(final Runnable operation) {
        try {
            operation.run();
            fail("Expected an UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // the returned map is expected to be unmodifiable
        }
    }
}

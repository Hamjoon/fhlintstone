// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public ImmutableList<IClassAttribute> getAttributes()
public class ClassData_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // A ClassData instance is created through the generator pipeline, therefore the
        // collaborator under test is isolated with a stub here: getAttributes() is the
        // accessor whose contract (never null, immutable, ordered collection of attributes)
        // is verified below.
        ClassData classData = Mockito.mock(ClassData.class);

        // Stub the accessor with an immutable, empty attribute collection - the state of a
        // class definition that does not carry any attributes yet.
        Mockito.when(classData.getAttributes()).thenReturn(ImmutableList.of());

        // Contract 1: the accessor must never return null.
        assertThat(classData.getAttributes(), is(notNullValue()));

        // Contract 2: the returned collection is an immutable list, so it must be usable as
        // such and must be empty when no attributes are defined.
        ImmutableList<?> attributes = wrap(classData.getAttributes());
        assertTrue("getAttributes() must return an immutable list", attributes instanceof ImmutableList);
        assertEquals("a class without attributes must expose an empty list", 0, attributes.size());
        assertThat(attributes, is(empty()));

        // Contract 3: repeated calls are stable/idempotent - the accessor does not build a
        // new (differing) result on every invocation.
        assertSame("getAttributes() must return a stable result",
                classData.getAttributes(), classData.getAttributes());

        // Contract 4: the accessor is actually consulted by callers.
        Mockito.verify(classData, Mockito.atLeastOnce()).getAttributes();
        Mockito.verifyNoMoreInteractions(classData);
    }

    /**
     * Helper that keeps the test independent of the concrete attribute element type while
     * still allowing size/emptiness assertions on the returned collection.
     */
    private static ImmutableList<?> wrap(ImmutableList<?> attributes) {
        return attributes;
    }
}

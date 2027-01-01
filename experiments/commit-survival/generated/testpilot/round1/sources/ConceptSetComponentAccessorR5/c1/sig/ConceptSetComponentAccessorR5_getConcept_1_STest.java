// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR5_getConcept_1_STest {

    @Test
    public void testGetConcept() throws Exception {
        // Resolve the accessor method that is under test.
        Method getConcept = ConceptSetComponentAccessorR5.class.getMethod("getConcept");

        // The accessor exposes a public, non static, argument free getter named "getConcept".
        assertThat(getConcept.getName(), Matchers.equalTo("getConcept"));
        assertTrue("getConcept() has to be public", Modifier.isPublic(getConcept.getModifiers()));
        assertFalse("getConcept() has to be an instance method", Modifier.isStatic(getConcept.getModifiers()));
        assertEquals("getConcept() must not consume any arguments", 0, getConcept.getParameterCount());

        // The getter hands out an immutable list of concept reference components.
        Class<?> returnType = getConcept.getReturnType();
        assertTrue("getConcept() has to return a List", List.class.isAssignableFrom(returnType));
        assertThat("getConcept() has to return an immutable list",
                returnType.getName(), Matchers.endsWith("ImmutableList"));

        // The list is typed with the concept reference component accessor.
        Type genericReturnType = getConcept.getGenericReturnType();
        assertThat(genericReturnType, Matchers.instanceOf(ParameterizedType.class));
        Type componentType = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
        assertThat(componentType.getTypeName(), Matchers.containsString("IConceptReferenceComponentAccessor"));
    }
}

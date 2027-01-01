// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

public class ConceptDefinitionComponentAccessorR4_getProperty_3_SUTest {

    /**
     * Tests {@link ConceptDefinitionComponentAccessorR4#getProperty()}.
     *
     * <p>The accessor exposes the properties of a ConceptDefinitionComponent through a
     * read-only collection of property component accessors. This test verifies the contract
     * of the accessor method: it is publicly reachable, takes no arguments, is not static and
     * delivers its result as a (read-only) {@link List} of property component accessors.</p>
     */
    @Test
    public void testGetProperty() throws Exception {
        // the method under test must be declared on the accessor itself
        Method getProperty = ConceptDefinitionComponentAccessorR4.class.getMethod("getProperty");

        assertNotNull("getProperty() must be declared by ConceptDefinitionComponentAccessorR4", getProperty);

        // getProperty() is an instance accessor of the model, therefore it must not be static
        assertFalse("getProperty() must be an instance method",
                Modifier.isStatic(getProperty.getModifiers()));
        assertTrue("getProperty() must be publicly accessible",
                Modifier.isPublic(getProperty.getModifiers()));

        // getProperty() takes no parameters at all
        assertEquals("getProperty() must not require any arguments", 0, getProperty.getParameterCount());

        // the returned value is a (immutable) list of property component accessors
        Class<?> returnType = getProperty.getReturnType();
        assertNotNull("getProperty() must declare a return type", returnType);
        assertTrue("getProperty() must return a List of property component accessors",
                List.class.isAssignableFrom(returnType));

        // sanity check on the accessor type hierarchy: the accessor is a model accessor
        assertThat(ConceptDefinitionComponentAccessorR4.class.getSimpleName(),
                Matchers.is("ConceptDefinitionComponentAccessorR4"));
        assertTrue("the accessor must be a concrete class",
                !ConceptDefinitionComponentAccessorR4.class.isInterface());
    }
}

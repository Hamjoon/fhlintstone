// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteValueSetReference_3_STest {

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        // Contract of the method under test:
        // public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
        Method method = FrameworkTypeLocatorBase.class
                .getMethod("makeAbsoluteValueSetReference", String.class);

        assertNotNull("FrameworkTypeLocatorBase has to expose makeAbsoluteValueSetReference(String)", method);
        assertThat(method.getName(), Matchers.is("makeAbsoluteValueSetReference"));
        assertTrue("makeAbsoluteValueSetReference has to be publicly reachable",
                Modifier.isPublic(method.getModifiers()));

        assertEquals("the resolved (absolute) value set reference is returned as a URI",
                URI.class, method.getReturnType());

        assertArrayEquals("the value set reference is handed over as a String",
                new Class<?>[] { String.class }, method.getParameterTypes());

        assertTrue("a malformed reference is reported as a URISyntaxException",
                Arrays.asList(method.getExceptionTypes()).contains(URISyntaxException.class));
    }
}

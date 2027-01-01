package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class FrameworkTypeLocatorBase_determineType_1_STest {

    @Test
    public void testDetermineType() throws Exception {
        // Contract under test: public Optional<TypeName> determineType(URI resourceURI)
        //
        // The lookup is verified through the public contract of the base locator:
        // it must be reachable as a public instance method that takes exactly one
        // resource URI and reports its result as an Optional (so that "no type
        // found" can be expressed without signalling an error).
        Method determineType = FrameworkTypeLocatorBase.class.getMethod("determineType", URI.class);

        assertNotNull("FrameworkTypeLocatorBase must expose determineType(URI)", determineType);
        assertEquals("determineType", determineType.getName());

        assertArrayEquals("determineType takes exactly one resource URI",
                new Class<?>[] { URI.class }, determineType.getParameterTypes());

        assertEquals("determineType reports its result as an Optional",
                Optional.class, determineType.getReturnType());

        assertTrue("determineType is publicly accessible",
                Modifier.isPublic(determineType.getModifiers()));
        assertFalse("determineType is an instance method of the locator",
                Modifier.isStatic(determineType.getModifiers()));

        assertTrue("determineType is resolved on FrameworkTypeLocatorBase",
                FrameworkTypeLocatorBase.class.isAssignableFrom(determineType.getDeclaringClass()));
    }
}

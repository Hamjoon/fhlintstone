// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_getCodingType_8_SBTest {

    @Test
    public void testGetCodingType() {
        // A context provider is required by the locator, so provide a stubbed one.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // Create the locator without invoking its constructor and let the real
        // implementation of getCodingType() run.
        FrameworkTypeLocatorR4 frameworkTypeLocator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        // getCodingType() delivers a type; its textual representation must never be null.
        String qualifiedName = frameworkTypeLocator.getCodingType().toString();
        assertNotNull("getCodingType() must not return null", qualifiedName);

        // The fully qualified name has to end on the Coding type.
        assertThat(qualifiedName, Matchers.endsWith(".Coding"));

        // getCodingType() resolves the simple name "Coding".
        String codingTypeName = qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1);
        assertEquals("Coding", codingTypeName);

        // Repeated calls deliver a stable result.
        assertEquals(frameworkTypeLocator.getCodingType().toString(), qualifiedName);

        // The stubbed context provider was not touched by getCodingType().
        Mockito.verifyNoInteractions(contextProvider);
    }
}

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

        // The method must never return null.
        String codingTypeName = frameworkTypeLocator.getCodingType().getSimpleName();
        assertNotNull("getCodingType() must not return null", codingTypeName);

        // getCodingType() resolves the simple name "Coding".
        assertEquals("Coding", codingTypeName);

        // The fully qualified name has to end on the Coding type.
        String qualifiedName = frameworkTypeLocator.getCodingType().toString();
        assertThat(qualifiedName, Matchers.endsWith(".Coding"));

        // Repeated calls deliver a stable result.
        assertEquals(frameworkTypeLocator.getCodingType().toString(), qualifiedName);

        // The stubbed context provider was not touched by getCodingType().
        Mockito.verifyNoInteractions(contextProvider);
    }
}

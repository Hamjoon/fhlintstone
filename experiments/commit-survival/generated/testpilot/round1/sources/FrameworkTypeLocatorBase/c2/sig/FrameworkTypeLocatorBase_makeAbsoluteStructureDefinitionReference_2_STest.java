// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.net.URISyntaxException;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteStructureDefinitionReference_2_STest {

    /**
     * A fully qualified (already absolute) reference to a structure definition.
     */
    private static final String ABSOLUTE_STRUCTURE_DEFINITION_REFERENCE =
            "http://example.org/fhir/StructureDefinition/Patient";

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws URISyntaxException {
        // The class under test is a base implementation, therefore a partial mock is used
        // so that the real implementation of makeAbsoluteStructureDefinitionReference(String)
        // is executed while the (abstract) surrounding type can still be instantiated.
        FrameworkTypeLocatorBase typeLocator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        URI absoluteReference =
                typeLocator.makeAbsoluteStructureDefinitionReference(ABSOLUTE_STRUCTURE_DEFINITION_REFERENCE);

        assertNotNull("An absolute structure definition reference must be returned.", absoluteReference);
        assertTrue("The returned reference must be an absolute URI.", absoluteReference.isAbsolute());
        assertEquals("An already absolute reference must be kept unchanged.",
                URI.create(ABSOLUTE_STRUCTURE_DEFINITION_REFERENCE), absoluteReference);
    }
}

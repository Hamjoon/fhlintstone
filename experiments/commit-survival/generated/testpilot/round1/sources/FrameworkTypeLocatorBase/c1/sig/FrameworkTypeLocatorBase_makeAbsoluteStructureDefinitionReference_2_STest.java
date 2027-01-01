package de.fhlintstone.accessors.implementations;

import java.net.URI;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteStructureDefinitionReference_2_STest {

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The locator is instantiated through Mockito so that the real implementation of
        // makeAbsoluteStructureDefinitionReference(String) is executed without having to know
        // the concrete construction/signature details of the (possibly abstract) base class.
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        String reference = "StructureDefinition/Patient";

        URI absoluteReference = locator.makeAbsoluteStructureDefinitionReference(reference);

        assertNotNull("makeAbsoluteStructureDefinitionReference must never return null", absoluteReference);
        assertThat("The returned URI must point to the requested structure definition",
                absoluteReference.toString(), Matchers.endsWith(reference));
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_STest {

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The selector needs a context, therefore provide a fully mocked one.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A relative structure definition reference has to be turned into an absolute one.
        URI absoluteReference = locatorSelector.makeAbsoluteStructureDefinitionReference("Patient");

        assertNotNull("makeAbsoluteStructureDefinitionReference must not return null", absoluteReference);
        assertTrue("The returned reference must be an absolute URI", absoluteReference.isAbsolute());
        assertThat(
                "The absolute reference must still point to the requested structure definition",
                absoluteReference.toString(),
                endsWith("Patient")
        );
    }
}

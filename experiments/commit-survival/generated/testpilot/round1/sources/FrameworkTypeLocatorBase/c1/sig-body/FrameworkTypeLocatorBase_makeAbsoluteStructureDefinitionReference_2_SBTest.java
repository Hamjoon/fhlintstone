// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
// @Override
//     public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
//         logger.entry(reference);
//         var typeCodeURI = new URI(reference);
//         if (!typeCodeURI.isAbsolute()) {
//             typeCodeURI = new URI(HL7_STRUCTURE_DEFINITION_PREFIX + reference);
//         }
//         return logger.exit(typeCodeURI);
//     }
public class FrameworkTypeLocatorBase_makeAbsoluteStructureDefinitionReference_2_SBTest {

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The class under test is a base implementation, so use a mock that delegates
        // to the real implementation instead of instantiating a concrete subclass.
        FrameworkTypeLocatorBase typeLocator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // --- an already absolute reference must be returned unchanged ---
        URI absoluteReference = new URI("http://example.org/fhir/StructureDefinition/Patient");
        URI absoluteResult = typeLocator.makeAbsoluteStructureDefinitionReference(absoluteReference.toString());

        assertNotNull("the result must never be null", absoluteResult);
        assertTrue("an absolute reference must stay absolute", absoluteResult.isAbsolute());
        assertEquals("an absolute reference must be returned unchanged",
                absoluteReference, absoluteResult);

        // --- a relative reference must be resolved against the HL7 prefix ---
        String relativeReference = "Patient";
        URI relativeResult = typeLocator.makeAbsoluteStructureDefinitionReference(relativeReference);

        assertNotNull("the result must never be null", relativeResult);
        assertTrue("a relative reference must be resolved to an absolute URI",
                relativeResult.isAbsolute());
        assertNotNull("the resolved URI must contain a scheme", relativeResult.getScheme());
        assertFalse("the resolved URI must not be the plain type code",
                relativeReference.equals(relativeResult.toString()));
        assertTrue("the resolved URI must end with the given type code",
                relativeResult.toString().endsWith(relativeReference));

        // --- the resolved reference is absolute, so a second call keeps it stable ---
        assertEquals("a resolved reference must be returned unchanged on a second call",
                relativeResult, typeLocator.makeAbsoluteStructureDefinitionReference(relativeResult.toString()));
    }
}

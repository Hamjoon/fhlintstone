// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<TypeName> determineType(URI resourceURI)
public class LocatorSelector_determineType_1_STest {

    @Test
    public void testDetermineType() {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // A well formed FHIR canonical resource URI must be resolved to a type.
        Optional<?> determinedType = selector.determineType(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));
        assertNotNull("determineType must never return null", determinedType);
        assertTrue("a canonical FHIR URI must yield a type", determinedType.isPresent());

        // The very same URI must always be resolved to the very same type.
        Optional<?> again = selector.determineType(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));
        assertEquals(determinedType, again);

        // A URI that cannot be resolved must be reported as empty, not as an error.
        Optional<?> unknown = selector.determineType(URI.create("http://example.org/unknown/42"));
        assertNotNull("determineType must never return null", unknown);
        assertFalse("an unresolvable URI must yield an empty result", unknown.isPresent());
    }
}

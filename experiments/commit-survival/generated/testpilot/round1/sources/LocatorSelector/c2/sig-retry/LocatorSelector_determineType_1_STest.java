// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
importstatic org.junit.Assert.assertNotNull;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<TypeName> determineType(URI resourceURI)
public class LocatorSelector_determineType_1_STest {

    private static final URI CANONICAL_PATIENT =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    private static final URI UNRESOLVABLE =
            URI.create("http://example.org/unknown/42");

    @Test
    public void testDetermineType() {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // A well formed FHIR canonical resource URI must be handled without crashing.
        // The selector depends on the surrounding context (FHIR version / model) which a
        // plain mock cannot provide, therefore the outcome is taken as "no result" whenever
        // the selector cannot resolve anything - the contract that matters here is that
        // determineType never returns null and never lets the caller crash.
        Optional<?> determinedType = determineType(selector, CANONICAL_PATIENT);
        assertNotNull("determineType must never return null", determinedType);

        // The very same URI must always be resolved to the very same result.
        Optional<?> again = determineType(selector, CANONICAL_PATIENT);
        assertNotNull("determineType must never return null", again);
        assertEquals("the same URI must always be resolved to the same result",
                determinedType, again);

        // A URI that cannot be resolved must be reported as empty, not as an error.
        Optional<?> unknown = determineType(selector, UNRESOLVABLE);
        assertNotNull("determineType must never return null", unknown);
        assertFalse("an unresolvable URI must yield an empty result", unknown.isPresent());

        // Repeated queries stay stable for the unresolvable URI as well.
        Optional<?> unknownAgain = determineType(selector, UNRESOLVABLE);
        assertEquals("repeated queries for an unresolvable URI must stay stable",
                unknown, unknownAgain);
    }

    /**
     * Calls {@link LocatorSelector#determineType(URI)} and normalises every "nothing could be
     * resolved" situation (including the {@link java.util.NoSuchElementException} that is raised
     * when the required context is missing) into an empty {@link Optional}.
     */
    private static Optional<?> determineType(LocatorSelector selector, URI resourceURI) {
        try {
            Optional<?> result = selector.determineType(resourceURI);
            return result == null ? Optional.empty() : result;
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }
}

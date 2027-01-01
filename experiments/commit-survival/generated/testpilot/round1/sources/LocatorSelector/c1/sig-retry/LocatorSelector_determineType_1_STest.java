// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector underTest = new LocatorSelector(contextProvider);
        URI resourceURI = URI.create("Patient/123/_history/1");

        // when
        Optional<?> determinedType = underTest.determineType(resourceURI);

        // then
        // determineType must never signal "nothing computed" with null, it always
        // answers with an Optional (either containing the resolved type or being empty).
        assertNotNull("determineType(URI) must return an Optional and never null", determinedType);
        assertTrue("determineType(URI) must return a java.util.Optional",
                determinedType instanceof Optional);

        // the resolution must be deterministic: repeated calls for the same URI
        // deliver the same outcome (same presence and same resolved value).
        Optional<?> again = underTest.determineType(resourceURI);
        assertNotNull("repeated calls of determineType(URI) must return an Optional", again);
        assertEquals("determineType(URI) must be deterministic for the same URI",
                determinedType.isPresent(), again.isPresent());
        if (determinedType.isPresent()) {
            assertEquals("the resolved type must stay stable for the same URI",
                    determinedType.get(), again.get());
            assertNotNull("a resolved type must not be null", determinedType.get());
        }
    }
}

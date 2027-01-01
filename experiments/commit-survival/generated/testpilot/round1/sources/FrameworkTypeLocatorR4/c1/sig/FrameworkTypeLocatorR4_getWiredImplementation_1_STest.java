// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// protected Optional<TypeName> getWiredImplementation(String resourceURI)
public class FrameworkTypeLocatorR4_getWiredImplementation_1_STest {

    @Test
    public void testGetWiredImplementation() {
        // The locator is exercised through a stubbed context provider so that the
        // lookup performed by getWiredImplementation(String) can be observed in isolation.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        String resourceURI = "http://hl7.org/fhir/StructureDefinition/Patient";

        // The contract of the method is to hand back an Optional describing the wired
        // implementation found (or not found) for the requested resource - never null.
        Optional<?> wiredImplementation = typeLocator.getWiredImplementation(resourceURI);

        assertThat("getWiredImplementation must always return an Optional",
                wiredImplementation, Matchers.notNullValue());

        // Repeated lookups for the same resource URI have to deliver the same result.
        Optional<?> sameWiredImplementation = typeLocator.getWiredImplementation(resourceURI);
        assertEquals(wiredImplementation, sameWiredImplementation);
    }
}

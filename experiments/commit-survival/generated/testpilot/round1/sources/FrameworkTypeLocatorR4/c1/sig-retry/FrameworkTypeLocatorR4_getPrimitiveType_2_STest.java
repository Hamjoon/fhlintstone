// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPrimitiveType(PrimitiveDatatype type)
public class FrameworkTypeLocatorR4_getPrimitiveType_2_STest {

    @Test
    public void testGetPrimitiveType() {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        PrimitiveDatatype[] datatypes = PrimitiveDatatype.values();
        assertThat(datatypes.length, Matchers.greaterThan(0));

        int supportedCount = 0;
        int unsupportedCount = 0;

        for (PrimitiveDatatype datatype : datatypes) {
            Object primitiveType;

            try {
                // The locator delivers a framework type for every datatype it supports.
                primitiveType = typeLocator.getPrimitiveType(datatype);
            } catch (IllegalArgumentException ex) {
                // Datatypes that are not supported have to be rejected explicitly
                // (e.g. "Type INTEGER64 is currently not supported.") instead of
                // silently returning null.
                unsupportedCount++;
                assertNotNull("No reason given for unsupported type " + datatype,
                        ex.getMessage());
                assertThat("Empty reason for unsupported type " + datatype,
                        ex.getMessage(),
                        Matchers.not(Matchers.emptyString()));
                continue;
            }

            supportedCount++;

            assertNotNull("No primitive type located for " + datatype, primitiveType);
            assertThat("Empty type representation for " + datatype,
                    primitiveType.toString(),
                    Matchers.not(Matchers.emptyString()));

            // Looking up the same datatype repeatedly has to stay consistent.
            Object repeatedType = typeLocator.getPrimitiveType(datatype);
            assertNotNull("Inconsistent result for " + datatype, repeatedType);
            assertEquals("Inconsistent result for " + datatype,
                    primitiveType.toString(),
                    repeatedType.toString());
        }

        // The locator must be able to map at least one primitive datatype,
        // otherwise the test would not verify anything at all.
        assertThat("No primitive type could be located at all",
                supportedCount,
                Matchers.greaterThan(0));

        // Every datatype is either mapped or explicitly rejected - none may be lost.
        assertEquals("Not every primitive datatype has been processed",
                datatypes.length,
                supportedCount + unsupportedCount);
    }
}

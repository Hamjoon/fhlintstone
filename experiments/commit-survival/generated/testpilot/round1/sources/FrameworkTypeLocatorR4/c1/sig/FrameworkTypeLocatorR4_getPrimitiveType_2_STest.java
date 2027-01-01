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

        for (PrimitiveDatatype datatype : datatypes) {
            // The locator must deliver a framework type for every known primitive datatype.
            Object primitiveType = typeLocator.getPrimitiveType(datatype);

            assertNotNull("No primitive type located for " + datatype, primitiveType);
            assertThat("Empty type representation for " + datatype,
                    primitiveType.toString(),
                    Matchers.not(Matchers.emptyString()));

            // Looking up the same datatype repeatedly has to stay consistent.
            assertEquals("Inconsistent result for " + datatype,
                    primitiveType.toString(),
                    typeLocator.getPrimitiveType(datatype).toString());
        }
    }
}

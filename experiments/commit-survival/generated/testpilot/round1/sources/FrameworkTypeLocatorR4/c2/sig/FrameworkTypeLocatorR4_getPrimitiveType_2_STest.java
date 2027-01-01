// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPrimitiveType(PrimitiveDatatype type)
public class FrameworkTypeLocatorR4_getPrimitiveType_2_STest {

    @Test
    public void testGetPrimitiveType() {
        // The locator needs a context provider, which is irrelevant for the
        // primitive type lookup, therefore a plain mock is sufficient here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // Every primitive datatype known to the model must be resolvable to a
        // framework (FHIR R4) primitive type - none of them may stay unmapped.
        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            Object primitiveType = typeLocator.getPrimitiveType(datatype);

            assertThat("No primitive type resolved for " + datatype,
                    primitiveType,
                    Matchers.notNullValue());
        }
    }
}

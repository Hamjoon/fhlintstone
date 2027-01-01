// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.EnumSet;
import java.util.Set;

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPrimitiveType(PrimitiveDatatype type)
public class FrameworkTypeLocatorR4_getPrimitiveType_2_STest {

    /**
     * FHIR R4 has no primitive type able to hold a 64 bit integer, therefore the
     * locator deliberately refuses to map this datatype instead of returning a
     * (wrong) type name. Such datatypes must raise an IllegalArgumentException.
     */
    private static final Set<PrimitiveDatatype> UNSUPPORTED_TYPES =
            EnumSet.of(PrimitiveDatatype.INTEGER64);

    @Test
    public void testGetPrimitiveType() {
        // The locator needs a context provider, which is irrelevant for the
        // primitive type lookup, therefore a plain mock is sufficient here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (UNSUPPORTED_TYPES.contains(datatype)) {
                // Not mappable in FHIR R4 -> the locator has to reject it.
                assertRejected(typeLocator, datatype);
            } else {
                // Every other primitive datatype known to the model must be
                // resolvable to a framework (FHIR R4) primitive type.
                Object primitiveType = typeLocator.getPrimitiveType(datatype);

                assertThat("No primitive type resolved for " + datatype,
                        primitiveType,
                        Matchers.notNullValue());
            }
        }
    }

    private void assertRejected(FrameworkTypeLocatorR4 typeLocator, PrimitiveDatatype datatype) {
        try {
            typeLocator.getPrimitiveType(datatype);
        } catch (IllegalArgumentException expected) {
            // This is the documented behaviour for unmappable datatypes.
            return;
        }
        fail("Expected " + datatype + " to be rejected by the type locator");
    }
}

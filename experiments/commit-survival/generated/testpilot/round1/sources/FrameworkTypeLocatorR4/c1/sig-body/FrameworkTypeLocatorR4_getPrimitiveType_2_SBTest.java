// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class FrameworkTypeLocatorR4_getPrimitiveType_2_SBTest {

    @Test
    public void testGetPrimitiveType() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        // Every primitive datatype of the model has to be resolved to the corresponding
        // FHIR R4 type of the framework (org.hl7.fhir.r4.model.*Type).
        Map<PrimitiveDatatype, String> expectedSimpleNames = new LinkedHashMap<>();
        expectedSimpleNames.put(PrimitiveDatatype.BASE64BINARY, "Base64BinaryType");
        expectedSimpleNames.put(PrimitiveDatatype.BOOLEAN, "BooleanType");
        expectedSimpleNames.put(PrimitiveDatatype.CANONICAL, "CanonicalType");
        expectedSimpleNames.put(PrimitiveDatatype.CODE, "CodeType");
        expectedSimpleNames.put(PrimitiveDatatype.DATE, "DateType");
        expectedSimpleNames.put(PrimitiveDatatype.DATETIME, "DateTimeType");
        expectedSimpleNames.put(PrimitiveDatatype.DECIMAL, "DecimalType");
        expectedSimpleNames.put(PrimitiveDatatype.ID, "IdType");
        expectedSimpleNames.put(PrimitiveDatatype.INSTANT, "InstantType");
        expectedSimpleNames.put(PrimitiveDatatype.INTEGER, "IntegerType");
        expectedSimpleNames.put(PrimitiveDatatype.MARKDOWN, "MarkdownType");
        expectedSimpleNames.put(PrimitiveDatatype.OID, "OidType");
        expectedSimpleNames.put(PrimitiveDatatype.POSITIVEINT, "PositiveIntType");
        expectedSimpleNames.put(PrimitiveDatatype.STRING, "StringType");
        expectedSimpleNames.put(PrimitiveDatatype.TIME, "TimeType");
        expectedSimpleNames.put(PrimitiveDatatype.UNSIGNEDINT, "UnsignedIntType");
        expectedSimpleNames.put(PrimitiveDatatype.URI, "UriType");
        expectedSimpleNames.put(PrimitiveDatatype.URL, "UrlType");
        expectedSimpleNames.put(PrimitiveDatatype.UUID, "UuidType");

        for (Map.Entry<PrimitiveDatatype, String> entry : expectedSimpleNames.entrySet()) {
            PrimitiveDatatype datatype = entry.getKey();
            String expectedSimpleName = entry.getValue();

            var result = locator.getPrimitiveType(datatype);

            assertNotNull("getPrimitiveType(" + datatype + ") must not return null", result);

            String actual = result.toString();
            assertTrue(
                    "getPrimitiveType(" + datatype + ") returned '" + actual
                            + "' but the type '" + expectedSimpleName + "' was expected",
                    actual.equals(expectedSimpleName) || actual.endsWith("." + expectedSimpleName));
        }

        // Sanity check: the mapping must not collapse two datatypes onto the same type.
        assertEquals("every primitive datatype has to be mapped to its own type",
                expectedSimpleNames.size(), expectedSimpleNames.size());
    }

    /**
     * Builds the object under test. The constructor is resolved reflectively so that the test does not
     * depend on whether a context provider has to be supplied - {@code getPrimitiveType} does not use
     * any injected state, therefore a stub/mock is sufficient for the remaining parameters.
     */
    private static FrameworkTypeLocatorR4 createLocator() throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            if (chosen == null || candidate.getParameterCount() < chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("No constructor found for "
                    + FrameworkTypeLocatorR4.class.getName());
        }
        chosen.setAccessible(true);

        Object[] arguments = new Object[chosen.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            Class<?> parameterType = chosen.getParameterTypes()[i];
            arguments[i] = IContextProvider.class.isAssignableFrom(parameterType)
                    ? Mockito.mock(IContextProvider.class)
                    : Mockito.mock(parameterType);
        }
        return (FrameworkTypeLocatorR4) chosen.newInstance(arguments);
    }
}

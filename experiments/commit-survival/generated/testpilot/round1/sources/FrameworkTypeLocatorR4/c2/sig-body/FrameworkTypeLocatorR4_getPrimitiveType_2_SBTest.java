// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import java.lang.reflect.Constructor;
import java.util.EnumMap;
import java.util.Map;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class FrameworkTypeLocatorR4_getPrimitiveType_2_SBTest {

    @Test
    public void testGetPrimitiveType() {
        FrameworkTypeLocatorR4 locator = createLocator();

        // Expected simple names of the FHIR R4 model types for every supported primitive datatype.
        Map<PrimitiveDatatype, String> expectedSimpleNames = new EnumMap<>(PrimitiveDatatype.class);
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

            TypeName actual = locator.getPrimitiveType(datatype);

            assertNotNull("getPrimitiveType returned null for " + datatype, actual);
            assertThat("getPrimitiveType did not return a ClassName for " + datatype,
                    actual, instanceOf(ClassName.class));
            assertEquals("Unexpected type mapped for " + datatype,
                    entry.getValue(), ((ClassName) actual).simpleName());
        }
    }

    private static FrameworkTypeLocatorR4 createLocator() {
        try {
            Constructor<FrameworkTypeLocatorR4> constructor =
                    FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        }
    }
}

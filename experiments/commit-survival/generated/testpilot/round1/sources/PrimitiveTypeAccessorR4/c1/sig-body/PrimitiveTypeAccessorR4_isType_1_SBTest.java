// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR4_isType_1_SBTest {

    @Test
    public void testIsType() throws Exception {
        Map<PrimitiveType.PrimitiveDatatype, PrimitiveType<?>> samples =
                new EnumMap<PrimitiveType.PrimitiveDatatype, PrimitiveType<?>>(PrimitiveType.PrimitiveDatatype.class);
        samples.put(PrimitiveType.PrimitiveDatatype.BASE64BINARY, new Base64BinaryType());
        samples.put(PrimitiveType.PrimitiveDatatype.BOOLEAN, new BooleanType());
        samples.put(PrimitiveType.PrimitiveDatatype.CANONICAL, new CanonicalType());
        samples.put(PrimitiveType.PrimitiveDatatype.CODE, new CodeType());
        samples.put(PrimitiveType.PrimitiveDatatype.DATE, new DateType());
        samples.put(PrimitiveType.PrimitiveDatatype.DATETIME, new DateTimeType());
        samples.put(PrimitiveType.PrimitiveDatatype.DECIMAL, new DecimalType());
        samples.put(PrimitiveType.PrimitiveDatatype.ID, new IdType());
        samples.put(PrimitiveType.PrimitiveDatatype.INSTANT, new InstantType());
        samples.put(PrimitiveType.PrimitiveDatatype.INTEGER, new IntegerType());
        samples.put(PrimitiveType.PrimitiveDatatype.MARKDOWN, new MarkdownType());
        samples.put(PrimitiveType.PrimitiveDatatype.OID, new OidType());
        samples.put(PrimitiveType.PrimitiveDatatype.POSITIVEINT, new PositiveIntType());
        samples.put(PrimitiveType.PrimitiveDatatype.STRING, new StringType());
        samples.put(PrimitiveType.PrimitiveDatatype.TIME, new TimeType());
        samples.put(PrimitiveType.PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType());
        samples.put(PrimitiveType.PrimitiveDatatype.URI, new UriType());
        samples.put(PrimitiveType.PrimitiveDatatype.URL, new UrlType());
        samples.put(PrimitiveType.PrimitiveDatatype.UUID, new UuidType());

        // every supported datatype must have a matching sample
        assertEquals(PrimitiveType.PrimitiveDatatype.values().length, samples.size());

        for (Map.Entry<PrimitiveType.PrimitiveDatatype, PrimitiveType<?>> sample : samples.entrySet()) {
            PrimitiveTypeAccessorR4 accessor = accessorFor(sample.getValue());
            assertTrue(sample.getKey() + " is not reported for " + sample.getValue().getClass().getSimpleName(),
                    accessor.isType(sample.getKey()));
        }

        // a string accessor only knows its own datatype
        PrimitiveTypeAccessorR4 stringAccessor = accessorFor(new StringType());
        assertTrue(stringAccessor.isType(PrimitiveType.PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveType.PrimitiveDatatype.CODE));
        assertFalse(stringAccessor.isType(PrimitiveType.PrimitiveDatatype.URL));
        assertFalse(stringAccessor.isType(PrimitiveType.PrimitiveDatatype.INTEGER));

        // a date accessor only knows its own datatype
        PrimitiveTypeAccessorR4 dateTimeAccessor = accessorFor(new DateTimeType());
        assertTrue(dateTimeAccessor.isType(PrimitiveType.PrimitiveDatatype.DATETIME));
        assertFalse(dateTimeAccessor.isType(PrimitiveType.PrimitiveDatatype.DATE));
        assertFalse(dateTimeAccessor.isType(PrimitiveType.PrimitiveDatatype.INSTANT));
        assertFalse(dateTimeAccessor.isType(PrimitiveType.PrimitiveDatatype.STRING));
    }

    /**
     * Builds an accessor around the given primitive type, supplying a mocked
     * {@link IAccessorCache} whenever the constructor asks for one.
     */
    private static PrimitiveTypeAccessorR4 accessorFor(final PrimitiveType<?> primitiveType) throws Exception {
        for (final Constructor<?> constructor : PrimitiveTypeAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean primitiveTypeSupplied = false;
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(primitiveType)) {
                    arguments[i] = primitiveType;
                    primitiveTypeSupplied = true;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable && primitiveTypeSupplied) {
                constructor.setAccessible(true);
                return (PrimitiveTypeAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("PrimitiveTypeAccessorR4 provides no constructor accepting a PrimitiveType.");
    }
}

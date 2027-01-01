package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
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
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Tests {@link PrimitiveTypeAccessorR4#isType(PrimitiveDatatype)}.
 *
 * The accessor under test simply maps the wrapped FHIR primitive type onto the matching
 * {@code PrimitiveDatatype}, therefore the test drives every supported primitive type as well as
 * a couple of "wrong" combinations.
 */
public class PrimitiveTypeAccessorR4_isType_1_SBTest {

    @Test
    public void testIsType() {
        // --- every supported primitive type is recognised by its own PrimitiveDatatype ---
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType()).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType()).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType()).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType()).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new IntegerType()).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(new MarkdownType()).isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(accessorFor(new OidType()).isType(PrimitiveDatatype.OID));
        assertTrue(accessorFor(new PositiveIntType()).isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(accessorFor(new StringType()).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new UnsignedIntType()).isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(accessorFor(new UriType()).isType(PrimitiveDatatype.URI));
        assertTrue(accessorFor(new UrlType()).isType(PrimitiveDatatype.URL));
        assertTrue(accessorFor(new UuidType()).isType(PrimitiveDatatype.UUID));

        // --- a primitive type is never reported as an unrelated PrimitiveDatatype ---
        assertFalse(accessorFor(new StringType()).isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessorFor(new BooleanType()).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new IntegerType()).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new DecimalType()).isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessorFor(new UriType()).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new TimeType()).isType(PrimitiveDatatype.DATE));
    }

    /**
     * Builds an accessor whose wrapped primitive type is the handed over one.
     */
    private static PrimitiveTypeAccessorR4 accessorFor(PrimitiveType primitiveType) {
        PrimitiveTypeAccessorR4 accessor = newAccessor(primitiveType);
        setFieldValue(accessor, "primitiveType", primitiveType);
        return accessor;
    }

    /**
     * Creates the accessor without depending on one concrete constructor signature: the first
     * declared constructor that can be fed with the given primitive type (plus mocks for interface
     * parameters) is used, otherwise the instance is created by Mockito without running any
     * constructor at all.
     */
    private static PrimitiveTypeAccessorR4 newAccessor(PrimitiveType primitiveType) {
        for (Constructor<?> constructor : PrimitiveTypeAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(primitiveType)) {
                    arguments[i] = primitiveType;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (PrimitiveTypeAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor cannot be used, try the next one
            }
        }
        PrimitiveTypeAccessorR4 accessor =
                Mockito.mock(PrimitiveTypeAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        disableLogger(accessor);
        return accessor;
    }

    private static void setFieldValue(Object target, String fieldName, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // not declared here (or not writable), look further up the hierarchy
            }
        }
    }

    /**
     * Makes sure that a logger created outside of a constructor is not {@code null}.
     */
    private static void disableLogger(Object target) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("logger");
                field.setAccessible(true);
                if (field.get(target) == null && field.getType().isInterface()) {
                    field.set(target, Proxy.newProxyInstance(field.getType().getClassLoader(),
                            new Class<?>[]{field.getType()}, new SilentLogger()));
                }
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // no logger declared here
            }
        }
    }

    private static class SilentLogger implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return defaultValue(method.getReturnType());
        }

        private static Object defaultValue(Class<?> type) {
            if (!type.isPrimitive()) {
                return null;
            }
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return Character.valueOf('\0');
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            return Double.valueOf(0d);
        }
    }
}

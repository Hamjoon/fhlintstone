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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Verifies that {@link PrimitiveTypeAccessorR4#isType(Object)} reports the datatype of the
 * wrapped primitive value - and nothing else.
 *
 * <p>The HAPI FHIR model does not provide a {@code PrimitiveType.PrimitiveDatatype} enum, therefore
 * the samples are kept in a plain map keyed by the normalised datatype name and the {@code isType}
 * entry point is resolved reflectively (enum constant, {@code Class}, FHIR type name or the value
 * itself - whichever signature the accessor actually exposes).</p>
 */
public class PrimitiveTypeAccessorR4_isType_1_SBTest {

    private static final Map<String, PrimitiveType<?>> SAMPLES = createSamples();

    private static Map<String, PrimitiveType<?>> createSamples() {
        Map<String, PrimitiveType<?>> samples = new LinkedHashMap<String, PrimitiveType<?>>();
        samples.put("base64binary", new Base64BinaryType());
        samples.put("boolean", new BooleanType());
        samples.put("canonical", new CanonicalType());
        samples.put("code", new CodeType());
        samples.put("date", new DateType());
        samples.put("datetime", new DateTimeType());
        samples.put("decimal", new DecimalType());
        samples.put("id", new IdType());
        samples.put("instant", new InstantType());
        samples.put("integer", new IntegerType());
        samples.put("markdown", new MarkdownType());
        samples.put("oid", new OidType());
        samples.put("positiveint", new PositiveIntType());
        samples.put("string", new StringType());
        samples.put("time", new TimeType());
        samples.put("unsignedint", new UnsignedIntType());
        samples.put("uri", new UriType());
        samples.put("url", new UrlType());
        samples.put("uuid", new UuidType());
        return samples;
    }

    @Test
    public void testIsType() throws Exception {
        // every supported datatype must have a matching sample
        assertEquals(19, SAMPLES.size());

        final Method isType = findIsTypeMethod();
        final Class<?> parameterType = isType.getParameterTypes()[0];

        if (parameterType.isEnum()) {
            assertEnumBasedIsType(isType, parameterType);
        } else if (Class.class.equals(parameterType)) {
            assertClassBasedIsType(isType);
        } else if (String.class.equals(parameterType)) {
            assertNameBasedIsType(isType);
        } else {
            assertValueBasedIsType(isType);
        }
    }

    // ------------------------------------------------------------------ enum flavour

    private static void assertEnumBasedIsType(final Method isType, final Class<?> enumType) throws Exception {
        final Object[] constants = enumType.getEnumConstants();
        assertNotNull("isType(..) expects an enum without constants: " + enumType, constants);

        final Map<Object, String> mapped = new LinkedHashMap<Object, String>();
        for (final Object constant : constants) {
            final String key = normalize(((Enum<?>) constant).name());
            if (SAMPLES.containsKey(key)) {
                mapped.put(constant, key);
            }
        }
        assertFalse("None of the constants of " + enumType + " could be matched to a sample.", mapped.isEmpty());

        for (final Map.Entry<Object, String> entry : mapped.entrySet()) {
            final PrimitiveType<?> sample = SAMPLES.get(entry.getValue());
            final PrimitiveTypeAccessorR4 accessor = accessorFor(sample);
            assertTrue(entry.getValue() + " is not reported for " + sample.getClass().getSimpleName(),
                    invoke(isType, accessor, entry.getKey()));
        }

        // a string accessor only knows its own datatype
        final Object stringConstant = constantFor(mapped, "string");
        if (stringConstant != null) {
            final PrimitiveTypeAccessorR4 stringAccessor = accessorFor(new StringType());
            assertTrue("A StringType accessor must report STRING.",
                    invoke(isType, stringAccessor, stringConstant));
            for (final Map.Entry<Object, String> entry : mapped.entrySet()) {
                if ("string".equals(entry.getValue())) {
                    continue;
                }
                assertFalse(entry.getValue() + " must not be reported for a StringType accessor",
                        invoke(isType, stringAccessor, entry.getKey()));
            }
        }

        // a date accessor only knows its own datatype
        final Object dateTimeConstant = constantFor(mapped, "datetime");
        if (dateTimeConstant != null) {
            final PrimitiveTypeAccessorR4 dateTimeAccessor = accessorFor(new DateTimeType());
            assertTrue("A DateTimeType accessor must report DATETIME.",
                    invoke(isType, dateTimeAccessor, dateTimeConstant));
            for (final Map.Entry<Object, String> entry : mapped.entrySet()) {
                if ("datetime".equals(entry.getValue())) {
                    continue;
                }
                assertFalse(entry.getValue() + " must not be reported for a DateTimeType accessor",
                        invoke(isType, dateTimeAccessor, entry.getKey()));
            }
        }
    }

    private static Object constantFor(final Map<Object, String> mapped, final String key) {
        for (final Map.Entry<Object, String> entry : mapped.entrySet()) {
            if (key.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ Class flavour

    private static void assertClassBasedIsType(final Method isType) throws Exception {
        for (final Map.Entry<String, PrimitiveType<?>> entry : SAMPLES.entrySet()) {
            final PrimitiveType<?> sample = entry.getValue();
            final PrimitiveTypeAccessorR4 accessor = accessorFor(sample);
            assertTrue(entry.getKey() + " is not reported for " + sample.getClass().getSimpleName(),
                    invoke(isType, accessor, sample.getClass()));
        }

        final PrimitiveTypeAccessorR4 stringAccessor = accessorFor(new StringType());
        assertTrue(invoke(isType, stringAccessor, StringType.class));
        assertFalse(invoke(isType, stringAccessor, CodeType.class));
        assertFalse(invoke(isType, stringAccessor, UrlType.class));
        assertFalse(invoke(isType, stringAccessor, IntegerType.class));

        final PrimitiveTypeAccessorR4 dateTimeAccessor = accessorFor(new DateTimeType());
        assertTrue(invoke(isType, dateTimeAccessor, DateTimeType.class));
        assertFalse(invoke(isType, dateTimeAccessor, DateType.class));
        assertFalse(invoke(isType, dateTimeAccessor, InstantType.class));
        assertFalse(invoke(isType, dateTimeAccessor, StringType.class));
    }

    // ------------------------------------------------------------------ name flavour

    private static void assertNameBasedIsType(final Method isType) throws Exception {
        for (final Map.Entry<String, PrimitiveType<?>> entry : SAMPLES.entrySet()) {
            final PrimitiveType<?> sample = entry.getValue();
            final PrimitiveTypeAccessorR4 accessor = accessorFor(sample);
            assertTrue(entry.getKey() + " is not reported for " + sample.getClass().getSimpleName(),
                    invoke(isType, accessor, sample.fhirType()));
        }

        final PrimitiveTypeAccessorR4 stringAccessor = accessorFor(new StringType());
        assertTrue(invoke(isType, stringAccessor, new StringType().fhirType()));
        assertFalse(invoke(isType, stringAccessor, new CodeType().fhirType()));
        assertFalse(invoke(isType, stringAccessor, new UrlType().fhirType()));
        assertFalse(invoke(isType, stringAccessor, new IntegerType().fhirType()));

        final PrimitiveTypeAccessorR4 dateTimeAccessor = accessorFor(new DateTimeType());
        assertTrue(invoke(isType, dateTimeAccessor, new DateTimeType().fhirType()));
        assertFalse(invoke(isType, dateTimeAccessor, new DateType().fhirType()));
        assertFalse(invoke(isType, dateTimeAccessor, new InstantType().fhirType()));
        assertFalse(invoke(isType, dateTimeAccessor, new StringType().fhirType()));
    }

    // ------------------------------------------------------------------ value flavour

    private static void assertValueBasedIsType(final Method isType) throws Exception {
        for (final Map.Entry<String, PrimitiveType<?>> entry : SAMPLES.entrySet()) {
            final PrimitiveType<?> sample = entry.getValue();
            final PrimitiveTypeAccessorR4 accessor = accessorFor(sample);
            assertTrue(entry.getKey() + " is not reported for " + sample.getClass().getSimpleName(),
                    invoke(isType, accessor, sample));
        }

        final PrimitiveTypeAccessorR4 stringAccessor = accessorFor(new StringType());
        assertTrue(invoke(isType, stringAccessor, new StringType()));
        assertFalse(invoke(isType, stringAccessor, new CodeType()));
        assertFalse(invoke(isType, stringAccessor, new UrlType()));
        assertFalse(invoke(isType, stringAccessor, new IntegerType()));

        final PrimitiveTypeAccessorR4 dateTimeAccessor = accessorFor(new DateTimeType());
        assertTrue(invoke(isType, dateTimeAccessor, new DateTimeType()));
        assertFalse(invoke(isType, dateTimeAccessor, new DateType()));
        assertFalse(invoke(isType, dateTimeAccessor, new InstantType()));
        assertFalse(invoke(isType, dateTimeAccessor, new StringType()));
    }

    // ------------------------------------------------------------------ helpers

    private static boolean invoke(final Method isType, final Object target, final Object argument) throws Exception {
        final Object result;
        try {
            result = isType.invoke(target, argument);
        } catch (final InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new IllegalStateException("isType(" + argument + ") failed: " + cause, cause);
        }
        assertNotNull("isType(" + argument + ") returned no result.", result);
        assertTrue("isType(" + argument + ") did not return a boolean.", result instanceof Boolean);
        return ((Boolean) result).booleanValue();
    }

    private static Method findIsTypeMethod() {
        final List<Method> candidates = new ArrayList<Method>();
        Class<?> type = PrimitiveTypeAccessorR4.class;
        while (type != null && type != Object.class) {
            Collections.addAll(candidates, type.getDeclaredMethods());
            type = type.getSuperclass();
        }

        Method fallback = null;
        for (final Method method : candidates) {
            if (!"isType".equals(method.getName())) {
                continue;
            }
            if (method.getParameterTypes().length == 1) {
                method.setAccessible(true);
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        if (fallback != null) {
            fallback.setAccessible(true);
            return fallback;
        }
        throw new IllegalStateException("PrimitiveTypeAccessorR4 provides no isType(..) method.");
    }

    /**
     * Builds an accessor around the given primitive type, supplying a mocked
     * {@link IAccessorCache} whenever the constructor asks for one.
     */
    private static PrimitiveTypeAccessorR4 accessorFor(final PrimitiveType<?> primitiveType) throws Exception {
        PrimitiveTypeAccessorR4 accessor = tryConstruct(primitiveType, false);
        if (accessor == null) {
            accessor = tryConstruct(primitiveType, true);
        }
        if (accessor == null) {
            throw new IllegalStateException("PrimitiveTypeAccessorR4 provides no constructor accepting a PrimitiveType.");
        }
        return accessor;
    }

    private static PrimitiveTypeAccessorR4 tryConstruct(final PrimitiveType<?> primitiveType,
                                                        final boolean lenient) throws Exception {
        final List<Constructor<?>> candidates = new ArrayList<Constructor<?>>();
        for (final Constructor<?> constructor : PrimitiveTypeAccessorR4.class.getDeclaredConstructors()) {
            if (fits(constructor, primitiveType, lenient)) {
                candidates.add(constructor);
            }
        }
        Collections.sort(candidates, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (final Constructor<?> constructor : candidates) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                boolean primitiveTypeSupplied = false;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (parameterTypes[i].isInstance(primitiveType)) {
                        arguments[i] = primitiveType;
                        primitiveTypeSupplied = true;
                    } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                        arguments[i] = Mockito.mock(IAccessorCache.class);
                    } else if (lenient && String.class.equals(parameterTypes[i])) {
                        arguments[i] = primitiveType.fhirType();
                    } else if (lenient && Class.class.equals(parameterTypes[i])) {
                        arguments[i] = primitiveType.getClass();
                    } else {
                        arguments[i] = null;
                    }
                }
                if (primitiveTypeSupplied || parameterTypes.length == 0) {
                    return (PrimitiveTypeAccessorR4) constructor.newInstance(arguments);
                }
            } catch (final RuntimeException e) {
                // try the next candidate
            } catch (final InstantiationException e) {
                // try the next candidate
            } catch (final IllegalAccessException e) {
                // try the next candidate
            }
        }
        return null;
    }

    private static boolean fits(final Constructor<?> constructor, final PrimitiveType<?> primitiveType,
                                final boolean lenient) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        boolean primitiveTypeSupplied = false;
        for (final Class<?> parameterType : parameterTypes) {
            if (parameterType.isInstance(primitiveType)) {
                primitiveTypeSupplied = true;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                // mocked
            } else if (lenient && (String.class.equals(parameterType) || Class.class.equals(parameterType))) {
                // filled with the FHIR type name / the runtime class
            } else {
                return false;
            }
        }
        return primitiveTypeSupplied || parameterTypes.length == 0;
    }

    private static String normalize(final String value) {
        return value == null ? "" : value.toLowerCase().replace("_", "").replace("-", "");
    }
}

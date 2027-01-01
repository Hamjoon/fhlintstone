// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;

/**
 * Verifies that {@link FrameworkTypeLocatorR4#getPrimitiveType(PrimitiveDatatype)} resolves every
 * supported primitive datatype to the corresponding FHIR R4 model type.
 *
 * <p>The test deliberately works without any compile time dependency on the type system used by
 * the locator (e.g. javapoet's {@code TypeName}/{@code ClassName}): the returned object is inspected
 * reflectively, so the test stays compilable even if that library is not on the test class path.</p>
 */
public class FrameworkTypeLocatorR4_getPrimitiveType_2_SBTest {

    @Test
    public void testGetPrimitiveType() throws Exception {
        Object locator = createLocator();
        assertNotNull("Could not create a FrameworkTypeLocatorR4 instance", locator);

        Method accessor = findMethod(locator.getClass(), "getPrimitiveType", PrimitiveDatatype.class);
        assertNotNull("FrameworkTypeLocatorR4 provides no getPrimitiveType(PrimitiveDatatype) method", accessor);
        accessor.setAccessible(true);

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

            Object actual = accessor.invoke(locator, datatype);

            assertNotNull("getPrimitiveType returned null for " + datatype, actual);

            String simpleName = resolveSimpleName(actual);
            assertThat("Unexpected type mapped for " + datatype, simpleName, is(entry.getValue()));
        }
    }

    private static Object createLocator() {
        try {
            Constructor<?> constructor = FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException ignored) {
            // fall through to the alternatives below
        }

        try {
            for (Constructor<?> constructor : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
                if (constructor.getParameterCount() != 0) {
                    continue;
                }
                constructor.setAccessible(true);
                return constructor.newInstance();
            }
        } catch (ReflectiveOperationException ignored) {
            // fall through to the mock based alternative
        }

        try {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable throwable) {
            return null;
        }
    }

    /**
     * Extracts the simple name of the resolved type, no matter whether the locator returns a
     * {@code Class}, a javapoet {@code TypeName}/{@code ClassName} or a plain {@code String}.
     */
    private static String resolveSimpleName(Object type) throws Exception {
        if (type instanceof Class) {
            return ((Class<?>) type).getSimpleName();
        }

        Method simpleNameMethod = findNoArgMethod(type.getClass(), "simpleName");
        if (simpleNameMethod == null) {
            simpleNameMethod = findNoArgMethod(type.getClass(), "getSimpleName");
        }
        if (simpleNameMethod != null) {
            simpleNameMethod.setAccessible(true);
            Object value = simpleNameMethod.invoke(type);
            if (value != null) {
                return trimToSimpleName(String.valueOf(value));
            }
        }

        return trimToSimpleName(String.valueOf(type));
    }

    private static String trimToSimpleName(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        value = value.replaceFirst("^(?:public |private |protected |static |final )*(?:class|interface|enum)\\s+", "");
        int parenthesis = value.indexOf('(');
        if (parenthesis >= 0) {
            value = value.substring(0, parenthesis);
        }
        int angleBracket = value.indexOf('<');
        if (angleBracket >= 0) {
            value = value.substring(0, angleBracket);
        }
        int lastDot = value.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < value.length() - 1) {
            value = value.substring(lastDot + 1);
        }
        return value;
    }

    private static Method findMethod(Class<?> type, String name, Class<?> parameterType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            Method method = findIn(current, name, parameterType);
            if (method != null) {
                return method;
            }
            for (Class<?> implementedInterface : current.getInterfaces()) {
                Method interfaceMethod = findMethod(implementedInterface, name, parameterType);
                if (interfaceMethod != null) {
                    return interfaceMethod;
                }
            }
        }
        return null;
    }

    private static Method findIn(Class<?> type, String name, Class<?> parameterType) {
        for (Method method : type.getDeclaredMethods()) {
            if (!method.getName().equals(name)) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isAssignableFrom(parameterType)) {
                return method;
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 0) {
                    return method;
                }
            }
        }
        return null;
    }
}

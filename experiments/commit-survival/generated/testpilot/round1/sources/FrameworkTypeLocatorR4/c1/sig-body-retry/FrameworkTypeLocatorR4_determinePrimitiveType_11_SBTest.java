// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
public class FrameworkTypeLocatorR4_determinePrimitiveType_11_SBTest {

    private static final String JAVA_POET = "com.squareup.javapoet.";

    @Test
    public void testDeterminePrimitiveType() throws Throwable {
        FrameworkTypeLocatorR4 locator = createLocator();

        Object string = constant(locator, "STRING");
        Object date = constant(locator, "DATE");
        Object bigDecimal = constant(locator, "BIG_DECIMAL");

        // base64Binary is mapped to a byte array
        assertThat(primitiveType(locator, constant(locator, "BASE64_BINARY_TYPE")),
                is(Optional.of(byteArrayType())));

        // boolean stays boolean
        assertThat(primitiveType(locator, constant(locator, "BOOLEAN_TYPE")),
                is(Optional.of(typeName("BOOLEAN"))));

        // everything textual is mapped to String
        assertThat(primitiveType(locator, constant(locator, "CANONICAL_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "CODE_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "ID_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "MARKDOWN_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "OID_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "STRING_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "TIME_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "URI_TYPE")),
                is(Optional.of(string)));
        assertThat(primitiveType(locator, constant(locator, "UUID_TYPE")),
                is(Optional.of(string)));

        // all date/time like types are mapped to the same date type
        assertThat(primitiveType(locator, constant(locator, "DATE_TIME_TYPE")),
                is(Optional.of(date)));
        assertThat(primitiveType(locator, constant(locator, "DATE_TYPE")),
                is(Optional.of(date)));
        assertThat(primitiveType(locator, constant(locator, "INSTANT_TYPE")),
                is(Optional.of(date)));

        // decimal is mapped to BigDecimal
        assertThat(primitiveType(locator, constant(locator, "DECIMAL_TYPE")),
                is(Optional.of(bigDecimal)));

        // all integral types are mapped to int
        assertThat(primitiveType(locator, constant(locator, "INTEGER_TYPE")),
                is(Optional.of(typeName("INT"))));
        assertThat(primitiveType(locator, constant(locator, "POSITIVE_INT_TYPE")),
                is(Optional.of(typeName("INT"))));
        assertThat(primitiveType(locator, constant(locator, "UNSIGNED_INT_TYPE")),
                is(Optional.of(typeName("INT"))));

        // an unknown framework type has no primitive counterpart
        assertThat(primitiveType(locator, unknownType()),
                is(Optional.<Object>empty()));
    }

    /**
     * Creates an instance of the class under test without knowing its concrete constructor signature.
     */
    private static FrameworkTypeLocatorR4 createLocator() {
        for (Constructor<?> constructor : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = mock(parameterTypes[i]);
                }
                return (FrameworkTypeLocatorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next declared constructor
            }
        }
        return mock(FrameworkTypeLocatorR4.class, CALLS_REAL_METHODS);
    }

    /**
     * Reads one of the framework type constants used by {@code determinePrimitiveType}.
     */
    private static Object constant(Object locator, String name) {
        for (Class<?> type : typeHierarchy(FrameworkTypeLocatorR4.class)) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return Modifier.isStatic(field.getModifiers()) ? field.get(null) : field.get(locator);
            } catch (NoSuchFieldException ignored) {
                // continue with the next type of the hierarchy
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot read constant '" + name + "'", e);
            }
        }
        throw new IllegalStateException("Constant '" + name + "' not found");
    }

    /**
     * Invokes {@code determinePrimitiveType} reflectively so that no compile time dependency
     * on the framework's type model is required.
     */
    @SuppressWarnings("unchecked")
    private static Optional<Object> primitiveType(FrameworkTypeLocatorR4 locator, Object frameworkType)
            throws Exception {
        Method method = determinePrimitiveTypeMethod();
        return (Optional<Object>) method.invoke(locator, frameworkType);
    }

    private static Method determinePrimitiveTypeMethod() throws Exception {
        for (Class<?> type : typeHierarchy(FrameworkTypeLocatorR4.class)) {
            for (Method method : type.getDeclaredMethods()) {
                if ("determinePrimitiveType".equals(method.getName())
                        && method.getParameterTypes().length == 1) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new IllegalStateException("No method 'determinePrimitiveType' found");
    }

    /**
     * All types of the hierarchy (super classes and interfaces) of the given type.
     */
    private static List<Class<?>> typeHierarchy(Class<?> start) {
        List<Class<?>> result = new ArrayList<Class<?>>();
        Deque<Class<?>> pending = new ArrayDeque<Class<?>>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Class<?> current = pending.remove();
            result.add(current);
            if (current.getSuperclass() != null) {
                pending.add(current.getSuperclass());
            }
            for (Class<?> implemented : current.getInterfaces()) {
                pending.add(implemented);
            }
        }
        return result;
    }

    /**
     * Builds {@code ArrayTypeName.of(TypeName.BYTE)} without referring to the type at compile time.
     */
    private static Object byteArrayType() throws Exception {
        Class<?> arrayTypeName = Class.forName(JAVA_POET + "ArrayTypeName");
        Class<?> typeName = Class.forName(JAVA_POET + "TypeName");
        Method of = arrayTypeName.getMethod("of", typeName);
        return of.invoke(null, typeName.getField("BYTE").get(null));
    }

    /**
     * Reads one of the well known {@code TypeName} constants (e.g. {@code INT}, {@code BOOLEAN}).
     */
    private static Object typeName(String fieldName) throws Exception {
        Class<?> typeName = Class.forName(JAVA_POET + "TypeName");
        return typeName.getField(fieldName).get(null);
    }

    /**
     * Builds a framework type that has no primitive counterpart.
     */
    private static Object unknownType() throws Exception {
        Class<?> className = Class.forName(JAVA_POET + "ClassName");
        Method get = className.getMethod("get", String.class, String.class);
        return get.invoke(null, "de.fhlintstone.unknown", "NotAPrimitiveType");
    }
}

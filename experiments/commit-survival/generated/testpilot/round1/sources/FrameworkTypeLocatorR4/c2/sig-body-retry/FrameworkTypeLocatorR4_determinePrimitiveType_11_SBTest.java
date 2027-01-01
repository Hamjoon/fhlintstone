// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@code FrameworkTypeLocatorR4#determinePrimitiveType(TypeName)}.
 * <p>
 * The javapoet classes ({@code TypeName}, {@code ArrayTypeName}) are not part of the
 * test compile class path, therefore every javapoet value is created and every call is
 * performed reflectively. The semantics of the assertions stay exactly the same.
 */
public class FrameworkTypeLocatorR4_determinePrimitiveType_11_SBTest {

    private static final String LOCATOR_CLASS =
            "de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4";
    private static final String TYPE_NAME_CLASS = "com.squareup.javapoet.TypeName";
    private static final String ARRAY_TYPE_NAME_CLASS = "com.squareup.javapoet.ArrayTypeName";

    // ------------------------------------------------------------------ helpers

    private static Class<?> typeNameClass() throws Exception {
        return Class.forName(TYPE_NAME_CLASS);
    }

    /** e.g. TypeName.BYTE, TypeName.INT, TypeName.BOOLEAN */
    private static Object primitiveType(String fieldName) throws Exception {
        Field field = typeNameClass().getField(fieldName);
        assertNotNull("missing javapoet constant " + fieldName, field);
        return field.get(null);
    }

    /** e.g. TypeName.get(BigDecimal.class) */
    private static Object typeName(Class<?> clazz) throws Exception {
        return typeNameClass().getMethod("get", Class.class).invoke(null, clazz);
    }

    /** e.g. ArrayTypeName.of(TypeName.BYTE) */
    private static Object arrayOfType(Object componentType) throws Exception {
        return Class.forName(ARRAY_TYPE_NAME_CLASS)
                .getMethod("of", typeNameClass())
                .invoke(null, componentType);
    }

    /** reads a static framework type constant of the class under test */
    private static Object frameworkType(Class<?> locatorClass, String fieldName) throws Exception {
        Field field = locatorClass.getField(fieldName);
        assertNotNull("missing framework type constant " + fieldName, field);
        return field.get(null);
    }

    private static Object newLocator() throws Exception {
        Class<?> locatorClass = Class.forName(LOCATOR_CLASS);
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        Constructor<?> constructor;
        try {
            constructor = locatorClass.getConstructor(IContextProvider.class);
        } catch (NoSuchMethodException ignored) {
            constructor = null;
            for (Constructor<?> candidate : locatorClass.getConstructors()) {
                if (candidate.getParameterCount() == 1) {
                    constructor = candidate;
                    break;
                }
            }
        }
        assertNotNull("no usable constructor found on " + LOCATOR_CLASS, constructor);
        return constructor.newInstance(contextProvider);
    }

    private static Method determinePrimitiveTypeMethod(Class<?> locatorClass) {
        for (Method method : locatorClass.getMethods()) {
            if ("determinePrimitiveType".equals(method.getName())
                    && method.getParameterCount() == 1) {
                return method;
            }
        }
        throw new IllegalStateException(
                "no determinePrimitiveType method found on " + locatorClass.getName());
    }

    private static Object determinePrimitiveType(Object locator, Object frameworkType)
            throws Exception {
        Method method = determinePrimitiveTypeMethod(locator.getClass());
        try {
            return method.invoke(locator, frameworkType);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new AssertionError(cause);
        }
    }

    // -------------------------------------------------------------------- test

    @Test
    public void testDeterminePrimitiveType() throws Exception {
        Class<?> locatorClass = Class.forName(LOCATOR_CLASS);
        Object locator = newLocator();

        // base64 binary data is represented by a byte array
        assertEquals(Optional.of(arrayOfType(primitiveType("BYTE"))),
                determinePrimitiveType(locator, frameworkType(locatorClass, "BASE64_BINARY_TYPE")));

        // boolean stays boolean
        assertEquals(Optional.of(primitiveType("BOOLEAN")),
                determinePrimitiveType(locator, frameworkType(locatorClass, "BOOLEAN_TYPE")));

        // every integer like framework type is mapped to int
        assertEquals(Optional.of(primitiveType("INT")),
                determinePrimitiveType(locator, frameworkType(locatorClass, "INTEGER_TYPE")));
        assertEquals(Optional.of(primitiveType("INT")),
                determinePrimitiveType(locator, frameworkType(locatorClass, "POSITIVE_INT_TYPE")));
        assertEquals(Optional.of(primitiveType("INT")),
                determinePrimitiveType(locator, frameworkType(locatorClass, "UNSIGNED_INT_TYPE")));

        // decimal is mapped to BigDecimal
        assertEquals(Optional.of(typeName(BigDecimal.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "DECIMAL_TYPE")));

        // all temporal framework types are mapped to java.util.Date
        assertEquals(Optional.of(typeName(Date.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "DATE_TYPE")));
        assertEquals(Optional.of(typeName(Date.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "DATE_TIME_TYPE")));
        assertEquals(Optional.of(typeName(Date.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "INSTANT_TYPE")));

        // everything else is mapped to String
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "STRING_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "CANONICAL_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "CODE_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "ID_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "MARKDOWN_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "OID_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "TIME_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "URI_TYPE")));
        assertEquals(Optional.of(typeName(String.class)),
                determinePrimitiveType(locator, frameworkType(locatorClass, "UUID_TYPE")));

        // a type which isn't a known framework type has no primitive counterpart
        Object result = determinePrimitiveType(locator, typeName(Object.class));
        assertTrue("expected an Optional result", result instanceof Optional);
        Optional<?> unknown = (Optional<?>) result;
        assertFalse("unknown framework types must not be mapped", unknown.isPresent());
        assertEquals(Optional.empty(), unknown);
    }
}

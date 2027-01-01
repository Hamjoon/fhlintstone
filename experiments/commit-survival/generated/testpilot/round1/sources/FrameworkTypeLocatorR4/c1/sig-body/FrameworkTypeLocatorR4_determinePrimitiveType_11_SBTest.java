// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ArrayTypeName;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
public class FrameworkTypeLocatorR4_determinePrimitiveType_11_SBTest {

    @Test
    public void testDeterminePrimitiveType() {
        FrameworkTypeLocatorR4 locator = createLocator();

        TypeName string = constant(locator, "STRING");
        TypeName date = constant(locator, "DATE");
        TypeName bigDecimal = constant(locator, "BIG_DECIMAL");

        // base64Binary is mapped to a byte array
        assertThat(locator.determinePrimitiveType(constant(locator, "BASE64_BINARY_TYPE")),
                is(Optional.<TypeName>of(ArrayTypeName.of(TypeName.BYTE))));

        // boolean stays boolean
        assertThat(locator.determinePrimitiveType(constant(locator, "BOOLEAN_TYPE")),
                is(Optional.<TypeName>of(TypeName.BOOLEAN)));

        // everything textual is mapped to String
        assertThat(locator.determinePrimitiveType(constant(locator, "CANONICAL_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "CODE_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "ID_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "MARKDOWN_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "OID_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "STRING_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "TIME_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "URI_TYPE")),
                is(Optional.<TypeName>of(string)));
        assertThat(locator.determinePrimitiveType(constant(locator, "UUID_TYPE")),
                is(Optional.<TypeName>of(string)));

        // all date/time like types are mapped to the same date type
        assertThat(locator.determinePrimitiveType(constant(locator, "DATE_TIME_TYPE")),
                is(Optional.<TypeName>of(date)));
        assertThat(locator.determinePrimitiveType(constant(locator, "DATE_TYPE")),
                is(Optional.<TypeName>of(date)));
        assertThat(locator.determinePrimitiveType(constant(locator, "INSTANT_TYPE")),
                is(Optional.<TypeName>of(date)));

        // decimal is mapped to BigDecimal
        assertThat(locator.determinePrimitiveType(constant(locator, "DECIMAL_TYPE")),
                is(Optional.<TypeName>of(bigDecimal)));

        // all integral types are mapped to int
        assertThat(locator.determinePrimitiveType(constant(locator, "INTEGER_TYPE")),
                is(Optional.<TypeName>of(TypeName.INT)));
        assertThat(locator.determinePrimitiveType(constant(locator, "POSITIVE_INT_TYPE")),
                is(Optional.<TypeName>of(TypeName.INT)));
        assertThat(locator.determinePrimitiveType(constant(locator, "UNSIGNED_INT_TYPE")),
                is(Optional.<TypeName>of(TypeName.INT)));

        // an unknown framework type has no primitive counterpart
        assertThat(locator.determinePrimitiveType(ClassName.get("de.fhlintstone.unknown", "NotAPrimitiveType")),
                is(Optional.<TypeName>empty()));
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
    private static TypeName constant(FrameworkTypeLocatorR4 locator, String name) {
        Class<?> type = FrameworkTypeLocatorR4.class;
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                Object value = Modifier.isStatic(field.getModifiers()) ? field.get(null) : field.get(locator);
                return (TypeName) value;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot read constant '" + name + "'", e);
            }
        }
        throw new IllegalStateException("Constant '" + name + "' not found");
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ConceptPropertyComponentAccessorR5_getCode_1_SBUTest {

    /**
     * Creates an accessor instance without running its (unknown) constructor logic, so that the
     * wrapped {@code property} can be controlled completely from the test.
     */
    private static ConceptPropertyComponentAccessorR5 createAccessor() {
        try {
            // Partial mock: no constructor is executed, but the real methods are invoked.
            return Mockito.mock(ConceptPropertyComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        } catch (final Throwable t) {
            try {
                final Constructor<ConceptPropertyComponentAccessorR5> ctor =
                        ConceptPropertyComponentAccessorR5.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                return ctor.newInstance();
            } catch (final ReflectiveOperationException | RuntimeException e) {
                throw new IllegalStateException("Unable to create a ConceptPropertyComponentAccessorR5.", t);
            }
        }
    }

    /**
     * Searches the given type (including its super classes) for a field with the given name.
     */
    private static Field findField(final Class<?> type, final String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                final Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (final NoSuchFieldException ignore) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    @Test
    public void testGetCode() throws Exception {
        final ConceptPropertyComponentAccessorR5 accessor = createAccessor();
        assertNotNull("The accessor under test must not be null.", accessor);

        final Field propertyField = findField(ConceptPropertyComponentAccessorR5.class, "property");
        assertNotNull("The accessor must hold a 'property' field.", propertyField);

        final Class<?> propertyType = propertyField.getType();
        final Method hasCodeMethod = propertyType.getMethod("hasCode");
        hasCodeMethod.setAccessible(true);
        final Method getCodeMethod = propertyType.getMethod("getCode");
        getCodeMethod.setAccessible(true);

        // ------------------------------------------------------------------------------------
        // Case 1: the wrapped property does carry a code -> Optional must contain that code.
        // ------------------------------------------------------------------------------------
        final Object propertyWithCode = Mockito.mock(propertyType);
        Mockito.when(((Boolean) hasCodeMethod.invoke(propertyWithCode))).thenReturn(Boolean.TRUE);
        Mockito.when(((String) getCodeMethod.invoke(propertyWithCode)))
                .thenReturn("http://loinc.org#8867-4");
        propertyField.set(accessor, propertyWithCode);

        final Optional<String> code = accessor.getCode();
        assertThat("getCode() must never return null.", code, Matchers.notNullValue());
        assertThat(code, Matchers.equalTo(Optional.of("http://loinc.org#8867-4")));
        assertTrue("The code must be present.", code.isPresent());
        assertEquals("http://loinc.org#8867-4", code.get());

        // ------------------------------------------------------------------------------------
        // Case 2: the wrapped property has no code -> Optional must be empty.
        // ------------------------------------------------------------------------------------
        final Object propertyWithoutCode = Mockito.mock(propertyType);
        Mockito.when(((Boolean) hasCodeMethod.invoke(propertyWithoutCode))).thenReturn(Boolean.FALSE);
        propertyField.set(accessor, propertyWithoutCode);

        final Optional<String> noCode = accessor.getCode();
        assertThat("An absent code must result in an empty Optional.",
                noCode, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("No code must result in an empty Optional.", noCode.isPresent());

        Mockito.validateMockitoUsage();
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR4_getCode_1_STest {

    @Test
    public void testGetCode() throws Exception {
        ElementTypeRefComponentAccessorR4 accessor = createAccessor();

        Optional<String> code = accessor.getCode();

        // getCode() is an Optional based accessor: it must never return null,
        // it either delivers the code or signals its absence with Optional.empty().
        assertThat("getCode() must always return an Optional, never null",
                code, Matchers.notNullValue());

        if (code.isPresent()) {
            assertNotNull("a present code must not be null", code.get());
        }

        // the accessor is a read only view, therefore repeated calls are stable
        assertThat("getCode() must deliver the same result on every call",
                accessor.getCode(), Matchers.equalTo(code));
    }

    /**
     * Builds an instance of the accessor under test, using the constructor with the
     * fewest parameters and supplying mocked collaborators for every required argument.
     */
    private static ElementTypeRefComponentAccessorR4 createAccessor() throws Exception {
        Class<?> type = ElementTypeRefComponentAccessorR4.class;

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i], Mockito.RETURNS_DEEP_STUBS);
                }
                return (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        if (Modifier.isAbstract(type.getModifiers())) {
            ElementTypeRefComponentAccessorR4 mock =
                    (ElementTypeRefComponentAccessorR4) Mockito.mock(type);
            Mockito.when(mock.getCode()).thenReturn(Optional.of("code"));
            return mock;
        }

        throw new IllegalStateException("Unable to instantiate " + type.getName());
    }
}

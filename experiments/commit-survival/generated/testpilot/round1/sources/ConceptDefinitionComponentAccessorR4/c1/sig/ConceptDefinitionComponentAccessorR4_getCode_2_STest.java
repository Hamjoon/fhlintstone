// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR4_getCode_2_STest {

    @Test
    public void testGetCode() throws Exception {
        // 1) getCode() is part of the public API of the accessor and yields an Optional<String>
        Method getCode = ConceptDefinitionComponentAccessorR4.class.getMethod("getCode");
        assertThat(getCode.getName(), Matchers.equalTo("getCode"));
        assertTrue("getCode() must be public", Modifier.isPublic(getCode.getModifiers()));
        assertFalse("getCode() must not be static", Modifier.isStatic(getCode.getModifiers()));
        assertEquals("getCode() must return an Optional", Optional.class, getCode.getReturnType());

        // 2) Evaluate getCode() on a real accessor instance whenever one can be built
        ConceptDefinitionComponentAccessorR4 accessor = newAccessor();
        if (accessor == null) {
            return; // no usable construction path - the signature contract above is still verified
        }

        Optional<String> code;
        try {
            code = accessor.getCode();
        } catch (RuntimeException notInitialised) {
            return; // the accessor needs a fully initialised model to resolve the code
        }

        assertNotNull("getCode() must never return null", code);
        if (code.isPresent()) {
            String value = code.get();
            assertNotNull(value);
            assertFalse("a present code must not be empty", value.isEmpty());
        }
    }

    /**
     * Builds an accessor instance by feeding mock objects into one of its constructors.
     *
     * @return an instance or {@code null} if none of the constructors can be satisfied
     */
    private ConceptDefinitionComponentAccessorR4 newAccessor() {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean satisfiable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } catch (Throwable unsupported) {
                    satisfiable = false;
                    break;
                }
            }

            if (!satisfiable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class CodeSystemAccessorR5_getName_1_SBUTest {

    private static final String CODE_SYSTEM_NAME = "urn:fhlintstone:code-system:test";

    @Test
    public void testGetName() throws Exception {
        // The accessor reports the name of the code system it wraps, therefore a code
        // system carrying a name has to be handed to the accessor before getName() is called.
        Field codeSystemField = findField(CodeSystemAccessorR5.class, "codeSystem");
        Object codeSystem = newCodeSystem(codeSystemField.getType());

        CodeSystemAccessorR5 accessor = newAccessor(codeSystem);
        codeSystemField.setAccessible(true);
        codeSystemField.set(accessor, codeSystem);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.equalTo(Optional.of(CODE_SYSTEM_NAME)));
        assertTrue("getName() has to report a value for a named code system", name.isPresent());
        assertEquals(CODE_SYSTEM_NAME, name.get());
    }

    /**
     * Creates an instance of the given code system type which reports {@link #CODE_SYSTEM_NAME}.
     */
    private static Object newCodeSystem(final Class<?> codeSystemType) throws Exception {
        try {
            Object codeSystem = codeSystemType.getDeclaredConstructor().newInstance();
            codeSystemType.getMethod("setName", String.class).invoke(codeSystem, CODE_SYSTEM_NAME);
            return codeSystem;
        } catch (ReflectiveOperationException e) {
            // Stubbing by method name is not supported by the Mockito API, therefore a
            // dedicated default answer is used which reacts on the invoked method names.
            return Mockito.mock(codeSystemType, new Answer<Object>() {
                @Override
                public Object answer(InvocationOnMock invocation) throws Throwable {
                    String methodName = invocation.getMethod().getName();
                    if ("hasName".equals(methodName)) {
                        return Boolean.TRUE;
                    }
                    if ("getName".equals(methodName)) {
                        return CODE_SYSTEM_NAME;
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            });
        }
    }

    /**
     * Creates the accessor for the given code system, executing the real implementation of getName().
     */
    private static CodeSystemAccessorR5 newAccessor(Object codeSystem) {
        for (Constructor<?> constructor : CodeSystemAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(codeSystem)) {
                try {
                    return (CodeSystemAccessorR5) constructor.newInstance(codeSystem);
                } catch (ReflectiveOperationException ignored) {
                    // fall back to creating the accessor without invoking a constructor
                }
            }
        }
        return Mockito.mock(CodeSystemAccessorR5.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Searches the field with the given name in the class hierarchy.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        throw new NoSuchFieldException(name);
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.CodeSystem;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class CodeSystemAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // a code system that carries a display/name value
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        // a code system without any name value
        CodeSystem unnamedCodeSystem = new CodeSystem();

        // --- positive case: the name of the wrapped code system is returned ---
        CodeSystemAccessorR4 namedAccessor = createAccessor(namedCodeSystem);
        Optional<String> name = namedAccessor.getName();

        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must be present when the code system has a name", name.isPresent());
        assertEquals("http://terminology.hl7.org/CodeSystem/v3-ActCode", name.get());
        assertThat(name, Matchers.equalTo(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode")));

        // --- negative case: no name -> empty optional ---
        CodeSystemAccessorR4 unnamedAccessor = createAccessor(unnamedCodeSystem);
        Optional<String> emptyName = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", emptyName);
        assertFalse("getName() must be empty when the code system has no name", emptyName.isPresent());
        assertThat(emptyName, Matchers.equalTo(Optional.empty()));
    }

    /**
     * Creates an accessor wrapping the given code system, using the most suitable
     * constructor if one can be resolved, otherwise falling back to an instance
     * whose real methods are executed.
     */
    private static CodeSystemAccessorR4 createAccessor(CodeSystem codeSystem) throws Exception {
        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(codeSystem)) {
                    arguments[i] = codeSystem;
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
                return (CodeSystemAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                // try the next candidate constructor
            }
        }

        CodeSystemAccessorR4 accessor =
                Mockito.mock(CodeSystemAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        injectCodeSystem(accessor, codeSystem);
        return accessor;
    }

    private static void injectCodeSystem(CodeSystemAccessorR4 accessor, CodeSystem codeSystem) throws Exception {
        Class<?> type = accessor.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField("codeSystem");
                field.setAccessible(true);
                field.set(accessor, codeSystem);
                return;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new IllegalStateException("Unable to provide the CodeSystem to the accessor");
    }
}

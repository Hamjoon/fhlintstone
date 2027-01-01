package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

public class CodeSystemAccessorR4B_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // a code system that carries a name
        CodeSystem codeSystemWithName = new CodeSystem();
        codeSystemWithName.setId("test-code-system");
        codeSystemWithName.setUrl("http://example.com/CodeSystem/test");
        codeSystemWithName.setName("Test Code System");

        // a code system without any name
        CodeSystem codeSystemWithoutName = new CodeSystem();
        codeSystemWithoutName.setId("test-code-system-without-name");
        codeSystemWithoutName.setUrl("http://example.com/CodeSystem/test-without-name");

        Object accessorWithName = newAccessor(codeSystemWithName);
        Object accessorWithoutName = newAccessor(codeSystemWithoutName);

        Method getName = CodeSystemAccessorR4B.class.getMethod("getName");

        // the accessor must expose the name of the wrapped code system
        Object resultWithName = getName.invoke(accessorWithName);
        assertNotNull("getName() must never return null", resultWithName);
        assertThat(resultWithName, Matchers.instanceOf(Optional.class));
        assertEquals(Optional.of("Test Code System"), resultWithName);

        // without a name the accessor must report an empty optional
        Object resultWithoutName = getName.invoke(accessorWithoutName);
        assertNotNull("getName() must never return null", resultWithoutName);
        assertThat(resultWithoutName, Matchers.instanceOf(Optional.class));
        assertEquals(Optional.empty(), resultWithoutName);
    }

    /**
     * Creates a CodeSystemAccessorR4B wrapping the given code system.
     */
    private static Object newAccessor(CodeSystem codeSystem) throws Exception {
        Class<?> type = CodeSystemAccessorR4B.class;

        Constructor<?> chosen = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            boolean acceptsCodeSystem = false;
            for (Class<?> param : params) {
                if (param.isAssignableFrom(CodeSystem.class)) {
                    acceptsCodeSystem = true;
                    break;
                }
            }
            if (acceptsCodeSystem && (chosen == null || params.length < chosen.getParameterCount())) {
                chosen = candidate;
            }
        }

        if (chosen != null) {
            chosen.setAccessible(true);
            Class<?>[] params = chosen.getParameterTypes();
            Object[] args = new Object[params.length];
            for (int i = 0; i < params.length; i++) {
                if (params[i].isAssignableFrom(CodeSystem.class)) {
                    args[i] = codeSystem;
                } else if (params[i].isInterface()) {
                    args[i] = Mockito.mock(params[i]);
                } else {
                    args[i] = null;
                }
            }
            return chosen.newInstance(args);
        }

        // fallback: default constructor plus a setter for the code system
        Object instance = type.getConstructor().newInstance();
        for (Method method : type.getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 1
                    && params[0].isAssignableFrom(CodeSystem.class)
                    && method.getName().startsWith("set")) {
                method.invoke(instance, codeSystem);
                return instance;
            }
        }

        throw new IllegalStateException("Unable to instantiate CodeSystemAccessorR4B");
    }
}

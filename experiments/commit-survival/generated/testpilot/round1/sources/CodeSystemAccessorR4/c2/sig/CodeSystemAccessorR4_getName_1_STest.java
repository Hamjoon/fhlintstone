// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getName()
public class CodeSystemAccessorR4_getName_1_STest {

    private static final String CODE_SYSTEM_NAME = "LOINC Code System";

    @Test
    public void testGetName() throws Exception {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(CODE_SYSTEM_NAME);

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        Optional<String> name = accessor.getName();

        assertNotNull("getName() must never return null", name);
        assertThat(name, Matchers.equalTo(Optional.of(CODE_SYSTEM_NAME)));
        assertEquals(CODE_SYSTEM_NAME, name.get());
    }

    /**
     * Creates the accessor under test. The public constructor of
     * {@link CodeSystemAccessorR4} is resolved reflectively so that the test does not
     * depend on whether the accessor additionally requires an {@link IAccessorCache}.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) throws Exception {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            if (takesExactlyOneResource(constructor.getParameterTypes(), codeSystem)
                    && (candidate == null || constructor.getParameterCount() < candidate.getParameterCount())) {
                candidate = constructor;
            }
        }
        assertNotNull("No usable constructor found in CodeSystemAccessorR4", candidate);

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < arguments.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else {
                arguments[i] = codeSystem;
            }
        }

        candidate.setAccessible(true);
        return (CodeSystemAccessorR4) candidate.newInstance(arguments);
    }

    private static boolean takesExactlyOneResource(Class<?>[] parameterTypes, CodeSystem codeSystem) {
        int resourceParameters = 0;
        for (Class<?> parameterType : parameterTypes) {
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                continue;
            }
            if (!parameterType.isInstance(codeSystem)) {
                return false;
            }
            resourceParameters++;
        }
        return resourceParameters == 1;
    }
}

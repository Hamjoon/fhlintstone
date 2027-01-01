// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() throws Exception {
        final String expectedName = "http://example.org/fhir/CodeSystem/color-extension";

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(expectedName);

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        Optional<String> name = accessor.getName();

        // getName() must never return null, but an (empty) Optional
        assertNotNull("getName() must not return null", name);
        assertTrue("getName() must return a value for a named code system", name.isPresent());
        assertThat(name, Matchers.is(Matchers.equalTo(Optional.of(expectedName))));
        assertEquals(expectedName, name.get());
    }

    /**
     * Builds the accessor for the given code system. A mocked {@link IAccessorCache} is
     * injected whenever the constructor of the accessor requires one, so that the test
     * stays independent of the exact constructor signature.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length && usable; i++) {
                if (parameterTypes[i].isInstance(codeSystem)) {
                    arguments[i] = codeSystem;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else {
                    usable = false;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (CodeSystemAccessorR4) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("Unable to instantiate " + CodeSystemAccessorR4.class.getName());
    }
}

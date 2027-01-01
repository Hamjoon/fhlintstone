// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getName()
public class CodeSystemAccessorR4_getName_1_STest {

    @Test
    public void testGetName() throws Exception {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        Optional<String> name = accessor.getName();

        // getName() must always deliver an Optional (never null)
        assertThat("getName() returned null", name, Matchers.notNullValue());

        // the configured name has to be exposed
        assertTrue("getName() returned an empty Optional", name.isPresent());
        assertEquals("LOINC", name.get());
        assertThat(name, Matchers.equalTo(Optional.of("LOINC")));

        // the accessor must be stable / repeatable
        assertThat(accessor.getName(), Matchers.equalTo(name));
    }

    /**
     * Builds the accessor for the given R4 CodeSystem resource. The smallest
     * usable constructor is preferred; remaining dependencies (e.g. an
     * {@link IAccessorCache}) are supplied as mocks.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) throws Exception {
        Constructor<?>[] constructors = CodeSystemAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (c1, c2) -> Integer.compare(c1.getParameterTypes().length, c2.getParameterTypes().length));

        for (Constructor<?> constructor : constructors) {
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

            if (usable) {
                constructor.setAccessible(true);
                return (CodeSystemAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Could not instantiate CodeSystemAccessorR4");
    }
}

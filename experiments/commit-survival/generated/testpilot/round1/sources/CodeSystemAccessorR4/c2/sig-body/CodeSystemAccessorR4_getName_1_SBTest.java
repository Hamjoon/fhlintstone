package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getName()
public class CodeSystemAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() {
        // given a CodeSystem resource that carries a name
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("LOINC Code System");

        CodeSystemAccessorR4 accessor = newAccessor(namedCodeSystem);

        // then the name is wrapped into an Optional
        assertThat(accessor.getName().isPresent(), is(true));
        assertThat(accessor.getName().get(), is("LOINC Code System"));

        // given a CodeSystem resource without a name
        CodeSystem unnamedCodeSystem = new CodeSystem();

        // then an empty Optional is returned
        assertThat(newAccessor(unnamedCodeSystem).getName(), is(Optional.<String>empty()));
    }

    /**
     * Builds a {@link CodeSystemAccessorR4} around the given resource, supplying
     * dummy values (mocks / nulls) for all further constructor parameters.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) {
        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            int codeSystemArguments = 0;
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i] == CodeSystem.class) {
                    arguments[i] = codeSystem;
                    codeSystemArguments++;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = mock(parameterTypes[i]);
                } else if (!parameterTypes[i].isPrimitive()) {
                    arguments[i] = null;
                } else {
                    usable = false;
                    break;
                }
            }

            if (!usable || codeSystemArguments != 1) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (CodeSystemAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Could not instantiate CodeSystemAccessorR4", e);
            }
        }
        throw new AssertionError("No suitable CodeSystemAccessorR4 constructor found");
    }
}

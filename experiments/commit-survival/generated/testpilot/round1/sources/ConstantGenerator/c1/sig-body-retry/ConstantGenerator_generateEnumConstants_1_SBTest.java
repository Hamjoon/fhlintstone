package de.fhlintstone.generator.valueset;

import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConstantGenerator_generateEnumConstants_1_SBTest {

    @Test
    public void testGenerateEnumConstants() throws Exception {
        IValueSetAccessor valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSetAccessor.getUrl())
                .thenReturn(Optional.of("http://example.org/ValueSet/test"));
        Mockito.when(valueSetAccessor.getCompose())
                .thenReturn(Optional.empty());

        ConstantGenerator generator = newConstantGenerator();
        var result = generator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.empty());
    }

    /**
     * Builds the {@link ConstantGenerator} using its (only) constructor.
     * The collaborator types are resolved reflectively so that the test does not
     * depend on the concrete parameter types of the constructor, while still
     * providing proper mock objects for every required dependency.
     */
    private static ConstantGenerator newConstantGenerator() throws Exception {
        Constructor<?> constructor = findConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createMock(parameterTypes[i]);
        }

        return (ConstantGenerator) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConstantGenerator.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 3) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("No constructor found for " + ConstantGenerator.class);
        }
        return fallback;
    }

    private static Object createMock(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            // fall back to a neutral value if the type cannot be mocked
            return null;
        }
    }
}

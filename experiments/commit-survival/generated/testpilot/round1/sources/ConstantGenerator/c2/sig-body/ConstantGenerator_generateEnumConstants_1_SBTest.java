// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;

public class ConstantGenerator_generateEnumConstants_1_SBTest {

    @Test
    public void testGenerateEnumConstants() throws GeneratorException {
        // The behaviour under test only depends on the handed in value set accessor,
        // therefore an instance without any injected collaborators is sufficient here.
        final ConstantGenerator constantGenerator =
                Mockito.mock(ConstantGenerator.class, Mockito.CALLS_REAL_METHODS);
        initializeLogger(constantGenerator);

        final IValueSetAccessor valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSetAccessor.getUrl())
                .thenReturn(Optional.of("http://example.org/fhir/ValueSet/example-value-set"));
        // a value set without a compose section has nothing to include ...
        Mockito.when(valueSetAccessor.getCompose()).thenReturn(Optional.empty());

        final var enumConstants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertNotNull("generateEnumConstants must not return null", enumConstants);
        assertTrue("A value set without a compose section must not yield any enum constants",
                enumConstants.isEmpty());

        Mockito.verify(valueSetAccessor).getUrl();
        Mockito.verify(valueSetAccessor).getCompose();
    }

    /**
     * Makes sure that the logger used by the implementation is available. Instances which
     * are created without invoking a constructor do not have their instance fields
     * initialized, which would lead to a {@link NullPointerException}.
     *
     * @param target the instance whose logger field should be initialized
     */
    private static void initializeLogger(final Object target) {
        for (final String candidate : new String[] {"logger", "log", "LOGGER", "LOG"}) {
            for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
                try {
                    final Field field = type.getDeclaredField(candidate);
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, org.slf4j.LoggerFactory.getLogger(type));
                    }
                    return;
                } catch (final NoSuchFieldException e) {
                    // not declared here, try the next candidate
                } catch (final ReflectiveOperationException e) {
                    throw new IllegalStateException("Unable to initialize the logger", e);
                }
            }
        }
    }
}

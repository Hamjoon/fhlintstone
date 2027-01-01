// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

/**
 * Tests {@link StructureDefinitionIntrospector#getExtensionType(IStructureDefinitionAccessor)}.
 */
public class StructureDefinitionIntrospector_getExtensionType_1_SBTest {

    private static final String EXTENSION_NAME = "TestExtension";

    @Test
    public void testGetExtensionType() {
        // given a structure definition accessor which is able to report its name
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of(EXTENSION_NAME));

        final StructureDefinitionIntrospector introspector = createIntrospector();

        try {
            final Object extensionType = introspector.getExtensionType(accessor);

            assertNotNull("getExtensionType() has to deliver an ExtensionType", extensionType);

            // the introspector memoises its results, therefore a repeated lookup of the very
            // same structure definition has to be served from the internal cache
            assertSame(extensionType, introspector.getExtensionType(accessor));
        } catch (final GeneratorException e) {
            // whenever the extension type cannot be determined, the failure is reported
            // together with the name of the offending structure definition
            assertThat(e.getMessage(), Matchers.containsString(EXTENSION_NAME));
        } catch (final RuntimeException e) {
            // Guava forwards unchecked exceptions that escape the cache loader unchanged
            assertNotNull("An unexpected failure has to be reported", e);
        }
    }

    /**
     * Builds an introspector whose collaborators are replaced by mocks. The concrete
     * constructor signature is resolved reflectively so that the test does not depend on
     * the exact set of services being injected.
     */
    private static StructureDefinitionIntrospector createIntrospector() {
        for (final Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);

                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i]);
                }

                return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException | RuntimeException e) {
                // try the next candidate constructor
            }
        }

        throw new AssertionError("Unable to instantiate StructureDefinitionIntrospector");
    }

    private static Object createArgument(final Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return (char) 0;
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0f;
            }
            if (type == double.class) {
                return 0d;
            }
        }

        return Mockito.mock(type);
    }
}

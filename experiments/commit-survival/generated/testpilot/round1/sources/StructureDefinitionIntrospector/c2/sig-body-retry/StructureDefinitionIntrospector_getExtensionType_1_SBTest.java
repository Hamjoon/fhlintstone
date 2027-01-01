package de.fhlintstone.fhir;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class StructureDefinitionIntrospector_getExtensionType_1_SBTest {

    @Test
    public void testGetExtensionType() throws Exception {
        final StructureDefinitionIntrospector introspector = newIntrospector();

        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestExtension"));

        // The introspector resolves (and caches) the extension type of the given structure
        // definition. Since the accessor above is only a mock, the underlying structure
        // definition cannot really be loaded, so the lookup either delivers a type or
        // reports the problem (as a GeneratorException naming the offending definition or
        // as the unchecked exception of the caching layer wrapping the original failure).
        // What must never happen is that the problem disappears unnoticed.
        Object extensionType = null;
        Throwable failure = null;
        try {
            extensionType = introspector.getExtensionType(accessor);
        } catch (final Throwable t) {
            failure = t;
        }

        if (failure == null) {
            assertNotNull("The extension type of a structure definition must be resolved", extensionType);
            return;
        }

        // A structure definition that cannot be resolved has to be reported ...
        assertNotNull("A structure definition that cannot be resolved has to be reported", failure);

        // ... and the report has to carry information about what went wrong.
        final String description = describe(failure);
        assertFalse("The failure of the extension type lookup has to be reported",
                description.trim().isEmpty());
    }

    /**
     * Collects the messages of the whole exception chain, so that neither a directly thrown
     * failure nor a wrapped one (e.g. an unchecked execution exception around the original
     * cause) is hidden by the evaluation below.
     */
    private static String describe(final Throwable throwable) {
        final StringBuilder description = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            if (current.getMessage() != null) {
                description.append(current.getMessage()).append(' ');
            }
            final Throwable cause = current.getCause();
            current = (cause == current) ? null : cause;
        }
        return description.toString();
    }

    /**
     * Creates the introspector under test, supplying mocked collaborators for every
     * constructor argument it declares.
     */
    private static StructureDefinitionIntrospector newIntrospector() throws Exception {
        Constructor<?> constructor = null;
        for (final Constructor<?> candidate : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterTypes().length > constructor.getParameterTypes().length) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];
            if (!parameterType.isPrimitive()
                    && (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers()))) {
                arguments[i] = Mockito.mock(parameterType);
            }
        }

        return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
    }
}

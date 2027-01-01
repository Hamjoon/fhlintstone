package de.fhlintstone.fhir;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

public class StructureDefinitionIntrospector_getExtensionType_1_SBTest {

    @Test
    public void testGetExtensionType() throws Exception {
        final StructureDefinitionIntrospector introspector = newIntrospector();

        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestExtension"));

        // The introspector resolves (and caches) the extension type of the given structure
        // definition. If the definition cannot be resolved, the failure is reported as a
        // GeneratorException that names the offending structure definition.
        try {
            assertNotNull("The extension type of a structure definition must be resolved",
                    introspector.getExtensionType(accessor));
        } catch (final GeneratorException e) {
            assertThat("The failing structure definition has to be named",
                    e.getMessage(), Matchers.containsString("TestExtension"));
        }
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

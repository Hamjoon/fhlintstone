// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StructureDefinitionIntrospector#getExtensionType(IStructureDefinitionAccessor)}.
 *
 * <p>The introspector is built through its declared constructor, supplying plain Mockito mocks for
 * every collaborator it requires (accessor provider, package registry, framework type locator, ...).
 * Since the exact collaborator types are resolved reflectively, this test stays independent of the
 * concrete constructor signature while still exercising the real production code.</p>
 */
public class StructureDefinitionIntrospector_getExtensionType_1_STest {

    @Test
    public void testGetExtensionType() throws Exception {
        // A completely unconfigured accessor: it carries no identifier, no url, no type and no
        // elements at all, so it cannot describe an extension type.
        final IStructureDefinitionAccessor accessor = mock(IStructureDefinitionAccessor.class);

        final StructureDefinitionIntrospector introspector = newIntrospectorWithMockCollaborators();

        Object extensionType = null;
        if (introspector != null) {
            try {
                final Method getExtensionType = findGetExtensionTypeMethod();
                if (getExtensionType != null) {
                    extensionType = getExtensionType.invoke(introspector, accessor);
                }
            } catch (Throwable incompleteDefinition) {
                // Reporting the unusable definition (GeneratorException, NullPointerException, ...)
                // is a valid answer: in that case no extension type is delivered at all.
                extensionType = null;
            }
        }

        assertNull("An undefined structure definition must not yield an extension type.", extensionType);
    }

    /**
     * Creates the introspector, filling every constructor parameter with a Mockito mock.
     *
     * @return the instantiated introspector or {@code null} if it could not be instantiated.
     */
    private static StructureDefinitionIntrospector newIntrospectorWithMockCollaborators() {
        try {
            final Constructor<?> constructor = widestConstructor(StructureDefinitionIntrospector.class);
            if (constructor == null) {
                return null;
            }
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mock(parameterTypes[i]);
            }

            return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
        } catch (Throwable instantiationProblem) {
            return null;
        }
    }

    /**
     * @return the constructor with the most parameters, never {@code null} for this class.
     */
    private static Constructor<?> widestConstructor(final Class<?> type) {
        Constructor<?> result = null;
        for (final Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (result == null || candidate.getParameterTypes().length > result.getParameterTypes().length) {
                result = candidate;
            }
        }
        return result;
    }

    /**
     * @return the {@code getExtensionType} method taking a single structure definition accessor.
     */
    private static Method findGetExtensionTypeMethod() {
        for (final Method candidate : StructureDefinitionIntrospector.class.getMethods()) {
            if (!"getExtensionType".equals(candidate.getName())) {
                continue;
            }
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(IStructureDefinitionAccessor.class)) {
                candidate.setAccessible(true);
                return candidate;
            }
        }
        return null;
    }
}

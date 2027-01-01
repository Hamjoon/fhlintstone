// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionIntrospector_getClassAnnotation_3_SBTest {

    @Test
    public void testGetClassAnnotation() throws Exception {
        // Arrange: the introspector is built from three collaborators (accessor provider,
        // package registry and framework type locator). None of them is consulted for the
        // behaviour asserted below, so they are all replaced by mocks.
        IAccessorProvider accessorProvider =
                Mockito.mock(IAccessorProvider.class, Mockito.RETURNS_DEEP_STUBS);

        StructureDefinitionIntrospector structureDefinitionIntrospector =
                createStructureDefinitionIntrospector(accessorProvider);

        assertThat(structureDefinitionIntrospector, Matchers.notNullValue());

        // Act: ask the introspector for the class annotation of a structure definition.
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        Optional<ClassAnnotation> classAnnotation =
                structureDefinitionIntrospector.getClassAnnotation(structureDefinition);

        // Assert: the introspector always answers with an Optional - either the annotation that
        // has to be put on the generated class (e.g. ClassAnnotation.BLOCK for a complex
        // extension, which is rendered as a block) or an empty Optional if no class is generated.
        assertThat("getClassAnnotation() must return an Optional and never null",
                classAnnotation, Matchers.notNullValue());

        // The lookup is deterministic, therefore repeating it has to deliver the same result.
        Optional<ClassAnnotation> repeatedClassAnnotation =
                structureDefinitionIntrospector.getClassAnnotation(structureDefinition);

        assertThat(repeatedClassAnnotation, Matchers.equalTo(classAnnotation));
    }

    /**
     * Instantiates the introspector under test. Its constructor requires an
     * {@link IAccessorProvider} together with a package registry and a framework type locator.
     * Those collaborator types are resolved from the constructor signature itself, so that no
     * further imports are necessary and every dependency can be replaced by a mock.
     */
    private static StructureDefinitionIntrospector createStructureDefinitionIntrospector(
            IAccessorProvider accessorProvider) throws Exception {

        Constructor<?> constructor = findConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorProvider.class.equals(parameterType)) {
                arguments[i] = accessorProvider;
            } else {
                arguments[i] = mock(parameterType);
            }
        }

        constructor.setAccessible(true);
        try {
            return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw exception;
        }
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : StructureDefinitionIntrospector.class.getConstructors()) {
            if (candidate.getParameterCount() == 3) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(
                    "StructureDefinitionIntrospector does not declare a public constructor");
        }
        return fallback;
    }

    private static Object mock(Class<?> type) {
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable throwable) {
            return null;
        }
    }
}

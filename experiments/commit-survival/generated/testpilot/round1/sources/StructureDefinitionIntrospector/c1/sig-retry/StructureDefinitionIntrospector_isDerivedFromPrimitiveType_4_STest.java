package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;

public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // given
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        final StructureDefinitionIntrospector introspector = createIntrospector(accessorProvider);

        // the element refers to the FHIR primitive type "string"
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("string"));

        // whichever type collection the introspector reads from the element definition,
        // it contains the single type reference above
        final IElementDefinitionAccessor elementDefinition = Mockito.mock(IElementDefinitionAccessor.class,
                (Answer<Object>) invocation -> {
                    if (Collection.class.isAssignableFrom(invocation.getMethod().getReturnType())) {
                        return Collections.singletonList(typeRef);
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                });

        // when
        final boolean derivedFromPrimitiveType = introspector.isDerivedFromPrimitiveType(elementDefinition);

        // then
        assertThat(derivedFromPrimitiveType, Matchers.is(true));
    }

    /**
     * Creates the introspector under test. The remaining collaborators (package registry and framework
     * type locator) are supplied as mocks; their concrete types are taken from the constructor signature
     * so that this test does not depend on the packages those interfaces are declared in.
     */
    private static StructureDefinitionIntrospector createIntrospector(final IAccessorProvider accessorProvider) throws Exception {
        Constructor<?> constructor = null;
        for (final Constructor<?> candidate : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length > 0
                    && IAccessorProvider.class.equals(parameterTypes[0])
                    && (constructor == null || parameterTypes.length > constructor.getParameterTypes().length)) {
                constructor = candidate;
            }
        }

        if (constructor == null) {
            throw new IllegalStateException("StructureDefinitionIntrospector provides no constructor taking an IAccessorProvider");
        }

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = accessorProvider;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = mockCollaborator(parameterTypes[i]);
        }

        constructor.setAccessible(true);
        return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
    }

    private static Object mockCollaborator(final Class<?> collaboratorType) {
        return Mockito.mock(collaboratorType, (Answer<Object>) invocation -> {
            final Class<?> returnType = invocation.getMethod().getReturnType();
            if (boolean.class.equals(returnType) || Boolean.class.equals(returnType)) {
                return Boolean.TRUE;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }
}

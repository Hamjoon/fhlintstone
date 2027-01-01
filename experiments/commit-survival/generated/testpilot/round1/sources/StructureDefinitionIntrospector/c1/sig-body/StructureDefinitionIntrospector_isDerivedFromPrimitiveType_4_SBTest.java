// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_SBTest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        final var accessorProvider = mock(IAccessorProvider.class);
        final var frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        final var introspector = createIntrospector(accessorProvider, frameworkTypeLocator);

        // An element declaring more than one type can never be derived from a single primitive type,
        // even if all of the individual types would be derived from PrimitiveType.
        final var multiTypedElement = mock(IElementDefinitionAccessor.class);
        final var stringType = mock(IElementTypeRefComponentAccessor.class);
        final var backboneElementType = mock(IElementTypeRefComponentAccessor.class);
        when(stringType.getCode()).thenAnswer(invocation -> Optional.of("string"));
        when(backboneElementType.getCode()).thenAnswer(invocation -> Optional.of("BackboneElement"));
        when(multiTypedElement.getType())
                .thenAnswer(invocation -> Arrays.asList(stringType, backboneElementType));

        assertFalse("Elements with multiple types can never be derived from a single primitive type.",
                introspector.isDerivedFromPrimitiveType(multiTypedElement));

        // An element without any type code cannot be evaluated at all and therefore causes an exception.
        final var typelessElement = mock(IElementDefinitionAccessor.class);
        when(typelessElement.getType()).thenAnswer(invocation -> Collections.emptyList());
        when(typelessElement.getId()).thenAnswer(invocation -> Optional.empty());

        try {
            introspector.isDerivedFromPrimitiveType(typelessElement);
            fail("Expected a GeneratorException for an element without an assigned type code.");
        } catch (final GeneratorException exception) {
            assertTrue("Unexpected exception message: " + exception.getMessage(),
                    exception.getMessage().contains("does not have a type code assigned"));
            assertTrue("The missing ID should be indicated in the exception message.",
                    exception.getMessage().contains("(no ID)"));
        }
    }

    /**
     * Creates an instance of the introspector under test, injecting the given mocks into the
     * dependencies of the introspector.
     *
     * @param accessorProvider     the mock replacing the accessor provider
     * @param frameworkTypeLocator the mock replacing the framework type locator
     * @return a fresh instance of {@link StructureDefinitionIntrospector}
     */
    private static StructureDefinitionIntrospector createIntrospector(final IAccessorProvider accessorProvider,
                                                                      final IFrameworkTypeLocator frameworkTypeLocator)
            throws ReflectiveOperationException {
        Constructor<?> selectedConstructor = null;
        Object[] selectedArguments = null;

        for (final Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            var injectable = true;

            for (var index = 0; index < parameterTypes.length; index++) {
                if (IAccessorProvider.class.isAssignableFrom(parameterTypes[index])) {
                    arguments[index] = accessorProvider;
                } else if (IFrameworkTypeLocator.class.isAssignableFrom(parameterTypes[index])) {
                    arguments[index] = frameworkTypeLocator;
                } else {
                    injectable = false;
                    break;
                }
            }

            if (injectable && (selectedConstructor == null
                    || parameterTypes.length > selectedConstructor.getParameterCount())) {
                selectedConstructor = constructor;
                selectedArguments = arguments;
            }
        }

        if (selectedConstructor == null) {
            throw new IllegalStateException("Unable to determine a constructor of "
                    + StructureDefinitionIntrospector.class.getName()
                    + " accepting the accessor provider and the framework type locator.");
        }

        selectedConstructor.setAccessible(true);
        return (StructureDefinitionIntrospector) selectedConstructor.newInstance(selectedArguments);
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_SBTest {

    /**
     * Sentinel marking a constructor parameter for which no value could be determined at all.
     */
    private static final Object UNSUPPORTED_PARAMETER = new Object();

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
     * <p>The introspector is instantiated reflectively. Every declared constructor is inspected and
     * the most suitable one is chosen: constructors receiving the supplied mocks win over the other
     * ones, remaining parameters are filled with substitutes (mocks, empty arrays or default values)
     * so that constructors with additional dependencies do not rule out the instantiation.</p>
     *
     * @param accessorProvider     the mock replacing the accessor provider
     * @param frameworkTypeLocator the mock replacing the framework type locator
     * @return a fresh instance of {@link StructureDefinitionIntrospector}
     */
    private static StructureDefinitionIntrospector createIntrospector(final IAccessorProvider accessorProvider,
                                                                      final IFrameworkTypeLocator frameworkTypeLocator)
            throws ReflectiveOperationException {
        final List<ConstructorCandidate> candidates = new ArrayList<>();

        for (final Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            final ConstructorCandidate candidate =
                    new ConstructorCandidate(constructor, accessorProvider, frameworkTypeLocator);
            if (candidate.isUsable()) {
                candidates.add(candidate);
            }
        }

        candidates.sort(Comparator
                .comparingInt((final ConstructorCandidate candidate) -> candidate.getSuppliedCount()).reversed()
                .thenComparingInt(candidate -> candidate.getConstructor().getParameterCount()));

        ReflectiveOperationException lastFailure = null;

        for (final ConstructorCandidate candidate : candidates) {
            try {
                return candidate.instantiate();
            } catch (final ReflectiveOperationException exception) {
                lastFailure = exception;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }

        throw new IllegalStateException("Unable to determine a constructor of "
                + StructureDefinitionIntrospector.class.getName()
                + " accepting the accessor provider and the framework type locator.");
    }

    /**
     * Determines a value for a constructor parameter which is not covered by one of the supplied mocks.
     *
     * @param parameterType the type of the parameter
     * @return a substitute value or {@link #UNSUPPORTED_PARAMETER} if nothing could be determined
     */
    private static Object substitute(final Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0.0F);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0.0D);
        }
        if (parameterType == char.class) {
            return Character.valueOf('\0');
        }
        if (parameterType.isPrimitive()) {
            return UNSUPPORTED_PARAMETER;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (!Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return mock(parameterType);
            } catch (final Throwable throwable) {
                // Fall through and try a plain instantiation below.
            }
        }
        try {
            final Constructor<?> defaultConstructor = parameterType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (final ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    /**
     * Bundles a constructor together with the arguments which would be passed to it.
     */
    private static final class ConstructorCandidate {

        private final Constructor<?> constructor;
        private final Object[] arguments;
        private final int suppliedCount;
        private final boolean usable;

        private ConstructorCandidate(final Constructor<?> constructor,
                                     final IAccessorProvider accessorProvider,
                                     final IFrameworkTypeLocator frameworkTypeLocator) {
            this.constructor = constructor;

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            this.arguments = new Object[parameterTypes.length];

            int supplied = 0;
            boolean usable = true;

            for (int index = 0; index < parameterTypes.length; index++) {
                final Class<?> parameterType = parameterTypes[index];
                Object value;

                if (parameterType.isInstance(accessorProvider)) {
                    value = accessorProvider;
                    supplied++;
                } else if (parameterType.isInstance(frameworkTypeLocator)) {
                    value = frameworkTypeLocator;
                    supplied++;
                } else {
                    value = substitute(parameterType);
                }

                if (value == UNSUPPORTED_PARAMETER) {
                    usable = false;
                    break;
                }

                this.arguments[index] = value;
            }

            this.suppliedCount = supplied;
            this.usable = usable;
        }

        private boolean isUsable() {
            return usable;
        }

        private int getSuppliedCount() {
            return suppliedCount;
        }

        private Constructor<?> getConstructor() {
            return constructor;
        }

        private StructureDefinitionIntrospector instantiate() throws ReflectiveOperationException {
            constructor.setAccessible(true);
            return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
        }
    }
}

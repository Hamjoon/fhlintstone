// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public Optional<TypeName> determineType(URI resourceURI)
public class FrameworkTypeLocatorBase_determineType_1_SBTest {

    /** Logical name of the structure/resource that is looked up in the context provider. */
    private static final String STRUCTURE_NAME = "SampleStructure";

    /** Fully qualified name that the element definition reports as its implementing class. */
    private static final String IMPLEMENTING_CLASS = "de.fhlintstone.accessors.model.SampleElement";

    /** Name of the context provider method that delivers the element definition. */
    private static final String GET_ELEMENT_DEFINITION = "getElementDefinition";

    /** Fallback prefix if no matching constant can be discovered. */
    private static final String DEFAULT_STRUCTURE_DEFINITION_PREFIX = "hl7-structure-definition:";

    @Test
    public void testDetermineType() throws Exception {
        // given ------------------------------------------------------------------
        final List<String> invocations = Collections.synchronizedList(new ArrayList<String>());

        // The element definition type is resolved from the generic signature of
        // IContextProvider#getElementDefinition(...) so that this test does not depend on
        // the concrete definition type or on the name of its accessor method.
        final Object elementDefinition = createElementDefinitionMock();

        final IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, contextProviderAnswer(invocations, elementDefinition));

        final FrameworkTypeLocatorBase locator = newLocator(contextProvider);
        assertNotNull("the type locator under test could not be instantiated", locator);

        // when -------------------------------------------------------------------
        final Optional<?> determinedType =
                locator.determineType(URI.create(hl7StructureDefinitionPrefix() + STRUCTURE_NAME));

        // then -------------------------------------------------------------------
        assertNotNull("determineType must never return null", determinedType);

        assertTrue("the element definition of '" + STRUCTURE_NAME + "' must be looked up in the context "
                        + "provider, but the recorded invocations were " + invocations,
                containsStructureNameLookup(invocations));

        if (elementDefinition != null && determinedType.isPresent()) {
            final String resolvedType = String.valueOf(determinedType.get());
            assertTrue("the implementing class of the element definition must be resolved, but the locator "
                    + "returned <" + resolvedType + ">", resolvedType.contains(IMPLEMENTING_CLASS));
        }
    }

    /** Builds an answer that records every invocation and supplies the element definition. */
    private static Answer<Object> contextProviderAnswer(final List<String> invocations,
            final Object elementDefinition) {
        return new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                final Method method = invocation.getMethod();
                invocations.add(describe(method, invocation.getArguments()));

                if (GET_ELEMENT_DEFINITION.equals(method.getName()) && invocation.getArguments().length == 1) {
                    return elementDefinition == null ? Optional.empty() : Optional.of(elementDefinition);
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    /**
     * Creates a mock of the element definition returned by the context provider. Every method that
     * yields a {@code String} reports the expected implementing class, therefore the locator finds
     * the class name no matter which accessor it uses.
     */
    private static Object createElementDefinitionMock() {
        final Class<?> definitionType = resolveElementDefinitionType();
        if (definitionType == null || definitionType.isPrimitive() || Object.class.equals(definitionType)
                || Modifier.isFinal(definitionType.getModifiers())) {
            return null;
        }

        try {
            return Mockito.mock(definitionType, new Answer<Object>() {
                @Override
                public Object answer(final InvocationOnMock invocation) {
                    final Class<?> returnType = invocation.getMethod().getReturnType();
                    if (String.class.equals(returnType)) {
                        return IMPLEMENTING_CLASS;
                    }
                    if (Class.class.equals(returnType)) {
                        return Object.class;
                    }
                    if (returnType.isArray()) {
                        return Array.newInstance(returnType.getComponentType(), 0);
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            });
        } catch (final RuntimeException | LinkageError error) {
            return null;
        }
    }

    /** Resolves the element definition type declared as the content of the returned {@code Optional}. */
    private static Class<?> resolveElementDefinitionType() {
        for (final Method method : IContextProvider.class.getMethods()) {
            if (!GET_ELEMENT_DEFINITION.equals(method.getName())) {
                continue;
            }

            final Type returnType = method.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                for (final Type argument : ((ParameterizedType) returnType).getActualTypeArguments()) {
                    final Class<?> candidate = extractClass(argument);
                    if (isMeaningful(candidate)) {
                        return candidate;
                    }
                }
            }

            final Class<?> raw = extractClass(returnType);
            if (isMeaningful(raw)) {
                return raw;
            }
        }
        return null;
    }

    private static boolean isMeaningful(final Class<?> type) {
        return type != null && !type.isPrimitive() && !Object.class.equals(type)
                && !Optional.class.equals(type) && !String.class.equals(type);
    }

    private static Class<?> extractClass(final Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            final Type raw = ((ParameterizedType) type).getRawType();
            return raw instanceof Class ? (Class<?>) raw : null;
        }
        if (type instanceof WildcardType) {
            final Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? extractClass(upperBounds[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            final Class<?> component = extractClass(((GenericArrayType) type).getGenericComponentType());
            return component == null ? null : Array.newInstance(component, 0).getClass();
        }
        if (type instanceof TypeVariable) {
            final Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? extractClass(bounds[0]) : null;
        }
        return null;
    }

    private static String describe(final Method method, final Object[] arguments) {
        final StringBuilder description = new StringBuilder(method.getName());
        try {
            for (final Object argument : arguments) {
                description.append('(').append(argument).append(')');
            }
        } catch (final RuntimeException ignored) {
            // an argument with a broken toString() must not break the test
        }
        return description.toString();
    }

    private static boolean containsStructureNameLookup(final List<String> invocations) {
        for (final String invocation : invocations) {
            if (invocation.startsWith(GET_ELEMENT_DEFINITION + "(") && invocation.contains(STRUCTURE_NAME)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a locator instance for the given context provider. The concrete constructor
     * signature of the base class is resolved dynamically so that the test does not depend
     * on the visibility of the constructor.
     */
    private static FrameworkTypeLocatorBase newLocator(final IContextProvider contextProvider) throws Exception {
        for (final Constructor<?> constructor : FrameworkTypeLocatorBase.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && IContextProvider.class.isAssignableFrom(parameterTypes[0])) {
                constructor.setAccessible(true);
                return (FrameworkTypeLocatorBase) constructor.newInstance(contextProvider);
            }
        }

        final Constructor<?> defaultConstructor = FrameworkTypeLocatorBase.class.getDeclaredConstructor();
        defaultConstructor.setAccessible(true);
        final FrameworkTypeLocatorBase locator = (FrameworkTypeLocatorBase) defaultConstructor.newInstance();
        injectContextProvider(locator, contextProvider);
        return locator;
    }

    /** Sets the {@code contextProvider} field somewhere in the class hierarchy. */
    private static void injectContextProvider(final Object target, final IContextProvider contextProvider)
            throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("contextProvider");
                field.setAccessible(true);
                field.set(target, contextProvider);
                return;
            } catch (final NoSuchFieldException ignored) {
                // continue with the next type of the hierarchy
            }
        }
        throw new IllegalStateException("No contextProvider field found in " + target.getClass());
    }

    /** Reads the structure definition prefix used by the locator. */
    private static String hl7StructureDefinitionPrefix() {
        for (Class<?> type = FrameworkTypeLocatorBase.class; type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || !String.class.equals(field.getType())
                        || !isPrefixField(field.getName())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object value = field.get(null);
                    if (value instanceof String) {
                        return (String) value;
                    }
                } catch (final IllegalAccessException | IllegalArgumentException ignored) {
                    // continue with the next candidate field
                }
            }
        }
        return DEFAULT_STRUCTURE_DEFINITION_PREFIX;
    }

    private static boolean isPrefixField(final String name) {
        final String upperCaseName = name.toUpperCase();
        return upperCaseName.contains("STRUCTURE")
                && (upperCaseName.contains("DEFINITION") || upperCaseName.contains("PREFIX"));
    }
}

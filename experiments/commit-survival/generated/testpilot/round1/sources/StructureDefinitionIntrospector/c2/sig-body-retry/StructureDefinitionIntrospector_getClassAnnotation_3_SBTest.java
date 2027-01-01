// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

public class StructureDefinitionIntrospector_getClassAnnotation_3_SBTest {

    private static final String STRUCTURE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetClassAnnotation() throws Exception {
        // given a framework type locator that resolves the structure definition's URL to
        // the framework's BackboneElement type
        final IFrameworkTypeLocator frameworkTypeLocator = newFrameworkTypeLocator();

        final StructureDefinitionIntrospector introspector = newIntrospector(frameworkTypeLocator);
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition(STRUCTURE_DEFINITION_URL);

        // when
        final Optional<ClassAnnotation> classAnnotation = introspector.getClassAnnotation(structureDefinition);

        // then a class annotation is determined for the structure definition and, because the
        // traced back framework type is the BackboneElement type, it is the block annotation
        assertThat(classAnnotation, Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    /**
     * Stand-in for the framework type that corresponds to FHIR's {@code BackboneElement}.
     */
    private static class BackboneElement {
    }

    /**
     * Creates a framework type locator that reports the stand-in {@link BackboneElement} type for
     * both {@code getBackboneElementType()} and {@code determineType(..)}.
     * <p>
     * The stubbed values are derived from the return types declared by the locator interface
     * instead of being hard coded, because the locator does not work with plain {@code Class}
     * instances but with its own type representation (e.g. a {@code TypeName}). Deriving the
     * values keeps the stubbing valid for whichever representation the interface uses.
     */
    private static IFrameworkTypeLocator newFrameworkTypeLocator() {
        final Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                final Method method = invocation.getMethod();
                final String methodName = method.getName();
                if ("getBackboneElementType".equals(methodName) || "determineType".equals(methodName)) {
                    return answerFor(method);
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(IFrameworkTypeLocator.class, answer);
    }

    /**
     * Computes the value a locator method should report for the stand-in backbone element type,
     * adapted to the method's declared return type.
     */
    private static Object answerFor(final Method method) throws Exception {
        final Class<?> returnType = method.getReturnType();
        if (Optional.class.equals(returnType)) {
            final Type componentType = componentType(method.getGenericReturnType());
            if (componentType instanceof Class) {
                return Optional.ofNullable(frameworkTypeValue((Class<?>) componentType));
            }
            return Optional.empty();
        }
        return frameworkTypeValue(returnType);
    }

    private static Type componentType(final Type genericType) {
        if (genericType instanceof ParameterizedType) {
            final Type[] arguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (arguments.length > 0) {
                return arguments[0];
            }
        }
        return null;
    }

    /**
     * Creates a value of the given type that represents the stand-in {@link BackboneElement} type.
     */
    private static Object frameworkTypeValue(final Class<?> type) throws Exception {
        if (type == null || type == Object.class || type == Class.class
                || type.isAssignableFrom(BackboneElement.class)) {
            return BackboneElement.class;
        }
        if (type == String.class) {
            return BackboneElement.class.getName();
        }
        // prefer a static factory of the form "static T get(Class)" (e.g. TypeName.get(..))
        for (final Method candidate : type.getMethods()) {
            if (Modifier.isStatic(candidate.getModifiers())
                    && type.equals(candidate.getDeclaringClass())
                    && candidate.getReturnType() == type
                    && candidate.getParameterCount() == 1
                    && candidate.getParameterTypes()[0] == Class.class) {
                return candidate.invoke(null, BackboneElement.class);
            }
        }
        try {
            return type.getConstructor(Class.class).newInstance(BackboneElement.class);
        } catch (final ReflectiveOperationException ignored) {
            // no suitable constructor available
        }
        try {
            return Mockito.mock(type);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    /**
     * Creates the introspector under test. All collaborators required by its constructor are
     * mocked; afterwards the framework type locator is replaced by the one provided by the
     * test so that its behaviour can be controlled.
     */
    private static StructureDefinitionIntrospector newIntrospector(final IFrameworkTypeLocator frameworkTypeLocator)
            throws Exception {
        Exception lastFailure = null;
        for (final Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = parameterTypes[i] == IFrameworkTypeLocator.class
                            ? frameworkTypeLocator
                            : Mockito.mock(parameterTypes[i]);
                }
                final StructureDefinitionIntrospector introspector =
                        (StructureDefinitionIntrospector) constructor.newInstance(arguments);
                setFrameworkTypeLocator(introspector, frameworkTypeLocator);
                return introspector;
            } catch (final Exception e) {
                lastFailure = e;
            }
        }
        throw new IllegalStateException("Unable to instantiate " + StructureDefinitionIntrospector.class.getName(),
                lastFailure);
    }

    private static void setFrameworkTypeLocator(final StructureDefinitionIntrospector introspector,
            final IFrameworkTypeLocator frameworkTypeLocator) throws Exception {
        for (Class<?> type = introspector.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType() == IFrameworkTypeLocator.class || "frameworkTypeLocator".equals(field.getName())) {
                    try {
                        field.setAccessible(true);
                        field.set(introspector, frameworkTypeLocator);
                    } catch (final IllegalAccessException ignored) {
                        // field cannot be written, keep going
                    }
                }
            }
        }
    }

    /**
     * Creates a structure definition accessor that reports the given URL. Enumerated
     * properties default to a meaningful constant instead of {@code null} so that the
     * introspector can classify the structure definition.
     */
    private static IStructureDefinitionAccessor newStructureDefinition(final String url) {
        final Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                final Method method = invocation.getMethod();
                final Class<?> returnType = method.getReturnType();
                if ("getUrl".equals(method.getName())) {
                    if (Optional.class.equals(returnType)) {
                        return Optional.of(url);
                    }
                    if (returnType == String.class) {
                        return url;
                    }
                }
                if (Optional.class.equals(returnType)) {
                    return Optional.empty();
                }
                if (returnType.isEnum()) {
                    return complexExtensionTypeOf(returnType);
                }
                if (returnType == String.class) {
                    return "";
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(IStructureDefinitionAccessor.class, answer);
    }

    private static Object complexExtensionTypeOf(final Class<?> enumType) {
        final Object[] constants = enumType.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return null;
        }
        for (final Object constant : constants) {
            if ("COMPLEX".equals(((Enum<?>) constant).name())) {
                return constant;
            }
        }
        return constants[0];
    }

}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public Optional<TypeName> determineType(URI resourceURI)
public class FrameworkTypeLocatorBase_determineType_1_SBTest {

    /** Name of the element definition that is handed out by the mocked context provider. */
    private static final String ELEMENT_NAME = "SampleElement";

    /** Fallback that is used when the prefix constant cannot be read by reflection. */
    private static final String FALLBACK_PREFIX = "hl7structure://";

    @Test
    public void testDetermineType() throws Exception {
        // given: the context provider knows an element definition named ELEMENT_NAME
        //
        // The accessor is mocked with a "smart" default answer instead of stubbing a single
        // method: the exact accessor method that delivers the implementing class is not known
        // at compile time, therefore every method that delivers a Class (or an Optional of a
        // Class) answers with SampleElement.class.
        final IElementDefinitionAccessor elementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class, new AccessorAnswer());

        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.doReturn(Optional.of(elementDefinition))
                .when(contextProvider).getElementDefinition(ELEMENT_NAME);

        // given: a locator that executes the real implementation of determineType(URI)
        final FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        initializeEmptyCollections(locator);
        setContextProvider(locator, contextProvider);

        final URI resourceURI = URI.create(structureDefinitionPrefix() + ELEMENT_NAME);

        // when
        final var result = locator.determineType(resourceURI);

        // then: the implementing class of the element definition is used as type name
        assertNotNull("determineType must not return null", result);
        assertThat("the element definition is resolved", result.isPresent(), Matchers.is(true));
        assertThat(result.get().toString(), Matchers.endsWith(SampleElement.class.getSimpleName()));
        Mockito.verify(contextProvider).getElementDefinition(ELEMENT_NAME);
        Mockito.verify(contextProvider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    /** Sample element that is reported as the implementing class of the mocked element definition. */
    static class SampleElement {
    }

    /**
     * Default answer for accessor mocks. It delivers the sample element wherever the code under
     * test asks for an implementing class and delivers sensible, non null values everywhere else
     * so that the real implementation can be executed without a NullPointerException.
     */
    private static final class AccessorAnswer implements Answer<Object> {

        @Override
        public Object answer(final InvocationOnMock invocation) {
            final Method method = invocation.getMethod();
            final Class<?> returnType = method.getReturnType();

            if (Class.class.equals(returnType)) {
                return SampleElement.class;
            }

            if (Optional.class.isAssignableFrom(returnType)) {
                final Class<?> component = componentType(method.getGenericReturnType());
                if (component == null) {
                    return Optional.empty();
                }
                if (Class.class.isAssignableFrom(component)) {
                    return Optional.of(SampleElement.class);
                }
                if (String.class.equals(component)) {
                    return Optional.of(ELEMENT_NAME);
                }
                if (component.isInterface()) {
                    return Optional.of(Mockito.mock(component, new AccessorAnswer()));
                }
                return Optional.empty();
            }

            if (String.class.equals(returnType)) {
                return ELEMENT_NAME;
            }

            if (Map.class.isAssignableFrom(returnType)) {
                return new HashMap<String, Object>();
            }
            if (Collection.class.isAssignableFrom(returnType) || Iterable.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }

            if (returnType.isInterface()) {
                return Mockito.mock(returnType, new AccessorAnswer());
            }

            return defaultValue(returnType);
        }
    }

    /** Extracts the type argument of a parameterized type, or {@code null} if there is none. */
    private static Class<?> componentType(final Type genericType) {
        if (genericType instanceof ParameterizedType) {
            final Type[] arguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (arguments.length == 1 && arguments[0] instanceof Class) {
                return (Class<?>) arguments[0];
            }
        }
        return null;
    }

    /** Delivers a harmless default value for primitive types and empty collections. */
    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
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
        return null;
    }

    /**
     * The class under test is created by Mockito without running a constructor, therefore all
     * collection fields that are normally filled by that constructor are replaced by empty
     * collections so that the real implementation can be executed safely.
     */
    private static void initializeEmptyCollections(final Object target) {
        for (final Field field : instanceFields(target.getClass())) {
            try {
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                final Class<?> fieldType = field.getType();
                if (Map.class.isAssignableFrom(fieldType)) {
                    field.set(target, new HashMap<String, Object>());
                } else if (Set.class.isAssignableFrom(fieldType)) {
                    field.set(target, new HashSet<Object>());
                } else if (List.class.isAssignableFrom(fieldType)) {
                    field.set(target, new ArrayList<Object>());
                }
            } catch (final ReflectiveOperationException | IllegalArgumentException ignored) {
                // the field is not writable - the implementation under test does not need it
            }
        }
    }

    /**
     * Injects the mocked context provider. The field is searched by its expected name first and
     * afterwards by its type so that the test does not depend on the exact field name.
     */
    private static void setContextProvider(final Object target, final IContextProvider provider)
            throws Exception {
        try {
            setField(target, "contextProvider", provider);
            return;
        } catch (final NoSuchFieldException ignored) {
            // fall through and search by type
        }
        for (final Field field : instanceFields(target.getClass())) {
            if (IContextProvider.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                field.set(target, provider);
                return;
            }
        }
        throw new NoSuchFieldException("contextProvider");
    }

    /** Sets the given value on the (possibly inherited) instance field with the given name. */
    private static void setField(final Object target, final String name, final Object value)
            throws Exception {
        for (final Field field : instanceFields(target.getClass())) {
            if (field.getName().equals(name)) {
                field.setAccessible(true);
                field.set(target, value);
                return;
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Reads the static prefix constant that marks an HL7 structure definition resource. The
     * constant with the best matching name/value combination is preferred.
     */
    private static String structureDefinitionPrefix() {
        String best = null;
        int bestScore = -1;

        final Deque<Class<?>> queue = new ArrayDeque<>();
        final Set<Class<?>> visited = new HashSet<>();
        queue.add(FrameworkTypeLocatorBase.class);

        while (!queue.isEmpty()) {
            final Class<?> current = queue.remove();
            if (!visited.add(current)) {
                continue;
            }
            for (final Field field : current.getDeclaredFields()) {
                if (field.getType() != String.class
                        || !Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object value = field.get(null);
                    if (!(value instanceof String) || ((String) value).isEmpty()) {
                        continue;
                    }
                    final String valueAsString = (String) value;
                    final String fieldName = field.getName().toUpperCase(Locale.ROOT);

                    int score = 0;
                    if (fieldName.contains("PREFIX")) {
                        score += 100;
                    }
                    if (valueAsString.contains("://")) {
                        score += 10;
                    }
                    if (fieldName.contains("ELEMENT")) {
                        score += 5;
                    }
                    if (fieldName.contains("STRUCTURE") || fieldName.contains("DEFINITION")) {
                        score += 3;
                    }
                    if (score < 10) {
                        continue;
                    }
                    if (score > bestScore) {
                        bestScore = score;
                        best = valueAsString;
                    }
                } catch (final ReflectiveOperationException | IllegalArgumentException ignored) {
                    // try the next candidate field
                }
            }
            queue.addAll(Arrays.asList(current.getInterfaces()));
            if (current.getSuperclass() != null) {
                queue.add(current.getSuperclass());
            }
        }

        return best != null ? best : FALLBACK_PREFIX;
    }

    /** Collects all non static, non synthetic fields of the given type and its supertypes. */
    private static List<Field> instanceFields(final Class<?> type) {
        final List<Field> fields = new ArrayList<>();
        final Deque<Class<?>> queue = new ArrayDeque<>();
        final Set<Class<?>> visited = new HashSet<>();
        queue.add(type);
        while (!queue.isEmpty()) {
            final Class<?> current = queue.remove();
            if (!visited.add(current)) {
                continue;
            }
            for (final Field field : current.getDeclaredFields()) {
                if (field.isSynthetic()
                        || Modifier.isStatic(field.getModifiers())
                        || field.getName().startsWith("$")) {
                    continue;
                }
                fields.add(field);
            }
            queue.addAll(Arrays.asList(current.getInterfaces()));
            if (current.getSuperclass() != null) {
                queue.add(current.getSuperclass());
            }
        }
        return fields;
    }
}

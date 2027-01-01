// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.SortedSet;

/**
 * Tests {@link ConstantGenerator#generateEnumConstants(IValueSetAccessor)}.
 */
public class ConstantGenerator_generateEnumConstants_1_STest {

    /** Limits the depth of the mocks that are created on demand. */
    private static final int MAX_MOCK_DEPTH = 4;

    @Test
    public void testGenerateEnumConstants() throws Exception {
        // A value set without any content: every accessor of the chain is answered with
        // an empty collection resp. an empty optional, therefore no enum constant can be derived.
        IValueSetAccessor valueSetAccessor = emptyValueSetAccessor();

        ConstantGenerator constantGenerator = newConstantGenerator();

        Object enumConstants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat("generateEnumConstants must always return a result.",
                enumConstants, Matchers.notNullValue());
        assertTrue("The result must be a list of enum constants.",
                enumConstants instanceof List);
        assertEquals("An empty value set must not yield any enum constant.",
                0, ((List<?>) enumConstants).size());
    }

    /**
     * Creates an accessor that simulates a value set without any content.
     * <p>
     * {@code Mockito.RETURNS_DEEP_STUBS} is deliberately <b>not</b> used here: it answers
     * every method - also the ones returning an {@link Optional} - with a plain mock. Such a
     * mock reports {@code isPresent() == false} but still allows {@code get()} /
     * {@code orElseThrow()}, which ends in a {@link java.util.NoSuchElementException}
     * ("No value present"). The answer used below returns empty collections, empty optionals
     * and neutral default values instead, so that the generator sees a really empty value set.
     */
    private static IValueSetAccessor emptyValueSetAccessor() {
        return Mockito.mock(IValueSetAccessor.class, new EmptyValueAnswer(0));
    }

    /**
     * An {@link Answer} that replies to every call with an "empty but valid" value.
     */
    private static final class EmptyValueAnswer implements Answer<Object> {

        private final int depth;

        private EmptyValueAnswer(int depth) {
            this.depth = depth;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            Object mock = invocation.getMock();
            Object[] arguments = invocation.getArguments();

            if (arguments != null && arguments.length == 1 && "equals".equals(method.getName())) {
                return mock == arguments[0];
            }
            if ((arguments == null || arguments.length == 0) && "hashCode".equals(method.getName())) {
                return System.identityHashCode(mock);
            }
            if ((arguments == null || arguments.length == 0) && "toString".equals(method.getName())) {
                return "IValueSetAccessor[empty]";
            }
            return emptyValue(method, depth);
        }
    }

    /**
     * Derives an empty (but usable) value for the given method.
     */
    private static Object emptyValue(Method method, int depth) {
        Class<?> type = method.getReturnType();

        if (type == Optional.class) {
            return emptyOptional(method);
        }
        if (type == OptionalInt.class) {
            return OptionalInt.empty();
        }
        if (type == OptionalLong.class) {
            return OptionalLong.empty();
        }
        if (type == OptionalDouble.class) {
            return OptionalDouble.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == String.class) {
            return "";
        }
        if (isScalar(type)) {
            return scalarValue(type);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (Map.class.isAssignableFrom(type)) {
            return Collections.emptyMap();
        }
        if (SortedSet.class.isAssignableFrom(type)) {
            return Collections.emptySortedSet();
        }
        if (Set.class.isAssignableFrom(type)) {
            return Collections.emptySet();
        }
        if (Collection.class.isAssignableFrom(type) || Iterable.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (depth < MAX_MOCK_DEPTH && isMockable(type)) {
            try {
                return Mockito.mock(type, new EmptyValueAnswer(depth + 1));
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * Builds an empty {@link Optional}. If the optional wraps a collection, an empty
     * collection is handed out inside the optional, so that even an unconditional
     * {@code get()} delivers "nothing" instead of failing.
     */
    private static Object emptyOptional(Method method) {
        Class<?> innerType = innerType(method);
        if (innerType == null) {
            return Optional.empty();
        }
        if (innerType.isArray()) {
            return Optional.of(Array.newInstance(innerType.getComponentType(), 0));
        }
        if (Map.class.isAssignableFrom(innerType)) {
            return Optional.of(Collections.emptyMap());
        }
        if (Collection.class.isAssignableFrom(innerType) || Iterable.class.isAssignableFrom(innerType)) {
            return Optional.of(new ArrayList<>());
        }
        if (innerType == String.class) {
            return Optional.of("");
        }
        if (isScalar(innerType)) {
            return Optional.of(scalarValue(innerType));
        }
        if (innerType.isEnum()) {
            Object[] constants = innerType.getEnumConstants();
            return constants.length > 0 ? Optional.of(constants[0]) : Optional.empty();
        }
        // There is nothing to follow in an empty value set.
        return Optional.empty();
    }

    /**
     * Resolves the element type of an {@code Optional<...>} return type.
     */
    private static Class<?> innerType(Method method) {
        Type genericReturnType = method.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        }
        return null;
    }

    private static boolean isScalar(Class<?> type) {
        return type.isPrimitive()
                || type == Boolean.class || type == Character.class
                || type == Byte.class || type == Short.class
                || type == Integer.class || type == Long.class
                || type == Float.class || type == Double.class;
    }

    private static Object scalarValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\u0000');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static boolean isMockable(Class<?> type) {
        if (type.isPrimitive() || type == Object.class || Modifier.isFinal(type.getModifiers())) {
            return false;
        }
        String packageName = type.getPackage() == null ? "" : type.getPackage().getName();
        return !(packageName.equals("java") || packageName.startsWith("java.")
                || packageName.equals("javax") || packageName.startsWith("javax."));
    }

    /**
     * Creates the generator under test. The collaborator arguments are replaced by mocks
     * so that the test does not depend on a concrete package registry / accessor provider.
     */
    private static ConstantGenerator newConstantGenerator() throws Exception {
        Constructor<?>[] constructors = ConstantGenerator.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (ConstantGenerator) constructor.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type) throws Exception {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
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
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type == String.class) {
            return "";
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception ignored) {
            return null;
        }
    }
}

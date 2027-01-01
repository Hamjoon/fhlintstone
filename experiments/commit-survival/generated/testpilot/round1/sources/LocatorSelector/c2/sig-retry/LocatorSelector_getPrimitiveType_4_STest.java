package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Test class for {@link LocatorSelector#getPrimitiveType(PrimitiveDatatype)}.
 */
public class LocatorSelector_getPrimitiveType_4_STest {

    /**
     * All generated mocks are cached, so that repeated lookups always deliver the very same
     * instance. Without this cache every call would have created a new mock and the
     * "stable result" assertion would have failed.
     */
    private static final Map<Class<?>, Object> MOCK_CACHE = new ConcurrentHashMap<>();

    /**
     * A plain {@code mock(IContextProvider.class)} answers every lookup with {@code null},
     * {@code Optional.empty()} or an empty collection. As soon as the selector tried to
     * resolve the requested information it ended up in {@code Optional.get()} resp.
     * {@code Optional.orElseThrow()} which blew up with
     * {@code java.util.NoSuchElementException: No value present}.
     * <p>
     * This answer therefore delivers "usable" values: non empty {@link Optional}s,
     * collections containing at least one element and deep stubs instead of {@code null}.
     */
    private static final Answer<Object> USABLE_VALUES = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            String methodName = invocation.getMethod().getName();

            if ("equals".equals(methodName) && invocation.getMethod().getParameterTypes().length == 1) {
                return invocation.getArguments()[0] == invocation.getMock();
            }
            if ("hashCode".equals(methodName)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("toString".equals(methodName)) {
                return invocation.getMethod().getDeclaringClass().getSimpleName() + "$Mock";
            }
            return createValue(invocation.getMethod().getGenericReturnType());
        }
    };

    @Test
    public void testGetPrimitiveType() throws UnsupportedFHIRVersionException {
        // Provide the selector with a context provider which can actually deliver values.
        IContextProvider contextProvider = collaborator(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A primitive datatype handed over to the selector.
        PrimitiveDatatype primitiveDatatype = collaborator(PrimitiveDatatype.class);

        // Execute the tested method.
        Object primitiveType = locatorSelector.getPrimitiveType(primitiveDatatype);

        // The selector has to resolve a type for the given primitive datatype ...
        assertNotNull("LocatorSelector must return a type for a primitive datatype", primitiveType);

        // ... and the resolution must be stable for the same datatype.
        assertEquals("getPrimitiveType must deliver the same type for the same primitive datatype",
                primitiveType, locatorSelector.getPrimitiveType(primitiveDatatype));
    }

    /**
     * Creates (or reuses) a mock which never hands out empty results.
     */
    @SuppressWarnings("unchecked")
    private static <T> T collaborator(Class<T> type) {
        return (T) mockInstance(type);
    }

    private static Object mockInstance(Class<?> type) {
        Object cached = MOCK_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        try {
            Object created = mock(type, USABLE_VALUES);
            MOCK_CACHE.put(type, created);
            return created;
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static Object createValue(Type type) {
        Class<?> rawType = rawType(type);
        if (rawType == null || rawType == Object.class) {
            return null;
        }

        if (Optional.class.equals(rawType)) {
            Object value = createValue(typeArgument(type, 0));
            return value == null ? Optional.empty() : Optional.of(value);
        }

        if (rawType.isEnum()) {
            Object[] constants = rawType.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }

        if (rawType.isArray()) {
            return Array.newInstance(rawType.getComponentType(), 0);
        }

        if (Collection.class.isAssignableFrom(rawType)) {
            Object element = createValue(typeArgument(type, 0));
            Collection<Object> collection;
            if (Set.class.isAssignableFrom(rawType)) {
                collection = new LinkedHashSet<>();
            } else if (List.class.isAssignableFrom(rawType)) {
                collection = new ArrayList<>();
            } else {
                collection = new LinkedList<>();
            }
            if (element != null) {
                collection.add(element);
            }
            return collection;
        }

        if (Map.class.isAssignableFrom(rawType)) {
            Object key = createValue(typeArgument(type, 0));
            Object value = createValue(typeArgument(type, 1));
            Map<Object, Object> map = new LinkedHashMap<>();
            if (key != null && value != null) {
                map.put(key, value);
            }
            return map;
        }

        if (rawType.isPrimitive()) {
            return primitiveValue(rawType);
        }

        if (rawType == String.class) {
            return "string";
        }
        if (rawType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (rawType == Character.class) {
            return Character.valueOf('x');
        }
        if (rawType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (rawType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (rawType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (rawType == Long.class) {
            return Long.valueOf(0L);
        }
        if (rawType == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (rawType == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (rawType == Class.class) {
            return null;
        }

        if (Modifier.isFinal(rawType.getModifiers())) {
            return null;
        }
        return mockInstance(rawType);
    }

    private static Object primitiveValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('x');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class) {
            return Double.valueOf(0.0d);
        }
        return null;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? rawType(upperBounds[0]) : null;
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? rawType(bounds[0]) : null;
        }
        return null;
    }

    private static Type typeArgument(Type type, int index) {
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            return arguments.length > index ? arguments[index] : null;
        }
        return null;
    }
}

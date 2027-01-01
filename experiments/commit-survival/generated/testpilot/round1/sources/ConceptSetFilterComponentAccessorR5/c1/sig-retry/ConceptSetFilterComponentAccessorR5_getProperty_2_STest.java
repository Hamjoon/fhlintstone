// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Supplier;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR5_getProperty_2_STest {

    private static final String VALUE = "property-value";

    @Test
    public void testGetProperty() throws Exception {
        // mock the cache that is handed to the accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, new CacheAnswer());

        // build the accessor with a mocked FHIR element (the concrete element type is
        // resolved reflectively, so no direct reference to the nested FHIR class is needed)
        Object accessor = createAccessor(cache);
        assertNotNull("accessor could not be created", accessor);

        Method getProperty = findNoArgMethod(ConceptSetFilterComponentAccessorR5.class, "getProperty");
        assertNotNull("getProperty() not found on the accessor", getProperty);

        Object result = getProperty.invoke(accessor);

        assertThat(result, Matchers.is(Matchers.equalTo(Optional.of(VALUE))));
    }

    // ------------------------------------------------------------------ helpers

    private static Object createAccessor(IAccessorCache cache) throws Exception {
        Class<?> accessorClass = ConceptSetFilterComponentAccessorR5.class;

        Constructor<?> chosen = null;
        Constructor<?> smallest = null;
        for (Constructor<?> candidate : accessorClass.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 2 && IAccessorCache.class.isAssignableFrom(params[1])) {
                chosen = candidate;
                break;
            }
            if (smallest == null || params.length < smallest.getParameterTypes().length) {
                smallest = candidate;
            }
        }
        if (chosen == null) {
            chosen = smallest;
        }
        assertNotNull("no usable constructor found", chosen);
        chosen.setAccessible(true);

        Class<?>[] params = chosen.getParameterTypes();
        Object[] args = new Object[params.length];
        for (int i = 0; i < params.length; i++) {
            Class<?> type = params[i];
            if (IAccessorCache.class.isAssignableFrom(type)) {
                args[i] = cache;
            } else if (type.isPrimitive()) {
                args[i] = primitiveDefault(type);
            } else if (type == String.class) {
                args[i] = VALUE;
            } else {
                args[i] = Mockito.mock(type, new ElementAnswer());
            }
        }
        return chosen.newInstance(args);
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Method m : type.getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == 0) {
                return m;
            }
        }
        return null;
    }

    private static Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == char.class) return '\0';
        return null;
    }

    /**
     * Answers every call on the mocked FHIR element: any no-arg accessor returning a
     * String yields the test value, everything else falls back to Mockito defaults.
     */
    private static class ElementAnswer implements Answer<Object> {
        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method m = invocation.getMethod();
            String name = m.getName();
            Object mock = invocation.getMock();
            Object[] arguments = invocation.getArguments();
            Class<?> returnType = m.getReturnType();

            if ("equals".equals(name) && arguments.length == 1) {
                return arguments[0] == mock;
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(mock);
            }
            if ("toString".equals(name)) {
                return "mocked-fhir-element";
            }
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (m.getParameterTypes().length == 0) {
                if (returnType == String.class || returnType == CharSequence.class) {
                    return VALUE;
                }
                if (Optional.class.equals(returnType)) {
                    return Optional.of(VALUE);
                }
                if (returnType == boolean.class || returnType == Boolean.class) {
                    return Boolean.TRUE;
                }
                if (returnType.getSimpleName().endsWith("Type")) {
                    Object wrapper = newPrimitiveWrapper(returnType);
                    if (wrapper != null) {
                        return wrapper;
                    }
                }
            }
            if (Optional.class.equals(returnType)) {
                return Optional.empty();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    /**
     * Answers cache calls: if a supplier is passed in, it is executed so that cached
     * lookups behave like a real (empty) cache.
     */
    private static class CacheAnswer implements Answer<Object> {
        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method m = invocation.getMethod();
            Class<?> returnType = m.getReturnType();
            Object[] arguments = invocation.getArguments();

            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            for (Object argument : arguments) {
                if (argument instanceof Supplier) {
                    Object supplied = ((Supplier<?>) argument).get();
                    if (supplied instanceof Optional) {
                        return supplied;
                    }
                    if (Optional.class.equals(returnType)) {
                        return Optional.ofNullable(supplied);
                    }
                    if (returnType.isPrimitive()) {
                        return Mockito.RETURNS_DEFAULTS.answer(invocation);
                    }
                    return supplied;
                }
            }
            if (Optional.class.equals(returnType)) {
                return Optional.empty();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    private static Object newPrimitiveWrapper(Class<?> type) {
        try {
            Constructor<?> constructor = type.getConstructor();
            Object instance = constructor.newInstance();
            for (Method m : type.getMethods()) {
                if ("setValue".equals(m.getName())
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == String.class) {
                    m.invoke(instance, VALUE);
                    return instance;
                }
            }
            return null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}

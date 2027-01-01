// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertNotNull;

public class PropertyAccessorR4_getValues_6_SBTest {

    @Test
    public void testGetValues() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IBaseAccessor firstValue = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor secondValue = Mockito.mock(IBaseAccessor.class);

        // The cache serves the accessors of the two model values, one after the other.
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class)))
                .thenReturn(firstValue, secondValue);

        // The model object wrapped by the accessor reports exactly two values.
        Answer<Object> modelAnswer = invocation ->
                "getValues".equals(invocation.getMethod().getName())
                        ? sampleValues(invocation.getMethod())
                        : Mockito.RETURNS_DEFAULTS.answer(invocation);

        Constructor<?> constructor = accessorConstructor();
        assertNotNull("PropertyAccessorR4 has no constructor usable for this test", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Class<?> modelType = null;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                modelType = parameterTypes[i];
                arguments[i] = Mockito.mock(parameterTypes[i], modelAnswer);
            }
        }
        assertNotNull("PropertyAccessorR4 does not wrap a model object", modelType);

        PropertyAccessorR4 accessor = (PropertyAccessorR4) constructor.newInstance(arguments);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat("every model value is mapped onto an accessor", values, contains(firstValue, secondValue));
    }

    /**
     * @return the constructor of {@link PropertyAccessorR4} which receives the accessor cache.
     */
    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    /**
     * @return two sample values fitting the return type of the model's {@code getValues()}.
     *         The contained elements are created according to the declared element type, so that
     *         they can be cast to that type (e.g. {@link Base}) without throwing a
     *         {@link ClassCastException}.
     */
    private static Object sampleValues(Method method) {
        Class<?> returnType = method.getReturnType();
        Class<?> elementType = elementTypeOf(method.getGenericReturnType());

        if (returnType.isArray()) {
            Class<?> componentType = returnType.getComponentType();
            Object array = Array.newInstance(componentType, 2);
            Array.set(array, 0, sampleElement(componentType, "first"));
            Array.set(array, 1, sampleElement(componentType, "second"));
            return array;
        }
        if (ImmutableList.class.isAssignableFrom(returnType)) {
            return ImmutableList.of(sampleElement(elementType, "first"),
                    sampleElement(elementType, "second"));
        }
        if (Set.class.isAssignableFrom(returnType)) {
            Set<Object> set = new LinkedHashSet<Object>();
            set.add(sampleElement(elementType, "first"));
            set.add(sampleElement(elementType, "second"));
            return set;
        }
        List<Object> list = new ArrayList<Object>();
        list.add(sampleElement(elementType, "first"));
        list.add(sampleElement(elementType, "second"));
        return list;
    }

    /**
     * @return the declared element type of the given (possibly generic) return type.
     */
    private static Class<?> elementTypeOf(Type returnType) {
        if (returnType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) returnType).getActualTypeArguments();
            if (arguments.length > 0 && arguments[0] instanceof Class) {
                return (Class<?>) arguments[0];
            }
        }
        return null;
    }

    /**
     * @return a single sample value which is compatible with {@code elementType}.
     */
    private static Object sampleElement(Class<?> elementType, String label) {
        Class<?> type = elementType == null ? Base.class : elementType;

        // Concrete element type: use a real instance created via its no-args constructor.
        if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
            try {
                Constructor<?> instanceConstructor = type.getDeclaredConstructor();
                instanceConstructor.setAccessible(true);
                return instanceConstructor.newInstance();
            } catch (ReflectiveOperationException ignored) {
                // fall through to the alternatives below
            }
        }

        // Abstract FHIR type (e.g. Base): use a concrete FHIR data type.
        if (Base.class.isAssignableFrom(type)) {
            return new StringType(label);
        }

        // Anything else: a mock is the most flexible stand-in.
        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException ignored) {
                // fall through
            }
        }
        return label;
    }
}

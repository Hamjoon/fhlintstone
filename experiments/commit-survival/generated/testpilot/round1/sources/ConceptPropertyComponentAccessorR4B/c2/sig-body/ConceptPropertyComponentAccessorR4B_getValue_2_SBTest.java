// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link ConceptPropertyComponentAccessorR4B#getValue()}.
 */
public class ConceptPropertyComponentAccessorR4B_getValue_2_SBTest {

    @Test
    public void testGetValue() throws Exception {

        // The object under test is created without invoking any constructor, therefore the
        // test does not depend on the concrete constructor signature. All real code of
        // getValue() is executed on this instance.
        ConceptPropertyComponentAccessorR4B accessor = Mockito.mock(
                ConceptPropertyComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field propertyField = findFieldByName(ConceptPropertyComponentAccessorR4B.class, "property");
        assertNotNull("The accessor is expected to provide a 'property' field.", propertyField);
        propertyField.setAccessible(true);

        // --- case 1: the property carries no value -> Optional.empty() ------------------
        propertyField.set(accessor, Mockito.mock(propertyField.getType(), new PropertyStub(false, null)));

        assertThat("getValue() must return an empty Optional if the property has no value.",
                accessor.getValue(), Matchers.equalTo(Optional.empty()));

        // --- case 2: the property carries a value -> the accessor is delivered by cache --
        Object propertyValue = new Object();
        Object cachedTypeAccessor = Mockito.mock(resolveTypeAccessorClass());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.doReturn(cachedTypeAccessor).when(cache).getAccessor(Mockito.any(), Mockito.any());

        Field cacheField = findFieldByType(ConceptPropertyComponentAccessorR4B.class, IAccessorCache.class);
        assertNotNull("The accessor is expected to provide an IAccessorCache.", cacheField);
        cacheField.setAccessible(true);
        cacheField.set(accessor, cache);

        propertyField.set(accessor, Mockito.mock(propertyField.getType(), new PropertyStub(true, propertyValue)));

        Optional<?> expectedValue = Optional.of(cachedTypeAccessor);
        assertThat("getValue() must return the accessor provided by the cache.",
                accessor.getValue(), Matchers.equalTo(expectedValue));

        Mockito.verify(cache, Mockito.atLeastOnce()).getAccessor(Mockito.any(), Mockito.any());
    }

    /**
     * Resolves the component type of the {@code Optional} returned by {@code getValue()}
     * (i.e. the type accessor which is handed out by the cache).
     */
    private static Class<?> resolveTypeAccessorClass() throws Exception {
        Type genericReturnType =
                ConceptPropertyComponentAccessorR4B.class.getMethod("getValue").getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            Type typeArgument = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
            if (typeArgument instanceof Class) {
                return (Class<?>) typeArgument;
            }
        }
        return Object.class;
    }

    private static Field findFieldByName(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignore) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }

    private static Field findFieldByType(Class<?> type, Class<?> expectedType) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && expectedType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    /**
     * Stub for the property holder: answers {@code hasValue()} with the configured flag and
     * {@code getValue()} with the configured value (if the return type fits).
     */
    private static final class PropertyStub implements Answer<Object> {

        private final boolean hasValue;
        private final Object value;

        private PropertyStub(boolean hasValue, Object value) {
            this.hasValue = hasValue;
            this.value = value;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            String methodName = invocation.getMethod().getName();
            if ("hasValue".equals(methodName)) {
                return hasValue;
            }
            if ("getValue".equals(methodName) && value != null) {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType.isAssignableFrom(value.getClass())) {
                    return value;
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }
}

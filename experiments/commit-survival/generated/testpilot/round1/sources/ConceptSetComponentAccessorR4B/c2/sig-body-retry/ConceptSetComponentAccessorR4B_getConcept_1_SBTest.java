package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.List;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
//         return this.component.getConcept().stream()
//                 .map(concept -> getCache().getAccessor(concept, IConceptReferenceComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4B_getConcept_1_SBTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testGetConcept() throws Exception {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?> constructor = findConstructor();
        Class<?> componentType = findComponentType(constructor.getParameterTypes());
        Object component = Mockito.mock(componentType);

        Method getConcept = findNoArgMethod(componentType, "getConcept");
        getConcept.setAccessible(true);

        Class<?> conceptType = firstTypeArgument(getConcept.getGenericReturnType());
        Object firstConcept = newConcept(conceptType);
        Object secondConcept = newConcept(conceptType);

        Mockito.when(getConcept.invoke(component))
                .thenReturn(Arrays.asList(firstConcept, secondConcept));

        Class<?> accessorType = firstTypeArgument(
                ConceptSetComponentAccessorR4B.class.getMethod("getConcept").getGenericReturnType());

        Object firstConceptAccessor = Mockito.mock(accessorType);
        Object secondConceptAccessor = Mockito.mock(accessorType);

        Object firstStub = cache.getAccessor(firstConcept, accessorType);
        Mockito.when(firstStub).thenReturn(firstConceptAccessor);
        Object secondStub = cache.getAccessor(secondConcept, accessorType);
        Mockito.when(secondStub).thenReturn(secondConceptAccessor);

        constructor.setAccessible(true);
        Object[] arguments = new Object[constructor.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = IAccessorCache.class.isAssignableFrom(constructor.getParameterTypes()[i])
                    ? cache
                    : component;
        }

        ConceptSetComponentAccessorR4B accessor =
                (ConceptSetComponentAccessorR4B) constructor.newInstance(arguments);

        // when
        List<?> conceptAccessors = accessor.getConcept();

        // then
        assertNotNull("getConcept() must never return null", conceptAccessors);
        assertEquals(2, conceptAccessors.size());
        assertThat(conceptAccessors,
                Matchers.contains(firstConceptAccessor, secondConceptAccessor));

        Mockito.verify(cache).getAccessor(firstConcept, accessorType);
        Mockito.verify(cache).getAccessor(secondConcept, accessorType);
    }

    private static Constructor<?> findConstructor() {
        for (Class<?> type = ConceptSetComponentAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (constructor.getParameterCount() == 2
                        && countCacheParameters(constructor.getParameterTypes()) == 1) {
                    return constructor;
                }
            }
        }
        throw new AssertionError("No suitable constructor found in "
                + ConceptSetComponentAccessorR4B.class.getName());
    }

    private static int countCacheParameters(Class<?>[] parameterTypes) {
        int count = 0;
        for (Class<?> parameterType : parameterTypes) {
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                count++;
            }
        }
        return count;
    }

    private static Class<?> findComponentType(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                return parameterType;
            }
        }
        throw new AssertionError("No component parameter found");
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return method;
            }
        }
        throw new AssertionError("No method " + name + "() found in " + type.getName());
    }

    private static Class<?> firstTypeArgument(Type type) {
        if (type instanceof ParameterizedType) {
            return toClass(((ParameterizedType) type).getActualTypeArguments()[0]);
        }
        return null;
    }

    private static Class<?> toClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return toClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return toClass(upperBounds[0]);
            }
        }
        return null;
    }

    private static Object newConcept(Class<?> conceptType) {
        if (conceptType != null && conceptType != Object.class && !conceptType.isPrimitive()) {
            try {
                return Mockito.mock(conceptType);
            } catch (RuntimeException ignored) {
                return new Object();
            }
        }
        return new Object();
    }
}

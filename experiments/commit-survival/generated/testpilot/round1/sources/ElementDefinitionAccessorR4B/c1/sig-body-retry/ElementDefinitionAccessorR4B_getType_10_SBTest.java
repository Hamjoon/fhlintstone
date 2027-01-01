// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR4B_getType_10_SBTest {

    @Test
    public void testGetType() throws Exception {
        // given: an ElementDefinition carrying two type components
        ElementDefinition elementDefinition = newElementDefinitionWithTwoTypes();

        IElementTypeRefComponentAccessor firstNameTypeAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor secondNameTypeAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        // the cache hands out the accessors for the type components, one after another
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(firstNameTypeAccessor, secondNameTypeAccessor);

        ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition, cache);

        // when
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        // then: every type component is mapped to its accessor, in the original order
        assertNotNull("getType() must never return null", result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstNameTypeAccessor, secondNameTypeAccessor));
        assertEquals(firstNameTypeAccessor, result.get(0));
        assertEquals(secondNameTypeAccessor, result.get(1));

        // and: exactly one cache lookup per type component was performed
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    /**
     * Builds an ElementDefinition holding two type components, without having to name the
     * (here not resolvable) component class explicitly.
     */
    private static ElementDefinition newElementDefinitionWithTwoTypes() throws Exception {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");

        Class<?> typeComponentClass = findTypeComponentClass();
        Object humanNameType = newTypeComponent(typeComponentClass, "HumanName");
        Object backboneElementType = newTypeComponent(typeComponentClass, "BackboneElement");

        Method addType = findSingleParameterMethod(ElementDefinition.class, "addType", typeComponentClass);
        if (addType != null) {
            addType.invoke(elementDefinition, humanNameType);
            addType.invoke(elementDefinition, backboneElementType);
        }
        else {
            @SuppressWarnings("rawtypes")
            List types = elementDefinition.getType();
            types.add(humanNameType);
            types.add(backboneElementType);
        }

        return elementDefinition;
    }

    private static Class<?> findTypeComponentClass() {
        for (Method method : ElementDefinition.class.getMethods()) {
            if (!"getType".equals(method.getName()) || method.getParameterTypes().length != 0) {
                continue;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType.isArray()) {
                return returnType.getComponentType();
            }
            Type genericReturnType = method.getGenericReturnType();
            if (genericReturnType instanceof ParameterizedType) {
                Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
                if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                    return (Class<?>) typeArguments[0];
                }
            }
        }

        for (Class<?> declared : ElementDefinition.class.getDeclaredClasses()) {
            if (declared.getSimpleName().startsWith("Type")) {
                return declared;
            }
        }

        throw new IllegalStateException("ElementDefinition does not expose any type component");
    }

    private static Object newTypeComponent(Class<?> typeComponentClass, String code) throws Exception {
        Constructor<?> constructor = typeComponentClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object typeComponent = constructor.newInstance();

        for (Method method : typeComponentClass.getMethods()) {
            if ("setCode".equals(method.getName())
                    && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0] == String.class) {
                method.invoke(typeComponent, code);
                break;
            }
        }

        return typeComponent;
    }

    private static Method findSingleParameterMethod(Class<?> type, String name, Class<?> argumentType) {
        for (Method method : type.getMethods()) {
            if (!method.getName().equals(name) || method.getParameterTypes().length != 1) {
                continue;
            }
            if (method.getParameterTypes()[0].isAssignableFrom(argumentType)) {
                return method;
            }
        }
        return null;
    }

    /**
     * Creates the accessor under test. The parameter order of the constructor is not assumed,
     * both possibilities are probed with a throw away cache first.
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition,
                                                            IAccessorCache cache) throws Exception {
        List<Object[]> candidates = new ArrayList<>();

        for (Constructor<?> constructor : ElementDefinition.class.getDeclaringClass() == null
                ? new Constructor[0] : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            if (parameterTypes[0].isInstance(elementDefinition) && parameterTypes[1].isInstance(cache)) {
                candidates.add(new Object[]{constructor, Boolean.TRUE});
            }
            if (parameterTypes[0].isInstance(cache) && parameterTypes[1].isInstance(elementDefinition)) {
                candidates.add(new Object[]{constructor, Boolean.FALSE});
            }
        }

        candidates.sort((left, right) -> Integer.compare(
                specificity((Constructor<?>) right[0]),
                specificity((Constructor<?>) left[0])));

        for (Object[] candidate : candidates) {
            Constructor<?> constructor = (Constructor<?>) candidate[0];
            boolean elementDefinitionFirst = (Boolean) candidate[1];

            if (isWorking(constructor, elementDefinitionFirst, elementDefinition)) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(
                        arguments(elementDefinitionFirst, elementDefinition, cache));
            }
        }

        throw new AssertionError("Could not create an ElementDefinitionAccessorR4B for the given cache");
    }

    private static Object[] arguments(boolean elementDefinitionFirst,
                                      ElementDefinition elementDefinition,
                                      IAccessorCache cache) {
        return elementDefinitionFirst
                ? new Object[]{elementDefinition, cache}
                : new Object[]{cache, elementDefinition};
    }

    private static int specificity(Constructor<?> constructor) {
        int result = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType != Object.class) {
                result++;
            }
        }
        return result;
    }

    private static boolean isWorking(Constructor<?> constructor,
                                     boolean elementDefinitionFirst,
                                     ElementDefinition elementDefinition) {
        IAccessorCache probeCache = Mockito.mock(IAccessorCache.class);
        IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(probeCache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(first, second);

        try {
            constructor.setAccessible(true);
            ElementDefinitionAccessorR4B probe = (ElementDefinitionAccessorR4B) constructor.newInstance(
                    arguments(elementDefinitionFirst, elementDefinition, probeCache));

            List<IElementTypeRefComponentAccessor> mapped = probe.getType();

            return mapped != null
                    && mapped.size() == 2
                    && mapped.get(0) == first
                    && mapped.get(1) == second;
        }
        catch (Throwable ignored) {
            return false;
        }
    }
}

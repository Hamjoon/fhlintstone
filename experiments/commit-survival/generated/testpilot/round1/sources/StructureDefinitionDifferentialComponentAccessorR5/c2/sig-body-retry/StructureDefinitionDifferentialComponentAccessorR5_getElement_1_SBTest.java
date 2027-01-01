// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
// @Override
//     public ImmutableList<IElementDefinitionAccessor> getElement() {
//         if (this.differentialComponent.hasElement()) {
//             return this.differentialComponent.getElement().stream()
//                     .map(element -> getCache().getAccessor(element, IElementDefinitionAccessor.class))
//                     .collect(ImmutableList.toImmutableList());
//         } else {
//             return ImmutableList.of();
//         }
//     }
public class StructureDefinitionDifferentialComponentAccessorR5_getElement_1_SBTest {

    @Test
    public void testGetElement() throws Exception {
        // --- differential component that does contain element definitions ---
        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setPath("StructureDefinition.identifier");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setPath("StructureDefinition.identifier.system");

        Constructor<?> accessorConstructor = findAccessorConstructor();
        Class<?> differentialType = findDifferentialType(accessorConstructor);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor firstElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class))
                .thenReturn(firstElementAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class))
                .thenReturn(secondElementAccessor);

        Object differentialComponent = newDifferentialComponent(differentialType, firstElement, secondElement);
        assertHasElement(differentialComponent, true);

        Object accessor = newAccessor(accessorConstructor, differentialComponent, cache);

        ImmutableList<IElementDefinitionAccessor> elements = invokeGetElement(accessor);

        assertNotNull(elements);
        assertThat(elements, Matchers.contains(firstElementAccessor, secondElementAccessor));
        assertThat(elements, Matchers.hasSize(2));

        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // --- differential component without any element definition ---
        Object emptyDifferentialComponent = newDifferentialComponent(differentialType);
        assertHasElement(emptyDifferentialComponent, false);

        IAccessorCache unusedCache = Mockito.mock(IAccessorCache.class);

        Object emptyAccessor = newAccessor(accessorConstructor, emptyDifferentialComponent, unusedCache);

        ImmutableList<IElementDefinitionAccessor> emptyElements = invokeGetElement(emptyAccessor);

        assertNotNull(emptyElements);
        assertThat(emptyElements, Matchers.empty());
        assertEquals(0, emptyElements.size());

        Mockito.verifyNoMoreInteractions(unusedCache);
    }

    private static Constructor<?> findAccessorConstructor() {
        Constructor<?> fallback = null;
        Class<?> type = StructureDefinitionDifferentialComponentAccessorR5.class;
        while (type != null && type != Object.class) {
            for (Constructor<?> candidate : type.getDeclaredConstructors()) {
                if (!acceptsCache(candidate)) {
                    continue;
                }
                candidate.setAccessible(true);
                if (candidate.getParameterCount() == 2) {
                    return candidate;
                }
                if (fallback == null) {
                    fallback = candidate;
                }
            }
            type = type.getSuperclass();
        }
        if (fallback != null) {
            return fallback;
        }
        throw new AssertionError("Could not find a constructor of "
                + StructureDefinitionDifferentialComponentAccessorR5.class.getName()
                + " that accepts an " + IAccessorCache.class.getName());
    }

    private static boolean acceptsCache(Constructor<?> candidate) {
        for (Class<?> parameterType : candidate.getParameterTypes()) {
            if (IAccessorCache.class.equals(parameterType)) {
                return true;
            }
        }
        return false;
    }

    private static Class<?> findDifferentialType(Constructor<?> accessorConstructor) {
        for (Class<?> parameterType : accessorConstructor.getParameterTypes()) {
            if (!IAccessorCache.class.equals(parameterType)) {
                return parameterType;
            }
        }
        throw new AssertionError("Could not determine the differential component type");
    }

    private static Object newAccessor(Constructor<?> accessorConstructor, Object differentialComponent,
                                      IAccessorCache cache) throws Exception {
        Class<?>[] parameterTypes = accessorConstructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = IAccessorCache.class.equals(parameterTypes[i]) ? cache : differentialComponent;
        }
        return accessorConstructor.newInstance(arguments);
    }

    private static Object newDifferentialComponent(Class<?> differentialType, ElementDefinition... elements)
            throws Exception {
        List<ElementDefinition> elementList = new ArrayList<>(Arrays.asList(elements));
        try {
            Constructor<?> constructor = differentialType.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object differentialComponent = constructor.newInstance();

            Method addElement = findMethod(differentialType, "addElement", ElementDefinition.class);
            if (addElement != null) {
                for (ElementDefinition element : elementList) {
                    addElement.invoke(differentialComponent, element);
                }
                return differentialComponent;
            }

            Method getElement = findMethod(differentialType, "getElement");
            if (getElement != null) {
                Object elementCollection = getElement.invoke(differentialComponent);
                if (elementCollection instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Object> target = (List<Object>) elementCollection;
                    target.addAll(elementList);
                    return differentialComponent;
                }
            }
        } catch (ReflectiveOperationException unableToInstantiate) {
            // fall back to a mocked differential component below
        }
        return mockDifferentialComponent(differentialType, elementList);
    }

    private static Object mockDifferentialComponent(Class<?> differentialType, List<ElementDefinition> elementList)
            throws Exception {
        Object mock = Mockito.mock(differentialType);

        Method hasElement = findMethod(differentialType, "hasElement");
        if (hasElement != null) {
            Mockito.when(hasElement.invoke(mock)).thenReturn(!elementList.isEmpty());
        }

        Method getElement = findMethod(differentialType, "getElement");
        if (getElement != null) {
            Mockito.when(getElement.invoke(mock)).thenReturn(elementList);
        }

        return mock;
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static void assertHasElement(Object differentialComponent, boolean expected) throws Exception {
        Method hasElement = findMethod(differentialComponent.getClass(), "hasElement");
        if (hasElement == null) {
            return;
        }
        Object actual = hasElement.invoke(differentialComponent);
        if (actual instanceof Boolean) {
            assertEquals(Boolean.valueOf(expected), actual);
        }
    }

    @SuppressWarnings("unchecked")
    private static ImmutableList<IElementDefinitionAccessor> invokeGetElement(Object accessor) throws Exception {
        Method getElement = StructureDefinitionDifferentialComponentAccessorR5.class.getMethod("getElement");
        Object result = getElement.invoke(accessor);
        assertTrue("getElement() must return an ImmutableList", result instanceof ImmutableList);
        return (ImmutableList<IElementDefinitionAccessor>) result;
    }
}

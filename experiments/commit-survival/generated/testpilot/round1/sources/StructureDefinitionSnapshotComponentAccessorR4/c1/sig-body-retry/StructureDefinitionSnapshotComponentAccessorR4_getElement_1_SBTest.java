// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_SBTest {

    private static final String FIRST_ELEMENT_ID = "element-1";
    private static final String SECOND_ELEMENT_ID = "element-2";

    @Test
    public void testGetElement() throws Exception {
        // given a snapshot component that carries two elements
        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId(FIRST_ELEMENT_ID);
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId(SECOND_ELEMENT_ID);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        final Map<Object, IElementDefinitionAccessor> accessors =
                new IdentityHashMap<Object, IElementDefinitionAccessor>();
        accessors.put(firstElement, firstAccessor);
        accessors.put(secondElement, secondAccessor);
        accessors.put(FIRST_ELEMENT_ID, firstAccessor);
        accessors.put(SECOND_ELEMENT_ID, secondAccessor);

        IAccessorCache cache = newCache(accessors);

        List<Object> elements = new ArrayList<Object>();
        elements.add(firstElement);
        elements.add(secondElement);

        Constructor<?> constructor = findSuitableConstructor();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                instantiate(constructor, cache, elements, true);

        // when
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // then every element is mapped to its own accessor, keeping the original order
        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        // and a snapshot component without elements results in an empty list
        IAccessorCache emptyCache = newCache(accessors);

        StructureDefinitionSnapshotComponentAccessorR4 emptyAccessor =
                instantiate(constructor, emptyCache, Collections.<Object>emptyList(), false);

        ImmutableList<IElementDefinitionAccessor> emptyResult = emptyAccessor.getElement();

        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertEquals(0, emptyResult.size());
    }

    private static IAccessorCache newCache(final Map<Object, IElementDefinitionAccessor> accessors) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(new Answer<Object>() {
                    @Override
                    public Object answer(InvocationOnMock invocation) {
                        Object[] arguments = invocation.getArguments();
                        return arguments.length > 0 ? accessors.get(arguments[0]) : null;
                    }
                });
        return cache;
    }

    /**
     * Picks the constructor that is able to receive the accessor cache, preferring the shortest one.
     */
    private static Constructor<?> findSuitableConstructor() {
        Constructor<?> best = null;
        for (Constructor<?> constructor
                : StructureDefinitionSnapshotComponentAccessorR4.class.getDeclaredConstructors()) {
            if (!usesCache(constructor)) {
                continue;
            }
            if (best == null || constructor.getParameterTypes().length < best.getParameterTypes().length) {
                best = constructor;
            }
        }
        if (best == null) {
            for (Constructor<?> constructor
                    : StructureDefinitionSnapshotComponentAccessorR4.class.getDeclaredConstructors()) {
                if (best == null
                        || constructor.getParameterTypes().length < best.getParameterTypes().length) {
                    best = constructor;
                }
            }
        }
        if (best == null) {
            throw new AssertionError(
                    "No suitable constructor found for StructureDefinitionSnapshotComponentAccessorR4");
        }
        return best;
    }

    private static boolean usesCache(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates the accessor under test, independent of the exact parameter order of its constructor.
     */
    private static StructureDefinitionSnapshotComponentAccessorR4 instantiate(
            Constructor<?> constructor, IAccessorCache cache, List<Object> elements, boolean populated)
            throws Exception {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            Class<?> parameterType = parameterTypes[index];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[index] = cache;
            } else {
                arguments[index] = createComponent(parameterType, elements, populated);
            }
        }
        constructor.setAccessible(true);
        return (StructureDefinitionSnapshotComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static Object createComponent(Class<?> type, List<Object> elements, boolean populated) {
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (Modifier.isFinal(type.getModifiers())) {
            if (List.class.isAssignableFrom(type)) {
                return new ArrayList<Object>(elements);
            }
            if (String.class.equals(type)) {
                return "component";
            }
            return null;
        }
        return Mockito.mock(type, new ComponentAnswer(elements, populated));
    }

    private static Object mockOf(Class<?> type, List<Object> elements, boolean populated) {
        try {
            return Mockito.mock(type, new ComponentAnswer(elements, populated));
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Answers every call of the wrapped snapshot component in a way that keeps the accessor
     * under test working, no matter which concrete component type it expects.
     */
    private static final class ComponentAnswer implements Answer<Object> {

        private final List<Object> elements;
        private final boolean populated;

        private ComponentAnswer(List<Object> elements, boolean populated) {
            this.elements = elements;
            this.populated = populated;
        }

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Class<?> declaringClass = method.getDeclaringClass();
            String methodName = method.getName();

            if (declaringClass == Object.class) {
                if ("hashCode".equals(methodName)) {
                    return Integer.valueOf(System.identityHashCode(invocation.getMock()));
                }
                if ("toString".equals(methodName)) {
                    return "snapshot-component";
                }
                if ("equals".equals(methodName)) {
                    Object[] arguments = invocation.getArguments();
                    return arguments.length > 0 && invocation.getMock().equals(arguments[0]);
                }
                return null;
            }

            Class<?> returnType = method.getReturnType();

            if (boolean.class.equals(returnType)) {
                return Boolean.valueOf(
                        populated && (methodName.startsWith("has") || methodName.startsWith("is")));
            }
            if (returnType.isPrimitive()) {
                return defaultValue(returnType);
            }
            if (void.class.equals(returnType)) {
                return null;
            }
            if (List.class.isAssignableFrom(returnType) || Iterable.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>(elements);
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return Collections.emptyMap();
            }
            if (String.class.equals(returnType)) {
                return "snapshot-component";
            }
            if (BackboneElement.class.isAssignableFrom(returnType)) {
                return mockOf(BackboneElement.class, elements, populated);
            }
            if (StructureDefinition.class.isAssignableFrom(returnType)) {
                return mockOf(StructureDefinition.class, elements, populated);
            }
            if (ElementDefinition.class.isAssignableFrom(returnType)) {
                return elements.isEmpty() ? null : elements.get(0);
            }
            return null;
        }
    }
}

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR4_children_2_SBTest {

    @Test
    public void testChildren() throws Exception {
        // The accessor the cache is expected to hand out for every child.
        final IPropertyAccessor mappedChild = Mockito.mock(IPropertyAccessor.class);

        // A cache that simply resolves every requested accessor to 'mappedChild'.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("hashCode".equals(methodName)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("equals".equals(methodName)) {
                return invocation.getMock() == invocation.getArgument(0);
            }
            if ("toString".equals(methodName)) {
                return "IAccessorCache#mock";
            }
            return mappedChild;
        });

        // Partial mock so that the real children() implementation is executed.
        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // Provide the cache used by getCache().
        Field cacheField = findFieldOfType(BaseAccessorR4.class, IAccessorCache.class);
        if (cacheField != null) {
            cacheField.set(accessor, cache);
        }
        Method getCache = findNoArgMethod(BaseAccessorR4.class, "getCache");
        if (getCache != null && !Modifier.isFinal(getCache.getModifiers())) {
            Object stubbingTarget = Mockito.doReturn(cache).when(accessor);
            getCache.invoke(stubbingTarget);
        }

        // Provide the delegate stored in 'base'.
        Field baseField = findField(BaseAccessorR4.class, "base");
        if (baseField == null) {
            baseField = findDelegateField(BaseAccessorR4.class);
        }
        assertNotNull("BaseAccessorR4 must delegate to a 'base' accessor", baseField);

        Object base = Mockito.mock(baseField.getType());
        baseField.set(accessor, base);

        Method baseChildren = findNoArgMethod(baseField.getType(), "children");
        assertNotNull("The delegate must expose a children() method", baseChildren);

        Collection<Object> delegateChildren = newCollectionFor(baseChildren.getReturnType());
        Object child = mockElementType(baseChildren);
        if (child != null) {
            delegateChildren.add(child);
        }
        if (!Modifier.isFinal(baseChildren.getModifiers())) {
            Object stubbingTarget = Mockito.doReturn(delegateChildren).when(base);
            baseChildren.invoke(stubbingTarget);
        }

        // Exercise the method under test.
        List<?> children = accessor.children();

        assertNotNull("children() must never return null", children);
        assertEquals("every child of the delegate must be exposed",
                delegateChildren.size(), children.size());
        if (!delegateChildren.isEmpty()) {
            assertSame("children must be resolved through the accessor cache",
                    mappedChild, children.get(0));
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }

    private static Field findFieldOfType(Class<?> type, Class<?> wantedType) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (wantedType.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static Field findDelegateField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (findNoArgMethod(field.getType(), "children") != null) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        Deque<Class<?>> queue = new ArrayDeque<>();
        Set<Class<?>> visited = new LinkedHashSet<>();
        if (type != null) {
            queue.add(type);
        }
        while (!queue.isEmpty()) {
            Class<?> current = queue.poll();
            if (current == null || current == Object.class || !visited.add(current)) {
                continue;
            }
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // continue searching in the super types
            }
            for (Class<?> superInterface : current.getInterfaces()) {
                if (superInterface != null) {
                    queue.add(superInterface);
                }
            }
            // Interfaces have no superclass (getSuperclass() returns null) and
            // ArrayDeque does not accept null elements - guard accordingly.
            Class<?> superClass = current.getSuperclass();
            if (superClass != null) {
                queue.add(superClass);
            }
        }
        return null;
    }

    private static Collection<Object> newCollectionFor(Class<?> returnType) {
        if (Set.class.isAssignableFrom(returnType)) {
            return new LinkedHashSet<>();
        }
        return new ArrayList<>();
    }

    private static Object mockElementType(Method childrenMethod) {
        try {
            Type genericReturnType = childrenMethod.getGenericReturnType();
            if (!(genericReturnType instanceof ParameterizedType)) {
                return null;
            }
            Type argument = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
            Class<?> elementType = null;
            if (argument instanceof Class) {
                elementType = (Class<?>) argument;
            } else if (argument instanceof ParameterizedType) {
                Type rawType = ((ParameterizedType) argument).getRawType();
                if (rawType instanceof Class) {
                    elementType = (Class<?>) rawType;
                }
            }
            if (elementType == null || elementType.isPrimitive()
                    || Modifier.isFinal(elementType.getModifiers())) {
                return null;
            }
            return Mockito.mock(elementType);
        } catch (RuntimeException e) {
            return null;
        }
    }
}

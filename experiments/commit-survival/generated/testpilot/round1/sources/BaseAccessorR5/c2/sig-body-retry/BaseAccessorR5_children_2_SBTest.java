// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// de.fhlintstone.accessors.model.BaseAccessorR5
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class BaseAccessorR5_children_2_SBTest {

    @Test
    public void testChildren() throws Exception {
        // ---- collaborators used by BaseAccessorR5#children() ----------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IPropertyAccessor wrapped1 = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor wrapped2 = Mockito.mock(IPropertyAccessor.class);

        // ---- the accessor that is wrapped by the instance under test --------
        Field baseField = findBaseField();
        Class<?> baseType = baseField != null ? baseField.getType() : IPropertyAccessor.class;
        Object base = Mockito.mock(baseType);

        BaseAccessorR5 accessor = newAccessor(cache, base);
        assertNotNull("BaseAccessorR5 could not be created", accessor);

        // make sure both collaborators are wired in, whatever way they are stored
        if (baseField != null) {
            baseField.setAccessible(true);
            baseField.set(accessor, base);
        }
        Field cacheField = findFieldOfType(IAccessorCache.class);
        if (cacheField != null) {
            cacheField.setAccessible(true);
            cacheField.set(accessor, cache);
        }

        // ---- the wrapped accessor hands out the two raw children ------------
        Method children = findMethod(baseType, "children");
        assertNotNull("the wrapped accessor has to provide children()", children);
        children.setAccessible(true);

        // ---- every raw child is mapped through the cache --------------------
        Method getAccessor = findMethod(cacheType(), "getAccessor");
        if (getAccessor == null) {
            getAccessor = findMethod(IAccessorCache.class, "getAccessor");
        }
        if (getAccessor == null) {
            getAccessor = findMethod(Accessor.class, "getAccessor");
        }
        assertNotNull("the cache has to provide getAccessor(...)", getAccessor);
        getAccessor.setAccessible(true);

        // The raw children have to be handed out in the type the implementation
        // expects (e.g. org.hl7.fhir.r5.model.Property) - otherwise the implicit
        // checkcast inside children() fails with a ClassCastException.
        Class<?> childType = resolveChildType(children, getAccessor);
        Object child1 = Mockito.mock(childType);
        Object child2 = Mockito.mock(childType);

        Mockito.doReturn(ImmutableList.of(child1, child2)).when(base);
        children.invoke(base);

        final AtomicInteger calls = new AtomicInteger();
        Mockito.doAnswer(invocation -> {
            for (Object argument : invocation.getArguments()) {
                if (argument == child1) {
                    return wrapped1;
                }
                if (argument == child2) {
                    return wrapped2;
                }
            }
            int index = calls.getAndIncrement();
            return index == 0 ? wrapped1 : wrapped2;
        }).when(cache);
        getAccessor.invoke(cache, argumentsFor(getAccessor, child1));

        // safety net: some implementations ask for all children at once
        Method getAccessors = findMethod(cacheType(), "getAccessors");
        if (getAccessors == null) {
            getAccessors = findMethod(IAccessorCache.class, "getAccessors");
        }
        if (getAccessors != null && allReferenceParameters(getAccessors)) {
            try {
                getAccessors.setAccessible(true);
                Mockito.doReturn(ImmutableList.of(wrapped1, wrapped2)).when(cache);
                getAccessors.invoke(cache, matcherArgumentsFor(getAccessors));
            } catch (RuntimeException ignored) {
                // the single element variant is enough then
            }
        }

        // ---- exercise -------------------------------------------------------
        ImmutableList<IPropertyAccessor> result = accessor.children();

        assertNotNull("children() must not return null", result);
        assertEquals("every child of the wrapped accessor is exposed", 2, result.size());
        assertSame("the first child is mapped through the cache", wrapped1, result.get(0));
        assertSame("the second child is mapped through the cache", wrapped2, result.get(1));
        assertThat(result, Matchers.contains(wrapped1, wrapped2));
    }

    /** The type the cache is exposed as by {@code getCache()}. */
    private static Class<?> cacheType() {
        Method getCache = findMethod(BaseAccessorR5.class, "getCache");
        if (getCache != null && IAccessorCache.class.isAssignableFrom(getCache.getReturnType())) {
            return getCache.getReturnType();
        }
        return IAccessorCache.class;
    }

    /** Creates the accessor under test, injecting the mocks into its constructor. */
    private static BaseAccessorR5 newAccessor(IAccessorCache cache, Object base) {
        for (Constructor<?> constructor : BaseAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else if (parameterTypes[i].isInstance(base)) {
                    arguments[i] = base;
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (BaseAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException ignored) {
                // try the next constructor
            }
        }
        // last resort: an instance that runs the real implementation
        return Mockito.mock(BaseAccessorR5.class, Mockito.CALLS_REAL_METHODS);
    }

    /** The instance field holding the wrapped/base accessor. */
    private static Field findBaseField() {
        for (Class<?> type = BaseAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("base");
                if (!Modifier.isStatic(field.getModifiers())) {
                    return field;
                }
            } catch (NoSuchFieldException ignored) {
                // keep looking in the super classes
            }
        }
        for (Class<?> type = BaseAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || field.getType().isPrimitive()
                        || IAccessorCache.class.isAssignableFrom(field.getType())
                        || field.getType() == String.class) {
                    continue;
                }
                return field;
            }
        }
        return null;
    }

    private static Field findFieldOfType(Class<?> fieldType) {
        for (Class<?> type = BaseAccessorR5.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && fieldType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        List<Method> candidates = new ArrayList<>(Arrays.asList(type.getMethods()));
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            candidates.addAll(Arrays.asList(current.getDeclaredMethods()));
        }
        Method found = null;
        for (Method method : candidates) {
            if (method.getName().equals(name)
                    && (found == null || method.getParameterCount() > found.getParameterCount())) {
                found = method;
            }
        }
        return found;
    }

    /** Builds plausible arguments so the stubbed method can be registered. */
    private static Object[] argumentsFor(Method method, Object accessorArgument) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (Class.class.equals(parameterTypes[i])) {
                arguments[i] = IPropertyAccessor.class;
            } else if (parameterTypes[i].isInstance(accessorArgument)) {
                arguments[i] = accessorArgument;
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    /** Builds "any" arguments so the stubbed method matches every invocation. */
    private static Object[] matcherArgumentsFor(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.any();
        }
        return arguments;
    }

    private static boolean allReferenceParameters(Method method) {
        for (Class<?> parameterType : method.getParameterTypes()) {
            if (parameterType.isPrimitive()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Determines the type the raw children have to be, so that the implicit
     * checkcast performed inside {@code children()} does not fail.
     */
    private static Class<?> resolveChildType(Method childrenMethod, Method getAccessorMethod) {
        Class<?> fromChildren = elementTypeOf(childrenMethod);
        if (fromChildren != null && !Object.class.equals(fromChildren)) {
            return fromChildren;
        }
        if (getAccessorMethod != null) {
            for (Class<?> parameterType : getAccessorMethod.getParameterTypes()) {
                if (!Class.class.equals(parameterType) && !parameterType.isPrimitive()) {
                    return parameterType;
                }
            }
        }
        return IPropertyAccessor.class;
    }

    /** The element type of a generic return type such as {@code List<Property>}. */
    private static Class<?> elementTypeOf(Method method) {
        if (method == null) {
            return null;
        }
        Type returnType = method.getGenericReturnType();
        if (!(returnType instanceof ParameterizedType)) {
            return null;
        }
        for (Type argument : ((ParameterizedType) returnType).getActualTypeArguments()) {
            Class<?> candidate = erase(argument);
            if (candidate != null && !Object.class.equals(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /** Reduces a type to its raw class, following wildcards, arrays and variables. */
    private static Class<?> erase(Type type) {
        int guard = 0;
        while (type != null && guard++ < 16) {
            if (type instanceof Class) {
                return (Class<?>) type;
            } else if (type instanceof ParameterizedType) {
                type = ((ParameterizedType) type).getRawType();
            } else if (type instanceof WildcardType) {
                WildcardType wildcard = (WildcardType) type;
                Type[] lower = wildcard.getLowerBounds();
                Type[] upper = wildcard.getUpperBounds();
                if (lower.length > 0) {
                    type = lower[0];
                } else if (upper.length > 0) {
                    type = upper[0];
                } else {
                    return null;
                }
            } else if (type instanceof GenericArrayType) {
                type = ((GenericArrayType) type).getGenericComponentType();
            } else if (type instanceof TypeVariable) {
                Type[] bounds = ((TypeVariable<?>) type).getBounds();
                type = bounds.length > 0 ? bounds[0] : null;
            } else {
                return null;
            }
        }
        return null;
    }
}

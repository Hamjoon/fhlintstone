// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests de.fhlintstone.accessors.model.ResourceAccessorR5#getId().
 */
public class ResourceAccessorR5_getId_1_SBTest {

    private static final String RESOURCE_ID = "123";

    /** Marker for "this parameter cannot be filled". */
    private static final Object NO_ARGUMENT = new Object();

    @Test
    public void testGetId() throws Exception {
        // the wrapped resource has an id -> the id is wrapped into an Optional
        Optional<String> id = getIdOf(newResourceAccessor(true, RESOURCE_ID));
        assertTrue("getId() has to return an Optional", id.isPresent());
        assertThat(id, is(Optional.of(RESOURCE_ID)));

        // the wrapped resource has no id -> an empty Optional is returned
        Optional<String> emptyId = getIdOf(newResourceAccessor(false, null));
        assertThat(emptyId, is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static Optional<String> getIdOf(Object accessor) throws Exception {
        Method getId = ResourceAccessorR5.class.getMethod("getId");
        try {
            return (Optional<String>) getId.invoke(accessor);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }

    /**
     * Creates a ResourceAccessorR5 which wraps a stubbed resource answering
     * the given values for hasId()/getId().
     */
    private static Object newResourceAccessor(boolean hasId, String id) throws Exception {
        Field resourceField = findResourceField();
        assertNotNull("no 'resource' field found in ResourceAccessorR5", resourceField);
        resourceField.setAccessible(true);

        Object resource = Mockito.mock(resourceField.getType(), new ResourceStub(hasId, id));
        Object accessor = createAccessor(resourceField.getType(), resource);

        if (resourceField.get(accessor) == null) {
            resourceField.set(accessor, resource);
        }
        return accessor;
    }

    private static Object createAccessor(Class<?> resourceType, Object resource) throws Exception {
        Constructor<?>[] constructors = ResourceAccessorR5.class.getDeclaredConstructors();
        List<String> problems = new ArrayList<String>();

        // constructors accepting the resource are preferred
        for (boolean requireResource : new boolean[]{true, false}) {
            for (Constructor<?> constructor : constructors) {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = !requireResource || acceptsResource(parameterTypes, resourceType);

                for (int i = 0; usable && i < parameterTypes.length; i++) {
                    Object argument = argumentFor(parameterTypes[i], resourceType, resource);
                    if (argument == NO_ARGUMENT) {
                        usable = false;
                        break;
                    }
                    arguments[i] = argument;
                }
                if (!usable) {
                    continue;
                }
                try {
                    return constructor.newInstance(arguments);
                } catch (ReflectiveOperationException e) {
                    problems.add(constructor + " -> " + e);
                }
            }
        }
        throw new AssertionError("Could not instantiate " + ResourceAccessorR5.class.getName() + ": " + problems);
    }

    private static boolean acceptsResource(Class<?>[] parameterTypes, Class<?> resourceType) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isAssignableFrom(resourceType)) {
                return true;
            }
        }
        return false;
    }

    private static Object argumentFor(Class<?> parameterType, Class<?> resourceType, Object resource) {
        if (parameterType.isInstance(resource)) {
            return resource;
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (List.class.isAssignableFrom(parameterType)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(parameterType)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(parameterType)) {
            return new HashMap<Object, Object>();
        }
        if (!Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType);
            } catch (RuntimeException e) {
                return NO_ARGUMENT;
            }
        }
        return NO_ARGUMENT;
    }

    private static Field findResourceField() {
        Field fallback = null;
        for (Class<?> current = ResourceAccessorR5.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if ("resource".equalsIgnoreCase(field.getName())) {
                    return field;
                }
                if (fallback == null
                        && !IAccessorCache.class.isAssignableFrom(field.getType())
                        && !field.getType().getName().startsWith("java.")) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    /** Stub answering hasId()/getId() on the mocked resource. */
    private static final class ResourceStub implements Answer<Object> {

        private final boolean hasId;
        private final String id;

        private ResourceStub(boolean hasId, String id) {
            this.hasId = hasId;
            this.id = id;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            String methodName = invocation.getMethod().getName();
            if ("hasId".equals(methodName)) {
                return Boolean.valueOf(hasId);
            }
            if ("getId".equals(methodName)) {
                return id;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }
}

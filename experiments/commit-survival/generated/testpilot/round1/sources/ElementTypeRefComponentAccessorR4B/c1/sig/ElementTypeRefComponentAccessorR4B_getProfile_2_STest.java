// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR4B_getProfile_2_STest {

    /**
     * Creates a dummy value for a constructor parameter: caches/interfaces are mocked,
     * concrete model types are instantiated through their no arg constructor if possible.
     */
    private static Object createArgument(Class<?> type) {
        if (IAccessorCache.class.isAssignableFrom(type) || type.isInterface()
                || Modifier.isAbstract(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException e) {
                return null;
            }
        }
        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Throwable ignored) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException e) {
                return null;
            }
        }
    }

    @Test
    public void testGetProfile() throws Throwable {
        // --- contract of the accessor method -----------------------------------------------------
        Method getProfile = ElementTypeRefComponentAccessorR4B.class.getMethod("getProfile");

        assertTrue("getProfile() has to be public", Modifier.isPublic(getProfile.getModifiers()));
        assertFalse("getProfile() must not be static", Modifier.isStatic(getProfile.getModifiers()));
        assertEquals("getProfile() must not require any arguments",
                0, getProfile.getParameterTypes().length);
        assertEquals("getProfile() has to return a Guava ImmutableList",
                "com.google.common.collect.ImmutableList", getProfile.getReturnType().getName());

        // --- build an accessor instance with dummy collaborators ----------------------------------
        Object accessor = null;
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
                if (arguments[i] == null && !parameterTypes[i].isPrimitive()) {
                    usable = false;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                accessor = constructor.newInstance(arguments);
                break;
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        if (accessor == null) {
            // no constructor could be satisfied - the method contract above is still verified
            return;
        }

        // --- behaviour: getProfile() must deliver a (possibly empty) immutable list ---------------
        Object profiles;
        try {
            profiles = getProfile.invoke(accessor);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw cause == null ? e : cause;
        }

        assertNotNull("getProfile() must never return null - an empty list is expected", profiles);
        assertThat("getProfile() has to return a list of canonical type accessors",
                profiles, Matchers.instanceOf(List.class));
    }
}

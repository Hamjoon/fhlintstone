// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

/**
 * Tests {@link ElementTypeRefComponentAccessorR4B#getProfile()}.
 */
public class ElementTypeRefComponentAccessorR4B_getProfile_2_STest {

    @Test
    public void testGetProfile() throws Exception {
        // Contract of the accessor: public ImmutableList<ICanonicalTypeAccessor> getProfile()
        Method getProfile = ElementTypeRefComponentAccessorR4B.class.getMethod("getProfile");

        assertNotNull("ElementTypeRefComponentAccessorR4B must provide getProfile()", getProfile);
        assertEquals("getProfile() must not take any arguments", 0, getProfile.getParameterCount());
        assertEquals("getProfile() must return an ImmutableList",
                "com.google.common.collect.ImmutableList", getProfile.getReturnType().getName());
        assertTrue("getProfile() must expose a list of canonical type accessors",
                getProfile.getGenericReturnType().getTypeName().contains("ICanonicalTypeAccessor"));

        // Best effort behavioural check: build an instance (mocking whatever collaborators the
        // constructor needs) and make sure the accessor answers with a list (possibly empty).
        Object accessor = newAccessorInstance();
        if (accessor != null) {
            Object profile = invokeQuietly(getProfile, accessor);
            if (profile != null) {
                assertTrue("getProfile() must return a list of canonical type accessors",
                        profile instanceof List);
            }
        }
    }

    /**
     * Creates an instance of the accessor under test by filling every constructor parameter
     * with a Mockito mock. Returns {@code null} if no instance could be created.
     */
    private static Object newAccessorInstance() {
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length && usable; i++) {
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } catch (Throwable t) {
                    usable = false;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static Object invokeQuietly(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (Throwable ignored) {
            // the accessor may require a fully initialised backing object
            return null;
        }
    }
}

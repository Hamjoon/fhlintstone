// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR4_getProfile_2_STest {

    /**
     * Builds the accessor without referring to the concrete wrapped component type
     * by name (that type is not visible from this test's compilation unit). The
     * component is created reflectively from the accessor's constructor signature.
     */
    private ElementTypeRefComponentAccessorR4 createAccessor() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?>[] candidates =
                ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors();

        for (Constructor<?> candidate : candidates) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean feasible = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else {
                    arguments[i] = newComponent(parameterTypes[i]);
                    if (arguments[i] == null) {
                        feasible = false;
                        break;
                    }
                }
            }

            if (!feasible) {
                continue;
            }

            try {
                candidate.setAccessible(true);
                return (ElementTypeRefComponentAccessorR4) candidate.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        throw new IllegalStateException(
                "Could not instantiate ElementTypeRefComponentAccessorR4 for this test.");
    }

    /**
     * Creates an "empty" instance of the wrapped component: a mock whenever possible
     * (mocks return empty collections by default), otherwise a freshly constructed
     * instance via its no-arg constructor.
     */
    private static Object newComponent(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            // e.g. final class / not mockable - fall back to a real instance
        }
        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Test
    public void testGetProfile() throws Exception {
        // The accessor is bound to an accessor cache and to the wrapped component.
        ElementTypeRefComponentAccessorR4 accessor = createAccessor();

        // Calling getProfile() must never blow up, even if the wrapped component
        // carries no profile information at all.
        assertNotNull("getProfile() must return a list", accessor.getProfile());

        // A component without any profile entries yields an empty (immutable) list.
        assertThat(accessor.getProfile(), Matchers.not(Matchers.nullValue()));
        assertThat(accessor.getProfile(), Matchers.empty());

        // Repeated calls are stable/idempotent - the accessor does not consume state.
        assertThat(accessor.getProfile(), Matchers.is(accessor.getProfile()));
    }
}

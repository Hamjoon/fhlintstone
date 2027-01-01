// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getName()
public class ValueSetAccessorR5_getName_1_STest {

    /**
     * Builds the accessor under test.
     *
     * The accessor is driven by the shared accessor cache, so a stubbed cache is used
     * instead of a real (resource backed) one. The constructor additionally requires the
     * underlying resource, therefore a second (model) argument is created reflectively so
     * that this test does not depend on the concrete model type at compile time.
     */
    private static ValueSetAccessorR5 createAccessor() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_DEEP_STUBS);

        Constructor<?> twoArgCtor = null;
        Constructor<?> oneArgCtor = null;
        for (Constructor<?> candidate : ValueSetAccessorR5.class.getConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 2 && params[0] == IAccessorCache.class) {
                twoArgCtor = candidate;
                break;
            }
            if (params.length == 1 && params[0] == IAccessorCache.class) {
                oneArgCtor = candidate;
            }
        }

        if (twoArgCtor != null) {
            Object resource = createResourceInstance(twoArgCtor.getParameterTypes()[1]);
            return (ValueSetAccessorR5) twoArgCtor.newInstance(cache, resource);
        }

        if (oneArgCtor != null) {
            return (ValueSetAccessorR5) oneArgCtor.newInstance(cache);
        }

        throw new IllegalStateException("No usable ValueSetAccessorR5 constructor found");
    }

    /**
     * Creates an (empty) instance of the given model type - preferably a real one, falling
     * back to a deep stubbed mock if the type cannot simply be instantiated.
     */
    private static Object createResourceInstance(Class<?> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Throwable ignored) {
            // fall through to the mock based variant
        }
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable ignored) {
            // nothing else we can do here
        }
        return null;
    }

    @Test
    public void testGetName() throws Exception {
        ValueSetAccessorR5 accessor = createAccessor();

        // getName() must never return null - it always delivers an Optional.
        Optional<String> name = accessor.getName();
        assertThat("getName() must always return an Optional", name, Matchers.notNullValue());

        // Calling it twice must deliver a stable result (no side effects / caching issues).
        Optional<String> nameAgain = accessor.getName();
        assertThat("repeated calls must return the same result", nameAgain, Matchers.equalTo(name));

        // If a name is delivered, it must be a usable (non null) String.
        if (name.isPresent()) {
            assertThat("delivered name must not be null", name.get(), Matchers.notNullValue());
        } else {
            // Without any cached resource data no name can be resolved.
            assertThat(name, Matchers.equalTo(Optional.empty()));
        }
    }
}

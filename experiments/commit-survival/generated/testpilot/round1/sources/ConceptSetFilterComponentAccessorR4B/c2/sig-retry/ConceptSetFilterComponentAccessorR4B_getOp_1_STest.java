// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<FilterOperator> getOp()
//
// NOTE: the previous version of this test imported
//       "org.hl7.fhir.r4b.model.ConceptSet.ConceptSetFilterComponent",
//       which is not a resolvable type (that nested class does not exist),
//       therefore the whole test failed to compile.
//       The model type is now obtained from the accessor's own constructor
//       signature, so the test no longer depends on a (wrong) nested type name.
public class ConceptSetFilterComponentAccessorR4B_getOp_1_STest {

    @Test
    public void testGetOp() throws Exception {
        // a filter component without any operator set
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(cache);

        // sanity check: the accessor could be built at all
        assertNotNull("the accessor could not be instantiated", accessor);

        Optional<?> op = accessor.getOp();

        // the accessor must always deliver an Optional (never null) ...
        assertNotNull("getOp() must never return null", op);

        // ... and it must be empty as long as no operator is set on the component
        assertThat("getOp() must be empty if no operator is set",
                op.isPresent(), Matchers.is(false));

        // the result must be stable for repeated calls
        assertThat("getOp() must return a consistent result",
                accessor.getOp().isPresent(), Matchers.is(false));
    }

    /**
     * Creates the accessor together with a freshly instantiated (i.e. completely empty)
     * model object - no operator is set on it.
     */
    private static ConceptSetFilterComponentAccessorR4B newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> constructor = findSuitableConstructor();
        assertNotNull("no suitable constructor found on the accessor", constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                arguments[i] = newEmptyModel(parameterTypes[i]);
            }
        }

        try {
            constructor.setAccessible(true);
        } catch (RuntimeException ignored) {
            // not critical - the constructor is normally public anyway
        }
        return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(arguments);
    }

    private static Constructor<?> findSuitableConstructor() {
        Constructor<?>[] constructors = ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors();
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : constructors) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[1])) {
                return candidate;
            }
            if (fallback == null && parameters.length > 0) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    private static Object newEmptyModel(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // ignore
            }
            return constructor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            // fall back to a mock if the model type cannot be instantiated directly
            return Mockito.mock(type);
        }
    }
}

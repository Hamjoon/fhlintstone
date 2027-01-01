// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Supplier;

// usage #1
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         ...
// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_SUTest {

    @Test
    public void testGetValue() throws Exception {
        final String canonicalUrl = "http://example.org/fhir/StructureDefinition/specialized-patient";

        // The accessor requires an IAccessorCache and a populated canonical type - not a plain String.
        final IAccessorCache cache = newCache();
        final Object canonicalType = newPopulatedCanonicalType(canonicalUrl);

        final CanonicalTypeAccessorR4B accessor = newAccessor(cache, canonicalType);
        assertNotNull("The accessor must not be null", accessor);

        final Optional<String> value = accessor.getValue();

        // getValue() must never return a null reference, but an (possibly empty) Optional
        assertNotNull("getValue() must return an Optional, never null", value);

        // For a populated canonical type the wrapped value is returned
        assertTrue("getValue() must report a value for a populated canonical type", value.isPresent());
        assertThat(value.get(), Matchers.is(canonicalUrl));

        // Repeated calls must deliver a stable result
        assertThat(accessor.getValue(), Matchers.is(value));
        assertThat(accessor.getValue().get(), Matchers.is(canonicalUrl));
    }

    /**
     * Builds the accessor via its real constructor {@code (IAccessorCache, <CanonicalType>)} so that the
     * test does not depend on the concrete FHIR model package of the canonical type.
     */
    private static CanonicalTypeAccessorR4B newAccessor(final IAccessorCache cache, final Object canonicalType)
            throws Exception {
        final Class<?> canonicalTypeClass = canonicalType.getClass();
        final Constructor<CanonicalTypeAccessorR4B> constructor =
                CanonicalTypeAccessorR4B.class.getDeclaredConstructor(IAccessorCache.class, canonicalTypeClass);
        constructor.setAccessible(true);
        return constructor.newInstance(cache, canonicalType);
    }

    /**
     * Creates an instance of the canonical type expected by the accessor and fills it with the given URL.
     */
    private static Object newPopulatedCanonicalType(final String value) throws Exception {
        final Class<?> canonicalTypeClass = findCanonicalTypeClass();

        final Constructor<?> constructor = canonicalTypeClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        final Object canonicalType = constructor.newInstance();

        final Method setter = findValueSetter(canonicalTypeClass);
        setter.invoke(canonicalType, value);

        return canonicalType;
    }

    private static Class<?> findCanonicalTypeClass() {
        for (final Constructor<?> constructor : CanonicalTypeAccessorR4B.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (!IAccessorCache.class.equals(parameterType)
                        && !parameterType.isPrimitive()
                        && !parameterType.getName().startsWith("java.")) {
                    return parameterType;
                }
            }
        }
        throw new IllegalStateException("Unable to determine the canonical type accepted by "
                + CanonicalTypeAccessorR4B.class.getName());
    }

    private static Method findValueSetter(final Class<?> canonicalTypeClass) {
        for (final Method method : canonicalTypeClass.getMethods()) {
            if ("setValue".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(String.class)) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new IllegalStateException("Unable to determine a value setter of " + canonicalTypeClass.getName());
    }

    /**
     * A cache mock that behaves like a pass-through cache: supplied computations are executed and
     * optional results default to {@link Optional#empty()} instead of {@code null}.
     */
    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class, invocation -> {
            final Method method = invocation.getMethod();

            if (Object.class.equals(method.getDeclaringClass())) {
                switch (method.getName()) {
                    case "hashCode":
                        return System.identityHashCode(invocation.getMock());
                    case "equals": {
                        final Object[] arguments = invocation.getArguments();
                        return arguments.length == 1 && invocation.getMock() == arguments[0];
                    }
                    case "toString":
                        return "IAccessorCache (mock)";
                    default:
                        return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            }

            for (final Object argument : invocation.getArguments()) {
                if (argument instanceof Supplier) {
                    return ((Supplier<?>) argument).get();
                }
            }

            if (Optional.class.equals(method.getReturnType())) {
                return Optional.empty();
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }
}

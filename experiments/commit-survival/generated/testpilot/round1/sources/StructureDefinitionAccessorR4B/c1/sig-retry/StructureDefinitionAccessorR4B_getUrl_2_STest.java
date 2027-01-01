package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class StructureDefinitionAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/patient";

        StructureDefinition resource = new StructureDefinition();
        resource.setUrl(expectedUrl);

        StructureDefinitionAccessorR4B accessor = newAccessor(resource);

        Optional<String> actualUrl = accessor.getUrl();

        assertTrue("getUrl() must return a present value when the resource defines a url",
                actualUrl.isPresent());
        assertThat(actualUrl, Matchers.equalTo(Optional.of(expectedUrl)));
        assertEquals(expectedUrl, actualUrl.get());
    }

    /**
     * Builds the accessor using the (IAccessorCache, StructureDefinition) constructor.
     * The cache instance is created reflectively so that the test does not depend on
     * the concrete cache implementation / its package.
     */
    private static StructureDefinitionAccessorR4B newAccessor(final StructureDefinition resource) {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && StructureDefinition.class.equals(parameterTypes[1])) {
                Object cache = createCache(parameterTypes[0]);
                try {
                    return (StructureDefinitionAccessorR4B) constructor.newInstance(cache, resource);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Unable to create StructureDefinitionAccessorR4B", e);
                }
            }
        }
        throw new IllegalStateException("No (IAccessorCache, StructureDefinition) constructor found");
    }

    private static Object createCache(final Class<?> cacheType) {
        if (cacheType.isInterface()) {
            return Proxy.newProxyInstance(cacheType.getClassLoader(), new Class<?>[] { cacheType },
                    (proxy, method, args) -> defaultValue(method.getReturnType()));
        }
        try {
            return cacheType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == null || !type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (char.class.equals(type)) {
            return (char) 0;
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
}

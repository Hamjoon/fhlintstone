// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ExtensionAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.AccessorCacheR5
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR5_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        // The cache under test is created reflectively, so that the test also works
        // when the default constructor of the cache is not publicly accessible.
        final Constructor<AccessorCacheR5> constructor = AccessorCacheR5.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        final AccessorCacheR5 cache = constructor.newInstance();

        final var cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must deliver a cache loader.", cacheLoader);

        // every supported model type has to be mapped onto its dedicated accessor
        // Property does not necessarily offer a constructor without parameters,
        // therefore the key is created reflectively.
        assertThat(cacheLoader.load(newModelInstance(Property.class)),
                Matchers.instanceOf(PropertyAccessorR5.class));
        assertThat(cacheLoader.load(new CodeSystem()), Matchers.instanceOf(CodeSystemAccessorR5.class));
        assertThat(cacheLoader.load(new StructureDefinition()),
                Matchers.instanceOf(StructureDefinitionAccessorR5.class));
        assertThat(cacheLoader.load(new ValueSet()), Matchers.instanceOf(ValueSetAccessorR5.class));
        assertThat(cacheLoader.load(new ElementDefinition()),
                Matchers.instanceOf(ElementDefinitionAccessorR5.class));
        assertThat(cacheLoader.load(new Extension()), Matchers.instanceOf(ExtensionAccessorR5.class));
        // Element is abstract, therefore an anonymous subclass is used as the key.
        assertThat(cacheLoader.load(new Element() { }), Matchers.instanceOf(ElementAccessorR5.class));

        // keys that are not part of the model must be rejected
        try {
            cacheLoader.load(new Object());
            fail("Loading an unsupported key type must be rejected.");
        } catch (final Exception exception) {
            assertNotNull("The unsupported key type must be reported with an exception.", exception);
        }
    }

    /**
     * Creates an instance of the given model type. The constructors are tried starting with the
     * one without parameters, so that the test also works for model types that do not offer a
     * constructor without parameters.
     *
     * @param type the type of the model object that should be created
     * @return a new instance of the given type
     * @throws Exception if no instance could be created
     */
    private static Object newModelInstance(final Class<?> type) throws Exception {
        final Constructor<?>[] constructors = type.getDeclaredConstructors();
        Exception lastFailure = null;
        for (final boolean preferParameterless : new boolean[] {Boolean.TRUE, Boolean.FALSE}) {
            for (final Constructor<?> candidate : constructors) {
                if (preferParameterless != (candidate.getParameterCount() == 0)) {
                    continue;
                }
                try {
                    candidate.setAccessible(true);
                    return candidate.newInstance(defaultValues(candidate.getParameterTypes()));
                } catch (final Exception failure) {
                    lastFailure = failure;
                }
            }
        }
        throw new IllegalStateException("Unable to create an instance of " + type.getName(), lastFailure);
    }

    /**
     * Creates the default values for the given parameter types.
     *
     * @param parameterTypes the types of the constructor parameters
     * @return an array with the default values
     */
    private static Object[] defaultValues(final Class<?>[] parameterTypes) {
        final Object[] values = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            values[i] = defaultValue(parameterTypes[i]);
        }
        return values;
    }

    /**
     * Delivers the default value for the given type.
     *
     * @param type the type of the value
     * @return the default value, {@code null} for all reference types
     */
    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}

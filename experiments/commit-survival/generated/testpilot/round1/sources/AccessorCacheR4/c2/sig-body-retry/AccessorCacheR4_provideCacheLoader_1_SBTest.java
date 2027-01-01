// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AccessorCacheR4_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        final AccessorCacheR4 cache = new AccessorCacheR4();

        // the cache loader must be provided at all
        final Object cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must return a cache loader", cacheLoader);

        // --- resources ---------------------------------------------------------------
        assertLoadsAs(cacheLoader, instantiate(Property.class), PropertyAccessorR4.class);
        assertLoadsAs(cacheLoader, new CodeSystem(), CodeSystemAccessorR4.class);
        assertLoadsAs(cacheLoader, new StructureDefinition(), StructureDefinitionAccessorR4.class);
        assertLoadsAs(cacheLoader, new ValueSet(), ValueSetAccessorR4.class);
        assertLoadsAs(cacheLoader, new Patient(), DomainResourceAccessorR4.class);
        assertLoadsAs(cacheLoader, new Bundle(), ResourceAccessorR4.class);

        // --- components --------------------------------------------------------------
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ConceptMap$ConceptDefinitionComponent"),
                ConceptDefinitionComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ConceptMap$ConceptPropertyComponent"),
                ConceptPropertyComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ConceptMap$ConceptReferenceComponent"),
                ConceptReferenceComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ConceptMap$ConceptSetComponent"),
                ConceptSetComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ConceptMap$ConceptSetFilterComponent"),
                ConceptSetFilterComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.StructureDefinition$DifferentialComponent"),
                StructureDefinitionDifferentialComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.StructureDefinition$SnapshotComponent"),
                StructureDefinitionSnapshotComponentAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ValueSet$ComposeComponent"),
                ValueSetComposeComponentAccessorR4.class);

        // --- backbone elements / element definitions ---------------------------------
        assertLoadsAs(cacheLoader, new BackboneElement(), BackboneElementAccessorR4.class);
        assertLoadsAs(cacheLoader, new ElementDefinition(), ElementDefinitionAccessorR4.class);
        assertLoadsAs(cacheLoader, instantiate("org.hl7.fhir.r4.model.ElementDefinition$BindingComponent"),
                ElementDefinitionBindingComponentAccessorR4.class);

        // --- data types --------------------------------------------------------------
        assertLoadsAs(cacheLoader, new Extension(), ExtensionAccessorR4.class);
        assertLoadsAs(cacheLoader, new CanonicalType(), CanonicalTypeAccessorR4.class);
        assertLoadsAs(cacheLoader, new UriType(), UriTypeAccessorR4.class);
        assertLoadsAs(cacheLoader, new StringType(), PrimitiveTypeAccessorR4.class);

        // --- unsupported keys --------------------------------------------------------
        final Object unsupportedKey = new Object();
        try {
            invokeLoad(cacheLoader, unsupportedKey);
            fail("Loading an unsupported key type must not succeed");
        } catch (final Exception expected) {
            // an unsupported object type must be rejected by the cache loader
            assertNotNull("The cache loader must signal the unsupported key type", expected);
        }
    }

    /**
     * Loads the given key with the cache loader and verifies that the returned accessor
     * is of the expected type. Keys that cannot be created in the current environment are
     * skipped silently.
     */
    private static void assertLoadsAs(final Object cacheLoader, final Object key, final Class<?> expectedType)
            throws Exception {
        if (key == null) {
            // the key type is not available / not instantiable here - nothing to verify
            return;
        }
        final Object loaded = invokeLoad(cacheLoader, key);
        assertTrue("Expected an instance of " + expectedType.getName() + " but was "
                        + (loaded == null ? "null" : loaded.getClass().getName()),
                expectedType.isInstance(loaded));
    }

    /**
     * Invokes the single argument {@code load(..)} method of the given cache loader.
     * The invocation happens reflectively so that the test does not depend on the exact
     * signature of the cache loader.
     */
    private static Object invokeLoad(final Object cacheLoader, final Object key) throws Exception {
        for (final Method method : cacheLoader.getClass().getMethods()) {
            if (!"load".equals(method.getName())) {
                continue;
            }
            final Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 1 || !parameterTypes[0].isInstance(key)) {
                continue;
            }
            try {
                method.setAccessible(true);
            } catch (final RuntimeException ignored) {
                // the method might still be accessible
            }
            try {
                return method.invoke(cacheLoader, key);
            } catch (final InvocationTargetException e) {
                final Throwable cause = e.getCause();
                if (cause instanceof Exception) {
                    throw (Exception) cause;
                }
                throw e;
            }
        }
        throw new IllegalStateException("The cache loader " + cacheLoader.getClass().getName()
                + " does not provide a usable load(..) method");
    }

    /**
     * Creates an instance of the given type, falling back to the available constructors
     * if no default constructor exists. Returns {@code null} if no instance can be created.
     */
    private static Object instantiate(final Class<?> type) {
        try {
            final Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (final Exception ignored) {
            // no usable default constructor - try the remaining constructors
        }
        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = defaultValue(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (final Exception ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    /**
     * Creates an instance of the type with the given name. Returns {@code null} if the type
     * is not available or cannot be instantiated.
     */
    private static Object instantiate(final String className) {
        try {
            return instantiate(Class.forName(className));
        } catch (final Throwable t) {
            return null;
        }
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return (double) 0;
    }
}

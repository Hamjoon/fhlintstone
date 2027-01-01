package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ValueSetAccessorR4B}.
 *
 * The tests verify the behaviour of the optional‑returning accessor methods
 * (name, url, description, compose) under both “present” and “absent” conditions.
 *
 * A tiny in‑memory {@link IAccessorCache} implementation is used so that we can
 * supply a deterministic {@link IValueSetComposeComponentAccessor} without resorting
 * to mocking frameworks (as required by the task description).
 */
public class ValueSetAccessorR4BTest {

    /** Simple {@link IAccessorCache} that returns a pre‑configured accessor for a given model object. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Object modelObject;
        private final IAccessor accessor;

        SimpleAccessorCache(Object modelObject, IAccessor accessor) {
            this.modelObject = modelObject;
            this.accessor = accessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (this.modelObject == modelObject && accessorType.isInstance(accessor)) {
                return (T) accessor;
            }
            return null;
        }
    }

    /** Proxy based dummy implementation of {@link IValueSetComposeComponentAccessor}. */
    private static IValueSetComposeComponentAccessor createDummyComposeAccessor() {
        InvocationHandler handler = (proxy, method, args) -> {
            // Return sensible defaults for primitive return types; otherwise null.
            Class<?> returnType = method.getReturnType();
            if (returnType.equals(boolean.class)) {
                return false;
            } else if (returnType.equals(int.class) || returnType.equals(long.class) ||
                       returnType.equals(short.class) || returnType.equals(byte.class) ||
                       returnType.equals(float.class) || returnType.equals(double.class)) {
                return 0;
            }
            return null; // for Object return types we do not need any behaviour in the tests.
        };

        return (IValueSetComposeComponentAccessor) Proxy.newProxyInstance(
                IValueSetComposeComponentAccessor.class.getClassLoader(),
                new Class[]{IValueSetComposeComponentAccessor.class},
                handler);
    }

    private ValueSet valueSetWithAllFields;
    private ValueSet valueSetWithoutFields;

    @Before
    public void setUp() {
        // ValueSet where name, url and description are set.
        valueSetWithAllFields = new ValueSet();
        valueSetWithAllFields.setName("TestValueSet");
        valueSetWithAllFields.setUrl("http://example.org/fhir/ValueSet/Test");
        valueSetWithAllFields.setDescription("A test ValueSet used for unit testing.");

        // ValueSet where none of the optional fields are set.
        valueSetWithoutFields = new ValueSet();
    }

    @Test
    public void testGetName_present() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithAllFields);

        Optional<String> nameOpt = accessor.getName();
        assertTrue("Name should be present", nameOpt.isPresent());
        assertEquals("TestValueSet", nameOpt.get());
    }

    @Test
    public void testGetName_absent() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithoutFields);

        Optional<String> nameOpt = accessor.getName();
        assertFalse("Name should be absent", nameOpt.isPresent());
    }

    @Test
    public void testGetUrl_present() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithAllFields);

        Optional<String> urlOpt = accessor.getUrl();
        assertTrue("URL should be present", urlOpt.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/Test", urlOpt.get());
    }

    @Test
    public void testGetUrl_absent() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithoutFields);

        Optional<String> urlOpt = accessor.getUrl();
        assertFalse("URL should be absent", urlOpt.isPresent());
    }

    @Test
    public void testGetDescription_present() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithAllFields);

        Optional<String> descOpt = accessor.getDescription();
        assertTrue("Description should be present", descOpt.isPresent());
        assertEquals("A test ValueSet used for unit testing.", descOpt.get());
    }

    @Test
    public void testGetDescription_absent() {
        IAccessorCache dummyCache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(dummyCache, valueSetWithoutFields);

        Optional<String> descOpt = accessor.getDescription();
        assertFalse("Description should be absent", descOpt.isPresent());
    }

    @Test
    public void testGetCompose_present() {
        // Prepare a compose component on the ValueSet.
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        valueSetWithAllFields.setCompose(compose);

        // Create a dummy accessor that will be returned by our cache.
        IValueSetComposeComponentAccessor dummyComposeAccessor = createDummyComposeAccessor();

        // Cache is configured to return the dummy accessor for the exact compose instance.
        IAccessorCache cache = new SimpleAccessorCache(compose, dummyComposeAccessor);

        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSetWithAllFields);

        Optional<IValueSetComposeComponentAccessor> composeOpt = accessor.getCompose();
        assertTrue("Compose accessor should be present", composeOpt.isPresent());
        assertSame("Returned accessor should be the one supplied by the cache",
                dummyComposeAccessor, composeOpt.get());
    }

    @Test
    public void testGetCompose_absent() {
        // No compose component is set on the ValueSet.
        IAccessorCache cache = new SimpleAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSetWithoutFields);

        Optional<IValueSetComposeComponentAccessor> composeOpt = accessor.getCompose();
        assertFalse("Compose accessor should be absent when ValueSet has no compose element", composeOpt.isPresent());
    }
}

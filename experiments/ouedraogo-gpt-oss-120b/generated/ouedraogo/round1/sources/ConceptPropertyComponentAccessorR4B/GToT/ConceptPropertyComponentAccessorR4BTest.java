package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptPropertyComponentAccessorR4BTest {

    /** ------------------------------------------------------------
     *  Helper classes used only inside the test suite
     *  ----------------------------------------------------------- */

    /**
     * Very small {@link ITypeAccessor} implementation.
     * All methods return harmless defaults because the test never
     * invokes them – we only need an instance to prove that the cache
     * returns the expected object.
     */
    private static class DummyTypeAccessor implements ITypeAccessor {

        @Override
        public com.google.common.collect.ImmutableList<IPropertyAccessor> children() {
            // No child elements for the dummy accessor
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }
    }

    /**
     * Simple {@link IAccessorCache} implementation that records the
     * arguments it receives.  It always returns the {@link DummyTypeAccessor}
     * for {@code getAccessor(Object, Class)} calls.
     */
    private static class RecordingCache implements IAccessorCache {

        Object lastModelObject;
        Class<?> lastClass;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastClass = accessorType;
            // The dummy accessor implements ITypeAccessor, which is compatible
            // with the requested type when the test asks for ITypeAccessor.
            return (T) new DummyTypeAccessor();
        }
    }

    /** ------------------------------------------------------------
     *  Public method list extracted from ConceptPropertyComponentAccessorR4B
     *  -----------------------------------------------------------
     *
     *  1. public ConceptPropertyComponentAccessorR4B(IAccessorCache cache,
     *                                               ConceptPropertyComponent property)
     *
     *  2. public java.util.Optional<String> getCode()
     *
     *  3. public java.util.Optional<ITypeAccessor> getValue()
     */

    /** ------------------------------------------------------------
     *  1. Constructor – normal usage
     *  ----------------------------------------------------------- */
    @Test
    public void constructor_shouldCreateInstance_whenValidArguments() {
        RecordingCache cache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        assertNotNull(accessor);
    }

    /** ------------------------------------------------------------
     *  2. getCode – code present
     *  ----------------------------------------------------------- */
    @Test
    public void getCode_shouldReturnPresentOptional_whenCodeIsSet() {
        RecordingCache cache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");               // set a code value

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        Optional<String> result = accessor.getCode();

        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    /** ------------------------------------------------------------
     *  2. getCode – code absent
     *  ----------------------------------------------------------- */
    @Test
    public void getCode_shouldReturnEmptyOptional_whenCodeIsNotSet() {
        RecordingCache cache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        Optional<String> result = accessor.getCode();

        assertFalse("Expected code to be absent", result.isPresent());
    }

    /** ------------------------------------------------------------
     *  3. getValue – value present
     *  ----------------------------------------------------------- */
    @Test
    public void getValue_shouldReturnPresentOptional_andDelegateToCache_whenValueIsSet() {
        RecordingCache cache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(new StringType("hello")); // set a FHIR primitive value

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        Optional<ITypeAccessor> result = accessor.getValue();

        // Verify that the Optional is present
        assertTrue("Expected value to be present", result.isPresent());

        // Verify that the accessor returned by the cache is the one we get back
        assertTrue("Returned accessor should be instance of DummyTypeAccessor",
                result.get() instanceof DummyTypeAccessor);

        // Verify that the cache received the exact model object we passed
        assertSame("Cache should receive the same value object",
                property.getValue(), cache.lastModelObject);

        // Verify that the requested accessor type matches the method signature
        assertEquals("Cache should be asked for ITypeAccessor",
                ITypeAccessor.class, cache.lastClass);
    }

    /** ------------------------------------------------------------
     *  3. getValue – value absent
     *  ----------------------------------------------------------- */
    @Test
    public void getValue_shouldReturnEmptyOptional_whenValueIsNotSet() {
        RecordingCache cache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        Optional<ITypeAccessor> result = accessor.getValue();

        assertFalse("Expected value to be absent", result.isPresent());

        // Cache must not be invoked when the underlying model has no value
        assertNull("Cache should not have been called", cache.lastModelObject);
        assertNull("Cache should not have been called", cache.lastClass);
    }

    /** ------------------------------------------------------------
     *  Edge case – null property passed to constructor
     *  ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNullPointerException_whenPropertyIsNull() {
        RecordingCache cache = new RecordingCache();
        // This should trigger a NPE inside the super‑constructor or our own code
        new ConceptPropertyComponentAccessorR4B(cache, null);
    }

    /** ------------------------------------------------------------
     *  Edge case – null cache passed to constructor
     *  ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNullPointerException_whenCacheIsNull() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        // The super‑constructor requires a non‑null cache; we expect NPE
        new ConceptPropertyComponentAccessorR4B(null, property);
    }
}

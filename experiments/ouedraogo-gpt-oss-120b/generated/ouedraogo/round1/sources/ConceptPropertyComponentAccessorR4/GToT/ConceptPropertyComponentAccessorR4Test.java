package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptPropertyComponentAccessorR4Test {

    /**
     * Simple {@link IAccessorCache} implementation used only for the tests.
     * It creates a {@link TestTypeAccessor} for any FHIR {@code Type} object
     * and records the last parameters it received so that the tests can verify
     * that the cache was consulted.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        Object lastObject;
        Class<?> lastType;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used in this test suite
            throw new UnsupportedOperationException("Not needed");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastObject = modelObject;
            this.lastType = accessorType;
            // The only accessor type we ever request in these tests is ITypeAccessor
            if (ITypeAccessor.class.isAssignableFrom(accessorType) && modelObject instanceof org.hl7.fhir.r4.model.Type) {
                return (T) new TestTypeAccessor(this, (org.hl7.fhir.r4.model.Type) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor request");
        }
    }

    /**
     * Minimal concrete implementation of {@link ITypeAccessor}.
     * It simply extends {@link ElementAccessorR4} so that all required
     * super‑class contracts are satisfied.
     */
    private static class TestTypeAccessor extends ElementAccessorR4 implements ITypeAccessor {
        TestTypeAccessor(IAccessorCache cache, org.hl7.fhir.r4.model.Type element) {
            super(cache, element);
        }
    }

    /*** -----------------------------------------------------------------
     *  BASIC TESTS – normal usage
     *  -----------------------------------------------------------------*/

    @Test
    public void testGetCode_whenCodeIsPresent_returnsOptionalWithValue() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("example-code");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Optional should be present when code is set", result.isPresent());
        assertEquals("example-code", result.get());
    }

    @Test
    public void testGetCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Optional should be empty when code is not set", result.isPresent());
    }

    @Test
    public void testGetValue_whenValueIsPresent_returnsOptionalWithAccessor() {
        // arrange
        StringType value = new StringType("test-value");
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(value);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertTrue("Optional should be present when value is set", result.isPresent());
        assertNotNull("Returned accessor must not be null", result.get());
        // verify that the accessor returned is of the expected test class
        assertTrue("Returned accessor should be an instance of TestTypeAccessor",
                result.get() instanceof TestTypeAccessor);
        // verify that the cache was called with the correct arguments
        assertSame("Cache should have been called with the original value object", value, cache.lastObject);
        assertEquals("Cache should have been asked for ITypeAccessor",
                ITypeAccessor.class, cache.lastType);
    }

    @Test
    public void testGetValue_whenValueIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertFalse("Optional should be empty when value is not set", result.isPresent());
        // cache must not have been consulted
        assertNull("Cache should not be called when there is no value", cache.lastObject);
    }

    /*** -----------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     *  -----------------------------------------------------------------*/

    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_whenCacheReturnsWrongType_throwsException() {
        // arrange – a cache that deliberately returns an accessor of the wrong type
        SimpleAccessorCache cache = new SimpleAccessorCache() {
            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                // Return a dummy accessor that does NOT implement ITypeAccessor
                return (T) new ElementAccessorR4(this, (org.hl7.fhir.r4.model.Element) modelObject);
            }
        };

        StringType value = new StringType("bad");
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(value);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act – this will attempt to cast the returned accessor to ITypeAccessor
        accessor.getValue(); // should throw because the cast fails inside the method
    }

    @Test
    public void testConstructor_withNullProperty_behavesAsExpected() {
        // The class does not perform explicit null‑checks, so a null property is allowed
        // but subsequent method calls must handle it gracefully (they will throw NPE).
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, null);

        // getCode should throw NPE because it dereferences property
        try {
            accessor.getCode();
            fail("Expected NullPointerException when property is null");
        } catch (NullPointerException ignored) {
        }

        // getValue should also throw NPE
        try {
            accessor.getValue();
            fail("Expected NullPointerException when property is null");
        } catch (NullPointerException ignored) {
        }
    }
}

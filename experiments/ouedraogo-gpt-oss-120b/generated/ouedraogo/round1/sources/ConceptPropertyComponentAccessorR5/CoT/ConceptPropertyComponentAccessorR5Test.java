package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptPropertyComponentAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation used only for the tests.
     * It creates a new {@link DummyTypeAccessor} for any object that is requested as an {@link ITypeAccessor}.
     */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor(this, modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Minimal {@link ITypeAccessor} implementation – it only stores the wrapped model object.
     */
    private static class DummyTypeAccessor extends Accessor implements ITypeAccessor {
        private final Object wrapped;

        public DummyTypeAccessor(IAccessorCache cache, Object wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        public Object getWrapped() {
            return wrapped;
        }
    }

    /*** PUBLIC METHOD LIST ***
     * 1. ConceptPropertyComponentAccessorR5(IAccessorCache cache, ConceptPropertyComponent property)
     * 2. Optional<String> getCode()
     * 3. Optional<ITypeAccessor> getValue()
     */

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetCode_whenCodeIsPresent_returnsOptionalWithCode() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("test-code");
        IAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("test-code", result.get());
    }

    @Test
    public void testGetCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        IAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void testGetValue_whenValueIsPresent_returnsAccessorFromCache() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType stringValue = new StringType("hello");
        property.setValue(stringValue);
        DummyAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertTrue("Expected Optional to be present", result.isPresent());
        ITypeAccessor typeAccessor = result.get();
        assertThat(typeAccessor, instanceOf(DummyTypeAccessor.class));
        assertSame("Wrapped object should be the same as the original value",
                stringValue, ((DummyTypeAccessor) typeAccessor).getWrapped());
    }

    @Test
    public void testGetValue_whenValueIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        IAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetCode_withEmptyStringCode_returnsOptionalPresentWithEmptyString() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode(""); // empty string is still a code
        IAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testConstructor_withNullCache_throwsNullPointerException() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("any");

        // act & assert
        try {
            new ConceptPropertyComponentAccessorR5(null, property);
            fail("Expected NullPointerException when cache is null");
        } catch (NullPointerException e) {
            // expected – the superclass BaseAccessorR5 checks for null cache
            assertThat(e.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }

    @Test
    public void testConstructor_withNullProperty_throwsNullPointerException() {
        // arrange
        IAccessorCache cache = new DummyAccessorCache();

        // act & assert
        try {
            new ConceptPropertyComponentAccessorR5(cache, null);
            fail("Expected NullPointerException when property is null");
        } catch (NullPointerException e) {
            // Expected – BackboneElementAccessorR5 (super) will forward the null to ElementAccessorR5
            assertThat(e.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }

    @Test
    public void testGetValue_whenCacheReturnsNullAccessor_returnsOptionalWithNull() {
        // This scenario checks the behaviour when the cache implementation mistakenly returns null.
        // According to the accessor code, the Optional will be created with the null value,
        // which results in a NullPointerException. We therefore verify that such a situation
        // propagates the exception.

        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(new StringType("value"));
        IAccessorCache badCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // deliberately return null
            }
        };

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(badCache, property);

        // act & assert
        try {
            accessor.getValue();
            fail("Expected NullPointerException because cache returned null accessor");
        } catch (NullPointerException e) {
            // Expected behaviour
        }
    }
}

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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Test suite for {@link ConceptPropertyComponentAccessorR5}.
 *
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributed one test case per public method, covering the
 * typical, edge‑case and error‑scenario aspects.
 */
public class ConceptPropertyComponentAccessorR5Test {

    /**
     * Very small concrete implementation of {@link ITypeAccessor}.
     * It satisfies the contract of {@link IBaseAccessor} by returning empty
     * children collections – sufficient for our unit‑test purposes.
     */
    private static final class DummyTypeAccessor extends Accessor implements ITypeAccessor {

        DummyTypeAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /**
     * Simple {@link IAccessorCache} implementation that records the
     * arguments it receives and always returns a {@link DummyTypeAccessor}
     * for any request. This allows us to verify that {@code getValue()}
     * forwards the call correctly without resorting to a mocking framework.
     */
    private static final class SimpleAccessorCache implements IAccessorCache {

        Object lastObject;
        Class<?> lastClass;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.lastObject = modelObject;
            this.lastClass = null;
            // The generic version is preferred in the production code,
            // but we provide a fallback here.
            return new DummyTypeAccessor(this);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastObject = modelObject;
            this.lastClass = accessorType;
            // In a real implementation the accessor type would influence the
            // returned instance. For the test we only need an ITypeAccessor.
            return (T) new DummyTypeAccessor(this);
        }
    }

    /*** ---------- getCode() tests ---------- ***/

    /** Expert 1 – typical case: property contains a code */
    @Test
    public void getCode_present_returnsOptionalWithValue() {
        // arrange
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode("example-code");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, prop);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("example-code", result.get());
    }

    /** Expert 2 – edge case: property has no code */
    @Test
    public void getCode_absent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent prop = new ConceptPropertyComponent(); // no code set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, prop);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    /** Expert 3 – error scenario: constructor receives null property */
    @Test(expected = NullPointerException.class)
    public void constructor_nullProperty_throwsNPE() {
        // arrange
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act – should throw NPE because the super‑constructor expects a non‑null BackboneElement
        new ConceptPropertyComponentAccessorR5(cache, null);
    }

    /*** ---------- getValue() tests ---------- ***/

    /** Expert 1 – typical case: property holds a value */
    @Test
    public void getValue_present_returnsAccessorFromCache() {
        // arrange
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setValue(new StringType("hello"));
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, prop);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertTrue("Expected value accessor to be present", result.isPresent());
        ITypeAccessor typeAccessor = result.get();

        // verify that the accessor returned by the cache is the one we get back
        assertThat(typeAccessor, instanceOf(ITypeAccessor.class));
        assertSame("Cache should have been consulted with the exact model object",
                prop.getValue(), cache.lastObject);
        assertEquals("Cache should have been asked for an ITypeAccessor",
                ITypeAccessor.class, cache.lastClass);
    }

    /** Expert 2 – edge case: property has no value */
    @Test
    public void getValue_absent_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent prop = new ConceptPropertyComponent(); // no value set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, prop);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertFalse("Expected value accessor to be absent", result.isPresent());
        // cache must not have been consulted
        assertNull("Cache should not have been called for absent value", cache.lastObject);
    }

    /** Expert 3 – error scenario: cache returns null (should never happen) */
    @Test
    public void getValue_cacheReturnsNull_returnsEmptyOptional() {
        // arrange
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setValue(new StringType("world"));

        // custom cache that deliberately returns null for the generic accessor request
        IAccessorCache faultyCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null;
            }
        };

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(faultyCache, prop);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        // The production code does not guard against a null return from the cache,
        // so a NullPointerException would be thrown when Optional.of(null) is called.
        // We assert that the exception is indeed thrown.
        try {
            result.isPresent(); // triggers the Optional creation inside accessor
            fail("Expected NullPointerException due to null accessor from cache");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

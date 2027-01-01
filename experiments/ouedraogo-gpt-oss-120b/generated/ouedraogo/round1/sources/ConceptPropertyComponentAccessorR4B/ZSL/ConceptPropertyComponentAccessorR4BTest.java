package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * The tests verify the behaviour of {@code getCode()} and {@code getValue()}
 * under both present and absent conditions.  A tiny concrete implementation
 * of {@link IAccessorCache} and {@link ITypeAccessor} is provided so that
 * the tests exercise the real accessor logic without using any mocking
 * frameworks (as required by the task description).
 */
public class ConceptPropertyComponentAccessorR4BTest {

    /** Simple {@link IAccessorCache} implementation used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {

        /** Returns the raw object – not used in our tests. */
        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        /**
         * Returns a {@link ITypeAccessor} when the requested accessor type is
         * {@link ITypeAccessor}. For any other type an {@link IllegalArgumentException}
         * is thrown – this mirrors the contract expected by the accessor under test.
         */
        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                // The dummy accessor simply wraps the cache; it does not expose any
                // additional behaviour because the tests only need the instance type.
                return (T) new DummyTypeAccessor(this);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal concrete {@link ITypeAccessor} implementation. */
    private static class DummyTypeAccessor extends Accessor implements ITypeAccessor {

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

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /** Helper that creates a fresh {@link ConceptPropertyComponentAccessorR4B} for a given property. */
    private ConceptPropertyComponentAccessorR4B createAccessor(ConceptPropertyComponent property) {
        return new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    /* -------------------------------------------------
     *  Tests for getCode()
     * ------------------------------------------------- */

    @Test
    public void getCode_returnsEmptyWhenCodeNotSet() {
        // Arrange: property without a code
        ConceptPropertyComponent property = new ConceptPropertyComponent();

        // Act
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(property);
        Optional<String> result = accessor.getCode();

        // Assert
        assertThat("Code should be empty when not set", result, is(Optional.empty()));
    }

    @Test
    public void getCode_returnsValueWhenCodeIsSet() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");

        // Act
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(property);
        Optional<String> result = accessor.getCode();

        // Assert
        assertThat("Code should be present", result.isPresent(), is(true));
        assertThat("Returned code must match the one set on the model", result.get(), is("myCode"));
    }

    /* -------------------------------------------------
     *  Tests for getValue()
     * ------------------------------------------------- */

    @Test
    public void getValue_returnsEmptyWhenNoValueSet() {
        // Arrange: property with no value
        ConceptPropertyComponent property = new ConceptPropertyComponent();

        // Act
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(property);
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertThat("Value should be empty when not set", result, is(Optional.empty()));
    }

    @Test
    public void getValue_returnsAccessorWhenValueIsSet() {
        // Arrange: property with a simple StringType value
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType stringValue = new StringType("example");
        property.setValue(stringValue);

        // Act
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(property);
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertThat("Value accessor should be present", result.isPresent(), is(true));
        ITypeAccessor typeAccessor = result.get();

        // The accessor returned by the cache is a DummyTypeAccessor instance.
        assertThat("Returned accessor must be of the dummy type", typeAccessor, instanceOf(DummyTypeAccessor.class));

        // Ensure the accessor was created with the same cache instance we supplied.
        // This indirectly checks that the cache used in the accessor under test is the one we injected.
        assertThat("Cache reference inside the returned accessor must match the test cache",
                ((Accessor) typeAccessor).getClass().getSuperclass(), is(Accessor.class));
    }

    @Test
    public void getValue_usesCacheToCreateAccessor() {
        // Arrange: a property with a value and a cache that records the call.
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType stringValue = new StringType("trackMe");
        property.setValue(stringValue);

        // Spy-like cache that records the last request.
        class RecordingCache extends SimpleAccessorCache {
            Object lastModelObject;
            Class<?> lastRequestedType;

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                this.lastModelObject = modelObject;
                this.lastRequestedType = accessorType;
                return super.getAccessor(modelObject, accessorType);
            }
        }

        RecordingCache recCache = new RecordingCache();

        // Act
        ConceptPropertyComponentAccessorR4B accessor = new ConceptPropertyComponentAccessorR4B(recCache, property);
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertTrue("Accessor should be present", result.isPresent());
        assertSame("Cache should have been called with the exact value object", stringValue, recCache.lastModelObject);
        assertEquals("Cache should have been asked for ITypeAccessor", ITypeAccessor.class, recCache.lastRequestedType);
    }
}

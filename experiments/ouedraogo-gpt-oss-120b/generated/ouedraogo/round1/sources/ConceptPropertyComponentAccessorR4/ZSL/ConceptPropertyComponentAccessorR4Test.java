package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ConceptPropertyComponentAccessorR4}.
 *
 * The tests construct real FHIR model objects and a lightweight {@link IAccessorCache}
 * implementation that returns a simple {@link ITypeAccessor} wrapper for {@link Type}
 * instances. No external mocking frameworks are used, complying with the restriction
 * to avoid mocking library interfaces.
 */
public class ConceptPropertyComponentAccessorR4Test {

    /**
     * Minimal {@link ITypeAccessor} implementation used by the test cache.
     * It simply stores the wrapped {@link Type} and reports no children.
     */
    private static class SimpleTypeAccessor implements ITypeAccessor {
        private final IAccessorCache cache;
        private final Type wrapped;

        SimpleTypeAccessor(IAccessorCache cache, Type wrapped) {
            this.cache = cache;
            this.wrapped = wrapped;
        }

        Type getWrapped() {
            return wrapped;
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // The IAccessor super‑interface does not declare any methods, so nothing else is required.
    }

    /**
     * Very small {@link IAccessorCache} implementation that knows how to create a
     * {@link SimpleTypeAccessor} for any {@link Type} object when the requested
     * accessor type is {@link ITypeAccessor}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (ITypeAccessor.class.isAssignableFrom(accessorType) && modelObject instanceof Type) {
                // Return a new SimpleTypeAccessor wrapped as the requested type.
                return (T) new SimpleTypeAccessor(this, (Type) modelObject);
            }
            // For any other request we return null (the production cache would never be called like this in our tests).
            return null;
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    @Test
    public void getCode_returnsEmptyWhenNoCodeSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<String> code = accessor.getCode();
        assertThat("Code should be empty when not set", code.isPresent(), is(false));
    }

    @Test
    public void getCode_returnsValueWhenCodeSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<String> code = accessor.getCode();
        assertThat("Code should be present", code.isPresent(), is(true));
        assertThat(code.get(), is("myCode"));
    }

    @Test
    public void getValue_returnsEmptyWhenNoValueSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<ITypeAccessor> value = accessor.getValue();
        assertThat("Value should be empty when not set", value.isPresent(), is(false));
    }

    @Test
    public void getValue_returnsWrappedAccessorWhenValueSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType stringValue = new StringType("hello world");
        property.setValue(stringValue); // set a concrete Type

        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<ITypeAccessor> optionalAccessor = accessor.getValue();
        assertThat("Value should be present", optionalAccessor.isPresent(), is(true));

        ITypeAccessor typeAccessor = optionalAccessor.get();
        assertThat("Returned accessor should be our SimpleTypeAccessor",
                typeAccessor, instanceOf(SimpleTypeAccessor.class));

        // Verify that the wrapped Type inside the accessor is exactly the one we set.
        SimpleTypeAccessor simple = (SimpleTypeAccessor) typeAccessor;
        assertSame("Wrapped Type instance should match the original", stringValue, simple.getWrapped());
    }

    @Test
    public void getValue_usesCacheToCreateAccessor() {
        // This test doubles as a sanity check that the cache method is indeed invoked.
        // We achieve this by using a cache that records the last request.
        class RecordingCache implements IAccessorCache {
            Object lastObject;
            Class<?> lastType;

            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                lastObject = modelObject;
                lastType = accessorType;
                if (ITypeAccessor.class.isAssignableFrom(accessorType) && modelObject instanceof Type) {
                    return (T) new SimpleTypeAccessor(this, (Type) modelObject);
                }
                return null;
            }
        }

        RecordingCache recCache = new RecordingCache();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType value = new StringType("cache test");
        property.setValue(value);

        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(recCache, property);
        Optional<ITypeAccessor> opt = accessor.getValue();

        assertTrue("Value should be present", opt.isPresent());
        assertSame("Cache should have received the exact Type instance", value, recCache.lastObject);
        assertEquals("Cache should have been asked for ITypeAccessor",
                ITypeAccessor.class, recCache.lastType);
    }
}

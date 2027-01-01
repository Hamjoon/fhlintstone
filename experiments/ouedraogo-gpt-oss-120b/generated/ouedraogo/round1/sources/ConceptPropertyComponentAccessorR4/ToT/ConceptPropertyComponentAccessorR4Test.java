package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptPropertyComponentAccessorR4Test {

    /** Simple in‑memory cache that returns the accessor we registered for a model object. */
    private static class DummyAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return accessorType.cast(accessor);
        }
    }

    /** Minimal concrete implementation of {@link ITypeAccessor}. */
    private static class DummyTypeAccessor extends Accessor implements ITypeAccessor {
        DummyTypeAccessor(IAccessorCache cache) {
            super(cache);
        }
    }

    @Test
    public void getCode_returnsPresentOptionalWhenCodeIsSet() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        DummyAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsNotSet() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code
        DummyAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getValue_returnsPresentOptionalWhenValueIsSet() {
        // arrange – create a FHIR StringType as the underlying model value
        StringType fhirString = new StringType("some value");
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(fhirString);

        DummyAccessorCache cache = new DummyAccessorCache();
        DummyTypeAccessor dummyAccessor = new DummyTypeAccessor(cache);
        // register the mapping so that the cache returns our dummy accessor for the StringType instance
        cache.register(fhirString, dummyAccessor);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertTrue("Expected value accessor to be present", result.isPresent());
        assertThat(result.get(), sameInstance(dummyAccessor));
    }

    @Test
    public void getValue_returnsEmptyOptionalWhenValueIsNotSet() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value
        DummyAccessorCache cache = new DummyAccessorCache();

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertFalse("Expected value accessor to be absent", result.isPresent());
    }

    @Test
    public void getValue_usesCacheToObtainAccessor() {
        // arrange
        StringType fhirString = new StringType("another value");
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(fhirString);

        DummyAccessorCache cache = new DummyAccessorCache();

        // Two different dummy accessors – only one is registered for the model object
        DummyTypeAccessor registeredAccessor = new DummyTypeAccessor(cache);
        DummyTypeAccessor unregisteredAccessor = new DummyTypeAccessor(cache);
        cache.register(fhirString, registeredAccessor);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertTrue(result.isPresent());
        // the accessor returned must be the *registered* one, not any other instance
        assertThat(result.get(), sameInstance(registeredAccessor));
        assertThat(result.get(), not(sameInstance(unregisteredAccessor)));
    }
}

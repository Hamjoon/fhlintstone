package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptPropertyComponentAccessorR4BTest {

    /** -----------------------------------------------------------------
     *  Helper classes used only inside the test suite
     *  -----------------------------------------------------------------
     */

    /** Simple implementation of {@link IAccessorCache} that returns a
     *  previously‑registered accessor for a given model object. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        /** Register an accessor that should be returned for the given model object. */
        void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException("Registered accessor is not of type " + accessorType);
            }
            return (T) accessor;
        }
    }

    /** Minimal concrete {@link ITypeAccessor}. It only stores the wrapped
     *  FHIR {@code Type} instance so that the test can verify identity. */
    private static class SimpleTypeAccessor extends Accessor implements ITypeAccessor {
        private final Object wrapped;

        SimpleTypeAccessor(IAccessorCache cache, Object wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        Object getWrapped() {
            return wrapped;
        }
    }

    /** -----------------------------------------------------------------
     *  Public method signatures of the class under test
     *  -----------------------------------------------------------------
     *
     *  public ConceptPropertyComponentAccessorR4B(IAccessorCache cache,
     *                                            ConceptPropertyComponent property)
     *
     *  public Optional<String> getCode()
     *
     *  public Optional<ITypeAccessor> getValue()
     *
     *  -----------------------------------------------------------------
     */

    /** Helper to create a fresh accessor for a given {@link ConceptPropertyComponent}. */
    private ConceptPropertyComponentAccessorR4B createAccessor(ConceptPropertyComponent prop,
                                                              SimpleAccessorCache cache) {
        return new ConceptPropertyComponentAccessorR4B(cache, prop);
    }

    /** ---------------------------------------------------------------
     *  Basic functionality tests
     *  ---------------------------------------------------------------
     */

    @Test
    public void testGetCodeWhenPresent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode("myCode");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);

        Optional<String> result = accessor.getCode();
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    @Test
    public void testGetCodeWhenAbsent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent(); // no code set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);

        Optional<String> result = accessor.getCode();
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void testGetCodeWhenEmptyString() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode(""); // empty string is still a value

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);

        Optional<String> result = accessor.getCode();
        assertTrue("Expected code to be present even if empty", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetValueWhenPresent() {
        // Prepare a FHIR StringType as the value
        StringType fhirString = new StringType("hello");
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setValue(fhirString);

        // Build a cache that returns a SimpleTypeAccessor for the StringType
        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleTypeAccessor typeAccessor = new SimpleTypeAccessor(cache, fhirString);
        cache.register(fhirString, typeAccessor);

        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);

        Optional<ITypeAccessor> opt = accessor.getValue();
        assertTrue("Expected value accessor to be present", opt.isPresent());
        assertSame("Returned accessor should be the one supplied by the cache",
                typeAccessor, opt.get());
    }

    @Test
    public void testGetValueWhenAbsent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent(); // no value set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);

        Optional<ITypeAccessor> opt = accessor.getValue();
        assertFalse("Expected value accessor to be absent", opt.isPresent());
    }

    /** ---------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  ---------------------------------------------------------------
     */

    @Test(expected = IllegalArgumentException.class)
    public void testCacheReturnsWrongAccessorTypeThrows() {
        // Property with a value
        StringType fhirString = new StringType("test");
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setValue(fhirString);

        // Cache returns an accessor of the wrong type (e.g., a BackboneElementAccessorR4B)
        SimpleAccessorCache cache = new SimpleAccessorCache();
        // Use a dummy accessor that is NOT an ITypeAccessor
        BackboneElementAccessorR4B dummy = new BackboneElementAccessorR4B(
                cache, new org.hl7.fhir.r4b.model.BackboneElement());
        cache.register(fhirString, dummy);

        ConceptPropertyComponentAccessorR4B accessor = createAccessor(prop, cache);
        // This call should trigger the IllegalArgumentException defined in SimpleAccessorCache
        accessor.getValue();
    }

    @Test
    public void testConstructorWithNullCacheDoesNotThrow() {
        // The library does not forbid a null cache, but we verify that the accessor
        // can still be instantiated and behaves gracefully for the methods that do not
        // depend on the cache.
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode("codeOnly");

        ConceptPropertyComponentAccessorR4B accessor = new ConceptPropertyComponentAccessorR4B(null, prop);

        // getCode works because it does not need the cache
        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("codeOnly", code.get());

        // getValue should return empty because there is no value set (and we avoid NPE)
        Optional<ITypeAccessor> value = accessor.getValue();
        assertFalse(value.isPresent());
    }
}

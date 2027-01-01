package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.Type;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConceptPropertyComponentAccessorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>Retrieving a code when present and when absent.</li>
 *   <li>Retrieving a value accessor when present and when absent.</li>
 *   <li>Ensuring the accessor returned by {@link IAccessorCache#getAccessor(Object, Class)} is the one
 *   that was supplied to the cache.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete implementation of {@link IAccessorCache}
 * and a minimal {@link ITypeAccessor} implementation are provided inside the test class.
 */
public class ConceptPropertyComponentAccessorR5Test {

    /** Simple {@link ITypeAccessor} implementation used for assertions. */
    private static final class SimpleTypeAccessor extends de.fhlintstone.accessors.Accessor implements ITypeAccessor {
        private final Type wrapped;

        SimpleTypeAccessor(IAccessorCache cache, Type wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        /** Expose the wrapped FHIR {@link Type} for potential future assertions. */
        public Type getWrapped() {
            return wrapped;
        }
    }

    /** Minimal {@link IAccessorCache} that always returns a predefined {@link ITypeAccessor}. */
    private static final class FixedAccessorCache implements IAccessorCache {
        private final ITypeAccessor typeAccessor;

        FixedAccessorCache(ITypeAccessor typeAccessor) {
            this.typeAccessor = typeAccessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The test expects only ITypeAccessor requests.
            if (accessorType.isInstance(typeAccessor)) {
                return (T) typeAccessor;
            }
            return null;
        }
    }

    /** Helper to create a fully‑initialised accessor under test. */
    private ConceptPropertyComponentAccessorR5 createAccessor(ConceptPropertyComponent property,
                                                             IAccessorCache cache) {
        return new ConceptPropertyComponentAccessorR5(cache, property);
    }

    /** --------------------------------------------------------------------- */
    /** Test {@link ConceptPropertyComponentAccessorR5#getCode()} when the code is set. */
    @Test
    public void testGetCodePresent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("example-code"); // set a non‑null code
        IAccessorCache dummyCache = new FixedAccessorCache(null); // value not needed for this test

        ConceptPropertyComponentAccessorR5 accessor = createAccessor(property, dummyCache);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("example-code", result.get());
    }

    /** --------------------------------------------------------------------- */
    /** Test {@link ConceptPropertyComponentAccessorR5#getCode()} when no code is present. */
    @Test
    public void testGetCodeAbsent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        IAccessorCache dummyCache = new FixedAccessorCache(null);

        ConceptPropertyComponentAccessorR5 accessor = createAccessor(property, dummyCache);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    /** --------------------------------------------------------------------- */
    /** Test {@link ConceptPropertyComponentAccessorR5#getValue()} when a value is set. */
    @Test
    public void testGetValuePresent() {
        // Arrange
        // Create a simple FHIR Type (StringType) to act as the value.
        StringType fhirString = new StringType("value-text");

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(fhirString); // attach the value to the property

        // Build a concrete ITypeAccessor that wraps the same FHIR Type.
        SimpleTypeAccessor typeAccessor = new SimpleTypeAccessor(null, fhirString);

        // Cache that will return the above accessor for any request.
        IAccessorCache cache = new FixedAccessorCache(typeAccessor);

        ConceptPropertyComponentAccessorR5 accessor = createAccessor(property, cache);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertTrue("Expected value accessor to be present", result.isPresent());
        assertSame("Returned accessor should be the one supplied by the cache", typeAccessor, result.get());

        // Additional sanity check: the wrapped FHIR Type inside the accessor matches the property value.
        assertEquals(fhirString, ((SimpleTypeAccessor) result.get()).getWrapped());
    }

    /** --------------------------------------------------------------------- */
    /** Test {@link ConceptPropertyComponentAccessorR5#getValue()} when no value is set. */
    @Test
    public void testGetValueAbsent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        IAccessorCache cache = new FixedAccessorCache(null);

        ConceptPropertyComponentAccessorR5 accessor = createAccessor(property, cache);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertFalse("Expected value accessor to be absent", result.isPresent());
    }

    /** --------------------------------------------------------------------- */
    /** Test that the accessor correctly propagates a null cache (should not throw). */
    @Test
    public void testConstructorWithNullCacheAndNoValue() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("code-only");

        // The cache is null – this is allowed because the accessor only uses the cache
        // when a value is present. In this scenario we do not request the cache.
        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(null, property);

        // Act & Assert
        assertEquals(Optional.of("code-only"), accessor.getCode());
        assertFalse("Value should be absent when none was set", accessor.getValue().isPresent());
    }
}

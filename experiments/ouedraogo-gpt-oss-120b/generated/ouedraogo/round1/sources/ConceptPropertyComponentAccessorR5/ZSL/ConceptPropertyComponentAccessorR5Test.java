package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Type;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ConceptPropertyComponentAccessorR5}.
 *
 * The tests exercise all public behaviours:
 * <ul>
 *   <li>Construction with a valid cache and property.</li>
 *   <li>{@link ConceptPropertyComponentAccessorR5#getCode()} – both present and absent.</li>
 *   <li>{@link ConceptPropertyComponentAccessorR5#getValue()} – both present and absent,
 *       and that the returned accessor comes from the supplied {@link IAccessorCache}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; instead, lightweight concrete stub
 * implementations of {@link IAccessorCache} and {@link ITypeAccessor} are provided
 * as inner classes.
 */
public class ConceptPropertyComponentAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation that returns a pre‑configured
     * {@link ITypeAccessor} for a given {@link Type} instance.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final ITypeAccessor typeAccessor;

        SimpleAccessorCache(ITypeAccessor typeAccessor) {
            this.typeAccessor = typeAccessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the class under test.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Only support ITypeAccessor for the test scenario.
            if (accessorType == ITypeAccessor.class && modelObject instanceof Type) {
                return (T) typeAccessor;
            }
            throw new IllegalArgumentException("Unsupported accessor request");
        }
    }

    /**
     * Minimal {@link ITypeAccessor} implementation required for the tests.
     * All navigation methods return empty results – the accessor is only used
     * as a marker object to verify that the cache returns the expected instance.
     */
    private static class DummyTypeAccessor implements ITypeAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /*** Test getCode() when the underlying property has no code ***/
    @Test
    public void testGetCodeAbsent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        IAccessorCache cache = new SimpleAccessorCache(new DummyTypeAccessor());
        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(cache, property);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("code should be absent", result.isPresent());
    }

    /*** Test getCode() when the underlying property has a code ***/
    @Test
    public void testGetCodePresent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        IAccessorCache cache = new SimpleAccessorCache(new DummyTypeAccessor());
        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(cache, property);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("code should be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    /*** Test getValue() when the underlying property has no value ***/
    @Test
    public void testGetValueAbsent() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        IAccessorCache cache = new SimpleAccessorCache(new DummyTypeAccessor());
        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(cache, property);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertFalse("value should be absent", result.isPresent());
    }

    /*** Test getValue() when the underlying property has a value ***/
    @Test
    public void testGetValuePresent() {
        // Arrange
        // Create a concrete FHIR Type instance to act as the value.
        StringType fhirString = new StringType("testValue");

        // Populate the property with both a code (optional) and the value.
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("propCode");
        property.setValue(fhirString);

        // Prepare a dummy ITypeAccessor that we expect to be returned by the cache.
        DummyTypeAccessor dummyAccessor = new DummyTypeAccessor();

        // Cache will return the dummy accessor when asked for an accessor of the given value.
        IAccessorCache cache = new SimpleAccessorCache(dummyAccessor);

        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(cache, property);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertTrue("value should be present", result.isPresent());
        assertSame("Returned accessor should be the one provided by the cache",
                dummyAccessor, result.get());
    }

    /*** Verify that the constructor correctly wires the cache and property ***/
    @Test
    public void testConstructorWiring() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("code123");
        DummyTypeAccessor dummy = new DummyTypeAccessor();
        IAccessorCache cache = new SimpleAccessorCache(dummy);

        // Act
        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(cache, property);

        // Assert – indirect verification via public methods
        assertThat(accessor.getCode(), is(Optional.of("code123")));
        // No value set, so getValue must be empty
        assertThat(accessor.getValue().isPresent(), is(false));
    }
}

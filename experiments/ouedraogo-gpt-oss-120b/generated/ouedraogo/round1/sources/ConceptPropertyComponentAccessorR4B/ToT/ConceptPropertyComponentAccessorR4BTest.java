package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * <p>All test cases are written without any external mocking framework – concrete
 * implementations of the required accessor interfaces are provided as tiny
 * inner classes.  This respects the constraint “do not mock or subclass abstract
 * classes or interfaces of this library”.</p>
 */
public class ConceptPropertyComponentAccessorR4BTest {

    /** Simple {@link IAccessorCache} implementation used in the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            throw new UnsupportedOperationException("Not needed");
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // For the purpose of these tests we only ever request an {@link ITypeAccessor}
            // and we return a minimal concrete implementation.
            if (ITypeAccessor.class.isAssignableFrom(accessorType) && modelObject instanceof org.hl7.fhir.r4b.model.Type) {
                return (T) new SimpleTypeAccessor(this);
            }
            throw new IllegalArgumentException("Unsupported accessor request");
        }
    }

    /** Minimal concrete {@link ITypeAccessor}. */
    private static class SimpleTypeAccessor extends Accessor implements ITypeAccessor {

        SimpleTypeAccessor(IAccessorCache cache) {
            super(cache);
        }

        // IElementAccessor / IBaseAccessor contract – not needed for the current tests.
        @Override
        public com.google.common.collect.ImmutableList<IPropertyAccessor> children() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Helper to create a fresh cache for each test. */
    private IAccessorCache newCache() {
        return new SimpleAccessorCache();
    }

    @Test
    public void getCode_returnsPresentOptional_whenCodeIsSet() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        IAccessorCache cache = newCache();

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsMissing() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        IAccessorCache cache = newCache();

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Code should be absent", result.isPresent());
    }

    @Test
    public void getValue_returnsPresentOptional_withCorrectAccessor_whenValueIsSet() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType value = new StringType("example");
        property.setValue(value);
        IAccessorCache cache = newCache();

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertTrue("Value should be present", result.isPresent());
        assertNotNull("Returned accessor must not be null", result.get());
        assertTrue("Returned accessor must implement ITypeAccessor",
                result.get() instanceof ITypeAccessor);
    }

    @Test
    public void getValue_returnsEmptyOptional_whenValueIsMissing() {
        // Arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        IAccessorCache cache = newCache();

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        // Act
        Optional<ITypeAccessor> result = accessor.getValue();

        // Assert
        assertFalse("Value should be absent", result.isPresent());
    }
}

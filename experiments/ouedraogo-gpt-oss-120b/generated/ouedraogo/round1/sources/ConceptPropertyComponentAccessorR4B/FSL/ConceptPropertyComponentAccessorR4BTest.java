package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * The tests verify the behaviour of {@code getCode()} and {@code getValue()}
 * under the four relevant combinations of presence/absence of a code and a
 * value.
 *
 * A tiny in‑memory {@link IAccessorCache} implementation is used so that the
 * tests do not rely on any external framework or on Mockito (the original
 * instruction explicitly forbids mocking). The cache simply returns a
 * {@link DummyTypeAccessor} instance for any request of type {@link ITypeAccessor}.
 */
public class ConceptPropertyComponentAccessorR4BTest {

    /** Simple {@link IAccessorCache} implementation used by the tests. */
    private static class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the code under test.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (ITypeAccessor.class.equals(accessorType)) {
                // Return a dummy accessor that wraps the supplied model object.
                return (T) new DummyTypeAccessor(modelObject);
            }
            // For any other accessor type we simply return null – the code under test
            // never asks for anything else.
            return null;
        }
    }

    /** Minimal {@link ITypeAccessor} implementation required by the accessor. */
    private static class DummyTypeAccessor implements ITypeAccessor {

        private final Object wrapped;

        DummyTypeAccessor(Object wrapped) {
            this.wrapped = wrapped;
        }

        /** Returns the underlying model object – useful for assertions. */
        Object getWrapped() {
            return wrapped;
        }

        // -----------------------------------------------------------------
        // IElementAccessor / IBaseAccessor contract – we return empty data
        // because the tests never inspect children.
        // -----------------------------------------------------------------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Shared cache instance used by all test cases. */
    private final IAccessorCache cache = new TestAccessorCache();

    /** Helper to create a {@link ConceptPropertyComponentAccessorR4B} with a fresh property. */
    private ConceptPropertyComponentAccessorR4B accessorFor(ConceptPropertyComponent property) {
        return new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    // -----------------------------------------------------------------
    // getCode() tests
    // -----------------------------------------------------------------

    @Test
    public void getCode_whenCodeIsAbsent_returnsEmptyOptional() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        ConceptPropertyComponentAccessorR4B accessor = accessorFor(property);

        Optional<String> result = accessor.getCode();

        assertFalse("Expected empty Optional when code is not present", result.isPresent());
    }

    @Test
    public void getCode_whenCodeIsPresent_returnsOptionalWithValue() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        ConceptPropertyComponentAccessorR4B accessor = accessorFor(property);

        Optional<String> result = accessor.getCode();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    // -----------------------------------------------------------------
    // getValue() tests
    // -----------------------------------------------------------------

    @Test
    public void getValue_whenValueIsAbsent_returnsEmptyOptional() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        ConceptPropertyComponentAccessorR4B accessor = accessorFor(property);

        Optional<ITypeAccessor> result = accessor.getValue();

        assertFalse("Expected empty Optional when value is not present", result.isPresent());
    }

    @Test
    public void getValue_whenValueIsPresent_returnsOptionalWithAccessor() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType fhirString = new StringType("hello world");
        property.setValue(fhirString);
        ConceptPropertyComponentAccessorR4B accessor = accessorFor(property);

        Optional<ITypeAccessor> result = accessor.getValue();

        assertTrue("Expected Optional to be present when value is set", result.isPresent());

        ITypeAccessor typeAccessor = result.get();
        assertNotNull("Returned accessor must not be null", typeAccessor);
        // Verify that the accessor we received is our DummyTypeAccessor and that it
        // wraps the original FHIR StringType instance.
        assertTrue("Returned accessor should be an instance of DummyTypeAccessor",
                typeAccessor instanceof DummyTypeAccessor);
        assertSame("Wrapped object must be the original FHIR value",
                fhirString, ((DummyTypeAccessor) typeAccessor).getWrapped());
    }

    // -----------------------------------------------------------------
    // Combination test – both code and value present
    // -----------------------------------------------------------------

    @Test
    public void getCodeAndValue_whenBothPresent_returnCorrectData() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("bothCode");
        StringType fhirString = new StringType("bothValue");
        property.setValue(fhirString);
        ConceptPropertyComponentAccessorR4B accessor = accessorFor(property);

        // Verify code
        Optional<String> codeOpt = accessor.getCode();
        assertTrue(codeOpt.isPresent());
        assertEquals("bothCode", codeOpt.get());

        // Verify value
        Optional<ITypeAccessor> valueOpt = accessor.getValue();
        assertTrue(valueOpt.isPresent());
        ITypeAccessor valueAcc = valueOpt.get();
        assertTrue(valueAcc instanceof DummyTypeAccessor);
        assertSame(fhirString, ((DummyTypeAccessor) valueAcc).getWrapped());
    }
}

package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConceptPropertyComponentAccessorR4}.
 * The tests cover:
 * <ul>
 *   <li>public constructor behaviour</li>
 *   <li>{@link ConceptPropertyComponentAccessorR4#getCode()}</li>
 *   <li>{@link ConceptPropertyComponentAccessorR4#getValue()}</li>
 *   <li>edge‑case situations such as missing code/value and null arguments.</li>
 * </ul>
 */
public class ConceptPropertyComponentAccessorR4Test {

    /* --------------------------------------------------------------------- *
     * Helper stub implementations                                            *
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link ITypeAccessor} implementation that simply wraps a
     * FHIR {@link org.hl7.fhir.r4.model.Type} instance.
     */
    private static class SimpleTypeAccessor extends Accessor implements ITypeAccessor {
        private final org.hl7.fhir.r4.model.Type wrapped;

        SimpleTypeAccessor(IAccessorCache cache, org.hl7.fhir.r4.model.Type wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        public org.hl7.fhir.r4.model.Type getWrapped() {
            return wrapped;
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that knows how to
     * create a {@link SimpleTypeAccessor} for any FHIR {@code Type}
     * when the requested accessor type is {@link ITypeAccessor}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not needed for the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new SimpleTypeAccessor(this, (org.hl7.fhir.r4.model.Type) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /* --------------------------------------------------------------------- *
     * 1. Constructor tests                                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldCreateInstance_WhenValidArguments() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // The newly created accessor must return empty optionals because
        // the wrapped property has neither code nor value set.
        assertFalse(accessor.getCode().isPresent());
        assertFalse(accessor.getValue().isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_ShouldThrowNPE_WhenCacheIsNull() {
        new ConceptPropertyComponentAccessorR4(null, new ConceptPropertyComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_ShouldThrowNPE_WhenPropertyIsNull() {
        new ConceptPropertyComponentAccessorR4(cache, null);
    }

    /* --------------------------------------------------------------------- *
     * 2. getCode() tests                                                     *
     * --------------------------------------------------------------------- */

    @Test
    public void getCode_ShouldReturnEmpty_WhenPropertyHasNoCode() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<String> result = accessor.getCode();
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void getCode_ShouldReturnOptionalWithValue_WhenCodeIsPresent() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("example-code");
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<String> result = accessor.getCode();
        assertTrue(result.isPresent());
        assertEquals("example-code", result.get());
    }

    @Test
    public void getCode_ShouldReturnOptionalContainingEmptyString_WhenCodeIsEmptyString() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode(""); // empty but still a code
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<String> result = accessor.getCode();
        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     * 3. getValue() tests                                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void getValue_ShouldReturnEmpty_WhenPropertyHasNoValue() {
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<ITypeAccessor> result = accessor.getValue();
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void getValue_ShouldReturnAccessorWrappingValue_WhenValueIsPresent() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType stringValue = new StringType("test-value");
        property.setValue(stringValue); // set a concrete FHIR type as value

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<ITypeAccessor> optAccessor = accessor.getValue();
        assertTrue(optAccessor.isPresent());

        ITypeAccessor typeAccessor = optAccessor.get();
        assertTrue(typeAccessor instanceof SimpleTypeAccessor);
        SimpleTypeAccessor simple = (SimpleTypeAccessor) typeAccessor;
        assertSame(stringValue, simple.getWrapped());
    }

    @Test
    public void getValue_ShouldWorkWithDifferentFhirTypes() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        // Using a BooleanType instead of StringType to prove type‑agnostic handling
        org.hl7.fhir.r4.model.BooleanType boolValue = new org.hl7.fhir.r4.model.BooleanType(true);
        property.setValue(boolValue);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        Optional<ITypeAccessor> opt = accessor.getValue();
        assertTrue(opt.isPresent());
        SimpleTypeAccessor sat = (SimpleTypeAccessor) opt.get();
        assertSame(boolValue, sat.getWrapped());
    }

    /* --------------------------------------------------------------------- *
     * 4. Combined scenarios (code & value together)                          *
     * --------------------------------------------------------------------- */

    @Test
    public void accessor_ShouldExposeBothCodeAndValue_WhenBothAreSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("combined-code");
        property.setValue(new StringType("combined-value"));

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(cache, property);

        // Verify code
        Optional<String> codeOpt = accessor.getCode();
        assertTrue(codeOpt.isPresent());
        assertEquals("combined-code", codeOpt.get());

        // Verify value
        Optional<ITypeAccessor> valueOpt = accessor.getValue();
        assertTrue(valueOpt.isPresent());
        SimpleTypeAccessor valueAcc = (SimpleTypeAccessor) valueOpt.get();
        assertTrue(valueAcc.getWrapped() instanceof StringType);
        assertEquals("combined-value", ((StringType) valueAcc.getWrapped()).getValue());
    }
}

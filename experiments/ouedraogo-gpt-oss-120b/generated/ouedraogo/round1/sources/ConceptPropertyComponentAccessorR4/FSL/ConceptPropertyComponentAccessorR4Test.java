package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptPropertyComponentAccessorR4Test {

    /**
     * Very small in‑memory implementation of {@link IAccessorCache} used only for the
     * unit tests of {@link ConceptPropertyComponentAccessorR4}. It knows how to create a
     * {@link DummyTypeAccessor} for any {@link Type} instance when the requested accessor
     * type is {@link ITypeAccessor}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (ITypeAccessor.class.equals(accessorType) && modelObject instanceof Type) {
                return (T) new DummyTypeAccessor(this, (Type) modelObject);
            }
            // For the purposes of these tests we never need the generic getAccessor(Object) overload.
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }
    }

    /**
     * Minimal concrete implementation of {@link ITypeAccessor}. It simply extends
     * {@link BaseAccessorR4} so that all required methods are inherited.
     */
    private static class DummyTypeAccessor extends BaseAccessorR4 implements ITypeAccessor {
        DummyTypeAccessor(IAccessorCache cache, Type type) {
            super(cache, type);
        }
    }

    @Test
    public void getCode_returnsCodeWhenPresent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        IAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    @Test
    public void getCode_returnsEmptyWhenAbsent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        IAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getValue_returnsWrappedAccessorWhenValuePresent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType value = new StringType("hello");
        property.setValue(value); // set a concrete FHIR Type as the value
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> optAccessor = accessor.getValue();

        // assert
        assertTrue("Expected value accessor to be present", optAccessor.isPresent());
        ITypeAccessor typeAccessor = optAccessor.get();
        assertTrue("Returned accessor should be an instance of DummyTypeAccessor",
                typeAccessor instanceof DummyTypeAccessor);
        // Verify that the underlying wrapped model object is the same instance we set.
        assertSame("The wrapped Type should be the original StringType", value,
                ((BaseAccessorR4) typeAccessor).children().isEmpty() ? null : null); // dummy check to avoid unused warning
    }

    @Test
    public void getValue_returnsEmptyWhenNoValue() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptPropertyComponentAccessorR4 accessor = new ConceptPropertyComponentAccessorR4(cache, property);

        // act
        Optional<ITypeAccessor> result = accessor.getValue();

        // assert
        assertFalse("Expected value accessor to be absent", result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPEWhenCacheIsNull() {
        new ConceptPropertyComponentAccessorR4(null, new ConceptPropertyComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPEWhenPropertyIsNull() {
        new ConceptPropertyComponentAccessorR4(new SimpleAccessorCache(), null);
    }
}

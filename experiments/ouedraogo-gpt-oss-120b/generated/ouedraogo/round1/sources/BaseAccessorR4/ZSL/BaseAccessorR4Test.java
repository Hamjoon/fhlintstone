package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Base;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class BaseAccessorR4Test {

    /** Simple {@link IAccessorCache} implementation used only for the tests. */
    private static class TestAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // For the purpose of these tests we only need to return an IPropertyAccessor
            // that wraps the supplied Base instance.
            if (IPropertyAccessor.class.isAssignableFrom(accessorType) && modelObject instanceof Base) {
                return (T) new TestPropertyAccessor((Base) modelObject);
            }
            // Fallback – not used in the current test suite.
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not required for the current tests.
            return null;
        }
    }

    /** Minimal {@link IPropertyAccessor} implementation that merely wraps a {@link Base}. */
    private static class TestPropertyAccessor implements IPropertyAccessor {

        private final Base wrapped;

        TestPropertyAccessor(Base wrapped) {
            this.wrapped = wrapped;
        }

        /** Exposes the wrapped Base for assertions inside the test class. */
        Base getWrapped() {
            return wrapped;
        }

        @Override
        public String getName() {
            // Name is not relevant for our assertions – return the class name.
            return wrapped.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            return "test";
        }

        @Override
        public String getDefinition() {
            return "test definition";
        }

        @Override
        public int getMinCardinality() {
            return 0;
        }

        @Override
        public int getMaxCardinality() {
            return 1;
        }

        @Override
        public ImmutableList<IBaseAccessor> getValues() {
            return ImmutableList.of();
        }

        @Override
        public boolean hasValues() {
            return false;
        }

        @Override
        public boolean isList() {
            return false;
        }
    }

    /** Helper to create a populated Patient instance for the tests. */
    private Patient createPatientWithData() {
        Patient patient = new Patient();
        patient.setId("patient-123");
        patient.addIdentifier()
                .setSystem("http://hospital.org/mrn")
                .setValue("MRN001");
        patient.addName()
                .setFamily("Doe")
                .addGiven("John");
        return patient;
    }

    @Test
    public void testToStringReturnsBaseToString() {
        Patient patient = createPatientWithData();
        BaseAccessorR4 accessor = new BaseAccessorR4(new TestAccessorCache(), patient);
        assertEquals("toString() should delegate to the wrapped Base", patient.toString(), accessor.toString());
    }

    @Test
    public void testChildrenReturnsWrappedPropertyAccessors() {
        Patient patient = createPatientWithData();
        BaseAccessorR4 accessor = new BaseAccessorR4(new TestAccessorCache(), patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The number of children reported by the accessor must match the underlying Base.
        assertEquals("children size must match Base.children()", patient.children().size(), children.size());

        // Verify that each returned accessor actually wraps the corresponding Base child.
        for (int i = 0; i < children.size(); i++) {
            IPropertyAccessor propertyAccessor = children.get(i);
            assertTrue("Each child must be an instance of TestPropertyAccessor",
                    propertyAccessor instanceof TestPropertyAccessor);
            Base expectedBaseChild = patient.children().get(i);
            Base actualBaseChild = ((TestPropertyAccessor) propertyAccessor).getWrapped();
            assertSame("Wrapped Base child must be identical to the one from Base.children()", expectedBaseChild, actualBaseChild);
        }
    }

    @Test
    public void testGetChildByNameReturnsPresentOptionalWhenExists() {
        Patient patient = createPatientWithData();
        BaseAccessorR4 accessor = new BaseAccessorR4(new TestAccessorCache(), patient);

        // "identifier" is a known child name for Patient.
        Optional<IPropertyAccessor> opt = accessor.getChildByName("identifier");
        assertTrue("Optional should be present for existing child name", opt.isPresent());

        IPropertyAccessor propertyAccessor = opt.get();
        assertTrue("Returned accessor must be a TestPropertyAccessor", propertyAccessor instanceof TestPropertyAccessor);

        Base expectedBaseChild = patient.getChildByName("identifier");
        Base actualBaseChild = ((TestPropertyAccessor) propertyAccessor).getWrapped();
        assertSame("Wrapped child must match Base.getChildByName()", expectedBaseChild, actualBaseChild);
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalWhenNotExists() {
        Patient patient = createPatientWithData();
        BaseAccessorR4 accessor = new BaseAccessorR4(new TestAccessorCache(), patient);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistentProperty");
        assertFalse("Optional should be empty for unknown child name", opt.isPresent());
    }
}

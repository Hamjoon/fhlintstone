package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Base;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR4Test {

    /** Simple stub for {@link IPropertyAccessor}. */
    private static class DummyPropertyAccessor implements IPropertyAccessor {
        private final Base wrapped;

        DummyPropertyAccessor(Base wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String getName() {
            return wrapped.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            return "DummyType";
        }

        @Override
        public String getDefinition() {
            return "Dummy definition for " + wrapped.getClass().getSimpleName();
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

    /** Simple stub for {@link IAccessorCache}. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class) {
                return (T) new DummyPropertyAccessor((Base) modelObject);
            }
            // fallback – not used in these tests
            return null;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not required for current tests
            return null;
        }
    }

    /** Helper to create a Patient with at least one child element (name). */
    private static Patient createPatientWithName() {
        Patient p = new Patient();
        p.addName().setFamily("Doe").addGiven("John");
        return p;
    }

    @Test
    public void testToString_returnsBaseToString() {
        Patient patient = createPatientWithName();
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), patient);

        assertEquals(patient.toString(), accessor.toString());
    }

    @Test
    public void testChildren_returnsWrappedChildren() {
        Patient patient = createPatientWithName();
        SimpleAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Patient should have at least one child (e.g., name)
        assertThat(children, is(not(empty())));

        // Verify each child is a DummyPropertyAccessor wrapping the original child Base
        for (IPropertyAccessor childAcc : children) {
            assertTrue(childAcc instanceof DummyPropertyAccessor);
            DummyPropertyAccessor dummy = (DummyPropertyAccessor) childAcc;
            assertThat(dummy.wrapped, isIn(patient.children()));
        }
    }

    @Test
    public void testChildren_returnsImmutableList() {
        Patient patient = createPatientWithName();
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // ImmutableList throws UnsupportedOperationException on mutating operations
        try {
            children.add(null);
            fail("Expected UnsupportedOperationException when adding to ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildByName_existing_returnsAccessor() {
        Patient patient = createPatientWithName();
        SimpleAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        // "name" is a valid child name for Patient
        Optional<IPropertyAccessor> opt = accessor.getChildByName("name");
        assertTrue(opt.isPresent());

        IPropertyAccessor childAcc = opt.get();
        assertTrue(childAcc instanceof DummyPropertyAccessor);
        DummyPropertyAccessor dummy = (DummyPropertyAccessor) childAcc;
        assertEquals("Patient", dummy.wrapped.getClass().getSimpleName()); // the child is a Base element (e.g., HumanName)
    }

    @Test
    public void testGetChildByName_nonExisting_returnsEmpty() {
        Patient patient = createPatientWithName();
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), patient);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonExistingChild");
        assertFalse(opt.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildByName_nullName_throwsNPE() {
        Patient patient = createPatientWithName();
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), patient);

        // According to the underlying Base implementation, passing null should
        // result in a NullPointerException which we propagate.
        accessor.getChildByName(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullBase_throwsNPE() {
        // The Accessor constructor does not guard against null, so BaseAccessorR4
        // will store a null reference and later methods will NPE.
        new BaseAccessorR4(new SimpleAccessorCache(), null);
    }

    @Test
    public void testToString_nullBase_throwsNPE() {
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), null);
        try {
            accessor.toString();
            fail("Expected NullPointerException when base is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

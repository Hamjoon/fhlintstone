package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.HumanName;
import org.hl7.fhir.r4b.model.Identifier;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class BaseAccessorR4BTest {

    /**
     * Very small concrete implementation of {@link IPropertyAccessor} used only for the tests.
     * It simply wraps a {@link org.hl7.fhir.r4b.model.Base} instance and returns
     * deterministic dummy values for the other methods.
     */
    private static class SimplePropertyAccessor implements IPropertyAccessor {
        private final org.hl7.fhir.r4b.model.Base base;

        SimplePropertyAccessor(org.hl7.fhir.r4b.model.Base base) {
            this.base = base;
        }

        @Override
        public String getName() {
            // For testing we return the FHIR element name if available,
            // otherwise the simple class name.
            return base.getElementName() != null ? base.getElementName() : base.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            return "typeCode";
        }

        @Override
        public String getDefinition() {
            return "definition";
        }

        @Override
        public int getMinCardinality() {
            return 0;
        }

        @Override
        public int getMaxCardinality() {
            return 0;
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

    /**
     * Minimal {@link IAccessorCache} implementation that knows how to create a
     * {@link SimplePropertyAccessor} for any FHIR {@link org.hl7.fhir.r4b.model.Base}
     * object when the requested accessor type is {@link IPropertyAccessor}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by BaseAccessorR4B – return null to satisfy the interface.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (IPropertyAccessor.class.equals(accessorType) && modelObject instanceof org.hl7.fhir.r4b.model.Base) {
                return (T) new SimplePropertyAccessor((org.hl7.fhir.r4b.model.Base) modelObject);
            }
            return null;
        }
    }

    /**
     * Helper that builds a {@link Patient} with a few populated children.
     * The patient will have:
     * - an identifier
     * - a name (HumanName)
     * - the active flag set
     */
    private Patient buildSamplePatient() {
        Patient patient = new Patient();

        // identifier
        Identifier id = patient.addIdentifier();
        id.setSystem("http://hospital.org");
        id.setValue("12345");

        // name
        HumanName name = patient.addName();
        name.setFamily("Doe");
        name.addGiven("John");

        // active flag
        patient.setActive(true);

        return patient;
    }

    @Test
    public void testToStringDelegatesToBase() {
        Patient patient = new Patient();
        patient.setId("patient-1");
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleAccessorCache(), patient);

        assertEquals("BaseAccessorR4B.toString() must return the wrapped Base's toString()",
                patient.toString(),
                accessor.toString());
    }

    @Test
    public void testChildrenReturnsAccessorForEachChild() {
        Patient patient = buildSamplePatient();
        SimpleAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The number of children reported by the accessor must match the number
        // returned by the underlying Base's children() list.
        assertEquals("Number of children should match Base.children() size",
                patient.children().size(),
                children.size());

        // Every element in the list must be a non‑null IPropertyAccessor instance.
        for (IPropertyAccessor childAccessor : children) {
            assertNotNull("Child accessor must not be null", childAccessor);
            assertTrue("Child accessor must be instance of IPropertyAccessor",
                    childAccessor instanceof IPropertyAccessor);
        }
    }

    @Test
    public void testGetChildByNameExistingReturnsOptionalWithAccessor() {
        Patient patient = buildSamplePatient();
        SimpleAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, patient);

        // "active" is a known child name of Patient
        Optional<IPropertyAccessor> maybeAccessor = accessor.getChildByName("active");

        assertTrue("Optional should be present for existing child name", maybeAccessor.isPresent());
        IPropertyAccessor childAccessor = maybeAccessor.get();
        assertNotNull("Returned accessor must not be null", childAccessor);
        // The accessor's name (as implemented in SimplePropertyAccessor) should be "active"
        assertEquals("active", childAccessor.getName());
    }

    @Test
    public void testGetChildByNameNonExistingReturnsEmptyOptional() {
        Patient patient = buildSamplePatient();
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleAccessorCache(), patient);

        Optional<IPropertyAccessor> maybeAccessor = accessor.getChildByName("nonexistent-property");

        assertFalse("Optional should be empty for a name that does not exist", maybeAccessor.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullBase() {
        // The class does not explicitly guard against null, but the
        // subsequent calls would throw NPE. This test documents the expected
        // behaviour when a null Base is supplied.
        new BaseAccessorR4B(new SimpleAccessorCache(), null);
    }
}

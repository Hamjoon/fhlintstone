package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Identifier;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class BaseAccessorR4Test {

    /**
     * Very small concrete implementation of {@link IPropertyAccessor} used only for the
     * purpose of exercising {@link BaseAccessorR4}.  It simply wraps a {@link org.hl7.fhir.r4.model.Base}
     * instance and returns deterministic stub values for the other methods.
     */
    private static class StubPropertyAccessor implements IPropertyAccessor {
        private final org.hl7.fhir.r4.model.Base wrapped;

        StubPropertyAccessor(org.hl7.fhir.r4.model.Base wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String getName() {
            // Use the FHIR element name (lower‑case class simple name) – this is sufficient for our tests.
            return wrapped.getClass().getSimpleName().toLowerCase();
        }

        @Override
        public String getTypeCode() {
            return "stub";
        }

        @Override
        public String getDefinition() {
            return "stub definition";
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

    /**
     * Minimal {@link IAccessorCache} implementation that always returns a {@link StubPropertyAccessor}
     * for any {@link org.hl7.fhir.r4.model.Base} object.  The generic {@code getAccessor(Object)}
     * method is delegated to the typed version for convenience.
     */
    private static class StubAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The only accessor type we ever request in these tests is IPropertyAccessor.
            if (IPropertyAccessor.class.equals(accessorType) && modelObject instanceof org.hl7.fhir.r4.model.Base) {
                return (T) new StubPropertyAccessor((org.hl7.fhir.r4.model.Base) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type or model object");
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by BaseAccessorR4 in the current test suite.
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /** ----------------------------------------------------------------------
     *  toString()
     *  ---------------------------------------------------------------------- */
    @Test
    public void toString_returnsBaseToString() {
        Patient patient = new Patient();
        patient.setId("patient-123");

        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), patient);

        // The accessor should delegate directly to the wrapped Base's toString().
        assertEquals(patient.toString(), accessor.toString());
    }

    /** ----------------------------------------------------------------------
     *  children() – empty list
     *  ---------------------------------------------------------------------- */
    @Test
    public void children_returnsEmptyListWhenBaseHasNoChildren() {
        Patient emptyPatient = new Patient(); // no fields set → no children
        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), emptyPatient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        assertTrue("Expected no children", children.isEmpty());
    }

    /** ----------------------------------------------------------------------
     *  children() – non‑empty list
     *  ---------------------------------------------------------------------- */
    @Test
    public void children_returnsWrappedChildren() {
        // Build a Patient with a single Identifier child.
        Patient patient = new Patient();
        Identifier identifier = patient.addIdentifier();
        identifier.setSystem("http://example.org");
        identifier.setValue("ABC-123");

        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The patient now has exactly one child (the Identifier we added).
        assertEquals("Patient should have exactly one child", 1, children.size());

        IPropertyAccessor childAccessor = children.get(0);
        assertNotNull("Child accessor must not be null", childAccessor);

        // Our StubPropertyAccessor reports the name as the lower‑case class name.
        assertEquals("identifier", childAccessor.getName());
    }

    /** ----------------------------------------------------------------------
     *  getChildByName() – existing child
     *  ---------------------------------------------------------------------- */
    @Test
    public void getChildByName_returnsOptionalWhenChildExists() {
        Patient patient = new Patient();
        patient.addIdentifier().setSystem("urn:test").setValue("XYZ");

        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), patient);

        Optional<IPropertyAccessor> maybeAccessor = accessor.getChildByName("identifier");

        assertTrue("Expected child to be present", maybeAccessor.isPresent());
        IPropertyAccessor childAccessor = maybeAccessor.get();

        // Verify that the returned accessor wraps the expected type.
        assertEquals("identifier", childAccessor.getName());
    }

    /** ----------------------------------------------------------------------
     *  getChildByName() – non‑existing child
     *  ---------------------------------------------------------------------- */
    @Test
    public void getChildByName_returnsEmptyOptionalWhenChildDoesNotExist() {
        Patient patient = new Patient(); // no identifier added
        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), patient);

        Optional<IPropertyAccessor> maybeAccessor = accessor.getChildByName("nonexistent");

        assertFalse("Expected empty Optional for unknown child name", maybeAccessor.isPresent());
    }

    /** ----------------------------------------------------------------------
     *  Integration sanity check: children() and getChildByName() are consistent.
     *  ---------------------------------------------------------------------- */
    @Test
    public void childrenAndGetChildByName_areConsistent() {
        Patient patient = new Patient();
        patient.addIdentifier().setSystem("urn:sys").setValue("val1");
        patient.addIdentifier().setSystem("urn:sys2").setValue("val2");

        BaseAccessorR4 accessor = new BaseAccessorR4(new StubAccessorCache(), patient);

        // children() should contain two Identifier accessors.
        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertEquals(2, children.size());

        // getChildByName("identifier") returns the *first* identifier accessor.
        Optional<IPropertyAccessor> opt = accessor.getChildByName("identifier");
        assertTrue(opt.isPresent());
        IPropertyAccessor byName = opt.get();

        // The accessor returned by getChildByName should be one of the elements from children().
        boolean found = children.stream().anyMatch(c -> c == byName);
        assertTrue("Accessor returned by getChildByName should be present in the children list", found);
    }
}

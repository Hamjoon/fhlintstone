package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Identifier;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class BaseAccessorR4Test {

    /**
     * Very small in‑memory implementation of {@link IAccessorCache}. It simply maps a model
     * object (a {@link org.hl7.fhir.r4.model.Base} instance) to a pre‑created
     * {@link IPropertyAccessor}.  This satisfies the “no mocking” rule while still
     * giving us full control over what the cache returns.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IPropertyAccessor> map = new HashMap<>();

        /** registers an accessor for a given model object */
        void register(Object modelObject, IPropertyAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used by BaseAccessorR4, but required by the interface
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) map.get(modelObject);
        }
    }

    /**
     * Minimal concrete implementation of {@link IPropertyAccessor}.  Only the methods
     * needed for the tests are implemented; everything else returns sensible defaults.
     */
    private static class DummyPropertyAccessor implements IPropertyAccessor {
        private final String name;

        DummyPropertyAccessor(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public String getTypeCode() { return "type"; }
        @Override public String getDefinition() { return "definition"; }
        @Override public int getMinCardinality() { return 0; }
        @Override public int getMaxCardinality() { return 1; }
        @Override public ImmutableList<IBaseAccessor> getValues() { return ImmutableList.of(); }
        @Override public boolean hasValues() { return false; }
        @Override public boolean isList() { return false; }
    }

    /** Helper that builds a {@link Patient} with a deterministic set of children. */
    private Patient buildPatient() {
        Patient p = new Patient();

        // child 1 – HumanName (field name)
        HumanName name = p.addName();
        name.setFamily("Doe");
        name.addGiven("John");

        // child 2 – Identifier (field identifier)
        Identifier id = p.addIdentifier();
        id.setSystem("urn:example");
        id.setValue("12345");

        return p;
    }

    /** Populate a {@link SimpleAccessorCache} with dummy property accessors for every child of the given base. */
    private SimpleAccessorCache buildCacheForChildren(Patient patient) {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        for (org.hl7.fhir.r4.model.Base child : patient.children()) {
            // use the child's FHIR element name as the accessor name – this mirrors what a real accessor would expose
            String childName = child.fhirType(); // e.g. "HumanName" or "Identifier"
            cache.register(child, new DummyPropertyAccessor(childName));
        }
        // also register the Patient itself (some callers may request it)
        cache.register(patient, new DummyPropertyAccessor("Patient"));
        return cache;
    }

    @Test
    public void testToString_ReturnsBaseToString() {
        Patient patient = buildPatient();
        SimpleAccessorCache cache = buildCacheForChildren(patient);
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertEquals("BaseAccessorR4.toString() should delegate to the wrapped Base",
                patient.toString(),
                accessor.toString());
    }

    @Test
    public void testChildren_ReturnsAllChildrenWrappedByCache() {
        Patient patient = buildPatient();
        SimpleAccessorCache cache = buildCacheForChildren(patient);
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The patient we built has exactly two children (name & identifier)
        assertEquals("Number of children should match the underlying Base", 2, children.size());

        // Verify that each returned accessor corresponds to the correct underlying child
        for (IPropertyAccessor childAccessor : children) {
            // The dummy accessor name is the FHIR type of the underlying child
            String expectedName = childAccessor.getName(); // e.g. "HumanName" or "Identifier"
            assertTrue("Returned accessor should be one we registered in the cache",
                    expectedName.equals("HumanName") || expectedName.equals("Identifier"));
        }
    }

    @Test
    public void testGetChildByName_Found() {
        Patient patient = buildPatient();
        SimpleAccessorCache cache = buildCacheForChildren(patient);
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        // "name" is a valid child name for Patient (it resolves to the HumanName list)
        Optional<IPropertyAccessor> opt = accessor.getChildByName("name");
        assertTrue("Child 'name' should be present", opt.isPresent());

        IPropertyAccessor accessorReturned = opt.get();
        // The dummy accessor we registered for the HumanName child reports its FHIR type as "HumanName"
        assertEquals("HumanName", accessorReturned.getName());
    }

    @Test
    public void testGetChildByName_NotFound() {
        Patient patient = buildPatient();
        SimpleAccessorCache cache = buildCacheForChildren(patient);
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistentField");
        assertFalse("Non‑existent child should result in Optional.empty()", opt.isPresent());
    }

    @Test
    public void testChildren_EmptyWhenBaseHasNoChildren() {
        // Create a Base that has no children – a simple Patient without any fields set
        Patient emptyPatient = new Patient(); // no names, no identifiers, etc.
        SimpleAccessorCache cache = buildCacheForChildren(emptyPatient);
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, emptyPatient);

        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertTrue("Children list should be empty when the underlying Base has no children", children.isEmpty());
    }
}

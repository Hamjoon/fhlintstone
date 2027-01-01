package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR5Test {

    /* --------------------------------------------------------------------- */
    /*  Helper / stub implementations                                         */
    /* --------------------------------------------------------------------- */

    /** Minimal stub for ICanonicalTypeAccessor – wraps a CanonicalType */
    private static class StubCanonicalAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType canonical;

        StubCanonicalAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }
    }

    /** Minimal cache that can create a StubCanonicalAccessor for CanonicalType objects */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            return null; // not needed for the current tests
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject,
                                                                          Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new StubCanonicalAccessor((CanonicalType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor request");
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1️⃣  Basic behaviour tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCode_whenCodeIsSet_returnsOptionalWithValue() {
        TypeRefComponent trc = new TypeRefComponent();
        trc.setCode("Patient");

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        Optional<String> result = accessor.getCode();

        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("Patient", result.get());
    }

    @Test
    public void testGetCode_whenCodeNotSet_returnsEmptyOptional() {
        TypeRefComponent trc = new TypeRefComponent(); // no code set

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        Optional<String> result = accessor.getCode();

        assertFalse("Expected empty Optional when code is missing", result.isPresent());
    }

    @Test
    public void testGetProfile_whenNoProfile_returnsEmptyImmutableList() {
        TypeRefComponent trc = new TypeRefComponent(); // no profiles added

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull("Resulting list must not be null", profiles);
        assertTrue("List should be empty when no profiles are present", profiles.isEmpty());

        // ImmutableList must throw UnsupportedOperationException on modification attempts
        assertThrows(UnsupportedOperationException.class, () -> profiles.add(null));
    }

    @Test
    public void testGetProfile_whenProfilesExist_returnsImmutableListOfAccessors() {
        CanonicalType p1 = new CanonicalType("http://example.org/StructureDefinition/One");
        CanonicalType p2 = new CanonicalType("http://example.org/StructureDefinition/Two");

        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(p1);
        trc.addProfile(p2);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        assertEquals("Two profile accessors expected", 2, result.size());
        assertEquals(p1.getValue(), result.get(0).getValue().orElse(null));
        assertEquals(p2.getValue(), result.get(1).getValue().orElse(null));

        // Verify immutability
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    /* --------------------------------------------------------------------- */
    /*  2️⃣  Edge‑case / exception tests                                      */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        new ElementTypeRefComponentAccessorR5(null, new TypeRefComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetProfile_nullProfileElement_throwsNPE() {
        // Create a TypeRefComponent whose internal profile list contains a null entry.
        // We achieve this by subclassing only the getter (the rest of the class works normally).
        TypeRefComponent trc = new TypeRefComponent() {
            @Override
            public java.util.List<CanonicalType> getProfile() {
                java.util.List<CanonicalType> list = new java.util.ArrayList<>();
                list.add(null); // illegal entry
                return list;
            }
        };

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        // The call should encounter the null entry and propagate NPE.
        accessor.getProfile();
    }

    @Test
    public void testGetProfile_originalListModificationDoesNotAffectReturnedList() {
        CanonicalType p = new CanonicalType("http://example.org/StructA");
        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(p);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getProfile();
        assertEquals(1, firstCall.size());

        // Mutate the underlying TypeRefComponent after the accessor has been created
        trc.getProfile().clear();

        // The accessor must still return the snapshot taken earlier.
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();
        assertEquals(1, secondCall.size());
        assertEquals(p.getValue(), secondCall.get(0).getValue().orElse(null));
    }

    @Test
    public void testGetProfile_largeNumberOfProfiles_allReturned() {
        TypeRefComponent trc = new TypeRefComponent();
        final int COUNT = 50;
        for (int i = 0; i < COUNT; i++) {
            trc.addProfile(new CanonicalType("urn:uuid:" + i));
        }

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(new StubAccessorCache(), trc);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();
        assertEquals("All profiles should be present", COUNT, result.size());

        // Spot‑check a few entries
        assertEquals("urn:uuid:0", result.get(0).getValue().orElse(null));
        assertEquals("urn:uuid:25", result.get(25).getValue().orElse(null));
        assertEquals("urn:uuid:49", result.get(49).getValue().orElse(null));
    }
}

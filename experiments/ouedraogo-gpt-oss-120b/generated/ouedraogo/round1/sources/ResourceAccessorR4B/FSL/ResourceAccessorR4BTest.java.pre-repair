package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR4BTest {

    /**
     * Simple stub implementation of {@link IAccessorCache} used only to satisfy the constructor.
     */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    @Test
    public void testGetId_whenResourceHasId_returnsOptionalWithId() {
        // arrange
        Patient patient = new Patient();
        patient.setId("patient-123");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(new DummyAccessorCache(), patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertTrue("Expected Optional to be present when id is set", idOpt.isPresent());
        assertEquals("patient-123", idOpt.get());
    }

    @Test
    public void testGetId_whenResourceHasNoId_returnsEmptyOptional() {
        // arrange
        Patient patient = new Patient(); // no id set
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(new DummyAccessorCache(), patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertFalse("Expected Optional to be empty when id is not set", idOpt.isPresent());
    }

    @Test
    public void testGetId_isIdStableAcrossCalls() {
        // arrange
        Patient patient = new Patient();
        patient.setId("stable-id");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(new DummyAccessorCache(), patient);

        // act & assert – call multiple times
        for (int i = 0; i < 3; i++) {
            Optional<String> idOpt = accessor.getId();
            assertTrue(idOpt.isPresent());
            assertEquals("stable-id", idOpt.get());
        }
    }

    @Test
    public void testConstructor_storesProvidedResourceViaReflection() throws Exception {
        // arrange
        Patient patient = new Patient();
        patient.setId("reflected-id");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(new DummyAccessorCache(), patient);

        // use reflection to read the private field 'resource'
        Field resourceField = ResourceAccessorR4B.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object storedResource = resourceField.get(accessor);

        // assert
        assertSame("The internal resource field should reference the instance passed to the constructor",
                patient, storedResource);
    }

    @Test
    public void testConstructor_allowsNullCache() {
        // arrange
        Patient patient = new Patient();
        patient.setId("null-cache-id");

        // act – pass null as the cache (the class does not use the cache for getId)
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(null, patient);

        // assert – getId still works
        Optional<String> idOpt = accessor.getId();
        assertTrue(idOpt.isPresent());
        assertEquals("null-cache-id", idOpt.get());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_throwsWhenResourceIsNull() {
        // The BaseAccessorR4B constructor expects a non‑null Base (the FHIR Resource
        // is a subclass of Base). Passing null should provoke a NPE somewhere in the
        // superclass; we verify that the exception propagates.
        new ResourceAccessorR4B(new DummyAccessorCache(), null);
    }
}

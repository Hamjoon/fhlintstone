package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ResourceAccessorR4}.
 *
 * These tests focus on the public contract of {@code ResourceAccessorR4},
 * especially the {@code getId()} method, and verify that the accessor can be
 * instantiated with a real {@link org.hl7.fhir.r4.model.Resource} implementation
 * (here a {@link Patient}) together with a mocked {@link IAccessorCache}.
 *
 * The tests are written with JUnit 4 and use only the classes, constructors,
 * and methods that are part of the supplied source code or its declared
 * dependencies.
 */
public class ResourceAccessorR4Test {

    /**
     * Helper that creates a mock {@link IAccessorCache}. The cache is not used
     * by the current implementation of {@code ResourceAccessorR4}, but the
     * constructor requires it, so we provide a harmless mock.
     */
    private IAccessorCache mockCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    @Test
    public void constructor_shouldAcceptValidResource_andNotThrow() {
        Patient patient = new Patient();               // a concrete Resource subclass
        IAccessorCache cache = mockCache();

        // No exception should be thrown
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        // Basic sanity check – the accessor’s toString (inherited from BaseAccessorR4)
        // should return a non‑null, non‑empty string.
        assertThat(accessor.toString(), not(isEmptyOrNullString()));
    }

    @Test
    public void getId_shouldReturnOptionalContainingId_whenResourceHasId() {
        Patient patient = new Patient();
        patient.setId("patient-123");                  // set a logical id
        IAccessorCache cache = mockCache();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOptional = accessor.getId();

        assertTrue("Expected id to be present", idOptional.isPresent());
        assertEquals("patient-123", idOptional.get());
    }

    @Test
    public void getId_shouldReturnEmptyOptional_whenResourceHasNoId() {
        Patient patient = new Patient();               // no id set
        IAccessorCache cache = mockCache();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOptional = accessor.getId();

        assertFalse("Expected id to be absent", idOptional.isPresent());
    }

    @Test
    public void getId_shouldReturnEmptyOptional_whenIdIsBlankString() {
        Patient patient = new Patient();
        patient.setId("");                            // blank id – HAPI treats it as “no id”
        IAccessorCache cache = mockCache();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOptional = accessor.getId();

        // According to the HAPI implementation, a blank id results in hasId() == false
        assertFalse("Expected id to be absent for blank string", idOptional.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNPE_whenResourceIsNull() {
        IAccessorCache cache = mockCache();

        // The BaseAccessorR4 constructor ultimately calls super(cache, (Base) null)
        // which will lead to a NPE when the superclass tries to use the Base argument.
        // This test confirms the defensive behavior.
        new ResourceAccessorR4(cache, null);
    }
}

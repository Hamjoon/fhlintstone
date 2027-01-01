package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResourceAccessorR4}.
 *
 * <p>The class under test owns exactly two pieces of behaviour:
 * <ul>
 *   <li>its constructor, which wires the wrapped {@link Resource} into the accessor hierarchy,</li>
 *   <li>{@link ResourceAccessorR4#getId()}, which maps {@code resource.hasId()} onto
 *       {@code Optional.of(id)} or {@code Optional.empty()}.</li>
 * </ul>
 *
 * <p>No collaborator of this library is mocked or subclassed: {@link IAccessorCache} is passed as
 * {@code null}, which is legal because neither the constructor chain nor {@code getId()} dereferences
 * it. The privately generated {@code getResource()} getter is not reachable from a test class and is
 * therefore verified indirectly through {@code getId()}.
 */
public class ResourceAccessorR4Test {

    /** A realistic FHIR logical id (UUID shaped). */
    private static final String PATIENT_ID = "0d1f2c3a-1b2c-4d5e-9f60-718293a4b5c6";

    /** Placeholder stand-in for a cache: never consulted by the code under test. */
    private static final IAccessorCache NO_CACHE = null;

    private Patient patient;
    private ResourceAccessorR4 accessor;

    @Before
    public void setUp() {
        patient = new Patient();
        patient.setId(PATIENT_ID);
        accessor = new ResourceAccessorR4(NO_CACHE, patient);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    /**
     * Typical use case: the constructor must produce a fully wired accessor that satisfies every
     * level of the accessor hierarchy.
     */
    @Test
    public void constructorWrapsResourceAndHonoursTheAccessorContracts() {
        Resource resource = new Patient();
        resource.setId("contract-check");

        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, resource);

        assertNotNull(underTest);
        assertThat(underTest, Matchers.instanceOf(ResourceAccessorR4.class));
        assertThat(underTest, Matchers.instanceOf(IResourceAccessor.class));
        assertThat(underTest, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(underTest, Matchers.instanceOf(BaseAccessorR4.class));
        assertThat(underTest, Matchers.instanceOf(Accessor.class));
    }

    /**
     * Replacement for the withdrawn "cache interaction" test: id resolution must not depend on a
     * registered cache, so a {@code null} cache is harmless here.
     */
    @Test
    public void idResolutionDoesNotDependOnTheAccessorCache() {
        Resource resource = new Patient();
        resource.setId("cache-independent");

        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, resource);

        assertEquals(Optional.of("cache-independent"), underTest.getId());
    }

    /**
     * Error scenario: wrapping nothing at all is not supported. Depending on where the guard lives
     * (constructor chain or {@code getId()}), the failure surfaces as a {@link NullPointerException};
     * both routes are accepted by this expectation.
     */
    @Test(expected = NullPointerException.class)
    public void getIdFailsWhenThereIsNoResourceToWrap() {
        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, null);

        underTest.getId();
    }

    // ------------------------------------------------------------------
    // getId() - happy path
    // ------------------------------------------------------------------

    /**
     * Typical use case: a resource carrying an id yields a present {@link Optional} with the raw id.
     */
    @Test
    public void getIdReturnsTheIdOfTheWrappedResource() {
        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("an identified resource must produce a present id", id.isPresent());
        assertEquals(PATIENT_ID, id.get());
        assertThat(id, Matchers.equalTo(Optional.of(PATIENT_ID)));
    }

    /**
     * The accessor is consumed through its interface type by the rest of the framework; the id must
     * resolve identically in that position.
     */
    @Test
    public void getIdIsAvailableThroughTheIResourceAccessorInterface() {
        IResourceAccessor asInterface = accessor;

        assertEquals(Optional.of(PATIENT_ID), asInterface.getId());
    }

    /**
     * Behavioural contract of the wrapper: it holds a reference to the very same resource instance,
     * so an id assigned after construction becomes visible immediately.
     */
    @Test
    public void getIdTracksIdsAssignedAfterConstruction() {
        Resource lateIdentifier = new Patient();
        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, lateIdentifier);

        assertFalse("a freshly created resource has no id", underTest.getId().isPresent());

        lateIdentifier.setId("assigned-later");

        assertEquals(Optional.of("assigned-later"), underTest.getId());
    }

    /**
     * Repeatability and side-effect freedom: repeated calls stay stable and the wrapped resource is
     * neither altered nor depleted by reading the id.
     */
    @Test
    public void getIdIsRepeatableAndLeavesTheResourceUntouched() {
        assertEquals(Optional.of(PATIENT_ID), accessor.getId());
        assertEquals(Optional.of(PATIENT_ID), accessor.getId());

        assertTrue("reading the id must not clear the resource id", patient.hasId());
        assertEquals(PATIENT_ID, patient.getId());
    }

    /**
     * Variety of resource kinds and id shapes: the accessor is generic over {@link Resource}, so
     * bundles, observations and patients alike must resolve.
     */
    @Test
    public void getIdWorksForEveryResourceKindAndIdShape() {
        Resource bundle = new Bundle();
        bundle.setId("bundle-42");

        Resource observation = new Observation();
        observation.setId("urn:uuid:59f1f486-ebcb-4cd9-bdc9-6b21d46bcbc01");

        Resource practitioner = new Patient();
        practitioner.setId("Practitioner-1");

        assertEquals(Optional.of("bundle-42"), new ResourceAccessorR4(NO_CACHE, bundle).getId());
        assertEquals(Optional.of("urn:uuid:59f1f486-ebcb-4cd9-bdc9-6b21d46bcbc01"),
                new ResourceAccessorR4(NO_CACHE, observation).getId());
        assertEquals(Optional.of("Practitioner-1"),
                new ResourceAccessorR4(NO_CACHE, practitioner).getId());
    }

    /**
     * Per-instance isolation: two accessors report their own resource's id, while two accessors
     * built around the same resource agree.
     */
    @Test
    public void separateAccessorsReportTheIdOfTheirOwnResource() {
        Resource other = new Patient();
        other.setId("other-patient");
        ResourceAccessorR4 otherAccessor = new ResourceAccessorR4(NO_CACHE, other);

        assertEquals(Optional.of("other-patient"), otherAccessor.getId());
        assertEquals(Optional.of(PATIENT_ID), accessor.getId());

        Resource shared = new Patient();
        shared.setId("shared-id");
        assertEquals(new ResourceAccessorR4(NO_CACHE, shared).getId(),
                new ResourceAccessorR4(NO_CACHE, shared).getId());
    }

    // ------------------------------------------------------------------
    // getId() - alternative branch
    // ------------------------------------------------------------------

    /**
     * Alternative branch: a resource that never received an id makes {@code hasId()} false, so
     * {@code getId()} must degrade to an empty {@link Optional} instead of returning {@code null}
     * or throwing.
     */
    @Test
    public void getIdReturnsEmptyOptionalWhenTheResourceCarriesNoId() {
        Resource unnamed = new Patient(); // deliberately never assigned an id
        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, unnamed);

        Optional<String> id = underTest.getId();

        assertNotNull("getId() must never return null", id);
        assertFalse(id.isPresent());
        assertThat(id, Matchers.<Optional<String>>equalTo(Optional.empty()));
    }

    /**
     * The empty result is stable and survives further reads of the same unidentified resource.
     */
    @Test
    public void emptyIdResultIsStableAcrossRepeatedCalls() {
        Resource unnamed = new Patient();
        ResourceAccessorR4 underTest = new ResourceAccessorR4(NO_CACHE, unnamed);

        assertEquals(Optional.empty(), underTest.getId());
        assertEquals(Optional.empty(), underTest.getId());
        assertFalse(unnamed.hasId());
    }
}

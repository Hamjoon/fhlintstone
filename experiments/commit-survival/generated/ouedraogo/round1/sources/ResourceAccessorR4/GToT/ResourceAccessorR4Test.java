/*
 * Test suite for ResourceAccessorR4 (FHIR R4).
 *
 * Covers:
 *   - construction / object wiring
 *   - getId() happy path
 *   - getId() boundary & edge cases (missing id, cleared id, exotic ids, resource subtypes,
 *     late mutation of the wrapped resource, repeated invocations, duplicate accessors)
 *   - consumer error scenario (Optional.get() on an absent value)
 *   - Lombok-generated equals()/hashCode() contract basics
 *   - shallow verification of inherited BaseAccessorR4 behaviour
 *
 * Notes on deliberately untested scenarios:
 *   - getResource() is @Getter(AccessLevel.PRIVATE) -> not part of the public API.
 *   - null cache / null resource: no null-handling is specified by the class or by the
 *     published dependency signatures, therefore no exception is asserted here.
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link ResourceAccessorR4}.
 */
public class ResourceAccessorR4Test {

    /**
     * The accessor cache is an opaque collaborator handle that is mandatory for the
     * constructor but is never touched by the code under test, therefore a plain mock
     * instance is sufficient - no stubbing and no behaviour verification is required.
     */
    private IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    // ------------------------------------------------------------------
    // 1. Constructor / object creation
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesWrapperAroundGivenResource() {
        Resource patient = new Patient();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertNotNull("The wrapper must be created", accessor);
    }

    @Test
    public void constructorProducesObjectHonouringAllAccessorContracts() {
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), new Patient());

        assertTrue("Must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("Must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("Must implement IAccessor", accessor instanceof IAccessor);
        assertTrue("Must extend BaseAccessorR4", accessor instanceof BaseAccessorR4);
    }

    @Test
    public void twoIndependentAccessorsCanBeCreatedForTheSameResource() {
        Patient patient = new Patient();
        patient.setId("shared-id");

        ResourceAccessorR4 first = new ResourceAccessorR4(newCache(), patient);
        ResourceAccessorR4 second = new ResourceAccessorR4(newCache(), patient);

        assertNotSame("Each construction yields its own wrapper", first, second);
        assertEquals("Both wrappers must expose the same id", first.getId(), second.getId());
    }

    // ------------------------------------------------------------------
    // 2. getId() - basic functionality
    // ------------------------------------------------------------------

    @Test
    public void getIdReturnsWrappedIdWhenResourceHasId() {
        Patient patient = new Patient();
        patient.setId("patient-4711");

        Optional<String> id = new ResourceAccessorR4(newCache(), patient).getId();

        assertNotNull("getId() always returns an Optional, never null", id);
        assertTrue("The id must be present", id.isPresent());
        assertEquals("patient-4711", id.get());
        assertEquals("The accessor must mirror the wrapped resource", patient.getId(), id.get());
    }

    @Test
    public void getIdReturnsEmptyOptionalWhenResourceHasNoId() {
        Resource patient = new Patient();
        assertFalse("Pre-condition: fixture must not carry an id", patient.hasId());

        Optional<String> id = new ResourceAccessorR4(newCache(), patient).getId();

        assertNotNull("getId() always returns an Optional, never null", id);
        assertFalse("No id must map to Optional.empty()", id.isPresent());
        assertEquals(Optional.empty(), id);
    }

    // ------------------------------------------------------------------
    // 3. getId() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void getIdWorksIndependentlyOfTheConcreteResourceType() {
        Bundle bundle = new Bundle();
        bundle.setId("bundle-1");
        OperationOutcome outcome = new OperationOutcome();
        outcome.setId("outcome-1");
        Resource idLess = new Patient();

        assertEquals(Optional.of("bundle-1"),
                new ResourceAccessorR4(newCache(), bundle).getId());
        assertEquals(Optional.of("outcome-1"),
                new ResourceAccessorR4(newCache(), outcome).getId());
        assertEquals(Optional.empty(),
                new ResourceAccessorR4(newCache(), idLess).getId());
    }

    @Test
    public void getIdHandlesUnusualIdPayloads() {
        String[] ids = {
            "a1B2_c3-D4.e5",
            "urn:uuid:5f2b1c9e-9c1d-4b64-b0f4-1a2b3c4d5e6f",
            "\u00e4\u00f6\u00fc-\u65e5\u672c-\u00dc",
            repeat('x', 512)
        };

        for (String candidate : ids) {
            Patient patient = new Patient();
            patient.setId(candidate);

            Optional<String> id = new ResourceAccessorR4(newCache(), patient).getId();

            assertTrue("Id '" + candidate.substring(0, Math.min(20, candidate.length())) + "...' must be present",
                    id.isPresent());
            assertEquals(candidate, id.get());
        }
    }

    @Test
    public void getIdReflectsLaterChangesOfTheWrappedResource() {
        Patient patient = new Patient();
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertFalse("Freshly wrapped resource carries no id", accessor.getId().isPresent());

        patient.setId("assigned-after-wrapping");
        assertEquals("The accessor wraps the resource by reference",
                Optional.of("assigned-after-wrapping"), accessor.getId());

        patient.setId(null);
        assertFalse("Clearing the id must fall back to Optional.empty()",
                accessor.getId().isPresent());
    }

    @Test
    public void getIdIsRepeatableAndConsistent() {
        Patient patient = new Patient();
        patient.setId("stable-id");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        Optional<String> firstCall = accessor.getId();
        Optional<String> secondCall = accessor.getId();

        assertEquals("Successive calls must not drift apart", firstCall, secondCall);
        assertEquals(Optional.of("stable-id"), firstCall);
        assertThat("Result must be a well-formed Optional", firstCall, Matchers.notNullValue());
    }

    // ------------------------------------------------------------------
    // 4. Error scenario: misuse of the returned Optional
    // ------------------------------------------------------------------

    @Test
    public void readingAnAbsentIdDirectlyThrowsNoSuchElement() {
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), new Patient());

        try {
            accessor.getId().get();
            fail("Expected a NoSuchElementException when reading an absent id");
        } catch (NoSuchElementException expected) {
            assertNotNull("The JDK supplies a message for this failure", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // 5. Generated object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndRejectsForeignObjects() {
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), new Patient());

        assertEquals("Equality must be reflexive", accessor, accessor);
        assertNotEquals("null can never be equal", accessor, null);
        assertNotEquals("Foreign types are rejected", accessor, "not-an-accessor");
        assertNotEquals("Wrapped models are not compared to raw resources", accessor, new Patient());
    }

    @Test
    public void hashCodeIsStableAcrossInvocations() {
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), new Patient());

        assertEquals("hashCode() must be deterministic", accessor.hashCode(), accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // 6. Shallow check that inherited BaseAccessorR4 behaviour stays reachable
    // ------------------------------------------------------------------

    @Test
    public void inheritedBaseAccessorBehaviourRemainsAvailable() {
        Patient patient = new Patient();
        patient.setId("wired-up");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        List<IPropertyAccessor> children = accessor.children();
        assertNotNull("children() must be delegated to BaseAccessorR4", children);

        Optional<IPropertyAccessor> unknownChild = accessor.getChildByName("noSuchProperty");
        assertNotNull("getChildByName() must always hand back an Optional", unknownChild);

        assertNotNull("toString() is provided by the inherited implementation",
                accessor.toString());
    }
}

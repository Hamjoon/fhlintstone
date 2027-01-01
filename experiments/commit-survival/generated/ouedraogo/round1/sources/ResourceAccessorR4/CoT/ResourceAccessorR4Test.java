package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import java.util.Optional;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 tests for {@link ResourceAccessorR4}.
 *
 * <p>The accessor only stores the wrapped {@link Resource} (plus the inherited
 * {@code IAccessorCache} reference of {@link BaseAccessorR4}) and exposes the logical id,
 * therefore the tests concentrate on the id delegation, the {@link Optional} contract and
 * the inherited accessor surface.</p>
 */
public class ResourceAccessorR4Test {

    private static final String ID = "patient-42";

    private Patient patient;
    private ResourceAccessorR4 accessor;

    @Before
    public void setUp() {
        patient = new Patient();
        patient.setId(ID);
        accessor = newAccessor(patient);
    }

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Creates an accessor. The cache is pure book-keeping for the accessor registry and is
     * not touched by {@code getId()}, so a "no cache" placeholder is used - no mocking needed.
     */
    private static ResourceAccessorR4 newAccessor(Resource resource) {
        return new ResourceAccessorR4((IAccessorCache) null, resource);
    }

    /**
     * Verifies the central invariant: the presence of the id returned by the accessor must
     * always mirror {@link Resource#hasId()} and the value must be handed out verbatim.
     */
    private static void assertIdBehaviourMatchesResource(ResourceAccessorR4 target, Resource resource) {
        Optional<String> id = target.getId();
        assertNotNull("getId() must never return null", id);
        assertEquals("id presence must match Resource#hasId()", resource.hasId(), id.isPresent());
        if (resource.hasId()) {
            assertEquals("id must be exposed verbatim", resource.getId(), id.get());
        } else {
            assertEquals(Optional.empty(), id);
        }
    }

    /* ------------------------------------------------------------------ */
    /* constructor / type contract                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorCreatesConcreteR4ResourceAccessor() {
        ResourceAccessorR4 target = newAccessor(patient);

        assertNotNull(target);
        assertEquals(ResourceAccessorR4.class, target.getClass());
        assertTrue("must implement IResourceAccessor", target instanceof IResourceAccessor);
        assertTrue("must implement IBaseAccessor", target instanceof IBaseAccessor);
        assertTrue("must implement IAccessor", target instanceof IAccessor);
        assertTrue("must extend BaseAccessorR4", target instanceof BaseAccessorR4);
        assertTrue("must extend Accessor", target instanceof Accessor);
    }

    @Test
    public void testConstructorWorksWithoutAnAccessorCache() {
        Patient withoutCacheRegistration = new Patient();
        withoutCacheRegistration.setId("unregistered");

        ResourceAccessorR4 target = newAccessor(withoutCacheRegistration);

        assertEquals(Optional.of("unregistered"), target.getId());
    }

    @Test
    public void testAccessorIsUsableThroughTheIResourceAccessorInterface() {
        IResourceAccessor asInterface = newAccessor(patient);

        assertThat(asInterface, notNullValue());
        assertThat(asInterface.getId().isPresent(), is(true));
        assertThat(asInterface.getId().get(), is(ID));
    }

    /* ------------------------------------------------------------------ */
    /* getId() - basic functionality                                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetIdReturnsWrappedIdWhenResourceHasAnId() {
        Optional<String> id = accessor.getId();

        assertNotNull(id);
        assertTrue(id.isPresent());
        assertEquals(ID, id.get());
        assertEquals(Optional.of(ID), id);
    }

    @Test
    public void testGetIdReturnsEmptyOptionalWhenResourceHasNoId() {
        Patient withoutId = new Patient();
        ResourceAccessorR4 target = newAccessor(withoutId);

        Optional<String> id = target.getId();

        assertNotNull(id);
        assertFalse(id.isPresent());
        assertEquals(Optional.empty(), id);
        assertFalse("Optional must not carry a value", id.isPresent());
    }

    @Test
    public void testGetIdIsIdempotentAcrossInvocations() {
        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();
        Optional<String> third = accessor.getId();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(Optional.of(ID), first);
    }

    @Test
    public void testGetIdReflectsIdAssignedAfterConstruction() {
        Patient lateId = new Patient();
        ResourceAccessorR4 target = newAccessor(lateId);

        assertFalse("no id before assignment", target.getId().isPresent());

        lateId.setId("assigned-later");

        assertEquals(Optional.of("assigned-later"), target.getId());
    }

    @Test
    public void testGetIdReflectsChangedIdOfTheWrappedResource() {
        patient.setId("first-value");
        assertEquals(Optional.of("first-value"), accessor.getId());

        patient.setId("second-value");

        assertEquals(Optional.of("second-value"), accessor.getId());
    }

    @Test
    public void testGetIdPresenceMirrorsResourceHasIdForVariousResources() {
        Resource[] resources = new Resource[]{
                new Patient(),
                new Observation(),
                new Encounter(),
                new Practitioner(),
                new Bundle()
        };

        for (Resource resource : resources) {
            ResourceAccessorR4 target = newAccessor(resource);
            assertIdBehaviourMatchesResource(target, resource);
        }
    }

    /* ------------------------------------------------------------------ */
    /* getId() - edge cases                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetIdHandlesEmptyStringId() {
        Patient emptyId = new Patient();
        emptyId.setId("");

        ResourceAccessorR4 target = newAccessor(emptyId);

        assertIdBehaviourMatchesResource(target, emptyId);
    }

    @Test
    public void testGetIdHandlesBlankAndWhitespaceOnlyIds() {
        String[] blanks = {" ", "   ", "\t", "\n"};

        for (String blank : blanks) {
            Patient resource = new Patient();
            resource.setId(blank);

            ResourceAccessorR4 target = newAccessor(resource);

            assertIdBehaviourMatchesResource(target, resource);
        }
    }

    @Test
    public void testGetIdHandsOutCompositeIdVerbatim() {
        Patient composite = new Patient();
        composite.setId("Patient/1234/_history/2");

        ResourceAccessorR4 target = newAccessor(composite);

        assertIdBehaviourMatchesResource(target, composite);
        assertEquals("Patient/1234/_history/2", target.getId().orElse(null));
    }

    @Test
    public void testGetIdHandlesSpecialCharactersAndNumericIds() {
        String[] specialIds = {"0", "-1", "a", "A1.b2_c3", "urn:uuid:12345", "with space", " leading", "trailing "};

        for (String candidate : specialIds) {
            Patient resource = new Patient();
            resource.setId(candidate);

            ResourceAccessorR4 target = newAccessor(resource);

            assertIdBehaviourMatchesResource(target, resource);
            if (resource.hasId()) {
                assertEquals(candidate, target.getId().get());
            }
        }
    }

    @Test
    public void testGetIdHandlesUnicodeId() {
        Patient unicode = new Patient();
        unicode.setId("pätïënt-✓-日本語");

        ResourceAccessorR4 target = newAccessor(unicode);

        assertIdBehaviourMatchesResource(target, unicode);
        assertEquals("pätïënt-✓-日本語", target.getId().get());
    }

    @Test
    public void testGetIdHandlesVeryLongId() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 20000; i++) {
            builder.append('x');
        }
        String longId = builder.toString();

        Patient resource = new Patient();
        resource.setId(longId);
        ResourceAccessorR4 target = newAccessor(resource);

        assertIdBehaviourMatchesResource(target, resource);
        assertEquals(longId, target.getId().get());
    }

    @Test
    public void testTwoAccessorsOnTheSameResourceShareTheSameId() {
        ResourceAccessorR4 first = newAccessor(patient);
        ResourceAccessorR4 second = newAccessor(patient);

        assertEquals(first.getId(), second.getId());
        assertEquals(Optional.of(ID), first.getId());
        assertEquals(Optional.of(ID), second.getId());
    }

    @Test
    public void testAccessorsOnDifferentResourcesAreIndependent() {
        Patient firstResource = new Patient();
        firstResource.setId("shared-id");
        Patient secondResource = new Patient();
        secondResource.setId("other-id");
        Patient thirdResource = new Patient();

        ResourceAccessorR4 first = newAccessor(firstResource);
        ResourceAccessorR4 second = newAccessor(secondResource);
        ResourceAccessorR4 third = newAccessor(thirdResource);

        assertEquals(Optional.of("shared-id"), first.getId());
        assertEquals(Optional.of("other-id"), second.getId());
        assertEquals(Optional.empty(), third.getId());
    }

    @Test
    public void testGetIdWorksForDifferentResourceTypes() {
        Observation observation = new Observation();
        observation.setId("obs-1");
        assertEquals(Optional.of("obs-1"), newAccessor(observation).getId());

        Encounter encounter = new Encounter();
        encounter.setId("enc-1");
        assertEquals(Optional.of("enc-1"), newAccessor(encounter).getId());

        Practitioner practitioner = new Practitioner();
        practitioner.setId("prac-1");
        assertEquals(Optional.of("prac-1"), newAccessor(practitioner).getId());

        Bundle bundle = new Bundle();
        bundle.setId("bundle-1");
        assertEquals(Optional.of("bundle-1"), newAccessor(bundle).getId());
    }

    @Test
    public void testGetIdOnAccessorWithoutResourceThrowsNullPointerException() {
        ResourceAccessorR4 target = null;
        try {
            target = new ResourceAccessorR4((IAccessorCache) null, null);
        } catch (NullPointerException expectedDuringConstruction) {
            // the wrapper refuses a null resource right away - acceptable behaviour
            return;
        }

        final ResourceAccessorR4 brokenAccessor = target;
        try {
            brokenAccessor.getId();
            fail("expected a NullPointerException when getId() is evaluated without a wrapped resource");
        } catch (NullPointerException expected) {
            assertNotNull(brokenAccessor);
        }
    }

    /* ------------------------------------------------------------------ */
    /* inherited accessor surface                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testChildrenIsNeverNull() {
        assertNotNull(accessor.children());
        assertNotNull(newAccessor(new Patient()).children());
    }

    @Test
    public void testGetChildByNameIsEmptyForUnknownElementName() {
        Optional<IPropertyAccessor> child = accessor.getChildByName("thisElementDoesNotExist");

        assertNotNull("getChildByName must return an Optional", child);
        assertFalse(child.isPresent());
    }

    @Test
    public void testToStringIsNeverNull() {
        assertNotNull(accessor.toString());
        assertThat(accessor.toString(), is(notNullValue()));
    }

    /* ------------------------------------------------------------------ */
    /* equals()/hashCode() generated by @EqualsAndHashCode(callSuper=true)*/
    /* ------------------------------------------------------------------ */

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ResourceAccessorR4 target = newAccessor(patient);

        assertEquals(target, target);
        assertEquals(target.hashCode(), target.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        ResourceAccessorR4 target = newAccessor(patient);

        assertFalse("must not be equal to null", target.equals(null));
        assertFalse("must not be equal to a foreign object", target.equals(ID));
        assertFalse("must not be equal to a different resource", target.equals(newAccessor(new Observation())));
    }

    @Test
    public void testEqualsIsSymmetricForDistinctWrappersOfTheSameResource() {
        ResourceAccessorR4 first = newAccessor(patient);
        ResourceAccessorR4 second = newAccessor(patient);

        assertEquals("equality must be symmetric", first.equals(second), second.equals(first));
        if (first.equals(second)) {
            assertEquals("equal objects must share the hash code", first.hashCode(), second.hashCode());
        }
    }
}

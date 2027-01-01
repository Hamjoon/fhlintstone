package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4b.model.Bundle;
import org.hl7.fhir.r4b.model.HumanName;
import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;

/**
 * Unit tests for {@link ResourceAccessorR4B}.
 *
 * <p>The class under test exposes exactly two members of its own: the constructor and
 * {@code getId()}. Everything else ({@code toString()}, {@code children()},
 * {@code getChildByName(String)}, {@code equals}/{@code hashCode}) comes from
 * {@link BaseAccessorR4B} resp. from Lombok, and is smoke-tested here.</p>
 *
 * <p>No mocking framework is used: a tiny hand written stub fulfils the
 * {@link IAccessorCache} contract so that a <b>real</b> {@link ResourceAccessorR4B}
 * instance is built through its public constructor.</p>
 */
public class ResourceAccessorR4BTest {

  // ------------------------------------------------------------------
  // Test fixture
  // ------------------------------------------------------------------

  /** Minimal, real implementation of the cache contract (no mocking). */
  private static final class StubAccessorCache implements IAccessorCache {

    @Override
    public IAccessor getAccessor(final Object modelObject) {
      return null;
    }

    @Override
    public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
      return null;
    }
  }

  private IAccessorCache cache;

  @Before
  public void setUp() {
    cache = new StubAccessorCache();
  }

  private static Patient patientWithId(final String id) {
    final Patient patient = new Patient();
    patient.setId(id);
    return patient;
  }

  private ResourceAccessorR4B accessorFor(final Resource resource) {
    return new ResourceAccessorR4B(cache, resource);
  }

  private ResourceAccessorR4B accessorWithId(final String id) {
    return accessorFor(patientWithId(id));
  }

  // ==================================================================
  // Basic functionality
  // ==================================================================

  @Test
  public void testConstructorProducesWorkingAccessorForEveryResourceType() {
    final Resource patient = patientWithId("patient-1");
    final Observation observation = new Observation();
    observation.setId("observation-1");
    final Bundle bundle = new Bundle();
    bundle.setId("bundle-1");

    final ResourceAccessorR4B patientAccessor = accessorFor(patient);
    final ResourceAccessorR4B observationAccessor = accessorFor(observation);
    final ResourceAccessorR4B bundleAccessor = accessorFor(bundle);

    assertNotNull(patientAccessor);
    assertNotNull(observationAccessor);
    assertNotNull(bundleAccessor);

    assertEquals(Optional.of("patient-1"), patientAccessor.getId());
    assertEquals(Optional.of("observation-1"), observationAccessor.getId());
    assertEquals(Optional.of("bundle-1"), bundleAccessor.getId());
  }

  @Test
  public void testConstructorExposesAllAccessorInterfaces() {
    final ResourceAccessorR4B accessor = accessorWithId("interfaces");

    assertTrue("must be a ResourceAccessorR4B", accessor instanceof ResourceAccessorR4B);
    assertTrue("must extend BaseAccessorR4B", accessor instanceof BaseAccessorR4B);
    assertTrue("must implement IResourceAccessor", accessor instanceof IResourceAccessor);
    assertTrue("must implement IBaseAccessor", accessor instanceof IBaseAccessor);
    assertTrue("must implement IAccessor", accessor instanceof IAccessor);
  }

  @Test
  public void testGetIdReturnsWrappedResourceId() {
    final ResourceAccessorR4B accessor = accessorWithId("e87f3qht");

    final Optional<String> id = accessor.getId();

    assertNotNull("getId() must never return null", id);
    assertTrue("getId() must be present", id.isPresent());
    assertEquals("e87f3qht", id.get());
    assertEquals(Optional.of("e87f3qht"), id);
  }

  @Test
  public void testGetIdIsEmptyWhenNoIdWasEverSet() {
    final ResourceAccessorR4B accessor = accessorFor(new Patient());

    final Optional<String> id = accessor.getId();

    assertNotNull("getId() must never return null", id);
    assertFalse("getId() must be empty for a resource without id", id.isPresent());
    assertEquals(Optional.empty(), id);
    assertEquals("empty Optional must map to null", null, id.orElse(null));
  }

  @Test
  public void testGetIdReflectsIdAssignedAfterConstruction() {
    final Patient patient = new Patient();
    final ResourceAccessorR4B accessor = accessorFor(patient);

    assertFalse(accessor.getId().isPresent());

    patient.setId("late-id");

    assertTrue(accessor.getId().isPresent());
    assertEquals(Optional.of("late-id"), accessor.getId());
  }

  @Test
  public void testInheritedApiRespondsWithoutError() {
    final Patient patient = patientWithId("smoke-test");
    final HumanName name = new HumanName();
    name.setFamily("Doe");
    patient.addName(name);

    final ResourceAccessorR4B accessor = accessorFor(patient);

    assertNotNull("toString() must not be null", accessor.toString());

    final List<IPropertyAccessor> children = accessor.children();
    assertNotNull("children() must not be null", children);

    final Optional<IPropertyAccessor> childByName = accessor.getChildByName("does-not-exist");
    assertNotNull("getChildByName() must return an Optional", childByName);
  }

  // ==================================================================
  // Edge cases and exception handling
  // ==================================================================

  @Test
  public void testGetIdIsEmptyForEmptyIdString() {
    // Resource.setId("") keeps hasId() == false, so the accessor must report "no id"
    final ResourceAccessorR4B accessor = accessorFor(patientWithId(""));

    assertFalse("an empty id string is not a real id", accessor.getId().isPresent());
    assertEquals(Optional.empty(), accessor.getId());
  }

  @Test
  public void testGetIdKeepsUnusualIdsVerbatim() {
    final String[] oddIds = new String[] {
      " ",                      // whitespace only
      "Patient/123",            // fully qualified looking id
      "urn:uuid:5c1e1a2b-1111-2222-3333-444455556666",
      "äöü-ß-1234",             // unicode
      "0",                      // falsy looking but valid
      new String(new char[64]).replace('\0', 'x') // long id
    };

    for (final String oddId : oddIds) {
      final ResourceAccessorR4B accessor = accessorFor(patientWithId(oddId));

      assertTrue("expected an id for '" + oddId + "'", accessor.getId().isPresent());
      assertEquals("id must be returned unchanged", oddId, accessor.getId().get());
    }
  }

  @Test
  public void testGetIdIsIdempotentAndDoesNotMutateResource() {
    final Patient patient = patientWithId("stable-id");
    final ResourceAccessorR4B accessor = accessorFor(patient);

    final Optional<String> first = accessor.getId();
    final Optional<String> second = accessor.getId();
    final Optional<String> third = accessor.getId();

    assertEquals(first, second);
    assertEquals(second, third);
    assertEquals("stable-id", patient.getId());
    assertTrue(patient.hasId());
  }

  @Test
  public void testTwoAccessorsWrapIndependentResources() {
    final ResourceAccessorR4B first = accessorWithId("first-id");
    final ResourceAccessorR4B second = accessorWithId("second-id");

    assertNotSame(first, second);
    assertEquals(Optional.of("first-id"), first.getId());
    assertEquals(Optional.of("second-id"), second.getId());
  }

  @Test
  public void testNullResourceFailsWithNullPointerException() {
    // The wrapped resource is dereferenced by getId(); depending on where the failure
    // happens (constructor of the super class or getId()) a NullPointerException is raised.
    try {
      final ResourceAccessorR4B accessor = new ResourceAccessorR4B(cache, null);
      final Optional<String> id = accessor.getId();
      org.junit.Assert.fail("Expected a NullPointerException for a null resource, but got " + id);
    } catch (final NullPointerException expected) {
      assertNotNull(expected);
    }
  }

  // ==================================================================
  // Equality / hashCode contract (Lombok @EqualsAndHashCode(callSuper = true))
  // ==================================================================

  @Test
  public void testEqualsIsReflexiveAndHashCodeIsStable() {
    final ResourceAccessorR4B accessor = accessorWithId("reflexive");

    assertEquals(accessor, accessor);
    assertEquals(accessor.hashCode(), accessor.hashCode());
  }

  @Test
  public void testAccessorsWrappingSameCacheAndResourceAreEqual() {
    final Resource resource = patientWithId("equal-id");

    final ResourceAccessorR4B first = new ResourceAccessorR4B(cache, resource);
    final ResourceAccessorR4B second = new ResourceAccessorR4B(cache, resource);

    assertEquals(first, second);
    assertEquals("equals must be symmetric", second, first);
    assertEquals("equal objects must share the hash code", first.hashCode(), second.hashCode());
  }

  @Test
  public void testAccessorIsNotEqualToNullNorAForeignObject() {
    final ResourceAccessorR4B accessor = accessorWithId("type-check");

    assertFalse("an accessor is never equal to null", accessor.equals(null));
    assertFalse("an accessor is never equal to a String", accessor.equals("type-check"));
    assertFalse("an accessor is never equal to another Object", accessor.equals(new Object()));
  }
}

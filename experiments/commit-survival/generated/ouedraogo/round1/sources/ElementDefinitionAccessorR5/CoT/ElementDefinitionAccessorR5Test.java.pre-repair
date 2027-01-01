package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for {@link ElementDefinitionAccessorR5}.
 *
 * <p>The class under test is a thin, read only wrapper around an
 * {@link ElementDefinition}. All tests therefore use real HAPI R5 model objects together with a
 * small hand written {@link IAccessorCache} implementation ({@link StubAccessorCache}) that only
 * knows the accessors of this package and reports every other request loudly.</p>
 */
public class ElementDefinitionAccessorR5Test {

  private StubAccessorCache cache;
  private ElementDefinition elementDefinition;
  private ElementDefinitionAccessorR5 accessor;

  @Before
  public void setUp() {
    cache = new StubAccessorCache();
    elementDefinition = new ElementDefinition();
    accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
  }

  // --------------------------------------------------------------------------------------------
  // Construction / type hierarchy
  // --------------------------------------------------------------------------------------------

  @Test
  public void testConstructorCreatesAnElementDefinitionAccessor() {
    assertNotNull(accessor);
    assertTrue(accessor instanceof ElementDefinitionAccessorR5);
    assertTrue(accessor instanceof BackboneTypeAccessorR5);
  }

  @Test
  public void testAccessorIsPartOfTheExpectedTypeHierarchy() {
    assertTrue(accessor instanceof IElementDefinitionAccessor);
    assertTrue(accessor instanceof IBackboneTypeAccessor);
    assertTrue(accessor instanceof ITypeAccessor);
    assertTrue(accessor instanceof IElementAccessor);
    assertTrue(accessor instanceof IBaseAccessor);
    assertTrue(accessor instanceof IAccessor);
  }

  @Test
  public void testConstructorKeepsWorkingForSeveralIndependentInstances() {
    ElementDefinition first = new ElementDefinition();
    first.setPath("Patient.name");
    ElementDefinition second = new ElementDefinition();
    second.setPath("Observation.code");

    ElementDefinitionAccessorR5 firstAccessor = new ElementDefinitionAccessorR5(cache, first);
    ElementDefinitionAccessorR5 secondAccessor = new ElementDefinitionAccessorR5(cache, second);

    assertEquals(Optional.of("Patient.name"), firstAccessor.getPath());
    assertEquals(Optional.of("Observation.code"), secondAccessor.getPath());
  }

  // --------------------------------------------------------------------------------------------
  // getId()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetIdReturnsTheIdOfTheWrappedElementDefinition() {
    elementDefinition.setId("Patient.name.family");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> id = underTest.getId();

    assertNotNull(id);
    assertTrue(id.isPresent());
    assertEquals("Patient.name.family", id.get());
    assertEquals(Optional.of("Patient.name.family"), id);
  }

  @Test
  public void testGetIdIsEmptyIfNoIdIsSet() {
    assertEquals(Optional.empty(), accessor.getId());
    assertFalse(accessor.getId().isPresent());
  }

  // --------------------------------------------------------------------------------------------
  // getPath()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetPathReturnsThePathOfTheWrappedElementDefinition() {
    elementDefinition.setPath("Patient.name.family.given");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> path = underTest.getPath();

    assertNotNull(path);
    assertTrue(path.isPresent());
    assertEquals("Patient.name.family.given", path.get());
    assertEquals(Optional.of("Patient.name.family.given"), path);
  }

  @Test
  public void testGetPathIsEmptyIfNoPathIsSet() {
    assertEquals(Optional.empty(), accessor.getPath());
  }

  // --------------------------------------------------------------------------------------------
  // getMin()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetMinReturnsTheMinimumCardinality() {
    elementDefinition.setMin(Integer.valueOf(1));
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<Integer> min = underTest.getMin();

    assertNotNull(min);
    assertTrue(min.isPresent());
    assertEquals(Integer.valueOf(1), min.get());
    assertEquals(Optional.of(Integer.valueOf(1)), min);
  }

  @Test
  public void testGetMinIsEmptyIfNoMinimumIsSet() {
    assertEquals(Optional.empty(), accessor.getMin());
  }

  // --------------------------------------------------------------------------------------------
  // getMax()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetMaxReturnsTheMaximumCardinality() {
    elementDefinition.setMax("3");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> max = underTest.getMax();

    assertNotNull(max);
    assertTrue(max.isPresent());
    assertEquals("3", max.get());
    assertEquals(Optional.of("3"), max);
  }

  @Test
  public void testGetMaxIsEmptyIfNoMaximumIsSet() {
    assertEquals(Optional.empty(), accessor.getMax());
  }

  // --------------------------------------------------------------------------------------------
  // getDefinition()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetDefinitionReturnsTheDefinitionText() {
    elementDefinition.setDefinition("The family name of a patient.");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> definition = underTest.getDefinition();

    assertNotNull(definition);
    assertTrue(definition.isPresent());
    assertEquals("The family name of a patient.", definition.get());
  }

  @Test
  public void testGetDefinitionIsEmptyIfNoDefinitionIsSet() {
    assertEquals(Optional.empty(), accessor.getDefinition());
  }

  // --------------------------------------------------------------------------------------------
  // getShort()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetShortReturnsTheShortDescription() {
    elementDefinition.setShort("Family name");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> shortText = underTest.getShort();

    assertNotNull(shortText);
    assertTrue(shortText.isPresent());
    assertEquals("Family name", shortText.get());
  }

  @Test
  public void testGetShortIsEmptyIfNoShortDescriptionIsSet() {
    assertEquals(Optional.empty(), accessor.getShort());
  }

  // --------------------------------------------------------------------------------------------
  // getFixed() / getPattern() / getBinding()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetFixedIsEmptyIfNoFixedValueIsSet() {
    assertEquals(Optional.empty(), accessor.getFixed());
    assertFalse(accessor.getFixed().isPresent());
  }

  @Test
  public void testGetPatternIsEmptyIfNoPatternIsSet() {
    assertEquals(Optional.empty(), accessor.getPattern());
    assertFalse(accessor.getPattern().isPresent());
  }

  @Test
  public void testGetBindingIsEmptyIfNoBindingIsSet() {
    assertEquals(Optional.empty(), accessor.getBinding());
    assertFalse(accessor.getBinding().isPresent());
  }

  // --------------------------------------------------------------------------------------------
  // getType()
  // --------------------------------------------------------------------------------------------

  @Test
  public void testGetTypeIsEmptyIfNoTypeIsDeclared() {
    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    assertNotNull(types);
    assertTrue(types.isEmpty());
    assertEquals(0, types.size());
  }

  @Test
  public void testGetTypeReturnsAnUnmodifiableList() {
    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    try {
      types.add(null);
      fail("Expected the returned type list to be unmodifiable");
    } catch (UnsupportedOperationException expected) {
      // expected - ImmutableList
    }
  }

  @Test
  public void testGetTypeAsksTheCacheForEveryTypeComponent() {
    elementDefinition.addType();

    try {
      accessor.getType();
      fail("Expected the cache to be asked for a type component accessor");
    } catch (UnsupportedModelObjectException expected) {
      // exactly one lookup per type component
      assertEquals(1, cache.getTypedLookupCount());
    }
  }

  // --------------------------------------------------------------------------------------------
  // Cross cutting / edge cases
  // --------------------------------------------------------------------------------------------

  @Test
  public void testNoMethodReturnsNull() {
    assertNotNull(accessor.getId());
    assertNotNull(accessor.getPath());
    assertNotNull(accessor.getMin());
    assertNotNull(accessor.getMax());
    assertNotNull(accessor.getDefinition());
    assertNotNull(accessor.getShort());
    assertNotNull(accessor.getFixed());
    assertNotNull(accessor.getPattern());
    assertNotNull(accessor.getBinding());
    assertNotNull(accessor.getType());
  }

  @Test
  public void testAllSimpleGettersOnAFullyPopulatedElementDefinition() {
    ElementDefinition definition = new ElementDefinition();
    definition.setId("Patient.name.family");
    definition.setPath("Patient.name.family");
    definition.setMin(Integer.valueOf(0));
    definition.setMax("1");
    definition.setDefinition("The family name of a patient.");
    definition.setShort("Family name");

    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, definition);

    assertEquals(Optional.of("Patient.name.family"), underTest.getId());
    assertEquals(Optional.of("Patient.name.family"), underTest.getPath());
    assertEquals(Optional.of(Integer.valueOf(0)), underTest.getMin());
    assertEquals(Optional.of("1"), underTest.getMax());
    assertEquals(Optional.of("The family name of a patient."), underTest.getDefinition());
    assertEquals(Optional.of("Family name"), underTest.getShort());
    assertFalse(underTest.getFixed().isPresent());
    assertFalse(underTest.getPattern().isPresent());
    assertFalse(underTest.getBinding().isPresent());
    assertTrue(underTest.getType().isEmpty());
  }

  @Test
  public void testGetMinSupportsZeroCardinality() {
    elementDefinition.setMin(Integer.valueOf(0));
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<Integer> min = underTest.getMin();

    assertTrue(min.isPresent());
    assertEquals(Integer.valueOf(0), min.get());
    assertEquals(elementDefinition.hasMin(), min.isPresent());
  }

  @Test
  public void testGetMaxSupportsUnboundedCardinality() {
    elementDefinition.setMax("*");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    Optional<String> max = underTest.getMax();

    assertTrue(max.isPresent());
    assertEquals("*", max.get());
    assertEquals(elementDefinition.hasMax(), max.isPresent());
  }

  @Test
  public void testPresenceOfEveryOptionalMirrorsTheHasSemanticsOfTheElementDefinition() {
    ElementDefinition definition = new ElementDefinition();
    definition.setId("Patient.name.family");
    definition.setPath("Patient.name.family");
    definition.setMin(Integer.valueOf(0));
    definition.setMax("1");
    definition.setDefinition("The family name of a patient.");
    definition.setShort("Family name");

    ElementDefinitionAccessorR5 populated = new ElementDefinitionAccessorR5(cache, definition);
    assertEquals(definition.hasId(), populated.getId().isPresent());
    assertEquals(definition.hasPath(), populated.getPath().isPresent());
    assertEquals(definition.hasMin(), populated.getMin().isPresent());
    assertEquals(definition.hasMax(), populated.getMax().isPresent());
    assertEquals(definition.hasDefinition(), populated.getDefinition().isPresent());
    assertEquals(definition.hasShort(), populated.getShort().isPresent());

    // and the very same invariants for a completely empty definition
    assertEquals(elementDefinition.hasId(), accessor.getId().isPresent());
    assertEquals(elementDefinition.hasPath(), accessor.getPath().isPresent());
    assertEquals(elementDefinition.hasMin(), accessor.getMin().isPresent());
    assertEquals(elementDefinition.hasMax(), accessor.getMax().isPresent());
    assertEquals(elementDefinition.hasDefinition(), accessor.getDefinition().isPresent());
    assertEquals(elementDefinition.hasShort(), accessor.getShort().isPresent());
  }

  @Test
  public void testValuesArePassedThroughUnchanged() {
    elementDefinition.setPath("  Patient.name  ");
    elementDefinition.setShort("Family \"name\" with umlauts ae/oe/u");
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    assertEquals(elementDefinition.getPath(), underTest.getPath().orElse(null));
    assertEquals(elementDefinition.getShort(), underTest.getShort().orElse(null));
    assertEquals(elementDefinition.getId(), underTest.getId().orElse(null));
    assertEquals(elementDefinition.getMax(), underTest.getMax().orElse(null));
    assertEquals(elementDefinition.getDefinition(), underTest.getDefinition().orElse(null));
  }

  @Test
  public void testAccessorReflectsLaterChangesOfTheWrappedElementDefinition() {
    ElementDefinition definition = new ElementDefinition();
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, definition);

    assertFalse(underTest.getPath().isPresent());

    definition.setPath("Observation.value");
    assertEquals(Optional.of("Observation.value"), underTest.getPath());

    definition.setMin(Integer.valueOf(3));
    assertEquals(Optional.of(Integer.valueOf(3)), underTest.getMin());

    definition.setId("Observation.value.id");
    assertEquals(Optional.of("Observation.value.id"), underTest.getId());

    definition.setMax("*");
    assertEquals(Optional.of("*"), underTest.getMax());
  }

  @Test
  public void testRepeatedCallsDeliverStableResults() {
    elementDefinition.setPath("Patient.name");
    elementDefinition.setMin(Integer.valueOf(2));
    ElementDefinitionAccessorR5 underTest = new ElementDefinitionAccessorR5(cache, elementDefinition);

    assertEquals(underTest.getId(), underTest.getId());
    assertEquals(underTest.getPath(), underTest.getPath());
    assertEquals(underTest.getMin(), underTest.getMin());
    assertEquals(underTest.getMax(), underTest.getMax());
    assertEquals(underTest.getDefinition(), underTest.getDefinition());
    assertEquals(underTest.getShort(), underTest.getShort());
    assertEquals(underTest.getType(), underTest.getType());
  }

  @Test
  public void testAbsentCompositeValuesNeverQueryTheCache() {
    accessor.getFixed();
    accessor.getPattern();
    accessor.getBinding();
    accessor.getType();

    assertEquals(0, cache.getTypedLookupCount());
    assertEquals(0, cache.getUntypedLookupCount());
  }

  // --------------------------------------------------------------------------------------------
  // Generated value object contract (Lombok @EqualsAndHashCode(callSuper = true))
  // --------------------------------------------------------------------------------------------

  @Test
  public void testAccessorsWrappingTheSameElementDefinitionAreEqual() {
    ElementDefinition shared = new ElementDefinition();
    shared.setPath("Patient.name");

    ElementDefinitionAccessorR5 first = new ElementDefinitionAccessorR5(cache, shared);
    ElementDefinitionAccessorR5 second = new ElementDefinitionAccessorR5(cache, shared);

    assertEquals(first, second);
    assertEquals(second, first);
    assertEquals(first, first);
    assertEquals(first.hashCode(), second.hashCode());
    assertFalse(first.equals(null));
    assertFalse(first.equals("Patient.name"));
  }

  @Test
  public void testAccessorsWrappingDifferentElementDefinitionsAreNotEqual() {
    ElementDefinition firstDefinition = new ElementDefinition();
    firstDefinition.setPath("Patient.name");
    ElementDefinition secondDefinition = new ElementDefinition();
    secondDefinition.setPath("Patient.birthDate");

    ElementDefinitionAccessorR5 first = new ElementDefinitionAccessorR5(cache, firstDefinition);
    ElementDefinitionAccessorR5 second = new ElementDefinitionAccessorR5(cache, secondDefinition);

    assertFalse(first.equals(second));
  }

  // --------------------------------------------------------------------------------------------
  // Test doubles
  // --------------------------------------------------------------------------------------------

  /**
   * Hand written {@link IAccessorCache} that only knows the R5 accessors of this package. Every
   * other request raises an {@link UnsupportedModelObjectException} so that the interaction
   * between the class under test and the cache can be verified.
   */
  private static final class StubAccessorCache implements IAccessorCache {

    private final Map<Object, IAccessor> accessors = new HashMap<>();
    private int untypedLookupCount;
    private int typedLookupCount;

    void register(Object modelObject, IAccessor modelAccessor) {
      accessors.put(modelObject, modelAccessor);
    }

    int getUntypedLookupCount() {
      return untypedLookupCount;
    }

    int getTypedLookupCount() {
      return typedLookupCount;
    }

    @Override
    public IAccessor getAccessor(Object modelObject) {
      untypedLookupCount++;
      IAccessor known = accessors.get(modelObject);
      if (known != null) {
        return known;
      }
      throw new UnsupportedModelObjectException(modelObject);
    }

    @Override
    public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
      typedLookupCount++;
      IAccessor known = accessors.get(modelObject);
      if (known != null && accessorType.isInstance(known)) {
        return accessorType.cast(known);
      }
      T created = accessorType.cast(create(modelObject, accessorType));
      accessors.put(modelObject, created);
      return created;
    }

    private IAccessor create(Object modelObject, Class<? extends IAccessor> accessorType) {
      if (modelObject instanceof ElementDefinition
          && IElementDefinitionAccessor.class.isAssignableFrom(accessorType)) {
        return new ElementDefinitionAccessorR5(this, (ElementDefinition) modelObject);
      }
      if (modelObject instanceof BackboneType
          && IBackboneTypeAccessor.class.isAssignableFrom(accessorType)) {
        return new BackboneTypeAccessorR5(this, (BackboneType) modelObject);
      }
      if (modelObject instanceof DataType && ITypeAccessor.class.isAssignableFrom(accessorType)) {
        return new TypeAccessorR5(this, (DataType) modelObject);
      }
      if (modelObject instanceof Element && accessorType == IElementAccessor.class) {
        return new ElementAccessorR5(this, (Element) modelObject);
      }
      throw new UnsupportedModelObjectException(modelObject);
    }
  }

  /** Raised by {@link StubAccessorCache} for model objects it cannot wrap. */
  private static final class UnsupportedModelObjectException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    UnsupportedModelObjectException(Object modelObject) {
      super("No accessor available for "
          + (modelObject == null ? "null" : modelObject.getClass().getName()));
    }
  }
}

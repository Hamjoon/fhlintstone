package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;

import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ElementDefinitionAccessorR5}.
 *
 * <p>Strategy agreed by the review board:</p>
 * <ul>
 * <li>The wrapped {@link ElementDefinition} is always a <b>real</b> HAPI R5 object.</li>
 * <li>{@link IAccessorCache} is the only collaborator without an available implementation,
 * therefore it is the only test double.</li>
 * <li>Where an {@code Optional} / {@code ImmutableList} is built from a cached accessor, the
 * real accessor under test (which is a genuine {@link ITypeAccessor}) is used as the cache
 * result, so no library interface has to be mocked.</li>
 * <li>No {@code assertThrows}: the project does not guarantee JUnit 4.13+, so
 * {@code try / fail / catch} is used instead.</li>
 * </ul>
 */
public class ElementDefinitionAccessorR5Test {

  private IAccessorCache cache;

  private ElementDefinition elementDefinition;

  private ElementDefinitionAccessorR5 accessor;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
    elementDefinition = new ElementDefinition();
    accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
  }

  // ---------------------------------------------------------------------------
  // Construction / type contract
  // ---------------------------------------------------------------------------

  @Test
  public void testConstructorWrapsTheGivenElementDefinitionIndependently() {
    ElementDefinition otherDefinition = new ElementDefinition();
    otherDefinition.setPath("Observation.value");
    ElementDefinitionAccessorR5 otherAccessor = new ElementDefinitionAccessorR5(cache, otherDefinition);

    assertNotNull(accessor);
    assertNotNull(otherAccessor);
    assertNotSame(accessor, otherAccessor);

    // each accessor sees its own model instance only
    assertEquals(Optional.of("Observation.value"), otherAccessor.getPath());
    assertEquals(Optional.empty(), accessor.getPath());
  }

  @Test
  public void testAccessorIsAnElementDefinitionTypeAccessor() {
    assertTrue(accessor instanceof IElementDefinitionAccessor);
    assertTrue(accessor instanceof ITypeAccessor);
  }

  // ---------------------------------------------------------------------------
  // getId()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetIdIsEmptyWhenIdIsNotSet() {
    Optional<String> id = accessor.getId();

    assertNotNull(id);
    assertFalse(id.isPresent());
    assertEquals(Optional.empty(), id);
  }

  @Test
  public void testGetIdReturnsWrappedIdWhenIdIsSet() {
    elementDefinition.setId("Patient.name.given");

    Optional<String> id = accessor.getId();

    assertTrue(id.isPresent());
    assertEquals("Patient.name.given", id.get());
    assertEquals(Optional.of("Patient.name.given"), accessor.getId());
  }

  // ---------------------------------------------------------------------------
  // getPath()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetPathIsEmptyWhenPathIsNotSet() {
    assertFalse(accessor.getPath().isPresent());
    assertEquals(Optional.empty(), accessor.getPath());
  }

  @Test
  public void testGetPathReturnsWrappedPathWhenPathIsSet() {
    elementDefinition.setPath("Patient.name");

    assertEquals(Optional.of("Patient.name"), accessor.getPath());
    assertTrue(accessor.getPath().isPresent());
  }

  // ---------------------------------------------------------------------------
  // getMin()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetMinIsEmptyWhenMinIsNotSet() {
    assertFalse(accessor.getMin().isPresent());
    assertEquals(Optional.empty(), accessor.getMin());
  }

  @Test
  public void testGetMinReturnsWrappedMinWhenMinIsSet() {
    elementDefinition.setMin(3);

    assertEquals(Optional.of(3), accessor.getMin());
    assertEquals(Integer.valueOf(3), accessor.getMin().get());
  }

  /** Edge case: 0 is a legal cardinality and must not be reported as "absent". */
  @Test
  public void testGetMinReturnsZeroWhenMinIsZero() {
    elementDefinition.setMin(0);

    Optional<Integer> min = accessor.getMin();

    assertTrue(min.isPresent());
    assertEquals(Integer.valueOf(0), min.get());
    assertEquals(Optional.of(0), accessor.getMin());
  }

  // ---------------------------------------------------------------------------
  // getMax()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetMaxIsEmptyWhenMaxIsNotSet() {
    assertFalse(accessor.getMax().isPresent());
  }

  @Test
  public void testGetMaxReturnsWrappedMaxWhenMaxIsSet() {
    elementDefinition.setMax("1..1");

    assertEquals(Optional.of("1..1"), accessor.getMax());
  }

  @Test
  public void testGetMaxSupportsUnboundedMultiplicity() {
    elementDefinition.setMax("*");

    assertEquals(Optional.of("*"), accessor.getMax());
  }

  // ---------------------------------------------------------------------------
  // getDefinition()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetDefinitionIsEmptyWhenDefinitionIsNotSet() {
    assertFalse(accessor.getDefinition().isPresent());
  }

  @Test
  public void testGetDefinitionReturnsWrappedDefinitionWhenDefinitionIsSet() {
    String definition = "http://hl7.org/fhir/StructureDefinition/Patient.name";
    elementDefinition.setDefinition(definition);

    assertEquals(Optional.of(definition), accessor.getDefinition());
  }

  // ---------------------------------------------------------------------------
  // getShort()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetShortIsEmptyWhenShortIsNotSet() {
    assertFalse(accessor.getShort().isPresent());
  }

  @Test
  public void testGetShortReturnsWrappedShortWhenShortIsSet() {
    elementDefinition.setShort("Name of a patient");

    assertEquals(Optional.of("Name of a patient"), accessor.getShort());
  }

  // ---------------------------------------------------------------------------
  // getFixed()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetFixedIsEmptyWhenFixedIsNotSet() {
    Optional<ITypeAccessor> fixed = accessor.getFixed();

    assertNotNull(fixed);
    assertFalse(fixed.isPresent());
    assertEquals(Optional.empty(), fixed);
  }

  @Test
  public void testGetFixedReturnsCacheProvidedTypeAccessorWhenFixedIsSet() {
    StringType fixedValue = new StringType("abc");
    elementDefinition.setFixed(fixedValue);

    // the accessor under test is itself a real ITypeAccessor
    Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ITypeAccessor.class))).thenReturn(accessor);

    Optional<ITypeAccessor> fixed = accessor.getFixed();

    assertTrue(fixed.isPresent());
    assertSame(accessor, fixed.get());
    Mockito.verify(cache)
        .getAccessor(Mockito.same(fixedValue), Mockito.eq(ITypeAccessor.class));
  }

  // ---------------------------------------------------------------------------
  // getPattern()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetPatternIsEmptyWhenPatternIsNotSet() {
    assertFalse(accessor.getPattern().isPresent());
  }

  @Test
  public void testGetPatternReturnsCacheProvidedTypeAccessorWhenPatternIsSet() {
    StringType patternValue = new StringType("xyz");
    elementDefinition.setPattern(patternValue);

    Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ITypeAccessor.class))).thenReturn(accessor);

    Optional<ITypeAccessor> pattern = accessor.getPattern();

    assertTrue(pattern.isPresent());
    assertSame(accessor, pattern.get());
    Mockito.verify(cache)
        .getAccessor(Mockito.same(patternValue), Mockito.eq(ITypeAccessor.class));
  }

  // ---------------------------------------------------------------------------
  // getBinding()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetBindingIsEmptyWhenBindingIsNotSet() {
    Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

    assertNotNull(binding);
    assertFalse(binding.isPresent());
    assertEquals(Optional.empty(), binding);
  }

  /**
   * Present branch. No concrete {@link IElementDefinitionBindingComponentAccessor} is available
   * in the scope of this test (and mocking a library interface is forbidden), therefore the test
   * asserts (1) that exactly the wrapped binding component is handed to the cache and (2) the
   * documented contract that a cache unable to deliver an accessor makes {@code Optional.of(null)}
   * fail with a {@link NullPointerException}.
   */
  @Test
  public void testGetBindingPassesWrappedBindingComponentToCache() {
    ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
    elementDefinition.setBinding(bindingComponent);

    try {
      accessor.getBinding();
      fail("Expected a NullPointerException because the cache cannot deliver a binding accessor.");
    } catch (NullPointerException e) {
      // expected: Optional.of() rejects the null result of the cache
    }

    Mockito.verify(cache)
        .getAccessor(Mockito.same(bindingComponent), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
  }

  // ---------------------------------------------------------------------------
  // getType()
  // ---------------------------------------------------------------------------

  @Test
  public void testGetTypeReturnsEmptyListWhenNoTypeIsDefined() {
    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    assertNotNull(types);
    assertTrue(types.isEmpty());
    // no side effects on the wrapped model
    assertEquals(0, elementDefinition.getType().size());
  }

  /**
   * Present branch. Every type component must be routed through the cache; because no concrete
   * {@link IElementTypeRefComponentAccessor} exists in this scope, the test asserts the delegation
   * and the documented behaviour of {@code ImmutableList.toImmutableList()} on a null element.
   */
  @Test
  public void testGetTypeDelegatesEveryTypeComponentToTheCache() {
    elementDefinition.addType();
    elementDefinition.getType().get(0).setCode("string");
    elementDefinition.addType();
    assertEquals(2, elementDefinition.getType().size());

    try {
      accessor.getType();
      fail("Expected a NullPointerException because the cache cannot deliver a type accessor.");
    } catch (NullPointerException e) {
      // expected: ImmutableList rejects the null result of the cache
    }

    Mockito.verify(cache, Mockito.atLeastOnce())
        .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementTypeRefComponentAccessor.class));
  }

  // ---------------------------------------------------------------------------
  // General behaviour
  // ---------------------------------------------------------------------------

  @Test
  public void testGettersAreIdempotentAndDoNotModifyTheWrappedElementDefinition() {
    elementDefinition.setPath("Patient.name");
    elementDefinition.setMin(1);
    elementDefinition.setMax("1");

    Optional<String> firstPath = accessor.getPath();
    Optional<String> secondPath = accessor.getPath();
    assertEquals(firstPath, secondPath);

    assertEquals(Optional.of(1), accessor.getMin());
    assertEquals(Optional.of(1), accessor.getMin());
    assertEquals(Optional.of("1"), accessor.getMax());

    assertTrue(accessor.getType().isEmpty());
    assertEquals("Patient.name", elementDefinition.getPath());
    assertEquals(0, elementDefinition.getType().size());
  }

  @Test
  public void testAllOptionalGettersAreEmptyForABlankElementDefinition() {
    assertFalse(accessor.getId().isPresent());
    assertFalse(accessor.getPath().isPresent());
    assertFalse(accessor.getMin().isPresent());
    assertFalse(accessor.getMax().isPresent());
    assertFalse(accessor.getDefinition().isPresent());
    assertFalse(accessor.getShort().isPresent());
    assertFalse(accessor.getFixed().isPresent());
    assertFalse(accessor.getPattern().isPresent());
    assertFalse(accessor.getBinding().isPresent());
    assertTrue(accessor.getType().isEmpty());
  }
}

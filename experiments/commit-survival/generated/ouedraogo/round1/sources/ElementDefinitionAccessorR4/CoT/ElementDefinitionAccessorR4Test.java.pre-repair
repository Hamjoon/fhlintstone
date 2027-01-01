package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ElementDefinitionAccessorR4}.
 *
 * <p>The {@link IAccessorCache} is a pure collaboration without a publicly available implementation, therefore a
 * Mockito double is used for it. All accessors that the class under test hands back are either real objects
 * ({@link TypeAccessorR4}) or, where the library offers no concrete implementation at all
 * ({@link IElementDefinitionBindingComponentAccessor}, {@link IElementTypeRefComponentAccessor}), test doubles.</p>
 */
public class ElementDefinitionAccessorR4Test {

  private static final String ELEMENT_ID = "name";
  private static final String ELEMENT_PATH = "Patient.name";
  private static final int ELEMENT_MIN = 1;
  private static final String ELEMENT_MAX = "1";
  private static final String ELEMENT_DEFINITION_TEXT = "The name of the patient.";
  private static final String ELEMENT_SHORT_TEXT = "Name";

  private IAccessorCache cache;
  private ElementDefinition elementDefinition;
  private ElementDefinitionAccessorR4 accessor;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
    elementDefinition = new ElementDefinition();
    accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
  }

  private static void fillSimpleProperties(ElementDefinition definition) {
    definition.setId(ELEMENT_ID);
    definition.setPath(ELEMENT_PATH);
    definition.setMin(ELEMENT_MIN);
    definition.setMax(ELEMENT_MAX);
    definition.setDefinition(ELEMENT_DEFINITION_TEXT);
    definition.setShort(ELEMENT_SHORT_TEXT);
  }

  // ---------------------------------------------------------------------------------------------
  // constructor / type hierarchy
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testConstructorCreatesAccessorForTheGivenElementDefinition() {
    assertNotNull(accessor);
    assertTrue(accessor instanceof IElementDefinitionAccessor);
    assertTrue(accessor instanceof IBackboneTypeAccessor);
    assertTrue(accessor instanceof ITypeAccessor);
    assertTrue(accessor instanceof IElementAccessor);
    assertTrue(accessor instanceof IBaseAccessor);
    assertTrue(accessor instanceof Accessor);
  }

  @Test
  public void testAccessorDelegatesToTheWrappedElementDefinition() {
    ElementDefinition definition = new ElementDefinition();
    ElementDefinitionAccessorR4 wrapper = new ElementDefinitionAccessorR4(cache, definition);

    assertFalse(wrapper.getId().isPresent());
    definition.setId("given");
    assertEquals(Optional.of("given"), wrapper.getId());

    definition.setPath("Patient.given");
    assertEquals(Optional.of("Patient.given"), wrapper.getPath());

    definition.setMin(0);
    assertEquals(Optional.of(0), wrapper.getMin());

    definition.setMax("*");
    assertEquals(Optional.of("*"), wrapper.getMax());

    definition.setDefinition("Some definition");
    assertEquals(Optional.of("Some definition"), wrapper.getDefinition());

    definition.setShort("Given name");
    assertEquals(Optional.of("Given name"), wrapper.getShort());
  }

  @Test
  public void testConstructorWithNullElementDefinitionEitherRejectsOrYieldsEmptyResults() {
    // The contract does not define the behaviour for a null model; both outcomes are accepted.
    try {
      ElementDefinitionAccessorR4 nullModelAccessor = new ElementDefinitionAccessorR4(cache, null);
      assertEquals(Optional.empty(), nullModelAccessor.getId());
      assertEquals(Optional.empty(), nullModelAccessor.getPath());
      assertEquals(Optional.empty(), nullModelAccessor.getMin());
      assertEquals(Optional.empty(), nullModelAccessor.getMax());
      assertEquals(Optional.empty(), nullModelAccessor.getDefinition());
      assertEquals(Optional.empty(), nullModelAccessor.getShort());
      assertTrue(nullModelAccessor.getType().isEmpty());
    } catch (NullPointerException | IllegalArgumentException expected) {
      // rejecting null input is an equally valid implementation
    }
  }

  // ---------------------------------------------------------------------------------------------
  // getId
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetIdIsEmptyWhenNoIdIsSet() {
    assertEquals(Optional.empty(), accessor.getId());
    assertFalse(accessor.getId().isPresent());
  }

  @Test
  public void testGetIdIsPresentWhenIdIsSet() {
    elementDefinition.setId(ELEMENT_ID);

    Optional<String> id = accessor.getId();

    assertTrue(id.isPresent());
    assertEquals(ELEMENT_ID, id.get());
    assertEquals(id, accessor.getId());
  }

  // ---------------------------------------------------------------------------------------------
  // getPath
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetPathIsEmptyWhenNoPathIsSet() {
    assertEquals(Optional.empty(), accessor.getPath());
    assertFalse(accessor.getPath().isPresent());
  }

  @Test
  public void testGetPathIsPresentWhenPathIsSet() {
    elementDefinition.setPath(ELEMENT_PATH);

    Optional<String> path = accessor.getPath();

    assertTrue(path.isPresent());
    assertEquals(ELEMENT_PATH, path.get());
    assertEquals(path, accessor.getPath());
  }

  @Test
  public void testGetPathPreservesSpecialCharacters() {
    String special = "Patient.name[given] family ";
    elementDefinition.setPath(special);

    assertEquals(Optional.of(special), accessor.getPath());
  }

  // ---------------------------------------------------------------------------------------------
  // getMin
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetMinIsEmptyWhenNoMinIsSet() {
    assertEquals(Optional.empty(), accessor.getMin());
    assertFalse(accessor.getMin().isPresent());
  }

  @Test
  public void testGetMinIsPresentWhenMinIsSet() {
    elementDefinition.setMin(ELEMENT_MIN);

    Optional<Integer> min = accessor.getMin();

    assertTrue(min.isPresent());
    assertEquals(Integer.valueOf(ELEMENT_MIN), min.get());
    assertEquals(min, accessor.getMin());
  }

  @Test
  public void testGetMinReportsZeroAsPresentValue() {
    elementDefinition.setMin(0);

    Optional<Integer> min = accessor.getMin();

    assertTrue(min.isPresent());
    assertEquals(Integer.valueOf(0), min.get());
  }

  // ---------------------------------------------------------------------------------------------
  // getMax
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetMaxIsEmptyWhenNoMaxIsSet() {
    assertEquals(Optional.empty(), accessor.getMax());
    assertFalse(accessor.getMax().isPresent());
  }

  @Test
  public void testGetMaxIsPresentWhenMaxIsSet() {
    elementDefinition.setMax(ELEMENT_MAX);

    Optional<String> max = accessor.getMax();

    assertTrue(max.isPresent());
    assertEquals(ELEMENT_MAX, max.get());
    assertEquals(max, accessor.getMax());
  }

  @Test
  public void testGetMaxSupportsUnboundedCardinality() {
    elementDefinition.setMax("*");

    assertEquals(Optional.of("*"), accessor.getMax());
  }

  // ---------------------------------------------------------------------------------------------
  // getDefinition
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetDefinitionIsEmptyWhenNoDefinitionIsSet() {
    assertEquals(Optional.empty(), accessor.getDefinition());
    assertFalse(accessor.getDefinition().isPresent());
  }

  @Test
  public void testGetDefinitionIsPresentWhenDefinitionIsSet() {
    elementDefinition.setDefinition(ELEMENT_DEFINITION_TEXT);

    Optional<String> definition = accessor.getDefinition();

    assertTrue(definition.isPresent());
    assertEquals(ELEMENT_DEFINITION_TEXT, definition.get());
    assertEquals(definition, accessor.getDefinition());
  }

  // ---------------------------------------------------------------------------------------------
  // getShort
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetShortIsEmptyWhenNoShortIsSet() {
    assertEquals(Optional.empty(), accessor.getShort());
    assertFalse(accessor.getShort().isPresent());
  }

  @Test
  public void testGetShortIsPresentWhenShortIsSet() {
    elementDefinition.setShort(ELEMENT_SHORT_TEXT);

    Optional<String> shortText = accessor.getShort();

    assertTrue(shortText.isPresent());
    assertEquals(ELEMENT_SHORT_TEXT, shortText.get());
    assertEquals(shortText, accessor.getShort());
  }

  // ---------------------------------------------------------------------------------------------
  // combination of all "simple" getters
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testAllSimpleGettersOnFullyPopulatedElementDefinition() {
    fillSimpleProperties(elementDefinition);

    assertEquals(Optional.of(ELEMENT_ID), accessor.getId());
    assertEquals(Optional.of(ELEMENT_PATH), accessor.getPath());
    assertEquals(Optional.of(ELEMENT_MIN), accessor.getMin());
    assertEquals(Optional.of(ELEMENT_MAX), accessor.getMax());
    assertEquals(Optional.of(ELEMENT_DEFINITION_TEXT), accessor.getDefinition());
    assertEquals(Optional.of(ELEMENT_SHORT_TEXT), accessor.getShort());
  }

  // ---------------------------------------------------------------------------------------------
  // getFixed
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetFixedIsEmptyWhenNoFixedValueIsSet() {
    assertEquals(Optional.empty(), accessor.getFixed());
    assertFalse(accessor.getFixed().isPresent());
    Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
  }

  @Test
  public void testGetFixedReturnsTypeAccessorWhenFixedValueIsSet() {
    final StringType fixedValue = new StringType("active");
    elementDefinition.setFixed(fixedValue);
    Mockito.when(cache.getAccessor(Mockito.same(fixedValue), Mockito.eq(ITypeAccessor.class)))
            .thenAnswer(invocation -> new TypeAccessorR4(cache, (Type) invocation.getArgument(0)));

    Optional<ITypeAccessor> fixed = accessor.getFixed();

    assertTrue(fixed.isPresent());
    assertNotNull(fixed.get());
    Mockito.verify(cache).getAccessor(fixedValue, ITypeAccessor.class);
  }

  @Test(expected = NullPointerException.class)
  public void testGetFixedThrowsNullPointerExceptionWhenCacheDeliversNoAccessor() {
    elementDefinition.setFixed(new StringType("active"));
    // the cache is not stubbed -> returns null -> Optional.of(null) fails
    accessor.getFixed();
  }

  // ---------------------------------------------------------------------------------------------
  // getPattern
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetPatternIsEmptyWhenNoPatternIsSet() {
    assertEquals(Optional.empty(), accessor.getPattern());
    assertFalse(accessor.getPattern().isPresent());
    Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
  }

  @Test
  public void testGetPatternReturnsTypeAccessorWhenPatternIsSet() {
    final StringType patternValue = new StringType("inactive");
    elementDefinition.setPattern(patternValue);
    Mockito.when(cache.getAccessor(Mockito.same(patternValue), Mockito.eq(ITypeAccessor.class)))
            .thenAnswer(invocation -> new TypeAccessorR4(cache, (Type) invocation.getArgument(0)));

    Optional<ITypeAccessor> pattern = accessor.getPattern();

    assertTrue(pattern.isPresent());
    assertNotNull(pattern.get());
    Mockito.verify(cache).getAccessor(patternValue, ITypeAccessor.class);
  }

  @Test(expected = NullPointerException.class)
  public void testGetPatternThrowsNullPointerExceptionWhenCacheDeliversNoAccessor() {
    elementDefinition.setPattern(new StringType("inactive"));
    accessor.getPattern();
  }

  // ---------------------------------------------------------------------------------------------
  // getBinding
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetBindingIsEmptyWhenNoBindingIsSet() {
    assertEquals(Optional.empty(), accessor.getBinding());
    assertFalse(accessor.getBinding().isPresent());
    Mockito.verify(cache, Mockito.never())
            .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
  }

  @Test
  public void testGetBindingReturnsComponentAccessorWhenBindingIsSet() {
    IElementDefinitionBindingComponentAccessor expected =
            Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
    ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
    elementDefinition.setBinding(binding);
    Mockito.when(cache.getAccessor(Mockito.same(binding),
            Mockito.eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(expected);

    Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

    assertTrue(result.isPresent());
    assertSame(expected, result.get());
    Mockito.verify(cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
  }

  @Test(expected = NullPointerException.class)
  public void testGetBindingThrowsNullPointerExceptionWhenCacheDeliversNoAccessor() {
    elementDefinition.setBinding(new ElementDefinition.BindingComponent());
    accessor.getBinding();
  }

  // ---------------------------------------------------------------------------------------------
  // getType
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetTypeReturnsEmptyListWhenNoTypeIsDefined() {
    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    assertNotNull(types);
    assertTrue(types.isEmpty());
    assertEquals(ImmutableList.of(), types);
    Mockito.verify(cache, Mockito.never())
            .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
  }

  @Test
  public void testGetTypeReturnsOneAccessorPerTypeComponentInOrder() {
    IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
    IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);

    elementDefinition.addType().setCode("Patient");
    elementDefinition.addType().setCode("RelatedPerson");

    Mockito.when(cache.getAccessor(Mockito.any(Object.class),
            Mockito.eq(IElementTypeRefComponentAccessor.class))).thenReturn(first, second);

    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    assertEquals(2, types.size());
    assertSame(first, types.get(0));
    assertSame(second, types.get(1));
    Mockito.verify(cache, Mockito.times(2))
            .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementTypeRefComponentAccessor.class));
  }

  @Test
  public void testGetTypeReturnsSingleAccessorForSingleTypeComponent() {
    IElementTypeRefComponentAccessor expected = Mockito.mock(IElementTypeRefComponentAccessor.class);
    ElementDefinition.TypeRefComponent typeRef = elementDefinition.addType();
    typeRef.setCode("Observation");
    Mockito.when(cache.getAccessor(typeRef, IElementTypeRefComponentAccessor.class)).thenReturn(expected);

    ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    assertEquals(1, types.size());
    assertSame(expected, types.get(0));
  }

  @Test
  public void testGetTypeListIsImmutable() {
    final ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

    try {
      types.add(Mockito.mock(IElementTypeRefComponentAccessor.class));
      fail("Expected the returned type list to be immutable");
    } catch (UnsupportedOperationException expected) {
      // expected for a Guava ImmutableList
    }
  }

  @Test
  public void testGetTypeIsStableAcrossInvocations() {
    IElementTypeRefComponentAccessor expected = Mockito.mock(IElementTypeRefComponentAccessor.class);
    elementDefinition.addType().setCode("Patient");
    Mockito.when(cache.getAccessor(Mockito.any(Object.class),
            Mockito.eq(IElementTypeRefComponentAccessor.class))).thenReturn(expected);

    assertEquals(accessor.getType(), accessor.getType());
  }

  // ---------------------------------------------------------------------------------------------
  // equals / hashCode (generated by @EqualsAndHashCode(callSuper = true))
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testEqualsAndHashCodeAreReflexiveAndConsistent() {
    assertEquals(accessor, accessor);
    assertEquals(accessor.hashCode(), accessor.hashCode());
    assertNotEquals(accessor, null);
    assertNotEquals(accessor, new Object());
  }
}

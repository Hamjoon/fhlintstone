/*
 * Unit tests for ElementTypeRefComponentAccessorR5 (FHIR R5).
 *
 * JUnit 4 test suite.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR5}.
 *
 * <p>The class under test is wrapped around a real {@link TypeRefComponent}; only the
 * collaborator {@link IAccessorCache} (for which no public implementation exists in the API
 * surface) is replaced by a Mockito mock. The class under test itself is never mocked.</p>
 */
public class ElementTypeRefComponentAccessorR5Test {

  private static final String CODE = "http://terminology.hl7.org/CodeSystem/object-role";
  private static final String PROFILE_ONE = "http://example.com/StructureDefinition/patient";
  private static final String PROFILE_TWO = "http://example.com/StructureDefinition/observation";

  private IAccessorCache cache;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
  }

  // ------------------------------------------------------------------
  // helpers
  // ------------------------------------------------------------------

  private static TypeRefComponent componentWithCode(String code) {
    TypeRefComponent component = new TypeRefComponent();
    component.setCode(code);
    return component;
  }

  private ElementTypeRefComponentAccessorR5 newAccessor(TypeRefComponent component) {
    return new ElementTypeRefComponentAccessorR5(cache, component);
  }

  // ------------------------------------------------------------------
  // constructor
  // ------------------------------------------------------------------

  /**
   * Basic test: the constructor creates a usable accessor and exposes the full type hierarchy.
   */
  @Test
  public void testConstructorStoresTypeRefComponentAndImplementsInterface() {
    TypeRefComponent component = new TypeRefComponent();

    ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, component);

    assertNotNull(accessor);
    assertTrue(accessor instanceof ElementTypeRefComponentAccessorR5);
    assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
    assertTrue(accessor instanceof IElementAccessor);
    assertTrue(accessor instanceof IBaseAccessor);
    assertTrue(accessor instanceof IAccessor);
    assertTrue(accessor instanceof ElementAccessorR5);
    assertTrue(accessor instanceof Accessor);
  }

  // ------------------------------------------------------------------
  // getCode()
  // ------------------------------------------------------------------

  /**
   * Basic test: no code element set -> Optional.empty().
   */
  @Test
  public void testGetCodeReturnsEmptyOptionalWhenCodeIsNotSet() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

    Optional<String> code = accessor.getCode();

    assertNotNull("getCode() must never return null", code);
    assertFalse("code must not be present", code.isPresent());
    assertEquals(Optional.empty(), code);
  }

  /**
   * Basic test: code element set -> Optional.of(value).
   */
  @Test
  public void testGetCodeReturnsOptionalWithValueWhenCodeIsSet() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(componentWithCode(CODE));

    Optional<String> code = accessor.getCode();

    assertTrue(code.isPresent());
    assertEquals(CODE, code.get());
    assertEquals(Optional.of(CODE), code);
  }

  /**
   * Edge case: the accessor is a live view on the wrapped element, therefore a code that is set
   * after construction must be visible immediately.
   */
  @Test
  public void testGetCodeReflectsCodeSetAfterConstruction() {
    TypeRefComponent component = new TypeRefComponent();
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    assertFalse(accessor.getCode().isPresent());

    component.setCode("type");
    assertEquals(Optional.of("type"), accessor.getCode());

    component.setCode("another-code");
    assertEquals(Optional.of("another-code"), accessor.getCode());
  }

  /**
   * Edge case: clearing the code again must fall back to Optional.empty().
   */
  @Test
  public void testGetCodeReturnsEmptyOptionalAfterCodeIsCleared() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(componentWithCode(CODE));
    assertEquals(Optional.of(CODE), accessor.getCode());

    new TypeRefComponent(); // keep the original component semantics obvious
    accessor = newAccessor(clearedCode());

    assertFalse(accessor.getCode().isPresent());
    assertEquals(Optional.empty(), accessor.getCode());
  }

  private static TypeRefComponent clearedCode() {
    TypeRefComponent component = componentWithCode(CODE);
    component.setCode(null);
    return component;
  }

  /**
   * Edge case: unusual but legal code values (whitespace, unicode, XML special characters, URNs)
   * must be handed through unchanged.
   */
  @Test
  public void testGetCodeHandlesWhitespaceAndSpecialCharacters() {
    String[] values = {
      "  ",
      "   padded value   ",
      "urn:oid:1.2.3.4.5",
      "a&b<c>d\"e'f",
      "äöüß – 日本語",
      "x"
    };

    for (String value : values) {
      ElementTypeRefComponentAccessorR5 accessor = newAccessor(componentWithCode(value));
      Optional<String> code = accessor.getCode();

      assertNotNull(code);
      assertTrue("code '" + value + "' should be present", code.isPresent());
      assertEquals(value, code.get());
    }
  }

  /**
   * Edge case: reading the code must be a pure local operation - the cache must not be used.
   */
  @Test
  public void testGetCodeDoesNotUseTheCache() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(componentWithCode(CODE));

    assertEquals(Optional.of(CODE), accessor.getCode());
    assertEquals(Optional.of(CODE), accessor.getCode());

    Mockito.verifyNoMoreInteractions(cache);
  }

  // ------------------------------------------------------------------
  // getProfile()
  // ------------------------------------------------------------------

  /**
   * Basic test: no profiles -> empty (but never null) ImmutableList and no cache access.
   */
  @Test
  public void testGetProfileReturnsEmptyListWhenNoProfileIsSet() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

    ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

    assertNotNull("getProfile() must never return null", profiles);
    assertThat(profiles, Matchers.empty());
    assertTrue(profiles.isEmpty());
    Mockito.verifyNoMoreInteractions(cache);
  }

  /**
   * Basic test: a single profile is resolved through the cache using ICanonicalTypeAccessor.
   */
  @Test
  public void testGetProfileReturnsOneAccessorPerProfile() {
    TypeRefComponent component = new TypeRefComponent();
    component.addProfile(PROFILE_ONE);
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

    assertNotNull(profiles);
    assertThat(profiles, Matchers.hasSize(1));
    Mockito.verify(cache).getAccessor(component.getProfile().get(0), ICanonicalTypeAccessor.class);
    Mockito.verifyNoMoreInteractions(cache);
  }

  /**
   * Edge case: several profiles are requested from the cache in document order.
   */
  @Test
  public void testGetProfileKeepsTheOrderOfTheProfiles() {
    TypeRefComponent component = new TypeRefComponent();
    component.addProfile(PROFILE_ONE);
    component.addProfile(PROFILE_TWO);
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

    assertThat(profiles, Matchers.hasSize(2));

    InOrder inOrder = Mockito.inOrder(cache);
    inOrder.verify(cache).getAccessor(component.getProfile().get(0), ICanonicalTypeAccessor.class);
    inOrder.verify(cache).getAccessor(component.getProfile().get(1), ICanonicalTypeAccessor.class);
    Mockito.verifyNoMoreInteractions(cache);
  }

  /**
   * Edge case: the accessor is a live view - profiles added after construction must be picked up.
   */
  @Test
  public void testGetProfileReflectsProfilesAddedAfterConstruction() {
    TypeRefComponent component = new TypeRefComponent();
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    assertThat(accessor.getProfile(), Matchers.empty());

    component.addProfile(PROFILE_ONE);
    assertThat(accessor.getProfile(), Matchers.hasSize(1));

    component.addProfile(PROFILE_TWO);
    assertThat(accessor.getProfile(), Matchers.hasSize(2));
  }

  /**
   * Edge case / exception: the returned list is an ImmutableList and must reject mutation.
   */
  @Test(expected = UnsupportedOperationException.class)
  public void testGetProfileReturnsImmutableList() {
    TypeRefComponent component = new TypeRefComponent();
    component.addProfile(PROFILE_ONE);
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    accessor.getProfile().add((ICanonicalTypeAccessor) null);
  }

  /**
   * Edge case: every call creates a new (defensive copy) but equal list instance.
   */
  @Test
  public void testGetProfileReturnsNewButEqualListOnEachCall() {
    TypeRefComponent component = new TypeRefComponent();
    component.addProfile(PROFILE_ONE);
    component.addProfile(PROFILE_TWO);
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    ImmutableList<ICanonicalTypeAccessor> first = accessor.getProfile();
    ImmutableList<ICanonicalTypeAccessor> second = accessor.getProfile();

    assertThat(first, Matchers.hasSize(2));
    assertThat(second, Matchers.hasSize(2));
    assertNotSame("each call must return a fresh list instance", first, second);
    assertEquals(first, second);
  }

  /**
   * Exception scenario: a failing cache must not be swallowed by the accessor.
   */
  @Test(expected = IllegalStateException.class)
  public void testGetProfilePropagatesCacheFailure() {
    TypeRefComponent component = new TypeRefComponent();
    component.addProfile(PROFILE_ONE);
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(component);

    Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
        .thenThrow(new IllegalStateException("cache failure"));

    accessor.getProfile();
  }

  // ------------------------------------------------------------------
  // constructor / contract edge cases
  // ------------------------------------------------------------------

  /**
   * Edge case: the behaviour for a null model object is not part of the contract. The test
   * documents that either the construction is rejected (NPE/IAE) or an accessor instance is
   * returned - both are acceptable, no unexpected exception may escape.
   */
  @Test
  public void testConstructorWithNullTypeRefComponent() {
    try {
      ElementTypeRefComponentAccessorR5 accessor =
          new ElementTypeRefComponentAccessorR5(cache, null);
      assertNotNull(accessor);
    } catch (NullPointerException | IllegalArgumentException expected) {
      // rejecting a null model object is a valid defensive implementation
    }
  }

  /**
   * Contract test for the generated equals()/hashCode() (Lombok @EqualsAndHashCode(callSuper=true)):
   * reflexive, null-safe, false for foreign types and stable hash code.
   */
  @Test
  public void testEqualsAndHashCodeContract() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

    assertEquals(accessor, accessor);
    assertFalse(accessor.equals(null));
    assertFalse(accessor.equals(new TypeRefComponent()));
    assertFalse(accessor.equals(CODE));
    assertEquals(accessor.hashCode(), accessor.hashCode());
  }

  // ------------------------------------------------------------------
  // inherited API smoke tests
  // ------------------------------------------------------------------

  @Test
  public void testInheritedToStringIsAvailable() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

    assertNotNull(accessor.toString());
  }

  @Test
  public void testInheritedChildrenAreAvailable() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

    ImmutableList<IPropertyAccessor> children = accessor.children();

    assertNotNull("children() must never return null", children);
  }

  @Test
  public void testInheritedGetChildByNameReturnsOptional() {
    ElementTypeRefComponentAccessorR5 accessor = newAccessor(componentWithCode(CODE));

    Optional<IPropertyAccessor> child = accessor.getChildByName("code");

    assertNotNull("getChildByName() must never return null", child);
  }
}

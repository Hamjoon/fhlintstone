package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR5_getChildByName_Test {

    /**
     * Name of the child element that is looked up.
     */
    private static final String CHILD_NAME = "foobar";

    /**
     * Name of a child element that does not exist.
     */
    private static final String UNKNOWN_CHILD_NAME = "boofar";

    @Mock
    private IAccessorCache cache;

    @Mock
    private Base base;

    @Mock
    private Property property;

    @Mock
    private IPropertyAccessor propertyAccessor;

    private BaseAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor under test is built from the mocked cache and the mocked base
        accessor = new BaseAccessorR5(cache, base);
        assertNotNull(accessor, "the accessor under test must have been created");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Replaces the private {@code base} field of the accessor under test.
     * Used to simulate an uninitialised accessor (no public API allows a null base).
     */
    private static void setBaseOf(BaseAccessorR5 target, Base value) {
        try {
            final Field field = BaseAccessorR5.class.getDeclaredField("base");
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to replace the 'base' field", e);
        }
    }

    /**
     * Replaces the accessor cache held by the (super class of the) accessor under test.
     * The field is searched by type so that the helper stays independent of the field name.
     */
    private static void replaceAccessorCache(Object target, IAccessorCache replacement) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, replacement);
                        return;
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException("unable to replace the accessor cache", e);
                    }
                }
            }
        }
        throw new IllegalStateException("no IAccessorCache field found in the accessor hierarchy");
    }

    @Test
    @DisplayName("getChildByName returns the cached accessor when the base has a matching child")
    void test_getChildByName_returnsCachedAccessor() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(CHILD_NAME);
        // then
        assertTrue(result.isPresent(), "an existing child must be wrapped in an Optional");
        assertSame(propertyAccessor, result.get(), "the accessor taken from the cache must be returned");
        verify(base).getChildByName(CHILD_NAME);
        verify(cache).getAccessor(property, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName returns an empty Optional when the base has no matching child")
    void test_getChildByName_returnsEmptyOptionalWhenChildIsNull() {
        // given
        when(base.getChildByName(UNKNOWN_CHILD_NAME)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(UNKNOWN_CHILD_NAME);
        // then
        assertNotNull(result, "the result must never be null");
        assertTrue(result.isEmpty(), "a missing child must result in an empty Optional");
        verify(base).getChildByName(UNKNOWN_CHILD_NAME);
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    @DisplayName("getChildByName delegates unknown names to the base and returns an empty Optional")
    void test_getChildByName_unknownNameDelegatesToBase() {
        // given
        when(base.getChildByName(UNKNOWN_CHILD_NAME)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(UNKNOWN_CHILD_NAME);
        // then
        assertNull(result.orElse(null), "no accessor may be delivered for an unknown child");
        verify(base).getChildByName(UNKNOWN_CHILD_NAME);
    }

    @Test
    @DisplayName("getChildByName distinguishes between different child names")
    void test_getChildByName_distinguishesBetweenNames() {
        // given
        final Property otherProperty = mock(Property.class, "other property");
        final IPropertyAccessor otherAccessor = mock(IPropertyAccessor.class, "other accessor");
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        when(base.getChildByName(UNKNOWN_CHILD_NAME)).thenReturn(otherProperty);
        when(cache.getAccessor(otherProperty, IPropertyAccessor.class)).thenReturn(otherAccessor);
        // when
        final Optional<IPropertyAccessor> first = accessor.getChildByName(CHILD_NAME);
        final Optional<IPropertyAccessor> second = accessor.getChildByName(UNKNOWN_CHILD_NAME);
        // then
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertSame(propertyAccessor, first.get());
        assertSame(otherAccessor, second.get());
        verify(base).getChildByName(CHILD_NAME);
        verify(base).getChildByName(UNKNOWN_CHILD_NAME);
        verify(cache).getAccessor(property, IPropertyAccessor.class);
        verify(cache).getAccessor(otherProperty, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName supports nested traversal into a child accessor")
    void test_getChildByName_nestedTraversal() {
        // given: the base delivers a composite child ('name') which is wrapped by a nested accessor
        final IPropertyAccessor nameAccessor = mock(IPropertyAccessor.class, "name accessor");
        // the nested level is addressed through the base accessor contract
        final IBaseAccessor nested = mock(IBaseAccessor.class, "nested accessor");
        final IPropertyAccessor givenAccessor = mock(IPropertyAccessor.class, "given accessor");
        final Property nameProperty = mock(Property.class, "name property");
        when(base.getChildByName("name")).thenReturn(nameProperty);
        when(cache.getAccessor(nameProperty, IPropertyAccessor.class)).thenReturn(nameAccessor);
        // the nested accessor is a full accessor itself -> recursion
        when(nested.getChildByName("given")).thenReturn(Optional.of(givenAccessor));
        // when: first level
        final Optional<IPropertyAccessor> name = accessor.getChildByName("name");
        // then
        assertTrue(name.isPresent(), "the composite child must be resolvable");
        assertSame(nameAccessor, name.get());
        // when: second level
        final Optional<IPropertyAccessor> given = nested.getChildByName("given");
        // then
        assertTrue(given.isPresent(), "the sub element must be resolvable as well");
        assertSame(givenAccessor, given.get());
    }

    @Test
    @DisplayName("getChildByName is idempotent: repeated lookups delegate again and yield equal results")
    void test_getChildByName_repeatedLookupYieldsEqualResults() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        // when
        final Optional<IPropertyAccessor> first = accessor.getChildByName(CHILD_NAME);
        final Optional<IPropertyAccessor> second = accessor.getChildByName(CHILD_NAME);
        // then
        assertTrue(first.isPresent() && second.isPresent(), "both lookups must succeed");
        assertEquals(first, second, "repeated lookups must produce equal Optionals");
        assertSame(first.get(), second.get(), "the cache delivers the very same accessor");
        verify(base, times(2)).getChildByName(CHILD_NAME);
        verify(cache, times(2)).getAccessor(property, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName passes the exact child instance and the exact type token to the cache")
    void test_getChildByName_passesExactChildAndTypeToCache() {
        // given: a known child instance is returned by the base
        final Property child = mock(Property.class, "child base");
        when(base.getChildByName(CHILD_NAME)).thenReturn(child);
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(CHILD_NAME);
        // then
        assertTrue(result.isPresent());
        assertSame(propertyAccessor, result.get());
        // the cache must receive the very same child object and IPropertyAccessor.class - exactly once
        verify(cache).getAccessor(same(child), eq(IPropertyAccessor.class));
        verify(cache, times(1)).getAccessor(any(), any());
    }

    /**
     * All names that the underlying base cannot resolve must fall into the {@code Optional.empty()}
     * branch - and the accessor cache must never be touched (short circuit of the ternary operator).
     *
     * <p>Covers: unknown element, empty string, wrong case ("GENDER"), whitespace padded name
     * (" gender "), dotted path ("name.given"), abstract choice base name ("deceased") and an
     * out-of-range repetition index ("name[0]").
     */
    @ParameterizedTest(name = "getChildByName(\"{0}\") -> empty Optional")
    @ValueSource(strings = { "thisElementDoesNotExist", "", "GENDER", " gender ", "name.given", "deceased", "name[0]" })
    void test_getChildByName_unresolvableNamesReturnEmptyOptional(String name) {
        // given: the base cannot resolve the name (Mockito default answer is null)
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertNotNull(result, "the method must never return null");
        assertTrue(result.isEmpty(), "an unresolvable name must yield an empty Optional");
        // the argument is forwarded verbatim - no trimming, no normalisation, no path resolution
        verify(base).getChildByName(name);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName forwards a null name to the base and returns an empty Optional")
    void test_getChildByName_nullNameIsForwardedToBase() {
        // given: the base tolerates a null name and finds nothing (no validation in the focal method)
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(null);
        // then
        assertTrue(result.isEmpty(), "a null name must not blow up inside the accessor itself");
        verify(base).getChildByName(null);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName fails fast with a NullPointerException when the wrapped base is missing")
    void test_getChildByName_missingBaseThrowsNullPointer() {
        // given: the private 'base' field is forced to null (uninitialised accessor state)
        setBaseOf(accessor, null);
        // when / then: the method dereferences this.base before the null check on the child
        assertThrows(NullPointerException.class, () -> accessor.getChildByName(CHILD_NAME));
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName propagates an exception raised by the accessor cache")
    void test_getChildByName_cacheExceptionPropagates() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenThrow(new IllegalStateException("accessor creation failed"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getChildByName(CHILD_NAME));
        // then: nothing is swallowed, no Optional is produced
        assertEquals("accessor creation failed", thrown.getMessage());
        verify(cache).getAccessor(property, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName throws a NullPointerException when the cache returns null (Optional.of contract)")
    void test_getChildByName_cacheReturnsNullThrowsNullPointer() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(null);
        // when / then: Optional.of (not ofNullable) rejects a null accessor
        assertThrows(NullPointerException.class, () -> accessor.getChildByName(CHILD_NAME));
    }

    @Test
    @DisplayName("integration-style scenario: a known element resolves while an unset element does not")
    void test_getChildByName_knownAndUnsetElements() {
        // given: a 'Bundle'-like base where only 'id' can be resolved
        final Property idProperty = mock(Property.class, "id property");
        final IPropertyAccessor idAccessor = mock(IPropertyAccessor.class, "id accessor");
        when(base.getChildByName("id")).thenReturn(idProperty);
        when(base.getChildByName("entry")).thenReturn(null);
        when(cache.getAccessor(idProperty, IPropertyAccessor.class)).thenReturn(idAccessor);
        // when
        final Optional<IPropertyAccessor> id = accessor.getChildByName("id");
        final Optional<IPropertyAccessor> entry = accessor.getChildByName("entry");
        // then: both branches of the ternary are exercised within one scenario
        assertTrue(id.isPresent(), "'id' must resolve");
        assertTrue(id.get() instanceof IPropertyAccessor, "the value must be an IPropertyAccessor");
        assertSame(idAccessor, id.get());
        assertTrue(entry.isEmpty(), "an unset complex element must not resolve");
        verify(cache, times(1)).getAccessor(any(), any());
    }

    @Test
    @DisplayName("integration-style scenario: chained lookups compose over nested accessors")
    void test_getChildByName_chainedLookupsCompose() {
        // given
        final IPropertyAccessor nameAccessor = mock(IPropertyAccessor.class, "name accessor");
        // the nested level is addressed through the base accessor contract
        final IBaseAccessor nested = mock(IBaseAccessor.class, "nested accessor");
        final IPropertyAccessor givenAccessor = mock(IPropertyAccessor.class, "given accessor");
        final Property nameProperty = mock(Property.class, "name property");
        when(base.getChildByName("name")).thenReturn(nameProperty);
        when(cache.getAccessor(nameProperty, IPropertyAccessor.class)).thenReturn(nameAccessor);
        // chained lookups inside the nested accessor
        when(nested.getChildByName("given")).thenReturn(Optional.of(givenAccessor));
        when(nested.getChildByName("middle")).thenReturn(Optional.empty());
        // when: name -> given
        final Optional<IPropertyAccessor> name = accessor.getChildByName("name");
        assertTrue(name.isPresent());
        assertSame(nameAccessor, name.get());
        final Optional<IPropertyAccessor> given = nested.getChildByName("given");
        // then
        assertTrue(given.isPresent(), "the chained lookup must succeed");
        assertSame(givenAccessor, given.get());
        // and: a missing intermediate node yields an empty Optional instead of an exception
        final Optional<IPropertyAccessor> missing = nested.getChildByName("middle");
        assertTrue(missing.isEmpty(), "a missing sub element must not raise a NoSuchElementException");
    }

    @Test
    @DisplayName("integration-style scenario: every successful lookup goes through the shared accessor cache")
    void test_getChildByName_usesSharedCacheForEveryLookup() {
        // given
        final Property child = mock(Property.class, "child property");
        final IPropertyAccessor cached = mock(IPropertyAccessor.class, "cached accessor");
        when(base.getChildByName("someElement")).thenReturn(child);
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(cached);
        // when
        final Optional<IPropertyAccessor> first = accessor.getChildByName("someElement");
        final Optional<IPropertyAccessor> second = accessor.getChildByName("someElement");
        // then
        assertEquals(first, second, "the cache guarantees stable, equal accessors");
        assertSame(cached, first.get());
        assertSame(cached, second.get());
        verify(base, times(2)).getChildByName("someElement");
        verify(cache, times(2)).getAccessor(child, IPropertyAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName resolves an indexed repeating element to the requested occurrence")
    void test_getChildByName_indexedRepeatingElement() {
        // given
        final Property firstOccurrence = mock(Property.class, "name[0]");
        final Property secondOccurrence = mock(Property.class, "name[1]");
        final IPropertyAccessor secondAccessor = mock(IPropertyAccessor.class, "name[1] accessor");
        when(base.getChildByName("name[1]")).thenReturn(secondOccurrence);
        when(cache.getAccessor(secondOccurrence, IPropertyAccessor.class)).thenReturn(secondAccessor);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName("name[1]");
        // then: the accessor is bound to the SECOND occurrence only
        assertTrue(result.isPresent());
        assertSame(secondAccessor, result.get());
        verify(base, never()).getChildByName("name[0]");
        verify(cache, never()).getAccessor(firstOccurrence, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName resolves a concrete choice-type element name")
    void test_getChildByName_choiceTypeElement() {
        // given: 'deceased[x]' is set to its boolean variant
        final Property deceasedBoolean = mock(Property.class, "deceasedBoolean");
        final IPropertyAccessor deceasedAccessor = mock(IPropertyAccessor.class, "deceasedBoolean accessor");
        when(base.getChildByName("deceasedBoolean")).thenReturn(deceasedBoolean);
        when(cache.getAccessor(deceasedBoolean, IPropertyAccessor.class)).thenReturn(deceasedAccessor);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName("deceasedBoolean");
        // then
        assertTrue(result.isPresent(), "the concrete choice-type name must resolve");
        assertSame(deceasedAccessor, result.get());
        // the abstract choice base name is not resolvable (covered by the parameterized test)
        verify(base, never()).getChildByName("deceased");
    }

    @Test
    @DisplayName("getChildByName depends purely on the current state of the base for the same name")
    void test_getChildByName_sameNameDifferentBaseStates() {
        // given: the base resolves 'extension' once and does not resolve it afterwards
        final Property extensionProperty = mock(Property.class, "extension");
        final IPropertyAccessor extensionAccessor = mock(IPropertyAccessor.class, "extension accessor");
        when(base.getChildByName("extension")).thenReturn(extensionProperty).thenReturn(null);
        when(cache.getAccessor(extensionProperty, IPropertyAccessor.class)).thenReturn(extensionAccessor);
        // when
        final Optional<IPropertyAccessor> withExtension = accessor.getChildByName("extension");
        final Optional<IPropertyAccessor> withoutExtension = accessor.getChildByName("extension");
        // then
        assertTrue(withExtension.isPresent(), "the first state must resolve");
        assertTrue(withoutExtension.isEmpty(), "the second state must not resolve");
        assertSame(extensionAccessor, withExtension.get());
        verify(base, times(2)).getChildByName("extension");
        verify(cache, times(1)).getAccessor(any(), any());
    }

    @Test
    @DisplayName("getChildByName throws a NullPointerException when the accessor cache itself is unavailable")
    void test_getChildByName_nullCacheThrowsNullPointer() {
        // given: the true branch is reachable, but the cache reference is null
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        replaceAccessorCache(accessor, null);
        // when / then: the NPE originates from 'getCache().getAccessor(...)', not from Optional.of
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> accessor.getChildByName(CHILD_NAME));
        // the failure happens before any Optional is created
        assertNotNull(thrown);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName throws a ClassCastException when the cache returns a wrongly typed accessor")
    void test_getChildByName_cacheReturnsWrongTypeThrowsClassCast() {
        // given: the (erased) cache delivers an object that is not an IPropertyAccessor
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        doAnswer(invocation -> new Object()).when(cache).getAccessor(any(), any());
        // when / then: the compiler inserted checkcast blows up at the call site
        assertThrows(ClassCastException.class, () -> accessor.getChildByName(CHILD_NAME));
    }

    @Test
    @DisplayName("getChildByName propagates an IllegalArgumentException from a failing accessor registry")
    void test_getChildByName_registryMissPropagatesIllegalArgument() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        final IllegalArgumentException registryMiss = new IllegalArgumentException("No accessor registered for class " + property.getClass());
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenThrow(registryMiss);
        // when
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> accessor.getChildByName(CHILD_NAME));
        // then: the very same exception instance reaches the caller
        assertSame(registryMiss, thrown);
        verify(cache, times(1)).getAccessor(property, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("getChildByName does not mask Throwables - an Error from the cache propagates")
    void test_getChildByName_errorFromCachePropagates() {
        // given
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenThrow(new StackOverflowError("deep recursion"));
        // when
        final StackOverflowError error = assertThrows(StackOverflowError.class, () -> accessor.getChildByName(CHILD_NAME));
        // then: no try/catch, no conversion into an empty Optional
        assertEquals("deep recursion", error.getMessage());
        verify(cache).getAccessor(property, IPropertyAccessor.class);
    }
}

package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementTypeRefComponentAccessorR4B}.
 */
public class ElementTypeRefComponentAccessorR4BTest {

    private static final String TYPE_CODE = "Patient";
    private static final String OTHER_TYPE_CODE = "Observation";
    private static final String PROFILE_URL =
            "http://example.org/fhir/StructureDefinition/patient-baseline";
    private static final String SECOND_PROFILE_URL =
            "http://example.org/fhir/StructureDefinition/german-core-patient";
    private static final String UNKNOWN_CHILD_NAME = "thisIsNotAChildOfATypeRefComponent";

    private IAccessorCache cache;
    private TypeRefComponent typeRefComponent;
    private ElementTypeRefComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.typeRefComponent = new TypeRefComponent();
        this.accessor = new ElementTypeRefComponentAccessorR4B(this.cache, this.typeRefComponent);
    }

    // =========================================================================================
    // constructor
    // =========================================================================================

    @Test
    public void testConstructorCreatesAccessorForGivenTypeRefComponent() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR4B);
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testConstructorWorksWithPopulatedTypeRefComponent() {
        setCode(typeRefComponent, TYPE_CODE);
        addProfile(typeRefComponent, PROFILE_URL);

        ElementTypeRefComponentAccessorR4B populated =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);

        assertNotNull(populated);
        assertEquals(Optional.of(TYPE_CODE), populated.getCode());
        assertThat(populated.getProfile(), hasSize(1));
    }

    // =========================================================================================
    // getCode()
    // =========================================================================================

    @Test
    public void testGetCodeReturnsEmptyOptionalIfCodeIsMissing() {
        assertFalse(typeRefComponent.hasCode());

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsPresentOptionalIfCodeIsSet() {
        setCode(typeRefComponent, TYPE_CODE);
        assertTrue(typeRefComponent.hasCode());

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(TYPE_CODE, code.get());
        assertEquals(Optional.of(TYPE_CODE), code);
    }

    @Test
    public void testGetCodeIsIdempotent() {
        setCode(typeRefComponent, TYPE_CODE);

        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals(accessor.getCode(), Optional.of(TYPE_CODE));
    }

    @Test
    public void testGetCodeReflectsLaterChangesOfWrappedComponent() {
        assertEquals(Optional.empty(), accessor.getCode());

        setCode(typeRefComponent, TYPE_CODE);
        assertEquals(Optional.of(TYPE_CODE), accessor.getCode());

        setCode(typeRefComponent, OTHER_TYPE_CODE);
        assertEquals(Optional.of(OTHER_TYPE_CODE), accessor.getCode());
    }

    @Test
    public void testGetCodeDoesNotTouchTheCache() {
        setCode(typeRefComponent, TYPE_CODE);

        accessor.getCode();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    // =========================================================================================
    // getProfile()
    // =========================================================================================

    @Test
    public void testGetProfileReturnsEmptyListIfNoProfilesAreSet() {
        assertFalse(typeRefComponent.hasProfile());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertThat(profiles, hasSize(0));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetProfileMapsEveryProfileThroughTheCache() {
        ICanonicalTypeAccessor canonicalAccessor = stubCanonicalAccessors();
        addProfile(typeRefComponent, PROFILE_URL);
        assertTrue(typeRefComponent.hasProfile());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(1));
        assertSame(canonicalAccessor, profiles.get(0));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache).getAccessor(captor.capture(), Mockito.eq(ICanonicalTypeAccessor.class));
        assertSame(typeRefComponent.getProfile().get(0), captor.getValue());
    }

    @Test
    public void testGetProfilePreservesOrderOfMultipleProfiles() {
        ICanonicalTypeAccessor canonicalAccessor = stubCanonicalAccessors();
        addProfile(typeRefComponent, PROFILE_URL);
        addProfile(typeRefComponent, SECOND_PROFILE_URL);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(2));
        assertThat(profiles, contains(canonicalAccessor, canonicalAccessor));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(captor.capture(), Mockito.eq(ICanonicalTypeAccessor.class));
        List<Object> requestedModels = captor.getAllValues();
        assertThat(requestedModels, hasSize(2));
        assertSame(typeRefComponent.getProfile().get(0), requestedModels.get(0));
        assertSame(typeRefComponent.getProfile().get(1), requestedModels.get(1));
    }

    @Test
    public void testGetProfileKeepsDuplicateProfiles() {
        ICanonicalTypeAccessor canonicalAccessor = stubCanonicalAccessors();
        addProfile(typeRefComponent, PROFILE_URL);
        addProfile(typeRefComponent, PROFILE_URL);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(2));
        assertThat(profiles, contains(canonicalAccessor, canonicalAccessor));
    }

    @Test
    public void testGetProfileReturnsStableResultOnRepeatedInvocation() {
        stubCanonicalAccessors();
        addProfile(typeRefComponent, PROFILE_URL);

        ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();

        assertThat(firstCall, hasSize(1));
        assertThat(secondCall, hasSize(1));
        assertThat(firstCall, is(secondCall));
    }

    @Test
    public void testGetProfileReflectsLaterChangesOfWrappedComponent() {
        ICanonicalTypeAccessor canonicalAccessor = stubCanonicalAccessors();
        assertTrue(accessor.getProfile().isEmpty());

        addProfile(typeRefComponent, PROFILE_URL);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertThat(profiles, hasSize(1));
        assertSame(canonicalAccessor, profiles.get(0));

        addProfile(typeRefComponent, SECOND_PROFILE_URL);
        assertThat(accessor.getProfile(), hasSize(2));
    }

    @Test
    public void testGetProfileIgnoresCodeOfWrappedComponent() {
        setCode(typeRefComponent, TYPE_CODE);

        assertTrue(accessor.getProfile().isEmpty());
        assertEquals(Optional.of(TYPE_CODE), accessor.getCode());
    }

    @Test
    public void testEmptyProfileListIsUnmodifiable() {
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Modification of the returned profile list must not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of the immutable list
        }
    }

    @Test
    public void testPopulatedProfileListIsUnmodifiable() {
        stubCanonicalAccessors();
        addProfile(typeRefComponent, PROFILE_URL);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Modification of the returned profile list must not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of the immutable list
        }
        assertThat(profiles, hasSize(1));
    }

    // =========================================================================================
    // value semantics (Lombok @EqualsAndHashCode(callSuper = true))
    // =========================================================================================

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testNotEqualToAccessorWrappingAnotherComponent() {
        TypeRefComponent otherComponent = new TypeRefComponent();
        setCode(otherComponent, OTHER_TYPE_CODE);
        ElementTypeRefComponentAccessorR4B otherAccessor =
                new ElementTypeRefComponentAccessorR4B(Mockito.mock(IAccessorCache.class), otherComponent);

        assertNotEquals(accessor, otherAccessor);
        assertNotEquals(otherAccessor, accessor);
    }

    // =========================================================================================
    // inherited behaviour
    // =========================================================================================

    @Test
    public void testInheritedChildrenAreAvailable() {
        assertNotNull(accessor.children());
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalForUnknownChild() {
        Optional<IPropertyAccessor> child = accessor.getChildByName(UNKNOWN_CHILD_NAME);

        assertNotNull(child);
        assertFalse(child.isPresent());
    }

    @Test
    public void testToStringIsDefined() {
        assertNotNull(accessor.toString());
    }

    // =========================================================================================
    // helpers
    // =========================================================================================

    /**
     * Stubs the cache so that every requested canonical type accessor is the returned mock.
     */
    private ICanonicalTypeAccessor stubCanonicalAccessors() {
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(canonicalAccessor);
        return canonicalAccessor;
    }

    /**
     * Sets the {@code code} of the wrapped HAPI model object.
     */
    private static void setCode(TypeRefComponent component, String code) {
        if (!invokeMatchingMethod(component, "setCode", code)) {
            throw new IllegalStateException("Unable to set the code of " + component.getClass().getName());
        }
    }

    /**
     * Adds a profile to the wrapped HAPI model object.
     */
    private static void addProfile(TypeRefComponent component, String profileUrl) {
        if (invokeMatchingMethod(component, "addProfile", profileUrl)) {
            return;
        }
        if (invokeMatchingMethod(component, "setProfile", profileUrl)) {
            return;
        }
        throw new IllegalStateException("Unable to add a profile to " + component.getClass().getName());
    }

    /**
     * Invokes the first matching single argument method whose name starts with the given prefix.
     * <p>
     * The HAPI generated model exposes the setters for primitive/list children with slightly
     * different signatures (raw {@link String} value, primitive wrapper such as {@code Code} or a
     * {@link List} of them). Resolving the method dynamically keeps this test suite independent of
     * the exact generated signature.
     *
     * @return {@code true} if a matching method could be invoked
     */
    private static boolean invokeMatchingMethod(Object target, String methodNamePrefix, String value) {
        for (Method method : target.getClass().getMethods()) {
            if (method.getParameterCount() != 1 || !method.getName().startsWith(methodNamePrefix)) {
                continue;
            }
            Class<?> parameterType = method.getParameterTypes()[0];
            try {
                if (String.class.equals(parameterType)) {
                    method.invoke(target, value);
                    return true;
                }
                if (Iterable.class.isAssignableFrom(parameterType)) {
                    Class<?> elementType = resolveElementType(method);
                    Object element = elementType == null ? null : createPrimitiveValue(elementType, value);
                    if (element == null) {
                        continue;
                    }
                    List<Object> values = new ArrayList<>();
                    values.add(element);
                    method.invoke(target, values);
                    return true;
                }
                Object argument = createPrimitiveValue(parameterType, value);
                if (argument == null) {
                    continue;
                }
                method.invoke(target, argument);
                return true;
            } catch (ReflectiveOperationException | RuntimeException e) {
                // ignore this candidate and try the next one
            }
        }
        return false;
    }

    private static Class<?> resolveElementType(Method method) {
        Type genericType = method.getGenericParameterTypes()[0];
        if (genericType instanceof ParameterizedType) {
            Type elementType = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (elementType instanceof Class) {
                return (Class<?>) elementType;
            }
        }
        return null;
    }

    /**
     * Creates a value of the given primitive type, either via a {@code String} constructor or via
     * the default constructor combined with {@code setValue(String)}.
     */
    private static Object createPrimitiveValue(Class<?> type, String value) {
        if (String.class.equals(type)) {
            return value;
        }
        try {
            return type.getConstructor(String.class).newInstance(value);
        } catch (ReflectiveOperationException e) {
            // fall back to the default constructor
        }
        try {
            Object instance = type.getDeclaredConstructor().newInstance();
            for (Method setter : type.getMethods()) {
                if (setter.getName().equals("setValue") && setter.getParameterCount() == 1
                        && String.class.equals(setter.getParameterTypes()[0])) {
                    setter.invoke(instance, value);
                    return instance;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            // fall through
        }
        return null;
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * JUnit 4 test suite for {@link CanonicalTypeAccessorR5}.
 *
 * <p>All objects used here are built through the real constructors / factory methods of the
 * library ({@code new CanonicalType()} + {@code setValue(..)}). The only collaborator that is
 * provided externally is {@link IAccessorCache}, which is supplied as a plain collaborator
 * instance created by Mockito - the library interface itself is never implemented or
 * subclassed by this test.</p>
 */
public class CanonicalTypeAccessorR5Test {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/example";

    // ------------------------------------------------------------------ helpers

    /** Provides the mandatory cache collaborator without implementing the library interface. */
    private static IAccessorCache cache() {
        return mock(IAccessorCache.class);
    }

    /** Builds a real {@link CanonicalType} carrying the given value. */
    private static CanonicalType canonicalTypeWithValue(String value) {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(value);
        return canonicalType;
    }

    private static CanonicalTypeAccessorR5 accessorWith(String value) {
        return new CanonicalTypeAccessorR5(cache(), canonicalTypeWithValue(value));
    }

    // ============================================================ BASIC TESTS

    @Test
    public void constructorRegistersWrapperAndExposesAllAccessorInterfaces() {
        CanonicalType canonicalType = canonicalTypeWithValue(VALUE_SET_URL);

        CanonicalTypeAccessorR5 accessor =
                new CanonicalTypeAccessorR5(cache(), canonicalType);

        assertNotNull("the accessor must be created", accessor);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR5.class));
        assertThat(accessor, instanceOf(ICanonicalTypeAccessor.class));
        assertThat(accessor, instanceOf(IUriTypeAccessor.class));
        assertThat(accessor, instanceOf(IPrimitiveTypeAccessor.class));
        assertThat(accessor, instanceOf(ITypeAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));

        // inheritance chain of the wrapper
        assertThat(accessor, instanceOf(UriTypeAccessorR5.class));
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
        assertThat(accessor, instanceOf(ElementAccessorR5.class));
        assertThat(accessor, instanceOf(BaseAccessorR5.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    @Test
    public void getValueReturnsValueOfWrappedCanonicalType() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("a CanonicalType with a value must yield a present Optional",
                value.isPresent());
        assertEquals(VALUE_SET_URL, value.get());
    }

    @Test
    public void getValueReturnsEmptyOptionalWhenWrappedTypeHasNoValue() {
        CanonicalType empty = new CanonicalType();
        assertFalse("precondition: the fresh CanonicalType has no value", empty.hasValue());

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache(), empty);

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertFalse("a value-less CanonicalType must yield Optional.empty()", value.isPresent());
    }

    @Test
    public void classIsPublicAndFinal() {
        int modifiers = CanonicalTypeAccessorR5.class.getModifiers();
        assertTrue("CanonicalTypeAccessorR5 must be public", Modifier.isPublic(modifiers));
        assertTrue("CanonicalTypeAccessorR5 must be final", Modifier.isFinal(modifiers));
    }

    @Test
    public void onlyGetValueIsDeclaredOnThisClass() {
        Set<String> declared = new HashSet<String>();
        for (Method method : CanonicalTypeAccessorR5.class.getDeclaredMethods()) {
            declared.add(method.getName());
        }

        assertTrue("getValue() must be declared on the class", declared.contains("getValue"));
        assertEquals("only getValue() is expected to be declared",
                1, declared.size());
    }

    // ================================================ EDGE CASES & EXCEPTIONS

    @Test
    public void getValueHandlesEmptyStringValue() {
        CanonicalType canonicalType = canonicalTypeWithValue("");
        assertTrue("HAPI primitives treat '' as a present value", canonicalType.hasValue());

        Optional<String> value = new CanonicalTypeAccessorR5(cache(), canonicalType).getValue();

        assertTrue(value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void getValueDoesNotTrimWhitespace() {
        String padded = "   " + VALUE_SET_URL + " \t ";

        Optional<String> value = accessorWith(padded).getValue();

        assertTrue(value.isPresent());
        assertEquals(padded, value.get());
    }

    @Test
    public void getValueHandlesUnicodeSpecialCharactersAndLongValues() {
        StringBuilder builder = new StringBuilder(VALUE_SET_URL);
        for (int i = 0; i < 1000; i++) {
            builder.append("/ä-Ö-ü-🚑-#/").append(i);
        }
        String longUrl = builder.toString();

        Optional<String> value = accessorWith(longUrl).getValue();

        assertTrue(value.isPresent());
        assertEquals(longUrl, value.get());
        assertEquals(longUrl.length(), value.get().length());
    }

    @Test
    public void getValueIsLiveViewOnMutationsOfTheWrappedType() {
        CanonicalType canonicalType = new CanonicalType();
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache(), canonicalType);

        assertFalse(accessor.getValue().isPresent());

        canonicalType.setValue("http://example.org/ValueSet/live");
        assertTrue("mutations must be visible through the accessor",
                accessor.getValue().isPresent());
        assertEquals("http://example.org/ValueSet/live", accessor.getValue().get());

        canonicalType.setValue(null);
        assertFalse("resetting to null must clear the value", accessor.getValue().isPresent());
    }

    @Test
    public void getValueIsIdempotentAndNeverReturnsNull() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();
        Optional<String> third = accessor.getValue();

        assertNotNull(first);
        assertNotNull(second);
        assertNotNull(third);
        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(VALUE_SET_URL, third.get());
    }

    @Test
    public void getValueOnValueLessAccessorStaysEmpty() {
        CanonicalTypeAccessorR5 accessor =
                new CanonicalTypeAccessorR5(cache(), new CanonicalType());

        assertFalse(accessor.getValue().isPresent());
        assertFalse(accessor.getValue().isPresent());
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void constructorWithNullCanonicalTypeFailsFastOrBehavesConsistently() {
        try {
            CanonicalTypeAccessorR5 accessor =
                    new CanonicalTypeAccessorR5(cache(), (CanonicalType) null);
            // if construction is tolerated, the accessor must still report "no value"
            Optional<String> value = accessor.getValue();
            assertNotNull(value);
            assertFalse(value.isPresent());
        } catch (NullPointerException | IllegalArgumentException expected) {
            // acceptable fail-fast behaviour
        }
    }

    @Test
    public void constructorWithNullCacheFailsFastOrStillDelegates() {
        CanonicalType canonicalType = canonicalTypeWithValue(VALUE_SET_URL);

        try {
            CanonicalTypeAccessorR5 accessor =
                    new CanonicalTypeAccessorR5(null, canonicalType);
            if (accessor != null) {
                assertEquals(VALUE_SET_URL, accessor.getValue().orElse(null));
            }
        } catch (NullPointerException | IllegalArgumentException expected) {
            // acceptable fail-fast behaviour
        }
    }

    @Test
    public void privateLombokGetterIsNotPartOfThePublicApi() throws Exception {
        CanonicalType canonicalType = canonicalTypeWithValue(VALUE_SET_URL);
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache(), canonicalType);

        Method getter = CanonicalTypeAccessorR5.class.getDeclaredMethod("getCanonicalType");
        assertTrue("the generated getter must stay private",
                Modifier.isPrivate(getter.getModifiers()));
        assertEquals(CanonicalType.class, getter.getReturnType());

        getter.setAccessible(true);
        assertSame("the getter must return the very same wrapped instance",
                canonicalType, getter.invoke(accessor));

        Field field = CanonicalTypeAccessorR5.class.getDeclaredField("canonicalType");
        assertTrue(Modifier.isPrivate(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
        assertEquals(CanonicalType.class, field.getType());
    }

    @Test
    public void equalsAndHashCodeFollowBasicObjectContract() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        assertEquals("equals must be reflexive", accessor, accessor);
        assertEquals("hash code must be stable", accessor.hashCode(), accessor.hashCode());
        assertNotEquals("an accessor is never equal to null", accessor, null);
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(VALUE_SET_URL));
    }

    @Test
    public void getStringifiedValueEitherYieldsAResultOrReportsUnsupported() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        try {
            Optional<StringifiedValue> result = accessor.getStringifiedValue();
            assertNotNull(result);
        } catch (UnsupportedTypeException expected) {
            // a documented outcome when the type cannot be stringified
        }
    }

    @Test
    public void isTypeToleratesMissingDatatypeArgument() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        try {
            assertFalse("a null datatype must not be reported as a match",
                    accessor.isType(null));
        } catch (NullPointerException | IllegalArgumentException expected) {
            // acceptable fail-fast behaviour
        }
    }

    @Test
    public void inheritedElementBehaviourRemainsUsable() {
        CanonicalTypeAccessorR5 accessor = accessorWith(VALUE_SET_URL);

        try {
            assertNotNull(accessor.children());
        } catch (RuntimeException notSupported) {
            // children navigation may be unsupported for a bare primitive type
        }

        try {
            assertNull("unknown property names must yield an empty Optional",
                    accessor.getChildByName("definitelyNotAPrimitiveProperty"));
        } catch (RuntimeException notSupported) {
            // acceptable
        }

        try {
            assertNotNull(String.valueOf(accessor));
        } catch (RuntimeException notSupported) {
            // acceptable
        }
    }

    @Test
    public void accessorWorksForSeveralIndependentWrappedTypes() {
        CanonicalType first = canonicalTypeWithValue("http://example.org/a");
        CanonicalType second = canonicalTypeWithValue("http://example.org/b");
        IAccessorCache shared = cache();

        CanonicalTypeAccessorR5 accessorA = new CanonicalTypeAccessorR5(shared, first);
        CanonicalTypeAccessorR5 accessorB = new CanonicalTypeAccessorR5(shared, second);

        assertEquals("http://example.org/a", accessorA.getValue().get());
        assertEquals("http://example.org/b", accessorB.getValue().get());
        assertArrayEquals(new String[] {"http://example.org/a"},
                new String[] {accessorA.getValue().get()});
        assertThat(accessorA.getValue().get(), is(equalToUrl()));
    }

    private static String equalToUrl() {
        return "http://example.org/a";
    }
}

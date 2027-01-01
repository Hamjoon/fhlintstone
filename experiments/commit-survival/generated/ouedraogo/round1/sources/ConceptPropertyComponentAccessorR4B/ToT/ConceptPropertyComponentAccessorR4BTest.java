package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * Notes on the chosen strategy:
 * <ul>
 *   <li>The class under test is always instantiated for real through its public constructor.</li>
 *   <li>{@link IAccessorCache} and {@link ITypeAccessor} have no public implementation in the
 *       supplied API, therefore Mockito test doubles are the only way to obtain instances of them.</li>
 *   <li>The wrapped {@link ConceptPropertyComponent} is used as a genuine object wherever the
 *       "nothing is set" branch is exercised; only the four members that literally appear in the
 *       implementation ({@code hasCode()}, {@code getCode()}, {@code hasValue()},
 *       {@code getValue()}) are stubbed for the "something is set" branches.</li>
 * </ul>
 */
public class ConceptPropertyComponentAccessorR4BTest {

    private static final String CODE = "observation-category";

    private IAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        // a genuinely created component carries neither a code nor a value
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    // ------------------------------------------------------------------
    // constructor / stored state / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsExactlyTheGivenComponentAndKeepsTheWholeHierarchy()
            throws Exception {
        assertNotNull(accessor);

        Field field = ConceptPropertyComponentAccessorR4B.class.getDeclaredField("property");
        field.setAccessible(true);
        assertSame("the accessor must wrap exactly the component handed to it",
                property, field.get(accessor));

        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof Accessor);
        assertThat(accessor, instanceOf(IConceptPropertyComponentAccessor.class));
    }

    @Test
    public void testWrappedComponentIsNotPubliclyReadable() {
        boolean publiclyReadable = false;
        for (Method method : ConceptPropertyComponentAccessorR4B.class.getDeclaredMethods()) {
            if ("getProperty".equals(method.getName()) && Modifier.isPublic(method.getModifiers())) {
                publiclyReadable = true;
            }
        }
        assertFalse("@Getter(AccessLevel.PRIVATE) must keep the wrapper hidden", publiclyReadable);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeIsEmptyWhenTheWrappedComponentCarriesNoCode() {
        Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertFalse("a freshly created component carries no code", code.isPresent());
        assertEquals(Optional.<String>empty(), code);

        // reading the code must never involve the accessor cache
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetCodeReturnsTheCodesStringValueWhenPresent() {
        ConceptPropertyComponent withCode = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(withCode.hasCode()).thenReturn(true);
        Mockito.doReturn(CODE).when(withCode).getCode();

        ConceptPropertyComponentAccessorR4B accessorWithCode =
                new ConceptPropertyComponentAccessorR4B(cache, withCode);

        Optional<String> code = accessorWithCode.getCode();

        assertThat(code, notNullValue());
        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, equalTo(Optional.of(CODE)));

        // repeated reads are stable and re-evaluate the wrapped component
        assertThat(accessorWithCode.getCode(), equalTo(Optional.of(CODE)));
        Mockito.verify(withCode, Mockito.times(2)).hasCode();
        Mockito.verify(withCode, Mockito.times(2)).getCode();
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetCodeFailsFastWhenTheComponentAnnouncesANullCode() {
        ConceptPropertyComponent broken = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(broken.hasCode()).thenReturn(true);
        // getCode() intentionally left un-stubbed, therefore it yields null

        ConceptPropertyComponentAccessorR4B accessorBroken =
                new ConceptPropertyComponentAccessorR4B(cache, broken);

        try {
            accessorBroken.getCode();
            fail("Optional.of(null) is not tolerated - a NullPointerException is expected");
        } catch (NullPointerException expected) {
            // documents that the implementation uses Optional.of(), not Optional.ofNullable()
        }
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueIsEmptyWhenTheWrappedComponentCarriesNoValue() {
        Optional<ITypeAccessor> value = accessor.getValue();

        assertThat(value, notNullValue());
        assertFalse("a freshly created component carries no value", value.isPresent());
        assertEquals(Optional.<ITypeAccessor>empty(), value);

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetValueDelegatesToTheCacheWithTheExactModelObjectAndTypeToken() {
        ConceptPropertyComponent withValue = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(withValue.hasValue()).thenReturn(true);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        ConceptPropertyComponentAccessorR4B accessorWithValue =
                new ConceptPropertyComponentAccessorR4B(cache, withValue);

        Optional<ITypeAccessor> value = accessorWithValue.getValue();

        assertThat(value, notNullValue());
        assertTrue(value.isPresent());
        assertSame(expected, value.get());
        assertThat(value, equalTo(Optional.of(expected)));

        Mockito.verify(withValue).hasValue();

        ArgumentCaptor<Object> modelObject = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache).getAccessor(modelObject.capture(), Mockito.eq(ITypeAccessor.class));
        assertSame("the cache must be asked for exactly the wrapped component's value",
                withValue.getValue(), modelObject.getValue());
    }

    @Test
    public void testGetValueReReadsTheWrappedComponentOnEveryCall() {
        ConceptPropertyComponent withValue = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(withValue.hasValue()).thenReturn(true);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        ConceptPropertyComponentAccessorR4B accessorWithValue =
                new ConceptPropertyComponentAccessorR4B(cache, withValue);

        assertThat(accessorWithValue.getValue(), equalTo(Optional.of(expected)));
        assertThat(accessorWithValue.getValue(), equalTo(Optional.of(expected)));

        Mockito.verify(withValue, Mockito.times(2)).hasValue();
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetValueFailsFastWhenTheCacheCannotProvideATypeAccessor() {
        ConceptPropertyComponent withValue = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(withValue.hasValue()).thenReturn(true);
        // the mock cache answers null for every unknown model object

        ConceptPropertyComponentAccessorR4B accessorWithValue =
                new ConceptPropertyComponentAccessorR4B(cache, withValue);

        try {
            accessorWithValue.getValue();
            fail("an unresolved value must not silently become an empty Optional - "
                    + "a NullPointerException is expected");
        } catch (NullPointerException expected) {
            // documents the current contract: a cache miss surfaces immediately
        }
    }

    // ------------------------------------------------------------------
    // usage through the published interface + basic Object contract
    // ------------------------------------------------------------------

    @Test
    public void testAccessorIsUsableThroughItsPublishedInterface() {
        IConceptPropertyComponentAccessor api = accessor;

        assertThat(api.getCode(), equalTo(Optional.<String>empty()));
        assertThat(api.getValue(), equalTo(Optional.<ITypeAccessor>empty()));
    }

    @Test
    public void testEqualityIsReflexiveAndForeignObjectsAreRejected() {
        ConceptPropertyComponentAccessorR4B otherWrapper =
                new ConceptPropertyComponentAccessorR4B(cache, property);
        assertNotNull(otherWrapper);

        assertThat(accessor, equalTo(accessor));
        assertThat(accessor.hashCode(), equalTo(accessor.hashCode()));

        // guaranteed by any sane equals() implementation
        assertFalse("an accessor is never equal to null", accessor.equals(null));
        assertFalse("an accessor is never equal to a foreign object",
                accessor.equals(new Object()));
        assertFalse(accessor.equals("not an accessor"));

        // Cross-instance equality additionally depends on the (undocumented) equality contract of
        // the super class chain created by @EqualsAndHashCode(callSuper = true) and is therefore
        // deliberately not asserted here.
    }

    @Test
    public void testToStringIsAvailableForDiagnostics() {
        assertNotNull(accessor.toString());
    }
}

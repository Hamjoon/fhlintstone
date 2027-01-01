package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers;
import static org.junit.Assert.*;

/**
 * Tests for {@link BaseAccessorR4}.
 *
 * <p>The FHIR model side is always exercised with genuine R4 objects built through their public
 * constructors/setters. The only test double is the {@link IAccessorCache} port, because the
 * library does not ship a concrete cache implementation - without one the wrapper cannot even be
 * constructed.</p>
 */
public class BaseAccessorR4Test {

    /** Test double for the cache port (no production implementation is available in scope). */
    private IAccessorCache cache;

    /** Value the cache hands back whenever the wrapper asks for a wrapped child. */
    private IPropertyAccessor propertyAccessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        propertyAccessor = Mockito.mock(IPropertyAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(propertyAccessor);
    }

    /** Builds a realistic R4 resource with exactly one populated element. */
    private static Patient patientWithName() {
        final Patient patient = new Patient();
        patient.addName().setFamily("Doe");
        return patient;
    }

    // ------------------------------------------------------------------ construction

    @Test
    public void testWrapperExposesTheDeclaredContracts() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, new Patient());

        assertTrue("wrapper must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("wrapper must be managed by the Accessor base class", accessor instanceof Accessor);
        assertNotNull("wrapper must always render something", accessor.toString());
    }

    // ------------------------------------------------------------------ toString()

    @Test
    public void testToStringDelegatesToTheWrappedBase() {
        final Patient patient = patientWithName();
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertThat(accessor.toString(), Matchers.equalTo(patient.toString()));
    }

    @Test
    public void testToStringOnBaseWithoutContent() {
        final Patient patient = new Patient();
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertNotNull(accessor.toString());
        assertThat(accessor.toString(), Matchers.equalTo(patient.toString()));
    }

    @Test(expected = NullPointerException.class)
    public void testToStringOnNullBaseThrowsNullPointerException() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, null);

        accessor.toString();
    }

    // ------------------------------------------------------------------ children()

    @Test
    public void testChildrenIsEmptyWhenTheBaseHasNoChildren() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, new Patient());

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull("children() must never return null", children);
        assertTrue("a fresh resource has no children", children.isEmpty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenMapsEveryBaseChildThroughTheCacheInOrder() {
        final Patient patient = new Patient();
        patient.addName().setFamily("Doe");
        patient.addName().setFamily("Smith");

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        final List<Base> baseChildren = patient.children();
        assertEquals("one wrapper per model child", baseChildren.size(), children.size());
        assertEquals(2, children.size());

        final ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(captor.capture(), Mockito.eq(IPropertyAccessor.class));

        assertEquals("first model child must be resolved first",
                baseChildren.get(0), captor.getAllValues().get(0));
        assertEquals("second model child must be resolved second",
                baseChildren.get(1), captor.getAllValues().get(1));

        for (final IPropertyAccessor child : children) {
            assertSame("every child must be the accessor supplied by the cache", propertyAccessor, child);
        }
    }

    @Test
    public void testChildrenIsRepeatable() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patientWithName());

        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();

        assertEquals(first, second);
        assertFalse(first.isEmpty());
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenResultIsImmutable() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patientWithName());

        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertFalse(children.isEmpty());

        try {
            children.add(propertyAccessor);
            fail("children() must return an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected - the contract is an ImmutableList
        }
    }

    @Test
    public void testChildrenPropagatesFailuresRaisedByTheCache() {
        Mockito.reset(cache);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenThrow(new IllegalStateException("no accessor registered"));

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patientWithName());

        try {
            accessor.children();
            fail("a failing cache must not be swallowed by children()");
        } catch (final IllegalStateException expected) {
            assertEquals("no accessor registered", expected.getMessage());
        }
    }

    // -------------------------------------------------------- getChildByName(String)

    @Test
    public void testGetChildByNameReturnsWrappedAccessorForExistingChild() {
        final Patient patient = patientWithName();
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        final Optional<IPropertyAccessor> child = accessor.getChildByName("name");

        assertTrue("an existing element must be reported", child.isPresent());
        assertSame(propertyAccessor, child.get());
        Mockito.verify(cache)
                .getAccessor(Mockito.same(patient.getName().get(0)), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalForUnknownName() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patientWithName());

        final Optional<IPropertyAccessor> child = accessor.getChildByName("this-element-does-not-exist");

        assertFalse(child.isPresent());
        assertEquals(Optional.empty(), child);
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalWhenTheBaseHasNoChildren() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, new Patient());

        assertFalse(accessor.getChildByName("name").isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameReturnsTheFirstOccurrenceOfARepeatedElement() {
        final Patient patient = new Patient();
        patient.addName().setFamily("Doe");
        patient.addName().setFamily("Smith");

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        final Optional<IPropertyAccessor> child = accessor.getChildByName("name");

        assertTrue(child.isPresent());
        assertSame(propertyAccessor, child.get());
        Mockito.verify(cache)
                .getAccessor(Mockito.same(patient.getName().get(0)), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNamePropagatesFailuresRaisedByTheCache() {
        Mockito.reset(cache);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenThrow(new IllegalStateException("cannot build accessor"));

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patientWithName());

        try {
            accessor.getChildByName("name");
            fail("a failing cache must not be swallowed by getChildByName()");
        } catch (final IllegalStateException expected) {
            assertEquals("cannot build accessor", expected.getMessage());
        }
    }
}

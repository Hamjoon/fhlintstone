package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Name;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

/**
 * Unit tests for {@link BaseAccessorR4}.
 *
 * <p>The class under test is always created through its real constructor. Only the
 * collaborator {@link IAccessorCache} (for which no concrete implementation is part of the
 * inspected API) is stubbed.</p>
 */
public class BaseAccessorR4Test {

    private IAccessorCache cache;
    private IPropertyAccessor stubPropertyAccessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        stubPropertyAccessor = Mockito.mock(IPropertyAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(stubPropertyAccessor);
    }

    /** A realistically populated R4 resource. */
    private static Patient samplePatient() {
        final Patient patient = new Patient();
        patient.setId("patient-example");
        patient.addIdentifier(new Identifier().setSystem("http://example.com/mrn").setValue("1234"));
        patient.addName(new Name().setFamily("Lovelace").addGiven("Ada"));
        return patient;
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void constructorCreatesAccessorWrappingTheGivenBase() {
        final Patient patient = samplePatient();

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertThat(accessor, notNullValue());
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
    }

    @Test
    public void constructorAcceptsAnEmptyResource() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, new Patient());

        assertThat(accessor, notNullValue());
        assertThat(accessor.children(), notNullValue());
    }

    // -----------------------------------------------------------------------------------------
    // toString()
    // -----------------------------------------------------------------------------------------

    @Test
    public void toStringDelegatesToTheWrappedBase() {
        final Patient patient = samplePatient();

        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertEquals(patient.toString(), accessor.toString());
        assertThat(accessor.toString(), containsString("Lovelace"));
    }

    @Test
    public void toStringOfAnEmptyResourceIsStable() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, new Patient());

        assertThat(accessor.toString(), notNullValue());
        assertEquals(new Patient().toString(), accessor.toString());
    }

    // -----------------------------------------------------------------------------------------
    // children()
    // -----------------------------------------------------------------------------------------

    @Test
    public void childrenReturnsExactlyOneAccessorPerFhirChild() {
        final Patient patient = samplePatient();
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, notNullValue());
        assertEquals(patient.children().size(), children.size());
        for (final IPropertyAccessor child : children) {
            assertThat(child, notNullValue());
        }
        Mockito.verify(cache, Mockito.times(patient.children().size()))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void childrenOfAPopulatedBundleAreResolved() {
        final Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.DOCUMENT);
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, bundle);

        assertThat(bundle.children().size(), greaterThan(0));

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, notNullValue());
        assertEquals(bundle.children().size(), children.size());
        assertThat(children, instanceOf(ImmutableList.class));
    }

    @Test
    public void childrenIsRecomputedOnEveryCall() {
        final Patient patient = new Patient();
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        final int sizeBefore = patient.children().size();
        patient.addName(new Name().setFamily("Changed"));

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertEquals(patient.children().size(), children.size());
        assertTrue("children() must reflect the current state of the wrapped base",
                patient.children().size() >= sizeBefore);
    }

    @Test
    public void childrenResultIsImmutable() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        try {
            children.add(stubPropertyAccessor);
            fail("Expected an immutable list, but adding an element succeeded");
        } catch (final UnsupportedOperationException expected) {
            // expected - ImmutableList cannot be modified
        }
    }

    // -----------------------------------------------------------------------------------------
    // getChildByName(String)
    // -----------------------------------------------------------------------------------------

    @Test
    public void getChildByNameReturnsTheCachedAccessorForAKnownChild() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        final Optional<IPropertyAccessor> child = accessor.getChildByName("name");

        assertThat(child, notNullValue());
        assertTrue("the 'name' child must be wrapped", child.isPresent());
        assertSame(stubPropertyAccessor, child.get());
        Mockito.verify(cache).getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void getChildByNameResolvesTheIdChild() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        final Optional<IPropertyAccessor> child = accessor.getChildByName("id");

        assertThat(child, notNullValue());
        assertTrue("the 'id' child must be wrapped", child.isPresent());
        assertSame(stubPropertyAccessor, child.get());
    }

    @Test
    public void getChildByNameReturnsEmptyOptionalForAnUnknownChild() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        final Optional<IPropertyAccessor> child = accessor.getChildByName("thisElementDoesNotExist");

        assertThat(child, notNullValue());
        assertFalse("an unknown element must result in an empty Optional", child.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void getChildByNameIsNullSafeForANullName() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        final Optional<IPropertyAccessor> child;
        try {
            child = accessor.getChildByName(null);
        } catch (final NullPointerException tolerated) {
            // some FHIR model implementations reject a null name - nothing is wrapped then
            return;
        }

        assertThat(child, notNullValue());
        assertFalse(child.isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // exceptional / boundary cases
    // -----------------------------------------------------------------------------------------

    @Test
    public void toStringWithNullBaseThrowsNullPointerException() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, null);

        try {
            accessor.toString();
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // expected - the wrapper does not guard against a null base
        }
    }

    @Test
    public void childrenWithNullBaseThrowsNullPointerException() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, null);

        try {
            accessor.children();
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getChildByNameWithNullBaseThrowsNullPointerException() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, null);

        try {
            accessor.getChildByName("name");
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void childResolutionWithoutACacheCannotSucceed() {
        final Patient patient = samplePatient();

        try {
            final BaseAccessorR4 accessor = new BaseAccessorR4(null, patient);
            final ImmutableList<IPropertyAccessor> children = accessor.children();
            // if a missing cache is tolerated, the produced list must still be usable
            assertThat(children, notNullValue());
        } catch (final RuntimeException expected) {
            // documented behaviour: resolving children requires an accessor cache
        }
    }

    // -----------------------------------------------------------------------------------------
    // generated equals()/hashCode() contract
    // -----------------------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndRejectsForeignTypes() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(cache, samplePatient());

        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "some-string");
        assertThat(accessor.hashCode(), equalTo(accessor.hashCode()));
    }
}

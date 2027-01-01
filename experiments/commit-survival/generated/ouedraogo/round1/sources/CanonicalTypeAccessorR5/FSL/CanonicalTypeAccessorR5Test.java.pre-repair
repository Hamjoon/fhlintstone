package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link CanonicalTypeAccessorR5}.
 */
public class CanonicalTypeAccessorR5Test {

    /**
     * Helper: builds an accessor around the given {@link CanonicalType}, re-using the
     * very same cache instance so that comparisons stay deterministic.
     */
    private static CanonicalTypeAccessorR5 accessorFor(final IAccessorCache cache,
                                                       final CanonicalType canonicalType) {
        return new CanonicalTypeAccessorR5(cache, canonicalType);
    }

    private static IAccessorCache newCache() {
        return mock(IAccessorCache.class);
    }

    @Test
    public void testConstructorCreatesAccessor() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("Structure/Patient");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        assertNotNull(accessor);
    }

    @Test
    public void testImplementsExpectedTypes() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("Structure/Patient");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        assertThat(accessor, instanceOf(CanonicalTypeAccessorR5.class));
        assertThat(accessor, instanceOf(ICanonicalTypeAccessor.class));
        assertThat(accessor, instanceOf(IUriTypeAccessor.class));
        assertThat(accessor, instanceOf(IPrimitiveTypeAccessor.class));
        assertThat(accessor, instanceOf(ITypeAccessor.class));
        assertThat(accessor, instanceOf(UriTypeAccessorR5.class));
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
        assertThat(accessor, instanceOf(ElementAccessorR5.class));
        assertThat(accessor, instanceOf(BaseAccessorR5.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void testGetValueReturnsValueIfPresent() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("Structure/Patient");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        Optional<String> value = accessor.getValue();

        assertThat(value, is(notNullValue()));
        assertTrue(value.isPresent());
        assertEquals("Structure/Patient", value.get());
    }

    @Test
    public void testGetValueKeepsValueUnchanged() {
        String uri = "http://example.org/fhir/StructureDefinition/some-profile";
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(uri);

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        assertThat(accessor.getValue().get(), is(uri));
    }

    @Test
    public void testGetValueIsEmptyForFreshCanonicalType() {
        CanonicalType canonicalType = new CanonicalType();

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        Optional<String> value = accessor.getValue();
        assertThat(value, is(notNullValue()));
        assertThat(value.isPresent(), is(false));
        assertThat(value, is(Optional.empty()));
    }

    @Test
    public void testGetValueReflectsChangesOfWrappedCanonicalType() {
        IAccessorCache cache = newCache();
        CanonicalType canonicalType = new CanonicalType();
        CanonicalTypeAccessorR5 accessor = accessorFor(cache, canonicalType);

        // no value yet
        assertThat(accessor.getValue(), is(Optional.empty()));

        // value gets set afterwards -> accessor delegates to the wrapped type
        canonicalType.setValue("ValueSet/my-value-set");
        assertThat(accessor.getValue(), is(Optional.of("ValueSet/my-value-set")));

        // changing the value again is reflected as well
        canonicalType.setValue("http://example.org/fhir/ValueSet/other");
        assertThat(accessor.getValue(), is(Optional.of("http://example.org/fhir/ValueSet/other")));
    }

    @Test
    public void testGetValueRepeatedCallsAreStable() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("PlanDefinition/xyz");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertThat(first, is(second));
        assertEquals(first, second);
        assertEquals(first.get(), second.get());
    }

    @Test
    public void testDifferentWrappedTypesProduceIndependentValues() {
        IAccessorCache cache = newCache();

        CanonicalType firstType = new CanonicalType();
        firstType.setValue("Structure/First");
        CanonicalType secondType = new CanonicalType();
        secondType.setValue("Structure/Second");

        CanonicalTypeAccessorR5 firstAccessor = accessorFor(cache, firstType);
        CanonicalTypeAccessorR5 secondAccessor = accessorFor(cache, secondType);

        assertNotEquals(firstAccessor, secondAccessor);
        assertEquals("Structure/First", firstAccessor.getValue().get());
        assertEquals("Structure/Second", secondAccessor.getValue().get());
    }

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("Structure/Patient");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "Structure/Patient");
    }

    @Test
    public void testWrappedInstanceIsTheGivenCanonicalType() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("CapabilityStatement/caps");

        CanonicalTypeAccessorR5 accessor = accessorFor(newCache(), canonicalType);

        // the accessor reports exactly the value of the very instance handed over
        assertThat(accessor.getValue().get(), is(sameInstance(canonicalType.getValue())));
    }
}

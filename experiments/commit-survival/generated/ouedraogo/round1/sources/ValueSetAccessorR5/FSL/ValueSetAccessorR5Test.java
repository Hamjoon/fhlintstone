package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests for {@link ValueSetAccessorR5}.
 */
public class ValueSetAccessorR5Test {

    private static final String NAME = "My ValueSet";
    private static final String URL = "http://example.org/fhir/ValueSet/my-valueset";
    private static final String DESCRIPTION = "Some description of the value set";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IAccessorCache newCache() {
        // IAccessorCache is the only collaborator needed by the constructor.
        return Mockito.mock(IAccessorCache.class);
    }

    private static ValueSet newEmptyValueSet() {
        return new ValueSet();
    }

    private static ValueSet newValueSetWithValueSetMetadata() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);
        return valueSet;
    }

    private static ValueSetAccessorR5 newAccessor(final ValueSet valueSet) {
        return new ValueSetAccessorR5(newCache(), valueSet);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIsPresentIfValueSetNameIsSet() {
        final ValueSet valueSet = newValueSetWithValueSetMetadata();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        final Optional<String> result = accessor.getName();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(NAME, result.get());
    }

    @Test
    public void testGetNameIsEmptyIfValueSetNameIsNotSet() {
        final ValueSetAccessorR5 accessor = newAccessor(newEmptyValueSet());

        final Optional<String> result = accessor.getName();

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetNameReflectsLaterChangesOfWrappedValueSet() {
        final ValueSet valueSet = newEmptyValueSet();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        assertFalse(accessor.getName().isPresent());

        valueSet.setName(NAME);

        assertTrue(accessor.getName().isPresent());
        assertEquals(NAME, accessor.getName().get());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIsPresentIfValueSetUrlIsSet() {
        final ValueSet valueSet = newValueSetWithValueSetMetadata();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        final Optional<String> result = accessor.getUrl();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(URL, result.get());
    }

    @Test
    public void testGetUrlIsEmptyIfValueSetUrlIsNotSet() {
        final ValueSetAccessorR5 accessor = newAccessor(newEmptyValueSet());

        final Optional<String> result = accessor.getUrl();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetUrlReflectsLaterChangesOfWrappedValueSet() {
        final ValueSet valueSet = newEmptyValueSet();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        assertFalse(accessor.getUrl().isPresent());

        valueSet.setUrl(URL);

        assertTrue(accessor.getUrl().isPresent());
        assertEquals(URL, accessor.getUrl().get());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIsPresentIfValueSetDescriptionIsSet() {
        final ValueSet valueSet = newValueSetWithValueSetMetadata();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        final Optional<String> result = accessor.getDescription();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(DESCRIPTION, result.get());
    }

    @Test
    public void testGetDescriptionIsEmptyIfValueSetDescriptionIsNotSet() {
        final ValueSetAccessorR5 accessor = newAccessor(newEmptyValueSet());

        final Optional<String> result = accessor.getDescription();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDescriptionReflectsLaterChangesOfWrappedValueSet() {
        final ValueSet valueSet = newEmptyValueSet();
        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        assertFalse(accessor.getDescription().isPresent());

        valueSet.setDescription(DESCRIPTION);

        assertTrue(accessor.getDescription().isPresent());
        assertEquals(DESCRIPTION, accessor.getDescription().get());
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeIsEmptyIfNoComposeIsSet() {
        final ValueSetAccessorR5 accessor = newAccessor(newEmptyValueSet());

        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetComposeIsPresentAndDelegatesToCacheIfComposeIsSet() {
        final ValueSet valueSet = newEmptyValueSet();
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);

        final IAccessorCache cache = newCache();
        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.doReturn(composeAccessor).when(cache)
                .getAccessor(Mockito.any(ValueSet.Compose.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));

        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());
        Mockito.verify(cache)
                .getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetComposeReflectsLaterChangesOfWrappedValueSet() {
        final ValueSet valueSet = newEmptyValueSet();
        final IAccessorCache cache = newCache();
        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.doReturn(composeAccessor).when(cache)
                .getAccessor(Mockito.any(ValueSet.Compose.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));

        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);
        assertFalse(accessor.getCompose().isPresent());

        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);

        assertTrue(accessor.getCompose().isPresent());
        assertSame(composeAccessor, accessor.getCompose().get());
    }

    // ------------------------------------------------------------------
    // combined behaviour / general contract
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsOnFullyPopulatedValueSet() {
        final ValueSet valueSet = newValueSetWithValueSetMetadata();
        valueSet.setCompose(new ValueSet.Compose());

        final IAccessorCache cache = newCache();
        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.doReturn(composeAccessor).when(cache)
                .getAccessor(Mockito.any(ValueSet.Compose.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));

        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(composeAccessor), accessor.getCompose());

        // repeated calls are stable
        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(composeAccessor), accessor.getCompose());
    }

    @Test
    public void testAllAccessorsAreEmptyForBareValueSet() {
        final ValueSetAccessorR5 accessor = newAccessor(newEmptyValueSet());

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getCompose());
    }

    @Test
    public void testAccessorIsInstanceOfExpectedTypes() {
        final ValueSetAccessorR5 accessor = newAccessor(newValueSetWithValueSetMetadata());

        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR5);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        final ValueSetAccessorR5 accessor = newAccessor(newValueSetWithValueSetMetadata());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertEquals(accessor.hashCode(), accessor.hashCode());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testConstructorKeepsWorkingWithNullFreeMinimalModel() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("");
        valueSet.setUrl("");
        valueSet.setDescription("");

        final ValueSetAccessorR5 accessor = newAccessor(valueSet);

        assertEquals(Optional.of(""), accessor.getName());
        assertEquals(Optional.of(""), accessor.getUrl());
        assertEquals(Optional.of(""), accessor.getDescription());
        assertFalse(accessor.getCompose().isPresent());
    }
}

/*
 * Tests for de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link StructureDefinitionAccessorR5}.
 *
 * <p>The model objects ({@link StructureDefinition}, {@link Extension}) are created as real
 * HAPI FHIR R5 objects, because the accessors simply delegate to the model's own
 * {@code hasX()} / {@code getX()} logic. The only test double is {@link IAccessorCache},
 * for which the library exposes no concrete implementation.</p>
 */
public class StructureDefinitionAccessorR5Test {

    private static final String URL_PREFIX = "http://example.com/fhir/StructureDefinition/";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // constructor / wiring
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsGivenStructureDefinitionAndKeepsInheritedBehaviour() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("structuredefinition-patient-profile");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertNotNull("the constructor must produce a usable accessor", accessor);
        assertTrue("the accessor must expose the R5 StructureDefinition contract",
                accessor instanceof IStructureDefinitionAccessor);
        assertEquals("the wrapped resource must stay reachable via the inherited API",
                Optional.of("structuredefinition-patient-profile"), accessor.getId());
    }

    @Test
    public void testConstructorDoesNotReplaceTheWrappedStructureDefinition() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("sd-1");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        // a second accessor over the very same model object sees the very same state
        StructureDefinitionAccessorR5 second =
                new StructureDefinitionAccessorR5(cache, structureDefinition);
        assertEquals(accessor.getUrl(), second.getUrl());
        assertEquals(accessor.getExtensions(), second.getExtensions());
    }

    // ------------------------------------------------------------------
    // baseline / edge cases for all optional elements
    // ------------------------------------------------------------------

    @Test
    public void testAllOptionalElementsAreEmptyOnABareStructureDefinition() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
        assertFalse("snapshot must be absent", accessor.getSnapshot().isPresent());
        assertFalse("differential must be absent", accessor.getDifferential().isPresent());
        assertTrue("no extensions expected", accessor.getExtensions().isEmpty());
        assertTrue("no modifier extensions expected", accessor.getModifierExtensions().isEmpty());
    }

    @Test
    public void testAllOptionalStringElementsAreEmptyWhenSetToEmptyStrings() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("");
        structureDefinition.setUrl("");
        structureDefinition.setDescription("");
        structureDefinition.setType("");
        structureDefinition.setBaseDefinition("");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals("an empty name is 'not present', not an empty Optional value",
                Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsValueWhenNameIsSet() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("Patient Profile");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.of("Patient Profile"), accessor.getName());
    }

    @Test
    public void testGetNameIsAbsentWhenNameIsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(URL_PREFIX + "patient-profile");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertFalse(accessor.getName().isPresent());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsValueWhenUrlIsSet() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/patient-profile");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/patient-profile"),
                accessor.getUrl());
    }

    @Test
    public void testGetUrlIsAbsentWhenUrlIsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("Patient Profile");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsValueWhenDescriptionIsSet() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription("A profile on Patient for ambulatory care.");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.of("A profile on Patient for ambulatory care."),
                accessor.getDescription());
    }

    @Test
    public void testGetDescriptionIsAbsentWhenDescriptionIsMissing() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertFalse(accessor.getDescription().isPresent());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsValueWhenTypeIsSet() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setType("Patient");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.of("Patient"), accessor.getType());
    }

    @Test
    public void testGetTypeIsAbsentWhenTypeIsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setType("");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertFalse(accessor.getType().isPresent());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionReturnsValueWhenBaseDefinitionIsSet() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Resource");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/Resource"),
                accessor.getBaseDefinition());
    }

    @Test
    public void testGetBaseDefinitionIsAbsentWhenBaseDefinitionIsMissing() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotIsAbsentWhenSnapshotIsMissing() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetSnapshotReturnsCachedAccessorForTheSnapshotComponent() {
        StructureDefinition structureDefinition = new StructureDefinition();
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        assertTrue("a set snapshot must be wrapped", result.isPresent());
        assertSame("the cached accessor of the snapshot component must be returned",
                expected, result.get());
        Mockito.verify(cache).getAccessor(snapshot,
                IStructureDefinitionSnapshotComponentAccessor.class);
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialIsAbsentWhenDifferentialIsMissing() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertFalse(accessor.getDifferential().isPresent());
    }

    @Test
    public void testGetDifferentialReturnsCachedAccessorForTheDifferentialComponent() {
        StructureDefinition structureDefinition = new StructureDefinition();
        StructureDefinition.StructureDefinitionDifferentialComponent differential =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        structureDefinition.setDifferential(differential);

        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(differential),
                Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result =
                accessor.getDifferential();
        assertTrue("a set differential must be wrapped", result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(differential,
                IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testSnapshotAndDifferentialAreWrappedIndependently() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        structureDefinition.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());

        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(differentialAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertSame(snapshotAccessor, accessor.getSnapshot().orElse(null));
        assertSame(differentialAccessor, accessor.getDifferential().orElse(null));
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsIsEmptyWhenNoExtensionsAreDefined() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull("an empty, but never null, list must be returned", extensions);
        assertTrue(extensions.isEmpty());
    }

    @Test
    public void testGetExtensionsMapsEveryComponentInOriginalOrder() {
        Extension first = new Extension();
        first.setUrl(URL_PREFIX + "first");
        Extension second = new Extension();
        second.setUrl(URL_PREFIX + "second");
        Extension third = new Extension();
        third.setUrl(URL_PREFIX + "third");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(first);
        structureDefinition.addExtension(second);
        structureDefinition.addExtension(third);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor thirdAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(third), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(thirdAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(ImmutableList.of(firstAccessor, secondAccessor, thirdAccessor),
                accessor.getExtensions());
        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(third, IExtensionAccessor.class);
    }

    @Test
    public void testGetExtensionsResultIsImmutable() {
        Extension extension = new Extension();
        extension.setUrl(URL_PREFIX + "extension");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(extension);

        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(extension), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(extensionAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(1, extensions.size());
        try {
            extensions.add(extensionAccessor);
            fail("the returned list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // expected - the accessor must hand out an immutable list
        }
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsIsEmptyWhenNoModifierExtensionsAreDefined() {
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensionsMapsEveryComponentInOriginalOrder() {
        Extension first = new Extension();
        first.setUrl(URL_PREFIX + "modifier-first");
        Extension second = new Extension();
        second.setUrl(URL_PREFIX + "modifier-second");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addModifierExtension(first);
        structureDefinition.addModifierExtension(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(secondAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(ImmutableList.of(firstAccessor, secondAccessor),
                accessor.getModifierExtensions());
        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetModifierExtensionsResultIsImmutable() {
        Extension modifier = new Extension();
        modifier.setUrl(URL_PREFIX + "modifier");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addModifierExtension(modifier);

        IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(modifier), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(modifierAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        try {
            accessor.getModifierExtensions().add(modifierAccessor);
            fail("the returned list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testPlainAndModifierExtensionsAreBothMappedToExtensionAccessors() {
        Extension plain = new Extension();
        plain.setUrl(URL_PREFIX + "plain");
        Extension modifier = new Extension();
        modifier.setUrl(URL_PREFIX + "modifier");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(plain);
        structureDefinition.addModifierExtension(modifier);

        IExtensionAccessor plainAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(plain), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(plainAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(modifier), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(modifierAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertThat(accessor.getExtensions(), Matchers.hasItem(plainAccessor));
        assertThat(accessor.getModifierExtensions(), Matchers.hasItem(modifierAccessor));
        Mockito.verify(cache, Mockito.atLeastOnce())
                .getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class));
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() generated with @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeAreConsistentForTheWrappedResource() {
        StructureDefinition first = new StructureDefinition();
        first.setId("sd-1");
        StructureDefinition second = new StructureDefinition();
        second.setId("sd-2");

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, first);

        assertEquals("equals must be reflexive", accessor, accessor);
        assertEquals("hashCode must be stable", accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
        assertNotEquals("accessors wrapping different resources must not be equal",
                accessor, new StructureDefinitionAccessorR5(cache, second));
    }
}


package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionAccessorR4}.
 */
public class StructureDefinitionAccessorR4Test {

    private IAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        structureDefinition = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameWithoutName() {
        assertFalse(structureDefinition.hasName());
        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void testGetNameWithEmptyName() {
        structureDefinition.setName("");
        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void testGetNameWithName() {
        structureDefinition.setName("My Structure Definition");
        assertTrue(accessor.getName().isPresent());
        assertEquals(Optional.of("My Structure Definition"), accessor.getName());
        // repeated calls are stable
        assertEquals(accessor.getName(), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlWithoutUrl() {
        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void testGetUrlWithEmptyUrl() {
        structureDefinition.setUrl("");
        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void testGetUrlWithUrl() {
        structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/my-resource");
        assertEquals(
                Optional.of("http://example.org/fhir/StructureDefinition/my-resource"),
                accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionWithoutDescription() {
        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionWithDescription() {
        structureDefinition.setDescription("A short description.");
        assertEquals(Optional.of("A short description."), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeWithoutType() {
        assertFalse(accessor.getType().isPresent());
        assertEquals(Optional.empty(), accessor.getType());
    }

    @Test
    public void testGetTypeWithType() {
        structureDefinition.setType("complex-type");
        assertEquals(Optional.of("complex-type"), accessor.getType());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionWithoutBaseDefinition() {
        assertFalse(accessor.getBaseDefinition().isPresent());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    @Test
    public void testGetBaseDefinitionWithBaseDefinition() {
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        assertEquals(
                Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotWithoutSnapshot() {
        assertFalse(structureDefinition.hasSnapshot());
        assertFalse(accessor.getSnapshot().isPresent());
        assertEquals(Optional.empty(), accessor.getSnapshot());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetSnapshotWithSnapshot() {
        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(
                        Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());
        assertTrue(structureDefinition.hasSnapshot());

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());

        Mockito.verify(cache).getAccessor(
                structureDefinition.getSnapshot(),
                IStructureDefinitionSnapshotComponentAccessor.class);
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialWithoutDifferential() {
        assertFalse(structureDefinition.hasDifferential());
        assertFalse(accessor.getDifferential().isPresent());
        assertEquals(Optional.empty(), accessor.getDifferential());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetDifferentialWithDifferential() {
        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(
                        Mockito.any(),
                        Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(expected);

        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());
        assertTrue(structureDefinition.hasDifferential());

        Optional<IStructureDefinitionDifferentialComponentAccessor> result =
                accessor.getDifferential();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());

        Mockito.verify(cache).getAccessor(
                structureDefinition.getDifferential(),
                IStructureDefinitionDifferentialComponentAccessor.class);
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsWithoutExtensions() {
        assertThat(accessor.getExtensions(), Matchers.empty());
        assertNotNull(accessor.getExtensions());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetExtensionsWithExtensions() {
        IExtensionAccessor first = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor second = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(first, second);

        structureDefinition.addExtension();
        structureDefinition.addExtension();

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, Matchers.hasSize(2));
        assertThat(extensions, Matchers.contains(first, second));
    }

    @Test
    public void testGetExtensionsWithModifierExtensionsOnly() {
        IExtensionAccessor modifier = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(modifier);

        structureDefinition.addModifierExtension();

        // modifier extensions are not regular extensions
        assertThat(accessor.getExtensions(), Matchers.empty());
        assertThat(accessor.getModifierExtensions(), Matchers.contains(modifier));
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsWithoutModifierExtensions() {
        assertThat(accessor.getModifierExtensions(), Matchers.empty());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetModifierExtensionsWithModifierExtensions() {
        IExtensionAccessor first = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor second = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(first, second);

        structureDefinition.addModifierExtension();
        structureDefinition.addModifierExtension();

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();
        assertThat(modifierExtensions, Matchers.hasSize(2));
        assertThat(modifierExtensions, Matchers.contains(first, second));
    }

    // ------------------------------------------------------------------
    // combined / misc
    // ------------------------------------------------------------------

    @Test
    public void testFullyPopulatedStructureDefinition() {
        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(extensionAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.any(),
                        Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(differentialAccessor);

        structureDefinition.setId("my-id");
        structureDefinition.setName("Fully Populated");
        structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/full");
        structureDefinition.setDescription("Everything set.");
        structureDefinition.setType("logical");
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());
        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());
        structureDefinition.addExtension();
        structureDefinition.addModifierExtension();

        assertEquals(Optional.of("Fully Populated"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/StructureDefinition/full"), accessor.getUrl());
        assertEquals(Optional.of("Everything set."), accessor.getDescription());
        assertEquals(Optional.of("logical"), accessor.getType());
        assertEquals(
                Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                accessor.getBaseDefinition());
        assertEquals(Optional.of(snapshotAccessor), accessor.getSnapshot());
        assertEquals(Optional.of(differentialAccessor), accessor.getDifferential());
        assertThat(accessor.getExtensions(), Matchers.contains(extensionAccessor));
        assertThat(accessor.getModifierExtensions(), Matchers.contains(extensionAccessor));
    }

    @Test
    public void testTwoAccessorsWrapDifferentStructureDefinitions() {
        StructureDefinition other = new StructureDefinition();
        other.setName("Other");

        StructureDefinitionAccessorR4 otherAccessor = new StructureDefinitionAccessorR4(cache, other);

        assertNotSame(accessor, otherAccessor);
        assertEquals(Optional.of("Other"), otherAccessor.getName());
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testIsAnInstanceofAllSuperTypes() {
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
    }
}


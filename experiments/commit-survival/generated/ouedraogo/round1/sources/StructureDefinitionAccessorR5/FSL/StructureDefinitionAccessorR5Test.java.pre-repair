
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

public class StructureDefinitionAccessorR5Test {

    private IAccessorCache cache;

    private StructureDefinition structureDefinition;

    private StructureDefinitionAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.structureDefinition = new StructureDefinition();
        this.accessor = new StructureDefinitionAccessorR5(this.cache, this.structureDefinition);
    }

    private static void assertEmpty(final Optional<?> optional) {
        assertFalse("expected empty Optional", optional.isPresent());
    }

    @Test
    public void testGetNameReturnsEmptyIfNameIsMissing() {
        assertEmpty(this.accessor.getName());

        this.structureDefinition.setName("");
        assertEmpty(this.accessor.getName());
    }

    @Test
    public void testGetNameReturnsNameIfPresent() {
        this.structureDefinition.setName("MyStructure");

        assertEquals(Optional.of("MyStructure"), this.accessor.getName());
    }

    @Test
    public void testGetUrlReturnsEmptyIfUrlIsMissing() {
        assertEmpty(this.accessor.getUrl());

        this.structureDefinition.setUrl("");
        assertEmpty(this.accessor.getUrl());
    }

    @Test
    public void testGetUrlReturnsUrlIfPresent() {
        this.structureDefinition.setName("MyStructure");
        this.structureDefinition.setUrl("http://example.org/StructureDefinition/my-structure");

        assertEquals(Optional.of("http://example.org/StructureDefinition/my-structure"), this.accessor.getUrl());
    }

    @Test
    public void testGetDescriptionReturnsEmptyIfDescriptionIsMissing() {
        assertEmpty(this.accessor.getDescription());

        this.structureDefinition.setDescription("");
        assertEmpty(this.accessor.getDescription());
    }

    @Test
    public void testGetDescriptionReturnsDescriptionIfPresent() {
        this.structureDefinition.setDescription("A short description of the structure.");

        assertEquals(Optional.of("A short description of the structure."), this.accessor.getDescription());
    }

    @Test
    public void testGetTypeReturnsEmptyIfTypeIsMissing() {
        assertEmpty(this.accessor.getType());

        this.structureDefinition.setType("");
        assertEmpty(this.accessor.getType());
    }

    @Test
    public void testGetTypeReturnsTypeIfPresent() {
        this.structureDefinition.setType("Patient");

        assertEquals(Optional.of("Patient"), this.accessor.getType());
    }

    @Test
    public void testGetBaseDefinitionReturnsEmptyIfBaseDefinitionIsMissing() {
        assertEmpty(this.accessor.getBaseDefinition());

        this.structureDefinition.setBaseDefinition("");
        assertEmpty(this.accessor.getBaseDefinition());
    }

    @Test
    public void testGetBaseDefinitionReturnsBaseDefinitionIfPresent() {
        this.structureDefinition.setBaseDefinition("http://fhir.hl7.org/StructureDefinition/DomainResource");

        assertEquals(Optional.of("http://fhir.hl7.org/StructureDefinition/DomainResource"),
                this.accessor.getBaseDefinition());
    }

    @Test
    public void testGetSnapshotReturnsEmptyIfSnapshotIsMissing() {
        assertEmpty(this.accessor.getSnapshot());
    }

    @Test
    public void testGetSnapshotReturnsAccessorFromCacheIfSnapshotIsPresent() {
        final StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        this.structureDefinition.setSnapshot(snapshot);

        final IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expected);

        assertEquals(Optional.of(expected), this.accessor.getSnapshot());
        Mockito.verify(this.cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void testGetDifferentialReturnsEmptyIfDifferentialIsMissing() {
        assertEmpty(this.accessor.getDifferential());
    }

    @Test
    public void testGetDifferentialReturnsAccessorFromCacheIfDifferentialIsPresent() {
        final StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        this.structureDefinition.setDifferential(differential);

        final IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expected);

        assertEquals(Optional.of(expected), this.accessor.getDifferential());
        Mockito.verify(this.cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testGetExtensionsReturnsEmptyListIfNoExtensions() {
        assertEquals(ImmutableList.of(), this.accessor.getExtensions());
    }

    @Test
    public void testGetExtensionsReturnsAccessorsInOrder() {
        final Extension first = new Extension();
        final Extension second = new Extension();
        this.structureDefinition.addExtension(first);
        this.structureDefinition.addExtension(second);

        final IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        final ImmutableList<IExtensionAccessor> result = this.accessor.getExtensions();

        assertEquals(2, result.size());
        assertEquals(firstAccessor, result.get(0));
        assertEquals(secondAccessor, result.get(1));
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), result);

        Mockito.verify(this.cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetModifierExtensionsReturnsEmptyListIfNoModifierExtensions() {
        assertEquals(ImmutableList.of(), this.accessor.getModifierExtensions());
    }

    @Test
    public void testGetModifierExtensionsReturnsAccessorsInOrder() {
        final Extension first = new Extension();
        final Extension second = new Extension();
        this.structureDefinition.addModifierExtension(first);
        this.structureDefinition.addModifierExtension(second);

        final IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        final ImmutableList<IExtensionAccessor> result = this.accessor.getModifierExtensions();

        assertEquals(2, result.size());
        assertEquals(firstAccessor, result.get(0));
        assertEquals(secondAccessor, result.get(1));
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), result);

        Mockito.verify(this.cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetExtensionsDoesNotReturnModifierExtensions() {
        final Extension modifierExtension = new Extension();
        this.structureDefinition.addModifierExtension(modifierExtension);

        assertEquals(ImmutableList.of(), this.accessor.getExtensions());
        assertEquals(1, this.accessor.getModifierExtensions().size());
    }

    @Test
    public void testGetModifierExtensionsDoesNotReturnExtensions() {
        final Extension extension = new Extension();
        this.structureDefinition.addExtension(extension);

        assertEquals(ImmutableList.of(), this.accessor.getModifierExtensions());
        assertEquals(1, this.accessor.getExtensions().size());
    }

    @Test
    public void testAccessorReflectsChangesOfWrappedStructureDefinition() {
        assertEmpty(this.accessor.getName());

        this.structureDefinition.setName("Later");

        assertEquals(Optional.of("Later"), this.accessor.getName());
    }

    @Test
    public void testAllValuesCombined() {
        this.structureDefinition.setName("Combined");
        this.structureDefinition.setUrl("http://example.org/StructureDefinition/combined");
        this.structureDefinition.setDescription("combined description");
        this.structureDefinition.setType("Composite");
        this.structureDefinition.setBaseDefinition("http://fhir.hl7.org/StructureDefinition/DomainResource");
        this.structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());
        this.structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());
        this.structureDefinition.addExtension(new Extension());

        assertEquals(Optional.of("Combined"), this.accessor.getName());
        assertEquals(Optional.of("http://example.org/StructureDefinition/combined"), this.accessor.getUrl());
        assertEquals(Optional.of("combined description"), this.accessor.getDescription());
        assertEquals(Optional.of("Composite"), this.accessor.getType());
        assertEquals(Optional.of("http://fhir.hl7.org/StructureDefinition/DomainResource"),
                this.accessor.getBaseDefinition());
        assertTrue(this.accessor.getSnapshot().isPresent());
        assertTrue(this.accessor.getDifferential().isPresent());
        assertEquals(1, this.accessor.getExtensions().size());
        assertEquals(ImmutableList.of(), this.accessor.getModifierExtensions());
    }

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertNotEquals(null, this.accessor);
    }
}


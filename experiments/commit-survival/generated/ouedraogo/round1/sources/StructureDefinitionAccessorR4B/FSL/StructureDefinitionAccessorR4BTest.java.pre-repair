package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StructureDefinitionAccessorR4B}.
 */
public class StructureDefinitionAccessorR4BTest {

    private IAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4B accessor;

    @Before
    public void setUp() {
        // the cache is a pure collaborator of the accessor, so a stub is used here
        cache = Mockito.mock(IAccessorCache.class);
        structureDefinition = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
    }

    @Test
    public void testImplementsInterface() {
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
        assertNotNull(accessor);
    }

    @Test
    public void testGetName_emptyIfNotSet() {
        Optional<String> name = accessor.getName();
        assertNotNull(name);
        assertFalse(name.isPresent());
    }

    @Test
    public void testGetName_ifSet() {
        structureDefinition.setName("Patient");

        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals("Patient", name.get());
        assertEquals(Optional.of("Patient"), name);
    }

    @Test
    public void testGetUrl_emptyIfNotSet() {
        Optional<String> url = accessor.getUrl();
        assertNotNull(url);
        assertFalse(url.isPresent());
    }

    @Test
    public void testGetUrl_ifSet() {
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/patient");

        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/patient", url.get());
    }

    @Test
    public void testGetDescription_emptyIfNotSet() {
        Optional<String> description = accessor.getDescription();
        assertNotNull(description);
        assertFalse(description.isPresent());
    }

    @Test
    public void testGetDescription_ifSet() {
        structureDefinition.setDescription("The patient entity");

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals("The patient entity", description.get());
    }

    @Test
    public void testGetType_emptyIfNotSet() {
        Optional<String> type = accessor.getType();
        assertNotNull(type);
        assertFalse(type.isPresent());
    }

    @Test
    public void testGetType_ifSet() {
        structureDefinition.setType("complex-type");

        Optional<String> type = accessor.getType();

        assertTrue(type.isPresent());
        assertEquals("complex-type", type.get());
    }

    @Test
    public void testGetBaseDefinition_emptyIfNotSet() {
        Optional<String> baseDefinition = accessor.getBaseDefinition();
        assertNotNull(baseDefinition);
        assertFalse(baseDefinition.isPresent());
    }

    @Test
    public void testGetBaseDefinition_ifSet() {
        structureDefinition.setBaseDefinition("DomainResource");

        Optional<String> baseDefinition = accessor.getBaseDefinition();

        assertTrue(baseDefinition.isPresent());
        assertEquals("DomainResource", baseDefinition.get());
    }

    @Test
    public void testGetSnapshot_emptyIfNotSet() {
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();
        assertNotNull(snapshot);
        assertFalse(snapshot.isPresent());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetSnapshot_ifSet() {
        StructureDefinition.SnapshotComponent snapshotComponent = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshotComponent);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.doReturn(expected).when(cache)
                .getAccessor(Mockito.same((Object) snapshotComponent),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        assertTrue(snapshot.isPresent());
        assertSame(expected, snapshot.get());
        Mockito.verify(cache)
                .getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void testGetDifferential_emptyIfNotSet() {
        Optional<IStructureDefinitionDifferentialComponentAccessor> differential = accessor.getDifferential();
        assertNotNull(differential);
        assertFalse(differential.isPresent());
    }

    @Test
    public void testGetDifferential_ifSet() {
        StructureDefinition.DifferentialComponent differentialComponent =
                new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(differentialComponent);

        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.doReturn(expected).when(cache)
                .getAccessor(Mockito.same((Object) differentialComponent),
                        Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));

        Optional<IStructureDefinitionDifferentialComponentAccessor> differential = accessor.getDifferential();

        assertTrue(differential.isPresent());
        assertSame(expected, differential.get());
        Mockito.verify(cache)
                .getAccessor(differentialComponent, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testGetExtensions_noExtensions() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertTrue(extensions.isEmpty());
        assertThat(extensions, Matchers.<IExtensionAccessor>empty());
    }

    @Test
    public void testGetExtensions_singleExtension() {
        Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition#extension");
        structureDefinition.addExtension(extension);

        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.doReturn(extensionAccessor).when(cache)
                .getAccessor(Mockito.same((Object) extension), Mockito.eq(IExtensionAccessor.class));

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(1, extensions.size());
        assertThat(extensions, Matchers.contains(extensionAccessor));
        Mockito.verify(cache).getAccessor(extension, IExtensionAccessor.class);
    }

    @Test
    public void testGetExtensions_multipleExtensionsInOrder() {
        Extension first = new Extension();
        first.setUrl("http://example.org/first");
        Extension second = new Extension();
        second.setUrl("http://example.org/second");
        structureDefinition.addExtension(first);
        structureDefinition.addExtension(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.doReturn(firstAccessor).when(cache).getAccessor(Mockito.same((Object) first),
                Mockito.eq(IExtensionAccessor.class));
        Mockito.doReturn(secondAccessor).when(cache).getAccessor(Mockito.same((Object) second),
                Mockito.eq(IExtensionAccessor.class));

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(2, extensions.size());
        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));
    }

    @Test
    public void testGetExtensions_returnsImmutableList() {
        Extension extension = new Extension();
        extension.setUrl("http://example.org/immutable");
        structureDefinition.addExtension(extension);

        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.doReturn(extensionAccessor).when(cache).getAccessor(Mockito.any(),
                Mockito.eq(IExtensionAccessor.class));

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        try {
            extensions.add(extensionAccessor);
            fail("expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
    }

    @Test
    public void testGetModifierExtensions_noModifierExtensions() {
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
        assertThat(modifierExtensions, Matchers.<IExtensionAccessor>empty());
    }

    @Test
    public void testAllProperties_emptyOnFreshStructureDefinition() {
        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getType().isPresent());
        assertFalse(accessor.getBaseDefinition().isPresent());
        assertFalse(accessor.getSnapshot().isPresent());
        assertFalse(accessor.getDifferential().isPresent());
        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }

    @Test
    public void testAllProperties_setOnStructureDefinition() {
        structureDefinition.setName("MyStructure");
        structureDefinition.setUrl("http://example.org/StructureDefinition/mymodule-mystucture");
        structureDefinition.setDescription("A description");
        structureDefinition.setType("complex-type");
        structureDefinition.setBaseDefinition("Element");

        assertEquals(Optional.of("MyStructure"), accessor.getName());
        assertEquals(Optional.of("http://example.org/StructureDefinition/mymodule-mystucture"), accessor.getUrl());
        assertEquals(Optional.of("A description"), accessor.getDescription());
        assertEquals(Optional.of("complex-type"), accessor.getType());
        assertEquals(Optional.of("Element"), accessor.getBaseDefinition());
    }
}

package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionAccessorR4}.
 *
 * <p>The accessor itself is always created through its real public constructor. Only the external
 * collaborator {@link IAccessorCache} and the component accessors it hands out (whose super
 * interfaces expose members outside the scope of these tests) are replaced by test doubles.</p>
 */
public class StructureDefinitionAccessorR4Test {

    private static final String NAME = "PatientDemographics";
    private static final String URL =
            "http://example.org/fhir/StructureDefinition/patient-demographics";
    private static final String DESCRIPTION = "Minimal demographic information about a patient.";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // fixtures and helpers
    // ------------------------------------------------------------------

    private static StructureDefinition fullyPopulated() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName(NAME);
        structureDefinition.setUrl(URL);
        structureDefinition.setDescription(DESCRIPTION);
        structureDefinition.setType(TYPE);
        structureDefinition.setBaseDefinition(BASE_DEFINITION);
        return structureDefinition;
    }

    private static Extension extension(String url) {
        Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    private StructureDefinitionAccessorR4 accessorFor(StructureDefinition structureDefinition) {
        return new StructureDefinitionAccessorR4(cache, structureDefinition);
    }

    /**
     * Makes the cache answer every request for {@code accessorType} with a test double.
     */
    private <T extends IAccessor> T stubComponentAccessor(Class<T> accessorType) {
        T componentAccessor = Mockito.mock(accessorType);
        Mockito.when(cache.<T>getAccessor(Mockito.any(), Mockito.eq(accessorType)))
                .thenReturn(componentAccessor);
        return componentAccessor;
    }

    // ------------------------------------------------------------------
    // constructor / general contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsGivenStructureDefinition() {
        StructureDefinition structureDefinition = fullyPopulated();

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(TYPE), accessor.getType());
    }

    @Test
    public void testConstructorAcceptsCompletelyEmptyStructureDefinition() {
        StructureDefinitionAccessorR4 accessor = accessorFor(new StructureDefinition());

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
        assertEquals(Optional.empty(), accessor.getSnapshot());
        assertEquals(Optional.empty(), accessor.getDifferential());
        assertThat(accessor.getExtensions(), empty());
        assertThat(accessor.getModifierExtensions(), empty());
    }

    @Test
    public void testAccessorIsPartOfItsDeclaredHierarchy() {
        StructureDefinitionAccessorR4 accessor = accessorFor(new StructureDefinition());

        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
    }

    @Test
    public void testAccessorIsUsableThroughItsInterface() {
        IStructureDefinitionAccessor accessor = accessorFor(fullyPopulated());

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsNameWhenPresent() {
        assertEquals(Optional.of(NAME), accessorFor(fullyPopulated()).getName());
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameIsMissing() {
        assertEquals(Optional.empty(), accessorFor(new StructureDefinition()).getName());
    }

    @Test
    public void testGetNameTreatsEmptyStringAsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("");

        assertEquals(Optional.empty(), accessorFor(structureDefinition).getName());
    }

    @Test
    public void testGetNameKeepsWhitespaceOnlyValue() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName(" ");

        assertEquals(Optional.of(" "), accessorFor(structureDefinition).getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsUrlWhenPresent() {
        assertEquals(Optional.of(URL), accessorFor(fullyPopulated()).getUrl());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlIsMissing() {
        assertEquals(Optional.empty(), accessorFor(new StructureDefinition()).getUrl());
    }

    @Test
    public void testGetUrlTreatsEmptyStringAsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("");

        assertEquals(Optional.empty(), accessorFor(structureDefinition).getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsDescriptionWhenPresent() {
        assertEquals(Optional.of(DESCRIPTION), accessorFor(fullyPopulated()).getDescription());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionIsMissing() {
        assertEquals(Optional.empty(), accessorFor(new StructureDefinition()).getDescription());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsTypeWhenPresent() {
        assertEquals(Optional.of(TYPE), accessorFor(fullyPopulated()).getType());
    }

    @Test
    public void testGetTypeReturnsEmptyWhenTypeIsMissing() {
        assertEquals(Optional.empty(), accessorFor(new StructureDefinition()).getType());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionReturnsValueWhenPresent() {
        assertEquals(Optional.of(BASE_DEFINITION),
                accessorFor(fullyPopulated()).getBaseDefinition());
    }

    @Test
    public void testGetBaseDefinitionReturnsEmptyWhenMissing() {
        assertEquals(Optional.empty(), accessorFor(new StructureDefinition()).getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotReturnsAccessorWhenSnapshotIsPresent() {
        IStructureDefinitionSnapshotComponentAccessor expected =
                stubComponentAccessor(IStructureDefinitionSnapshotComponentAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot =
                accessorFor(structureDefinition).getSnapshot();

        assertTrue(snapshot.isPresent());
        assertSame(expected, snapshot.get());
    }

    @Test
    public void testGetSnapshotRequestsSnapshotComponentFromCache() {
        stubComponentAccessor(IStructureDefinitionSnapshotComponentAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        StructureDefinition.SnapshotComponent snapshotComponent =
                new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshotComponent);

        assertTrue(accessorFor(structureDefinition).getSnapshot().isPresent());

        Mockito.verify(cache)
                .getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void testGetSnapshotReturnsEmptyWhenSnapshotIsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName(NAME);

        assertEquals(Optional.empty(), accessorFor(structureDefinition).getSnapshot());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetSnapshotPropagatesNullFromCacheAsNullPointerException() {
        // the cache is not stubbed -> it answers null -> Optional.of(null) blows up
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());

        try {
            accessorFor(structureDefinition).getSnapshot();
            fail("Expected a NullPointerException because Optional.of(...) rejects null");
        } catch (NullPointerException expected) {
            // documented current behaviour
        }
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialReturnsAccessorWhenDifferentialIsPresent() {
        IStructureDefinitionDifferentialComponentAccessor expected =
                stubComponentAccessor(IStructureDefinitionDifferentialComponentAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());

        Optional<IStructureDefinitionDifferentialComponentAccessor> differential =
                accessorFor(structureDefinition).getDifferential();

        assertTrue(differential.isPresent());
        assertSame(expected, differential.get());
    }

    @Test
    public void testGetDifferentialRequestsDifferentialComponentFromCache() {
        stubComponentAccessor(IStructureDefinitionDifferentialComponentAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        StructureDefinition.DifferentialComponent differentialComponent =
                new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(differentialComponent);

        assertTrue(accessorFor(structureDefinition).getDifferential().isPresent());

        Mockito.verify(cache)
                .getAccessor(differentialComponent,
                        IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testGetDifferentialReturnsEmptyWhenDifferentialIsMissing() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName(NAME);

        assertEquals(Optional.empty(), accessorFor(structureDefinition).getDifferential());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    public void testGetDifferentialPropagatesNullFromCacheAsNullPointerException() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());

        try {
            accessorFor(structureDefinition).getDifferential();
            fail("Expected a NullPointerException because Optional.of(...) rejects null");
        } catch (NullPointerException expected) {
            // documented current behaviour
        }
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsMapsEveryExtensionThroughTheCache() {
        IExtensionAccessor expected = stubComponentAccessor(IExtensionAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(extension("http://example.org/one"));
        structureDefinition.addExtension(extension("http://example.org/two"));

        ImmutableList<IExtensionAccessor> extensions =
                accessorFor(structureDefinition).getExtensions();

        assertThat(extensions, hasSize(2));
        assertSame(expected, extensions.get(0));
        assertSame(expected, extensions.get(1));
    }

    @Test
    public void testGetExtensionsReturnsEmptyListWhenThereAreNoExtensions() {
        ImmutableList<IExtensionAccessor> extensions =
                accessorFor(new StructureDefinition()).getExtensions();

        assertNotNull(extensions);
        assertThat(extensions, empty());
    }

    @Test
    public void testGetExtensionsReturnsImmutableList() {
        stubComponentAccessor(IExtensionAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(extension("http://example.org/one"));

        ImmutableList<IExtensionAccessor> extensions =
                accessorFor(structureDefinition).getExtensions();

        try {
            extensions.clear();
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsMapsEveryModifierExtensionThroughTheCache() {
        IExtensionAccessor expected = stubComponentAccessor(IExtensionAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addModifierExtension(extension("http://example.org/mod-one"));
        structureDefinition.addModifierExtension(extension("http://example.org/mod-two"));

        ImmutableList<IExtensionAccessor> modifierExtensions =
                accessorFor(structureDefinition).getModifierExtensions();

        assertThat(modifierExtensions, hasSize(2));
        assertSame(expected, modifierExtensions.get(0));
        assertSame(expected, modifierExtensions.get(1));
    }

    @Test
    public void testGetModifierExtensionsReturnsEmptyListWhenThereAreNone() {
        ImmutableList<IExtensionAccessor> modifierExtensions =
                accessorFor(new StructureDefinition()).getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertThat(modifierExtensions, empty());
    }

    @Test
    public void testGetModifierExtensionsReturnsImmutableList() {
        stubComponentAccessor(IExtensionAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addModifierExtension(extension("http://example.org/mod-one"));

        ImmutableList<IExtensionAccessor> modifierExtensions =
                accessorFor(structureDefinition).getModifierExtensions();

        try {
            modifierExtensions.clear();
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testRegularAndModifierExtensionsAreReportedSeparately() {
        stubComponentAccessor(IExtensionAccessor.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(extension("http://example.org/plain"));
        structureDefinition.addModifierExtension(extension("http://example.org/modifier"));

        StructureDefinitionAccessorR4 accessor = accessorFor(structureDefinition);

        assertThat(accessor.getExtensions(), hasSize(1));
        assertThat(accessor.getModifierExtensions(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualityIsReflexiveAndHashIsStable() {
        StructureDefinitionAccessorR4 accessor = accessorFor(fullyPopulated());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testAccessorsWrappingDifferentStructureDefinitionsAreNotEqual() {
        StructureDefinition other = fullyPopulated();
        other.setName("SomeOtherProfile");

        assertFalse(accessorFor(fullyPopulated()).equals(accessorFor(other)));
    }
}

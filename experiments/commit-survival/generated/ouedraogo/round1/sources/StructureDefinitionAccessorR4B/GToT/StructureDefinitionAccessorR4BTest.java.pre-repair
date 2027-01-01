/*
 * Comprehensive JUnit 4 test suite for de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
 *
 * Strategy agreed upon by the reviewing panel:
 *   - the wrapped FHIR object is ALWAYS a real org.hl7.fhir.r4b.model.StructureDefinition
 *     (no mocking of the model),
 *   - IAccessorCache is the single injected collaborator and therefore a test double,
 *   - the opaque accessor handles handed back by the cache are stand-ins, because the
 *     library publishes neither concrete implementations nor public constructors for them,
 *   - every hasX() branch, every cache lookup and every failure mode of the stream
 *     collection is pinned down.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4BTest {

    private static final String URL_PATIENT = "http://hl7.org/fhir/StructureDefinition/Patient";

    /** Test double for the single injected collaborator. */
    private IAccessorCache cache;

    /** The real FHIR object that is wrapped. */
    private StructureDefinition structureDefinition;

    /** The object under test. */
    private StructureDefinitionAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(URL_PATIENT);
        accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    private static Extension newExtension(String url) {
        Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    // -----------------------------------------------------------------------------------------
    // constructor / wiring
    // -----------------------------------------------------------------------------------------

    @Test
    public void constructorProducesAFullyWiredAccessor() {
        StructureDefinition definition = new StructureDefinition();
        definition.setId("patient");
        definition.setUrl(URL_PATIENT);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, definition);

        assertNotNull(subject);
        assertTrue("must implement IStructureDefinitionAccessor", subject instanceof IStructureDefinitionAccessor);
        assertTrue("must implement IMetadataResourceAccessor", subject instanceof IMetadataResourceAccessor);
        assertTrue("must implement ICanonicalResourceAccessor", subject instanceof ICanonicalResourceAccessor);
        assertTrue("must implement IDomainResourceAccessor", subject instanceof IDomainResourceAccessor);
        assertTrue("must implement IResourceAccessor", subject instanceof IResourceAccessor);
        assertTrue("must extend CanonicalResourceAccessorR4B", subject instanceof CanonicalResourceAccessorR4B);
        assertEquals("inherited id handling must keep working", Optional.of("patient"), subject.getId());
    }

    @Test
    public void constructorWrapsInsteadOfCopyingTheStructureDefinition() {
        assertEquals(Optional.empty(), accessor.getName());

        structureDefinition.setName("changed after construction");

        assertEquals("the wrapper must see live state of the wrapped resource",
                Optional.of("changed after construction"), accessor.getName());
    }

    @Test
    public void accessorsSharingACacheAreIndependent() {
        StructureDefinition other = new StructureDefinition();
        other.setUrl("http://example.com/fhir/StructureDefinition/Encounter");
        other.setName("Encounter");
        StructureDefinitionAccessorR4B otherAccessor = new StructureDefinitionAccessorR4B(cache, other);

        structureDefinition.setName("Patient");

        assertEquals(Optional.of("Patient"), accessor.getName());
        assertEquals(Optional.of("Encounter"), otherAccessor.getName());
        assertEquals(Optional.of(other.getUrl()), otherAccessor.getUrl());
    }

    // -----------------------------------------------------------------------------------------
    // getName()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getNameReturnsTheWrappedValue() {
        structureDefinition.setName("Patient");

        assertEquals(Optional.of("Patient"), accessor.getName());
    }

    @Test
    public void getNameIsEmptyWhenTheNameIsMissing() {
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void getNameTreatsAnEmptyStringAsPresent() {
        structureDefinition.setName("");

        Optional<String> name = accessor.getName();

        assertTrue("hasName() is a null check, so '' is present", name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void getNameKeepsPaddingAndUnicodeIntact() {
        structureDefinition.setName("  Pätient Pröfile ünicode  ");

        assertEquals(Optional.of("  Pätient Pröfile ünicode  "), accessor.getName());
    }

    // -----------------------------------------------------------------------------------------
    // getUrl()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getUrlReturnsTheWrappedUrl() {
        assertEquals(Optional.of(URL_PATIENT), accessor.getUrl());
    }

    @Test
    public void getUrlIsEmptyWhenTheUrlIsMissing() {
        StructureDefinition bare = new StructureDefinition();
        StructureDefinitionAccessorR4B bareAccessor = new StructureDefinitionAccessorR4B(cache, bare);

        assertEquals(Optional.empty(), bareAccessor.getUrl());
    }

    @Test
    public void getUrlKeepsOddCharactersIntact() {
        String url = "http://example.com/fhir/StructureDefinition/pätient v1.0.0?sys=x&code=y#fragment";
        structureDefinition.setUrl(url);

        assertEquals(Optional.of(url), accessor.getUrl());
    }

    // -----------------------------------------------------------------------------------------
    // getDescription()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsTheWrappedValue() {
        structureDefinition.setDescription("The patient administrative resource.");

        assertEquals(Optional.of("The patient administrative resource."), accessor.getDescription());
    }

    @Test
    public void getDescriptionIsEmptyWhenTheDescriptionIsMissing() {
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void getDescriptionKeepsMultiLineAndLongTextIntact() {
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            longText.append(i % 3 == 0 ? "\n" : (i % 3 == 1 ? "\t" : "x"));
        }
        String description = "line 1\nline 2\ttabbed\r\n" + longText;
        structureDefinition.setDescription(description);

        assertEquals(Optional.of(description), accessor.getDescription());
    }

    // -----------------------------------------------------------------------------------------
    // getType()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getTypeReturnsTheWrappedValue() {
        structureDefinition.setType("fhir-resource");

        assertEquals(Optional.of("fhir-resource"), accessor.getType());
    }

    @Test
    public void getTypeIsEmptyWhenTheTypeIsMissing() {
        assertEquals(Optional.empty(), accessor.getType());
    }

    // -----------------------------------------------------------------------------------------
    // getBaseDefinition()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getBaseDefinitionReturnsTheWrappedValue() {
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                accessor.getBaseDefinition());
    }

    @Test
    public void getBaseDefinitionIsEmptyWhenItIsMissing() {
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // -----------------------------------------------------------------------------------------
    // getSnapshot()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getSnapshotIsEmptyWhenThereIsNoSnapshot() {
        assertEquals(Optional.empty(), accessor.getSnapshot());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void getSnapshotResolvesTheComponentThroughTheCache() {
        StructureDefinition.SnapshotComponent component = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(component);
        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(component, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expected);

        Optional<IStructureDefinitionSnapshotComponentAccessor> actual = accessor.getSnapshot();

        assertTrue(actual.isPresent());
        assertSame("the exact component instance must be handed to the cache", expected, actual.get());
        Mockito.verify(cache).getAccessor(component, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getSnapshotPropagatesAFailedCacheLookup() {
        structureDefinition.setSnapshot(new StructureDefinition.SnapshotComponent());
        // cache is not stubbed -> returns null -> Optional.of(null)
        accessor.getSnapshot();
    }

    // -----------------------------------------------------------------------------------------
    // getDifferential()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getDifferentialIsEmptyWhenThereIsNoDifferential() {
        assertEquals(Optional.empty(), accessor.getDifferential());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    public void getDifferentialResolvesTheComponentThroughTheCache() {
        StructureDefinition.DifferentialComponent component = new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(component);
        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(component, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expected);

        Optional<IStructureDefinitionDifferentialComponentAccessor> actual = accessor.getDifferential();

        assertTrue(actual.isPresent());
        assertSame(expected, actual.get());
        Mockito.verify(cache).getAccessor(component, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getDifferentialPropagatesAFailedCacheLookup() {
        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());
        // cache is not stubbed -> returns null -> Optional.of(null)
        accessor.getDifferential();
    }

    @Test
    public void snapshotAndDifferentialAreResolvedIndependently() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        structureDefinition.setSnapshot(snapshot);
        structureDefinition.setDifferential(differential);

        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(snapshotAccessor);
        Mockito.when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(differentialAccessor);

        assertEquals(Optional.of(snapshotAccessor), accessor.getSnapshot());
        assertEquals(Optional.of(differentialAccessor), accessor.getDifferential());
    }

    // -----------------------------------------------------------------------------------------
    // getExtensions()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getExtensionsIsEmptyWhenThereAreNoExtensions() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertThat(extensions, Matchers.empty());
    }

    @Test
    public void getExtensionsMapsEveryComponentInTheRightOrder() {
        Extension first = newExtension("http://example.com/fhir/StructureDefinition/first");
        Extension second = newExtension("http://example.com/fhir/StructureDefinition/second");
        structureDefinition.getExtension().add(first);
        structureDefinition.getExtension().add(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getExtensionsPropagatesAFailedCacheLookup() {
        structureDefinition.getExtension().add(newExtension("http://example.com/fhir/StructureDefinition/boom"));
        // cache is not stubbed -> null element -> ImmutableList.toImmutableList() rejects it
        accessor.getExtensions();
    }

    @Test
    public void getExtensionsReturnsAnImmutableList() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        try {
            extensions.add(null);
            fail("the returned list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // documented Guava behaviour
        }
    }

    // -----------------------------------------------------------------------------------------
    // getModifierExtensions()
    // -----------------------------------------------------------------------------------------

    @Test
    public void getModifierExtensionsIsEmptyWhenThereAreNoModifierExtensions() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getModifierExtensions();

        assertNotNull(extensions);
        assertThat(extensions, Matchers.empty());
    }

    @Test
    public void getModifierExtensionsMapsEveryComponentInTheRightOrder() {
        Extension first = newExtension("http://example.com/fhir/StructureDefinition/mod-first");
        Extension second = newExtension("http://example.com/fhir/StructureDefinition/mod-second");
        structureDefinition.getModifierExtension().add(first);
        structureDefinition.getModifierExtension().add(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IExtensionAccessor> extensions = accessor.getModifierExtensions();

        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getModifierExtensionsPropagatesAFailedCacheLookup() {
        structureDefinition.getModifierExtension()
                .add(newExtension("http://example.com/fhir/StructureDefinition/boom"));
        accessor.getModifierExtensions();
    }

    @Test
    public void extensionsAndModifierExtensionsNeverLeakIntoEachOther() {
        Extension plain = newExtension("http://example.com/fhir/StructureDefinition/plain");
        Extension modifier = newExtension("http://example.com/fhir/StructureDefinition/modifier");
        structureDefinition.getExtension().add(plain);
        structureDefinition.getModifierExtension().add(modifier);

        IExtensionAccessor plainAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(plain, IExtensionAccessor.class)).thenReturn(plainAccessor);
        Mockito.when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(modifierAccessor);

        assertThat(accessor.getExtensions(), Matchers.contains(plainAccessor));
        assertThat(accessor.getModifierExtensions(), Matchers.contains(modifierAccessor));
    }

    // -----------------------------------------------------------------------------------------
    // cross cutting behaviour
    // -----------------------------------------------------------------------------------------

    @Test
    public void bareStructureDefinitionYieldsEmptyResultsEverywhere() {
        StructureDefinition bare = new StructureDefinition();
        StructureDefinitionAccessorR4B bareAccessor = new StructureDefinitionAccessorR4B(cache, bare);

        assertEquals(Optional.empty(), bareAccessor.getName());
        assertEquals(Optional.empty(), bareAccessor.getUrl());
        assertEquals(Optional.empty(), bareAccessor.getDescription());
        assertEquals(Optional.empty(), bareAccessor.getType());
        assertEquals(Optional.empty(), bareAccessor.getBaseDefinition());
        assertEquals(Optional.empty(), bareAccessor.getSnapshot());
        assertEquals(Optional.empty(), bareAccessor.getDifferential());
        assertThat(bareAccessor.getExtensions(), Matchers.empty());
        assertThat(bareAccessor.getModifierExtensions(), Matchers.empty());
    }

    @Test
    public void fullyPopulatedStructureDefinitionExposesEveryMember() {
        StructureDefinition definition = new StructureDefinition();
        definition.setId("lab-result");
        definition.setUrl("http://example.com/fhir/StructureDefinition/lab-result");
        definition.setName("LabResult");
        definition.setDescription("A laboratory result.");
        definition.setType("fhir-resource");
        definition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        definition.setSnapshot(new StructureDefinition.SnapshotComponent());
        definition.setDifferential(new StructureDefinition.DifferentialComponent());
        definition.getExtension().add(newExtension("http://example.com/fhir/StructureDefinition/plain"));
        definition.getModifierExtension().add(newExtension("http://example.com/fhir/StructureDefinition/modifier"));

        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor modifierExtensionAccessor = Mockito.mock(IExtensionAccessor.class);

        Mockito.when(cache.getAccessor(definition.getSnapshot(),
                IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotAccessor);
        Mockito.when(cache.getAccessor(definition.getDifferential(),
                IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(differentialAccessor);
        Mockito.when(cache.getAccessor(definition.getExtension().get(0), IExtensionAccessor.class))
                .thenReturn(extensionAccessor);
        Mockito.when(cache.getAccessor(definition.getModifierExtension().get(0), IExtensionAccessor.class))
                .thenReturn(modifierExtensionAccessor);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, definition);

        assertEquals(Optional.of("lab-result"), subject.getId());
        assertEquals(Optional.of("LabResult"), subject.getName());
        assertEquals(Optional.of("http://example.com/fhir/StructureDefinition/lab-result"), subject.getUrl());
        assertEquals(Optional.of("A laboratory result."), subject.getDescription());
        assertEquals(Optional.of("fhir-resource"), subject.getType());
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                subject.getBaseDefinition());
        assertEquals(Optional.of(snapshotAccessor), subject.getSnapshot());
        assertEquals(Optional.of(differentialAccessor), subject.getDifferential());
        assertThat(subject.getExtensions(), Matchers.contains(extensionAccessor));
        assertThat(subject.getModifierExtensions(), Matchers.contains(modifierExtensionAccessor));
    }

    @Test
    public void repeatedCallsAreStable() {
        structureDefinition.setName("Patient");
        structureDefinition.setDescription("stable description");
        structureDefinition.getExtension().add(newExtension("http://example.com/fhir/StructureDefinition/x"));

        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(structureDefinition.getExtension().get(0), IExtensionAccessor.class))
                .thenReturn(extensionAccessor);

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getDescription(), accessor.getDescription());
        assertEquals(accessor.getExtensions(), accessor.getExtensions());
        assertEquals(1, accessor.getExtensions().size());
        assertThat(accessor.getModifierExtensions(), Matchers.empty());
    }

    @Test
    public void readingTheAccessorNeverMutatesTheWrappedStructureDefinition() {
        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getType();
        accessor.getBaseDefinition();
        accessor.getSnapshot();
        accessor.getDifferential();
        accessor.getExtensions();
        accessor.getModifierExtensions();

        assertFalse(structureDefinition.hasName());
        assertFalse(structureDefinition.hasDescription());
        assertFalse(structureDefinition.hasType());
        assertFalse(structureDefinition.hasBaseDefinition());
        assertFalse(structureDefinition.hasSnapshot());
        assertFalse(structureDefinition.hasDifferential());
        assertTrue(structureDefinition.getExtension().isEmpty());
        assertTrue(structureDefinition.getModifierExtension().isEmpty());
    }
}

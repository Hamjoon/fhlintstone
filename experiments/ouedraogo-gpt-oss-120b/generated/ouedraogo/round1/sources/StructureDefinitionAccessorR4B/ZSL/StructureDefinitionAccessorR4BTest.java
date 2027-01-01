package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4BTest {

    /**
     * Minimal {@link IAccessorCache} implementation that returns {@code null}
     * for any accessor request. This is sufficient for the tests that only
     * verify the behaviour when the underlying {@link StructureDefinition}
     * does **not** contain snapshot, differential or extensions.
     */
    private static class NullAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    /**
     * Helper creates a fresh {@link StructureDefinition} with no optional
     * elements set. All boolean {@code hasXxx()} checks will therefore return
     * {@code false}.
     */
    private StructureDefinition createEmptyStructureDefinition() {
        return new StructureDefinition();
    }

    @Test
    public void testGetName_whenPresent_returnsValue() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition();

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_whenPresent_returnsValue() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Test");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Test", url.get());
    }

    @Test
    public void testGetUrl_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition();

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_whenPresent_returnsValue() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A test description");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void testGetDescription_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition();

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_whenPresent_returnsValue() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Observation");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Observation", type.get());
    }

    @Test
    public void testGetType_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition();

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_whenPresent_returnsValue() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());
    }

    @Test
    public void testGetBaseDefinition_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition();

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no snapshot set

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse("Snapshot should be absent", accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_whenAbsent_returnsEmpty() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no differential set

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertFalse("Differential should be absent", accessor.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_whenNoneDefined_returnsEmptyList() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no extensions

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertNotNull(extensions);
        assertTrue("Extensions list should be empty", extensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_whenNoneDefined_returnsEmptyList() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no modifier extensions

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> modExtensions = accessor.getModifierExtensions();
        assertNotNull(modExtensions);
        assertTrue("Modifier extensions list should be empty", modExtensions.isEmpty());
    }

    @Test
    public void testAllOptionalFieldsCombined() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("CombinedName");
        sd.setUrl("http://example.org/Combined");
        sd.setDescription("Combined description");
        sd.setType("Patient");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Resource");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(new NullAccessorCache(), sd);

        assertEquals(Optional.of("CombinedName"), accessor.getName());
        assertEquals(Optional.of("http://example.org/Combined"), accessor.getUrl());
        assertEquals(Optional.of("Combined description"), accessor.getDescription());
        assertEquals(Optional.of("Patient"), accessor.getType());
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/Resource"), accessor.getBaseDefinition());

        // snapshot, differential, extensions remain empty
        assertFalse(accessor.getSnapshot().isPresent());
        assertFalse(accessor.getDifferential().isPresent());
        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }
}

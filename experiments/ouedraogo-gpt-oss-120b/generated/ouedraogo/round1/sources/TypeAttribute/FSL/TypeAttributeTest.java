package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class TypeAttributeTest {

    /** Minimal stub for {@link IElementDefinitionAccessor}. */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal stub for {@link IMappedType}. */
    private static class DummyMappedType implements IMappedType {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    @Test
    public void testBuilderWithAllFields() {
        IElementDefinitionAccessor element = new DummyElementDefinitionAccessor();
        IMappedType mapped = new DummyMappedType();

        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("javaField")
                .withFhirName("fhirField")
                .withElementId("elem-id")
                .withElement(element)
                .withMin(1)
                .withMax(5)
                .withAttributeType(TypeName.get(String.class))
                .modelTypes(ImmutableList.of(mapped))
                .withExtension(true)
                .withModifier(false)
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withDefinition(Optional.of("Full definition"))
                .withShortDefinition(Optional.of("Short"))
                .withBindingValueSet(Optional.of("http://valueset.org"))
                .build();

        assertEquals("javaField", attr.getJavaName());
        assertEquals("fhirField", attr.getFhirName());
        assertEquals("elem-id", attr.getElementId());
        assertSame(element, attr.getElement());
        assertEquals(1, attr.getMin());
        assertEquals(5, attr.getMax());
        assertEquals(TypeName.get(String.class), attr.getAttributeType());

        ImmutableCollection<IMappedType> modelTypes = attr.getModelTypes();
        assertEquals(1, modelTypes.size());
        assertTrue(modelTypes.contains(mapped));

        assertTrue(attr.isExtension());
        assertFalse(attr.isModifier());

        assertEquals(Optional.of("http://example.org/ext"), attr.getExtensionUrl());
        assertEquals(Optional.of("Full definition"), attr.getDefinition());
        assertEquals(Optional.of("Short"), attr.getShortDefinition());
        assertEquals(Optional.of("http://valueset.org"), attr.getBindingValueSet());
    }

    @Test
    public void testBuilderDefaults() {
        // Only mandatory fields are set; all optionals stay empty and booleans default to false.
        IElementDefinitionAccessor element = new DummyElementDefinitionAccessor();

        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("eid")
                .withElement(element)
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(Integer.class))
                .withExtension(false)
                .withModifier(false)
                .build();

        assertEquals("j", attr.getJavaName());
        assertEquals("f", attr.getFhirName());
        assertEquals("eid", attr.getElementId());
        assertSame(element, attr.getElement());
        assertEquals(0, attr.getMin());
        assertEquals(1, attr.getMax());
        assertEquals(TypeName.get(Integer.class), attr.getAttributeType());

        // default collection is empty and immutable
        assertTrue(attr.getModelTypes().isEmpty());

        assertFalse(attr.isExtension());
        assertFalse(attr.isModifier());

        assertEquals(Optional.empty(), attr.getExtensionUrl());
        assertEquals(Optional.empty(), attr.getDefinition());
        assertEquals(Optional.empty(), attr.getShortDefinition());
        assertEquals(Optional.empty(), attr.getBindingValueSet());
    }

    @Test
    public void testModelTypesImmutability() {
        IMappedType mapped = new DummyMappedType();
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("x")
                .withFhirName("y")
                .withElementId("z")
                .withElement(new DummyElementDefinitionAccessor())
                .withMin(0)
                .withMax(0)
                .withAttributeType(TypeName.get(Object.class))
                .modelTypes(ImmutableList.of(mapped))
                .build();

        ImmutableCollection<IMappedType> collection = attr.getModelTypes();
        assertEquals(1, collection.size());

        // The collection must be immutable – attempting to modify it should throw.
        try {
            collection.add(new DummyMappedType());
            fail("Expected UnsupportedOperationException when adding to immutable collection");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        IElementDefinitionAccessor element = new DummyElementDefinitionAccessor();

        TypeAttribute a1 = TypeAttribute.builder()
                .withJavaName("name")
                .withFhirName("fhir")
                .withElementId("eid")
                .withElement(element)
                .withMin(1)
                .withMax(2)
                .withAttributeType(TypeName.get(Long.class))
                .withExtension(true)
                .withModifier(false)
                .build();

        TypeAttribute a2 = TypeAttribute.builder()
                .withJavaName("name")
                .withFhirName("fhir")
                .withElementId("eid")
                .withElement(element)
                .withMin(1)
                .withMax(2)
                .withAttributeType(TypeName.get(Long.class))
                .withExtension(true)
                .withModifier(false)
                .build();

        TypeAttribute a3 = TypeAttribute.builder()
                .withJavaName("different")
                .withFhirName("fhir")
                .withElementId("eid")
                .withElement(element)
                .withMin(1)
                .withMax(2)
                .withAttributeType(TypeName.get(Long.class))
                .withExtension(true)
                .withModifier(false)
                .build();

        // Equality
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // Not equal to a different instance
        assertNotEquals(a1, a3);
    }

    @Test
    public void testToStringContainsRelevantFields() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("javaX")
                .withFhirName("fhirX")
                .withElementId("idX")
                .withElement(new DummyElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(Boolean.class))
                .withDefinition(Optional.of("some definition"))
                .build();

        String s = attr.toString();

        // Expected format: TypeAttribute [javaName=..., fhirName=..., definition=...]
        assertTrue(s.startsWith("TypeAttribute ["));
        assertTrue(s.contains("javaName=javaX"));
        assertTrue(s.contains("fhirName=fhirX"));
        assertTrue(s.contains("definition=Optional[some definition]"));
    }
}

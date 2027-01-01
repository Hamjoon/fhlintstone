package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TypeAttributeTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations for the required interfaces.
     * ---------------------------------------------------------------------- */
    private static class StubMappedType implements IMappedType {
        @Override public Optional<String> getProfile()               { return Optional.empty(); }
        @Override public Optional<java.net.URI> getProfileURI()    { return Optional.empty(); }
        @Override public Optional<String> getTypeCode()            { return Optional.empty(); }
        @Override public Optional<java.net.URI> getTypeCodeURI()   { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType()    { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType()    { return Optional.empty(); }
        @Override public Optional<TypeName> getType()               { return Optional.empty(); }
    }

    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        @Override public Optional<String> getId()                     { return Optional.empty(); }
        @Override public Optional<String> getPath()                   { return Optional.empty(); }
        @Override public Optional<Integer> getMin()                   { return Optional.empty(); }
        @Override public Optional<String> getMax()                    { return Optional.empty(); }
        @Override public Optional<String> getDefinition()            { return Optional.empty(); }
        @Override public Optional<String> getShort()                  { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed()    { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern()  { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor> getType() {
            return com.google.common.collect.ImmutableList.of();
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a “normal” instance used by many tests.
     * ---------------------------------------------------------------------- */
    private TypeAttribute buildStandardInstance() {
        return TypeAttribute.builder()
                .withJavaName("myJavaName")
                .withFhirName("myFhirName")
                .withElementId("elemId")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .build();
    }

    /* ----------------------------------------------------------------------
     * 1. Basic getter tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetJavaName() {
        TypeAttribute attr = buildStandardInstance();
        assertEquals("myJavaName", attr.getJavaName());
    }

    @Test
    public void testGetFhirName() {
        TypeAttribute attr = buildStandardInstance();
        assertEquals("myFhirName", attr.getFhirName());
    }

    @Test
    public void testGetElementId() {
        TypeAttribute attr = buildStandardInstance();
        assertEquals("elemId", attr.getElementId());
    }

    @Test
    public void testGetElement() {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor();
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(element)
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .build();
        assertSame(element, attr.getElement());
    }

    @Test
    public void testGetMinAndMax() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(2)
                .withMax(5)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .build();
        assertEquals(2, attr.getMin());
        assertEquals(5, attr.getMax());
    }

    @Test
    public void testGetAttributeType() {
        TypeAttribute attr = buildStandardInstance();
        assertEquals(TypeName.INT, attr.getAttributeType());
    }

    @Test
    public void testGetModelTypes() {
        StubMappedType mt1 = new StubMappedType();
        StubMappedType mt2 = new StubMappedType();
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(mt1)
                .withModelTypes(mt2)               // singular builder adds each entry
                .withExtension(false)
                .withModifier(false)
                .build();
        ImmutableCollection<IMappedType> coll = attr.getModelTypes();
        assertThat(coll, containsInAnyOrder(mt1, mt2));
        assertEquals(2, coll.size());
    }

    @Test
    public void testIsExtensionAndIsModifier() {
        TypeAttribute trueAttr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(true)
                .withModifier(true)
                .build();

        assertTrue(trueAttr.isExtension());
        assertTrue(trueAttr.isModifier());

        TypeAttribute falseAttr = buildStandardInstance();
        assertFalse(falseAttr.isExtension());
        assertFalse(falseAttr.isModifier());
    }

    @Test
    public void testOptionalFieldsDefaultEmpty() {
        TypeAttribute attr = buildStandardInstance();
        assertFalse(attr.getExtensionUrl().isPresent());
        assertFalse(attr.getDefinition().isPresent());
        assertFalse(attr.getShortDefinition().isPresent());
        assertFalse(attr.getBindingValueSet().isPresent());
    }

    @Test
    public void testOptionalFieldsWithValues() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .withExtensionUrl("http://example.org/ext")
                .withDefinition("def")
                .withShortDefinition("short")
                .withBindingValueSet("vs")
                .build();

        assertEquals(Optional.of("http://example.org/ext"), attr.getExtensionUrl());
        assertEquals(Optional.of("def"), attr.getDefinition());
        assertEquals(Optional.of("short"), attr.getShortDefinition());
        assertEquals(Optional.of("vs"), attr.getBindingValueSet());
    }

    @Test
    public void testToStringContainsKeyFields() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("javaX")
                .withFhirName("fhirY")
                .withElementId("elem")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .withDefinition("some definition")
                .build();

        String s = attr.toString();
        assertThat(s, allOf(
                containsString("javaName=javaX"),
                containsString("fhirName=fhirY"),
                containsString("definition=Optional[some definition]")
        ));
    }

    /* ----------------------------------------------------------------------
     * 2. Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testBuilderMissingRequiredField_javaName() {
        // javaName is required – omitting it must cause NPE at build()
        TypeAttribute.builder()
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .build();
    }

    @Test
    public void testEmptyModelTypesCollection() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                // No call to withModelTypes(...)
                .withExtension(false)
                .withModifier(false)
                .build();

        assertNotNull(attr.getModelTypes());
        assertTrue(attr.getModelTypes().isEmpty());
    }

    @Test
    public void testNegativeCardinalityValues() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(-5)
                .withMax(-1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .build();

        assertEquals(-5, attr.getMin());
        assertEquals(-1, attr.getMax());
    }

    @Test(expected = NullPointerException.class)
    public void testBuilderNullOptionalExtensionUrl() {
        // Lombok generated builder does not allow null for an Optional field.
        TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                .withExtensionUrl(null)   // should NPE
                .build();
    }

    @Test
    public void testToStringWhenDefinitionIsEmpty() {
        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("j")
                .withFhirName("f")
                .withElementId("e")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.INT)
                .withModelTypes(new StubMappedType())
                .withExtension(false)
                .withModifier(false)
                // No explicit definition – default empty
                .build();

        String s = attr.toString();
        assertThat(s, containsString("definition=Optional.empty"));
    }
}

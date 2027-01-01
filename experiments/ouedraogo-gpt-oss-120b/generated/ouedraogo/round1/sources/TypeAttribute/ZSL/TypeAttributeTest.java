package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TypeAttributeTest {

    /** Simple stub for {@link IElementDefinitionAccessor}. All methods return empty / default values. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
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
        // IBackboneTypeAccessor does not declare any methods in this test context.
    }

    /** Simple stub for {@link IMappedType}. All methods return empty {@link Optional}s. */
    private static class StubMappedType implements IMappedType {
        private final Optional<String> profile;
        private final Optional<URI> profileURI;
        private final Optional<String> typeCode;
        private final Optional<URI> typeCodeURI;
        private final Optional<TypeName> preferredType;
        private final Optional<TypeName> frameworkType;
        private final Optional<TypeName> type;

        StubMappedType() {
            this.profile = Optional.empty();
            this.profileURI = Optional.empty();
            this.typeCode = Optional.empty();
            this.typeCodeURI = Optional.empty();
            this.preferredType = Optional.empty();
            this.frameworkType = Optional.empty();
            this.type = Optional.empty();
        }

        @Override public Optional<String> getProfile() { return profile; }
        @Override public Optional<URI> getProfileURI() { return profileURI; }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return typeCodeURI; }
        @Override public Optional<TypeName> getPreferredType() { return preferredType; }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
        @Override public Optional<TypeName> getType() { return type; }
    }

    /** Helper to create a fully‑populated {@link TypeAttribute} instance using the builder. */
    private TypeAttribute buildFullAttribute() {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor();
        StubMappedType mapped1 = new StubMappedType();
        StubMappedType mapped2 = new StubMappedType();

        return TypeAttribute.builder()
                .withJavaName("javaField")
                .withFhirName("fhirField")
                .withElementId("element.id")
                .withElement(element)
                .withMin(1)
                .withMax(5)
                .withAttributeType(TypeName.get(String.class))
                .withModelTypes(mapped1)
                .withModelTypes(mapped2)
                .withExtension(true)
                .withModifier(false)
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withDefinition(Optional.of("A definition"))
                .withShortDefinition(Optional.of("Short"))
                .withBindingValueSet(Optional.of("http://example.org/valueset"))
                .build();
    }

    @Test
    public void testBuilderCreatesObjectWithAllFields() {
        TypeAttribute attr = buildFullAttribute();

        // Verify simple scalar getters
        assertEquals("javaField", attr.getJavaName());
        assertEquals("fhirField", attr.getFhirName());
        assertEquals("element.id", attr.getElementId());
        assertNotNull(attr.getElement());
        assertEquals(1, attr.getMin());
        assertEquals(5, attr.getMax());
        assertEquals(TypeName.get(String.class), attr.getAttributeType());
        assertTrue(attr.isExtension());
        assertFalse(attr.isModifier());

        // Verify optional fields are present
        assertTrue(attr.getExtensionUrl().isPresent());
        assertEquals("http://example.org/ext", attr.getExtensionUrl().get());
        assertTrue(attr.getDefinition().isPresent());
        assertEquals("A definition", attr.getDefinition().get());
        assertTrue(attr.getShortDefinition().isPresent());
        assertEquals("Short", attr.getShortDefinition().get());
        assertTrue(attr.getBindingValueSet().isPresent());
        assertEquals("http://example.org/valueset", attr.getBindingValueSet().get());

        // Verify collection handling (Singular)
        ImmutableCollection<IMappedType> modelTypes = attr.getModelTypes();
        assertThat(modelTypes, hasSize(2));
        assertThat(modelTypes, containsInAnyOrder(attr.getModelTypes().toArray()));
    }

    @Test
    public void testBuilderDefaultsWhenOptionalFieldsNotSet() {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor();

        TypeAttribute attr = TypeAttribute.builder()
                .withJavaName("onlyJava")
                .withFhirName("onlyFhir")
                .withElementId("only.id")
                .withElement(element)
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(Integer.class))
                .withExtension(false)
                .withModifier(true)
                .build();

        // Mandatory fields are set correctly
        assertEquals("onlyJava", attr.getJavaName());
        assertEquals("onlyFhir", attr.getFhirName());
        assertEquals("only.id", attr.getElementId());
        assertEquals(0, attr.getMin());
        assertEquals(1, attr.getMax());
        assertEquals(TypeName.get(Integer.class), attr.getAttributeType());
        assertFalse(attr.isExtension());
        assertTrue(attr.isModifier());

        // Optional fields must be empty
        assertFalse(attr.getExtensionUrl().isPresent());
        assertFalse(attr.getDefinition().isPresent());
        assertFalse(attr.getShortDefinition().isPresent());
        assertFalse(attr.getBindingValueSet().isPresent());

        // Model types collection defaults to empty immutable collection
        assertNotNull(attr.getModelTypes());
        assertTrue(attr.getModelTypes().isEmpty());
    }

    @Test
    public void testEqualsAndHashCode() {
        TypeAttribute a1 = buildFullAttribute();
        TypeAttribute a2 = buildFullAttribute();

        // Objects built with identical data must be equal and have same hash code
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // Change a single field and verify inequality
        TypeAttribute a3 = TypeAttribute.builder()
                .withJavaName("different")
                .withFhirName(a1.getFhirName())
                .withElementId(a1.getElementId())
                .withElement(a1.getElement())
                .withMin(a1.getMin())
                .withMax(a1.getMax())
                .withAttributeType(a1.getAttributeType())
                .withExtension(a1.isExtension())
                .withModifier(a1.isModifier())
                .withModelTypes(a1.getModelTypes().asList().get(0))
                .withExtensionUrl(a1.getExtensionUrl())
                .withDefinition(a1.getDefinition())
                .withShortDefinition(a1.getShortDefinition())
                .withBindingValueSet(a1.getBindingValueSet())
                .build();

        assertNotEquals(a1, a3);
        assertNotEquals(a1.hashCode(), a3.hashCode());
    }

    @Test
    public void testToStringContainsKeyInformation() {
        TypeAttribute attr = buildFullAttribute();
        String str = attr.toString();

        // Ensure the three fields that toString mentions are present
        assertThat(str, containsString("javaName=javaField"));
        assertThat(str, containsString("fhirName=fhirField"));
        assertThat(str, containsString("definition=Optional[A definition]"));

        // When definition is empty, the string should still be syntactically correct
        TypeAttribute withoutDef = TypeAttribute.builder()
                .withJavaName("x")
                .withFhirName("y")
                .withElementId("z")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(Object.class))
                .withExtension(false)
                .withModifier(false)
                .build();

        String str2 = withoutDef.toString();
        assertThat(str2, containsString("definition=Optional.empty"));
    }
}

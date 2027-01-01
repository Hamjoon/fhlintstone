package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TypeAttributeTest {

    /** Simple stub for {@link IElementDefinitionAccessor}. */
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
        // IBackboneTypeAccessor methods (if any) are inherited – no additional methods required for the test.
    }

    /** Simple stub for {@link IMappedType}. */
    private static class StubMappedType implements IMappedType {
        private final Optional<String> profile;
        private final Optional<URI> profileURI;
        private final Optional<String> typeCode;
        private final Optional<URI> typeCodeURI;
        private final Optional<TypeName> preferredType;
        private final Optional<TypeName> frameworkType;
        private final Optional<TypeName> type;

        StubMappedType(Optional<String> profile,
                       Optional<URI> profileURI,
                       Optional<String> typeCode,
                       Optional<URI> typeCodeURI,
                       Optional<TypeName> preferredType,
                       Optional<TypeName> frameworkType,
                       Optional<TypeName> type) {
            this.profile = profile;
            this.profileURI = profileURI;
            this.typeCode = typeCode;
            this.typeCodeURI = typeCodeURI;
            this.preferredType = preferredType;
            this.frameworkType = frameworkType;
            this.type = type;
        }

        @Override public Optional<String> getProfile() { return profile; }
        @Override public Optional<URI> getProfileURI() { return profileURI; }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return typeCodeURI; }
        @Override public Optional<TypeName> getPreferredType() { return preferredType; }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
        @Override public Optional<TypeName> getType() { return type; }
    }

    private TypeAttribute.Builder baseBuilder() {
        return TypeAttribute.builder()
                .withJavaName("javaField")
                .withFhirName("fhirField")
                .withElementId("elementId")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(String.class))
                .withExtension(false)
                .withModifier(false);
    }

    @Test
    public void testToStringContainsKeyFields() {
        TypeAttribute attr = baseBuilder().build();

        String str = attr.toString();

        assertThat(str, startsWith("TypeAttribute [javaName=javaField"));
        assertThat(str, containsString("fhirName=fhirField"));
        // default definition is Optional.empty()
        assertThat(str, containsString("definition=Optional.empty"));
    }

    @Test
    public void testOptionalFieldsDefaultToEmpty() {
        TypeAttribute attr = baseBuilder().build();

        assertFalse(attr.getExtensionUrl().isPresent());
        assertFalse(attr.getDefinition().isPresent());
        assertFalse(attr.getShortDefinition().isPresent());
        assertFalse(attr.getBindingValueSet().isPresent());
    }

    @Test
    public void testOptionalFieldsCanBeSetViaBuilder() {
        TypeAttribute attr = baseBuilder()
                .withExtensionUrl(Optional.of("http://example.org/ext"))
                .withDefinition(Optional.of("Full definition"))
                .withShortDefinition(Optional.of("Short def"))
                .withBindingValueSet(Optional.of("http://example.org/valueset"))
                .build();

        assertThat(attr.getExtensionUrl(), is(Optional.of("http://example.org/ext")));
        assertThat(attr.getDefinition(), is(Optional.of("Full definition")));
        assertThat(attr.getShortDefinition(), is(Optional.of("Short def")));
        assertThat(attr.getBindingValueSet(), is(Optional.of("http://example.org/valueset")));
    }

    @Test
    public void testModelTypesSingularBuilderAndImmutability() {
        StubMappedType mt1 = new StubMappedType(
                Optional.of("profile1"),
                Optional.empty(),
                Optional.of("code1"),
                Optional.empty(),
                Optional.of(TypeName.get(Integer.class)),
                Optional.empty(),
                Optional.empty());

        StubMappedType mt2 = new StubMappedType(
                Optional.empty(),
                Optional.of(URI.create("urn:example:profile2")),
                Optional.empty(),
                Optional.of(URI.create("urn:example:code2")),
                Optional.empty(),
                Optional.of(TypeName.get(Long.class)),
                Optional.empty());

        TypeAttribute attr = baseBuilder()
                .modelTypes(mt1)          // singular add
                .modelTypes(mt2)          // another singular add
                .build();

        ImmutableCollection<IMappedType> models = attr.getModelTypes();
        assertThat(models, containsInAnyOrder(mt1, mt2));
        assertTrue(models instanceof ImmutableCollection);

        // The collection must be immutable – attempts to modify should throw.
        try {
            models.add(mt1);
            fail("Expected UnsupportedOperationException when modifying ImmutableCollection");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StubMappedType mt = new StubMappedType(
                Optional.of("profile"),
                Optional.empty(),
                Optional.of("code"),
                Optional.empty(),
                Optional.of(TypeName.get(Double.class)),
                Optional.empty(),
                Optional.empty());

        TypeAttribute attr1 = baseBuilder()
                .withExtension(true)
                .withModifier(true)
                .withDefinition(Optional.of("def"))
                .modelTypes(mt)
                .build();

        TypeAttribute attr2 = TypeAttribute.builder()
                .withJavaName("javaField")
                .withFhirName("fhirField")
                .withElementId("elementId")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(String.class))
                .withExtension(true)
                .withModifier(true)
                .withDefinition(Optional.of("def"))
                .modelTypes(mt)
                .build();

        assertEquals(attr1, attr2);
        assertEquals(attr1.hashCode(), attr2.hashCode());

        // Change a field -> not equal
        TypeAttribute attr3 = TypeAttribute.builder()
                .withJavaName("different")
                .withFhirName("fhirField")
                .withElementId("elementId")
                .withElement(new StubElementDefinitionAccessor())
                .withMin(0)
                .withMax(1)
                .withAttributeType(TypeName.get(String.class))
                .withExtension(true)
                .withModifier(true)
                .withDefinition(Optional.of("def"))
                .modelTypes(mt)
                .build();

        assertNotEquals(attr1, attr3);
    }

    @Test
    public void testBuilderAllowsInconsistentMinMaxValues() {
        // No validation in the class – the builder should accept any int values.
        TypeAttribute attr = baseBuilder()
                .withMin(5)
                .withMax(3)   // max < min
                .build();

        assertEquals(5, attr.getMin());
        assertEquals(3, attr.getMax());
    }
}

package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TypeInformationTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations for the various interfaces that are required
     * ---------------------------------------------------------------------- */

    /** Minimal stub for IElementDefinitionAccessor – no behaviour needed for tests. */
    private static class StubElementDefinitionAccessor implements de.fhlintstone.accessors.model.IElementDefinitionAccessor {
        // No methods are required for the current test suite.
    }

    /** Minimal stub for IMappedType – no behaviour needed for tests. */
    private static class StubMappedType implements de.fhlintstone.accessors.implementations.IMappedType {
        // No methods are required for the current test suite.
    }

    /** Minimal stub for StringifiedValue – only a toString implementation is needed. */
    private static class StubStringifiedValue extends de.fhlintstone.accessors.model.StringifiedValue {
        private final String value;

        StubStringifiedValue(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /** Minimal stub for ITypeAttribute – supplies the values required by the interface. */
    private static class StubTypeAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final IElementDefinitionAccessor element;
        private final int min;
        private final int max;
        private final TypeName attributeType;

        StubTypeAttribute(String javaName, String fhirName, String elementId,
                         IElementDefinitionAccessor element, int min, int max,
                         TypeName attributeType) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.element = element;
            this.min = min;
            this.max = max;
            this.attributeType = attributeType;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public IElementDefinitionAccessor getElement() { return element; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() {
            return ImmutableList.of();
        }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifier() { return false; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShortDefinition() { return Optional.empty(); }
        @Override public Optional<String> getBindingValueSet() { return Optional.empty(); }
    }

    /** Minimal stub for ITypeFixedValue – supplies the values required by the interface. */
    private static class StubTypeFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<de.fhlintstone.accessors.model.StringifiedValue> value;

        StubTypeFixedValue(boolean complex, String elementId, String elementPath,
                           String localName, TypeName type,
                           Optional<de.fhlintstone.accessors.model.StringifiedValue> value) {
            this.complex = complex;
            this.elementId = elementId;
            this.elementPath = elementPath;
            this.localName = localName;
            this.type = type;
            this.value = value;
        }

        @Override public boolean isComplex() { return complex; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<de.fhlintstone.accessors.model.StringifiedValue> getValue() { return value; }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() {
            return ImmutableList.of();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (including signatures) extracted from TypeInformation
     * ---------------------------------------------------------------------- */
    // Getter methods (generated by Lombok @Getter)
    //   URI getResourceURI()
    //   IBaseResource getResource()
    //   Optional<String> getElementId()
    //   boolean isGenerated()
    //   TypeName getTypeName()
    //   String getDefinitionName()
    //   Optional<String> getDescription()
    //   Optional<ClassAnnotation> getClassAnnotation()
    //   Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration()
    //   Optional<NestedClassConfiguration> getNestedConfiguration()
    //   Optional<TypeName> getParentTypeName()
    //   ImmutableList<ITypeAttribute> getAttributes()
    //   ImmutableList<ITypeFixedValue> getFixedValues()
    //   ImmutableList<ITypeInformation> getNestedTypes()
    // Mutating methods
    //   void addAttribute(ITypeAttribute attribute)
    //   void addFixedValue(ITypeFixedValue value)
    //   void addNestedType(ITypeInformation nestedType)

    /* ----------------------------------------------------------------------
     * 2. Basic test cases for normal functionality
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuilderCreatesObjectWithProvidedValues() throws Exception {
        URI uri = new URI("http://example.org/fhir/StructureDefinition/MyResource");
        TypeName tn = TypeName.get(String.class);
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(null)               // allowed to be null for this test
                .withGenerated(true)
                .withTypeName(tn)
                .withDefinitionName("MyDefinition")
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration()))
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration()))
                .withParentTypeName(Optional.of(TypeName.get(Integer.class)))
                .build();

        // Verify getters
        assertEquals(uri, ti.getResourceURI());
        assertNull(ti.getResource());
        assertTrue(ti.isGenerated());
        assertEquals(tn, ti.getTypeName());
        assertEquals("MyDefinition", ti.getDefinitionName());
        assertThat(ti.getDescription(), is(Optional.of("A description")));
        assertThat(ti.getClassAnnotation(), is(Optional.of(ClassAnnotation.RESOURCE)));
        assertTrue(ti.getTopLevelConfiguration().isPresent());
        assertTrue(ti.getNestedConfiguration().isPresent());
        assertThat(ti.getParentTypeName(), is(Optional.of(TypeName.get(Integer.class))));
        // Optional fields that were not set should be empty
        assertThat(ti.getElementId(), is(Optional.empty()));
    }

    @Test
    public void testAddAndRetrieveAttribute() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                new StubElementDefinitionAccessor(),
                0, 1, TypeName.get(Integer.class));

        ti.addAttribute(attr);
        ImmutableList<ITypeAttribute> attrs = ti.getAttributes();

        assertEquals(1, attrs.size());
        assertSame(attr, attrs.get(0));
    }

    @Test
    public void testAddAndRetrieveFixedValue() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ITypeFixedValue fv = new StubTypeFixedValue(
                false, "elemId", "path", "local", TypeName.get(String.class),
                Optional.of(new StubStringifiedValue("value")));

        ti.addFixedValue(fv);
        ImmutableList<ITypeFixedValue> fvs = ti.getFixedValues();

        assertEquals(1, fvs.size());
        assertSame(fv, fvs.get(0));
    }

    @Test
    public void testAddAndRetrieveNestedType() {
        TypeInformation parent = TypeInformation.builder()
                .withResourceURI(URI.create("urn:parent"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Parent")
                .build();

        TypeInformation child = TypeInformation.builder()
                .withResourceURI(URI.create("urn:child"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Child")
                .build();

        parent.addNestedType(child);
        ImmutableList<ITypeInformation> nested = parent.getNestedTypes();

        assertEquals(1, nested.size());
        assertSame(child, nested.get(0));
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetAttributesReturnsImmutableList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addAttribute(new StubTypeAttribute(
                "a", "b", "c", new StubElementDefinitionAccessor(),
                0, 1, TypeName.get(String.class)));

        ImmutableList<ITypeAttribute> attrs = ti.getAttributes();
        assertThrows(UnsupportedOperationException.class, () -> attrs.add(null));
    }

    @Test
    public void testGetFixedValuesReturnsImmutableList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addFixedValue(new StubTypeFixedValue(
                false, "id", "path", "local", TypeName.get(String.class), Optional.empty()));

        ImmutableList<ITypeFixedValue> fvs = ti.getFixedValues();
        assertThrows(UnsupportedOperationException.class, () -> fvs.add(null));
    }

    @Test
    public void testGetNestedTypesReturnsImmutableList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addNestedType(ti); // add self as nested for simplicity
        ImmutableList<ITypeInformation> nested = ti.getNestedTypes();
        assertThrows(UnsupportedOperationException.class, () -> nested.remove(0));
    }

    @Test
    public void testAddNullAttributeIsAllowedAndReturnedInList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addAttribute(null);
        ImmutableList<ITypeAttribute> attrs = ti.getAttributes();
        assertEquals(1, attrs.size());
        assertNull(attrs.get(0));
    }

    @Test
    public void testAddNullFixedValueIsAllowedAndReturnedInList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addFixedValue(null);
        ImmutableList<ITypeFixedValue> fvs = ti.getFixedValues();
        assertEquals(1, fvs.size());
        assertNull(fvs.get(0));
    }

    @Test
    public void testAddNullNestedTypeIsAllowedAndReturnedInList() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        ti.addNestedType(null);
        ImmutableList<ITypeInformation> nested = ti.getNestedTypes();
        assertEquals(1, nested.size());
        assertNull(nested.get(0));
    }

    @Test
    public void testDefaultOptionalFieldsAreEmpty() {
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        assertThat(ti.getElementId(), is(Optional.empty()));
        assertThat(ti.getDescription(), is(Optional.empty()));
        assertThat(ti.getClassAnnotation(), is(Optional.empty()));
        assertThat(ti.getTopLevelConfiguration(), is(Optional.empty()));
        assertThat(ti.getNestedConfiguration(), is(Optional.empty()));
        assertThat(ti.getParentTypeName(), is(Optional.empty()));
    }
}

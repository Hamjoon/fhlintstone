package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class TypeInformationTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    private static class DummyAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final int min;
        private final int max;
        private final TypeName attributeType;

        DummyAttribute(String javaName, String fhirName, String elementId,
                       int min, int max, TypeName attributeType) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.min = min;
            this.max = max;
            this.attributeType = attributeType;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return ImmutableList.of(); }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifier() { return false; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShortDefinition() { return Optional.empty(); }
        @Override public Optional<String> getBindingValueSet() { return Optional.empty(); }
    }

    private static class DummyFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;

        DummyFixedValue(boolean complex, String elementId, String elementPath,
                        String localName, TypeName type, Optional<StringifiedValue> value) {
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
        @Override public Optional<StringifiedValue> getValue() { return value; }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return ImmutableList.of(); }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Builder default values                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void builderCreatesObjectWithDefaults() throws Exception {
        URI uri = new URI("http://example.org/fhir/StructureDefinition/Test");
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(null)               // resource is optional for our tests
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("TestDefinition")
                .build();

        // Required fields
        assertEquals(uri, info.getResourceURI());
        assertNull(info.getResource());
        assertEquals(false, info.isGenerated());
        assertEquals(TypeName.get(String.class), info.getTypeName());
        assertEquals("TestDefinition", info.getDefinitionName());

        // Optional fields – should be empty
        assertFalse(info.getElementId().isPresent());
        assertFalse(info.getDescription().isPresent());
        assertFalse(info.getClassAnnotation().isPresent());
        assertFalse(info.getTopLevelConfiguration().isPresent());
        assertFalse(info.getNestedConfiguration().isPresent());
        assertFalse(info.getParentTypeName().isPresent());

        // Collections – should be empty immutable lists
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Builder with explicit optional values                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void builderAcceptsOptionalValues() throws Exception {
        URI uri = new URI("urn:test");
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(null)
                .withElementId(Optional.of("elem-1"))
                .withGenerated(true)
                .withTypeName(TypeName.get(Integer.class))
                .withDefinitionName("Def")
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration()))
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration()))
                .withParentTypeName(Optional.of(TypeName.get(Long.class)))
                .build();

        assertEquals(Optional.of("elem-1"), info.getElementId());
        assertEquals(Optional.of("A description"), info.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), info.getClassAnnotation());
        assertTrue(info.getTopLevelConfiguration().isPresent());
        assertTrue(info.getNestedConfiguration().isPresent());
        assertEquals(Optional.of(TypeName.get(Long.class)), info.getParentTypeName());
    }

    /* --------------------------------------------------------------------- */
    /* 3. addAttribute and getAttributes behavior                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void addAttributeAppendsAndReturnsImmutableList() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        DummyAttribute attr1 = new DummyAttribute("java1", "fhir1", "id1", 0, 1, TypeName.get(String.class));
        DummyAttribute attr2 = new DummyAttribute("java2", "fhir2", "id2", 1, 1, TypeName.get(Integer.class));

        info.addAttribute(attr1);
        info.addAttribute(attr2);

        ImmutableList<ITypeAttribute> attrs = info.getAttributes();
        assertEquals(2, attrs.size());
        assertTrue(attrs.contains(attr1));
        assertTrue(attrs.contains(attr2));

        // Verify immutability – attempting to modify should throw UnsupportedOperationException
        try {
            attrs.add(attr1);
            fail("Expected UnsupportedOperationException when modifying returned attribute list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test(expected = NullPointerException.class)
    public void addAttributeRejectsNull() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        info.addAttribute(null);
    }

    /* --------------------------------------------------------------------- */
    /* 4. addFixedValue and getFixedValues behavior                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addFixedValueAppendsAndReturnsImmutableList() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        DummyFixedValue fv1 = new DummyFixedValue(false, "eid1", "path1", "local1",
                TypeName.get(String.class), Optional.empty());
        DummyFixedValue fv2 = new DummyFixedValue(true, "eid2", "path2", "local2",
                TypeName.get(Integer.class), Optional.of(new StringifiedValue("42")));

        info.addFixedValue(fv1);
        info.addFixedValue(fv2);

        ImmutableList<ITypeFixedValue> fvs = info.getFixedValues();
        assertEquals(2, fvs.size());
        assertTrue(fvs.contains(fv1));
        assertTrue(fvs.contains(fv2));

        // immutability check
        try {
            fvs.remove(0);
            fail("Expected UnsupportedOperationException when modifying returned fixed value list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test(expected = NullPointerException.class)
    public void addFixedValueRejectsNull() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        info.addFixedValue(null);
    }

    /* --------------------------------------------------------------------- */
    /* 5. addNestedType and getNestedTypes behavior                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addNestedTypeAppendsAndReturnsImmutableList() {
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
        assertTrue(nested.contains(child));

        // immutability check
        try {
            nested.clear();
            fail("Expected UnsupportedOperationException when modifying returned nested type list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test(expected = NullPointerException.class)
    public void addNestedTypeRejectsNull() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        info.addNestedType(null);
    }

    /* --------------------------------------------------------------------- */
    /* 6. Verify that getters for all fields return the values supplied to   */
    /*    the builder (including boolean and Optional handling).            */
    /* --------------------------------------------------------------------- */

    @Test
    public void allGettersReturnExpectedValues() throws Exception {
        URI uri = new URI("http://example.org");
        TypeName tn = TypeName.get(Double.class);
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(null)
                .withElementId(Optional.of("elem"))
                .withGenerated(true)
                .withTypeName(tn)
                .withDefinitionName("DefName")
                .withDescription(Optional.of("Desc"))
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration()))
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration()))
                .withParentTypeName(Optional.of(TypeName.get(Long.class)))
                .build();

        assertEquals(uri, info.getResourceURI());
        assertNull(info.getResource());
        assertEquals(Optional.of("elem"), info.getElementId());
        assertTrue(info.isGenerated());
        assertEquals(tn, info.getTypeName());
        assertEquals("DefName", info.getDefinitionName());
        assertEquals(Optional.of("Desc"), info.getDescription());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), info.getClassAnnotation());
        assertTrue(info.getTopLevelConfiguration().isPresent());
        assertTrue(info.getNestedConfiguration().isPresent());
        assertEquals(Optional.of(TypeName.get(Long.class)), info.getParentTypeName());
    }
}

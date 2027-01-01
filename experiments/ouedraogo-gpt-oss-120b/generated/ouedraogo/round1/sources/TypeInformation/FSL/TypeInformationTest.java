package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;


import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import com.palantir.javapoet.TypeName;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class TypeInformationTest {

    /** Simple concrete implementation of {@link ITypeAttribute} used only for testing. */
    private static final class DummyAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;

        DummyAttribute(String javaName, String fhirName) {
            this.javaName = javaName;
            this.fhirName = fhirName;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return "elementId"; }
        @Override public IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return 0; }
        @Override public int getMax() { return 1; }
        @Override public TypeName getAttributeType() { return TypeName.get(String.class); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() { return com.google.common.collect.ImmutableList.of(); }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifier() { return false; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShortDefinition() { return Optional.empty(); }
        @Override public Optional<String> getBindingValueSet() { return Optional.empty(); }
    }

    /** Simple concrete implementation of {@link ITypeFixedValue} used only for testing. */
    private static final class DummyFixedValue implements ITypeFixedValue {
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;

        DummyFixedValue(String elementId, String elementPath, String localName, TypeName type) {
            this.elementId = elementId;
            this.elementPath = elementPath;
            this.localName = localName;
            this.type = type;
        }

        @Override public boolean isComplex() { return false; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return Optional.empty(); }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return ImmutableList.of(); }
    }

    @Test
    public void testBuilderAllFieldsSet() throws Exception {
        URI uri = new URI("http://example.org/resource");
        TypeName tn = TypeName.get(Integer.class);
        StructureDefinitionClassConfiguration topCfg = new StructureDefinitionClassConfiguration();
        NestedClassConfiguration nestedCfg = new NestedClassConfiguration();

        TypeInformation info = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(null)                // using null for IBaseResource (allowed by the class)
                .withElementId(Optional.of("elemId"))
                .withGenerated(true)
                .withTypeName(tn)
                .withDefinitionName("DefName")
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(topCfg))
                .withNestedConfiguration(Optional.of(nestedCfg))
                .withParentTypeName(Optional.of(TypeName.get(String.class)))
                .build();

        assertEquals(uri, info.getResourceURI());
        assertNull(info.getResource());
        assertEquals(Optional.of("elemId"), info.getElementId());
        assertTrue(info.isGenerated());
        assertEquals(tn, info.getTypeName());
        assertEquals("DefName", info.getDefinitionName());
        assertEquals(Optional.of("A description"), info.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), info.getClassAnnotation());
        assertEquals(Optional.of(topCfg), info.getTopLevelConfiguration());
        assertEquals(Optional.of(nestedCfg), info.getNestedConfiguration());
        assertEquals(Optional.of(TypeName.get(String.class)), info.getParentTypeName());

        // default collections must be empty
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    @Test
    public void testBuilderDefaultsAreEmptyOptionals() throws Exception {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(new URI("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        assertEquals(Optional.empty(), info.getElementId());
        assertEquals(Optional.empty(), info.getDescription());
        assertEquals(Optional.empty(), info.getClassAnnotation());
        assertEquals(Optional.empty(), info.getTopLevelConfiguration());
        assertEquals(Optional.empty(), info.getNestedConfiguration());
        assertEquals(Optional.empty(), info.getParentTypeName());
    }

    @Test
    public void testAddAndRetrieveAttributes() throws Exception {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(new URI("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        DummyAttribute attr1 = new DummyAttribute("javaName1", "fhirName1");
        DummyAttribute attr2 = new DummyAttribute("javaName2", "fhirName2");

        info.addAttribute(attr1);
        info.addAttribute(attr2);

        ImmutableList<ITypeAttribute> attrs = info.getAttributes();
        assertEquals(2, attrs.size());
        assertSame(attr1, attrs.get(0));
        assertSame(attr2, attrs.get(1));

        // verify immutability
        try {
            attrs.add(attr1);
            fail("Expected UnsupportedOperationException when modifying returned attributes list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testAddAndRetrieveFixedValues() throws Exception {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(new URI("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        DummyFixedValue fv1 = new DummyFixedValue("id1", "path1", "local1", TypeName.get(String.class));
        DummyFixedValue fv2 = new DummyFixedValue("id2", "path2", "local2", TypeName.get(Integer.class));

        info.addFixedValue(fv1);
        info.addFixedValue(fv2);

        ImmutableList<ITypeFixedValue> fixed = info.getFixedValues();
        assertEquals(2, fixed.size());
        assertSame(fv1, fixed.get(0));
        assertSame(fv2, fixed.get(1));

        // immutability check
        try {
            fixed.remove(0);
            fail("Expected UnsupportedOperationException when modifying returned fixed values list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testAddAndRetrieveNestedTypes() throws Exception {
        TypeInformation parent = TypeInformation.builder()
                .withResourceURI(new URI("urn:parent"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Parent")
                .build();

        TypeInformation child1 = TypeInformation.builder()
                .withResourceURI(new URI("urn:child1"))
                .withResource(null)
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Child1")
                .build();

        TypeInformation child2 = TypeInformation.builder()
                .withResourceURI(new URI("urn:child2"))
                .withResource(null)
                .withGenerated(true)
                .withTypeName(TypeName.get(Integer.class))
                .withDefinitionName("Child2")
                .build();

        parent.addNestedType(child1);
        parent.addNestedType(child2);

        ImmutableList<ITypeInformation> nested = parent.getNestedTypes();
        assertEquals(2, nested.size());
        assertSame(child1, nested.get(0));
        assertSame(child2, nested.get(1));

        // immutability check
        try {
            nested.clear();
            fail("Expected UnsupportedOperationException when modifying returned nested types list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testMultipleAdditionsPreserveOrderAcrossAllCollections() throws Exception {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(new URI("urn:test"))
                .withResource(null)
                .withGenerated(false)
                .withTypeName(TypeName.get(Object.class))
                .withDefinitionName("Def")
                .build();

        // attributes
        DummyAttribute a1 = new DummyAttribute("a1", "A1");
        DummyAttribute a2 = new DummyAttribute("a2", "A2");
        info.addAttribute(a1);
        info.addAttribute(a2);

        // fixed values
        DummyFixedValue f1 = new DummyFixedValue("f1", "F1", "L1", TypeName.get(String.class));
        DummyFixedValue f2 = new DummyFixedValue("f2", "F2", "L2", TypeName.get(Integer.class));
        info.addFixedValue(f1);
        info.addFixedValue(f2);

        // nested types
        TypeInformation n1 = TypeInformation.builder()
                .withResourceURI(new URI("urn:n1"))
                .withResource(null)
                .withGenerated(true)
                .withTypeName(TypeName.get(Long.class))
                .withDefinitionName("N1")
                .build();
        TypeInformation n2 = TypeInformation.builder()
                .withResourceURI(new URI("urn:n2"))
                .withResource(null)
                .withGenerated(true)
                .withTypeName(TypeName.get(Double.class))
                .withDefinitionName("N2")
                .build();
        info.addNestedType(n1);
        info.addNestedType(n2);

        // verify order
        ImmutableList<ITypeAttribute> attrs = info.getAttributes();
        assertEquals(a1, attrs.get(0));
        assertEquals(a2, attrs.get(1));

        ImmutableList<ITypeFixedValue> fixed = info.getFixedValues();
        assertEquals(f1, fixed.get(0));
        assertEquals(f2, fixed.get(1));

        ImmutableList<ITypeInformation> nested = info.getNestedTypes();
        assertEquals(n1, nested.get(0));
        assertEquals(n2, nested.get(1));
    }
}

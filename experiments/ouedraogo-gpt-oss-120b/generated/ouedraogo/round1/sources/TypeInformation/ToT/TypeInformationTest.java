package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;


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

    /** Minimal stub for {@link ITypeAttribute}. */
    private static class StubAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;

        StubAttribute(String javaName, String fhirName) {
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
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() { return ImmutableList.of(); }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifier() { return false; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShortDefinition() { return Optional.empty(); }
        @Override public Optional<String> getBindingValueSet() { return Optional.empty(); }
    }

    /** Minimal stub for {@link ITypeFixedValue}. */
    private static class StubFixedValue implements ITypeFixedValue {
        private final String elementId;
        private final TypeName type;

        StubFixedValue(String elementId, TypeName type) {
            this.elementId = elementId;
            this.type = type;
        }

        @Override public boolean isComplex() { return false; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return "path"; }
        @Override public String getLocalName() { return "local"; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return Optional.empty(); }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return ImmutableList.of(); }
    }

    /** Minimal anonymous {@link IBaseResource}. */
    private static final IBaseResource DUMMY_RESOURCE = new IBaseResource() {};

    private static final URI DUMMY_URI = URI.create("urn:test:resource");

    /** Helper to build a fully‑specified {@link TypeInformation} instance. */
    private static TypeInformation buildFullInstance() {
        return TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withElementId(Optional.of("elemId"))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("DefName")
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration()))
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration()))
                .withParentTypeName(Optional.of(TypeName.get(Integer.class)))
                .build();
    }

    @Test
    public void builderSetsAllSuppliedValues() {
        TypeInformation info = buildFullInstance();

        assertEquals(DUMMY_URI, info.getResourceURI());
        assertSame(DUMMY_RESOURCE, info.getResource());
        assertTrue(info.getElementId().isPresent());
        assertEquals("elemId", info.getElementId().get());
        assertTrue(info.isGenerated());
        assertEquals(TypeName.get(String.class), info.getTypeName());
        assertEquals("DefName", info.getDefinitionName());
        assertTrue(info.getDescription().isPresent());
        assertEquals("A description", info.getDescription().get());
        assertTrue(info.getClassAnnotation().isPresent());
        assertEquals(ClassAnnotation.RESOURCE, info.getClassAnnotation().get());
        assertTrue(info.getTopLevelConfiguration().isPresent());
        assertTrue(info.getNestedConfiguration().isPresent());
        assertTrue(info.getParentTypeName().isPresent());
        assertEquals(TypeName.get(Integer.class), info.getParentTypeName().get());

        // default collections must be empty
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    @Test
    public void builderUsesDefaultsWhenOptionalsNotProvided() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(Long.class))
                .withDefinitionName("OnlyRequired")
                .build();

        // Optional fields should be empty
        assertFalse(info.getElementId().isPresent());
        assertFalse(info.getDescription().isPresent());
        assertFalse(info.getClassAnnotation().isPresent());
        assertFalse(info.getTopLevelConfiguration().isPresent());
        assertFalse(info.getNestedConfiguration().isPresent());
        assertFalse(info.getParentTypeName().isPresent());

        // Primitive boolean defaults to false as set above
        assertFalse(info.isGenerated());
    }

    @Test
    public void addAttributeAndGetAttributesReturnImmutableCopy() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Test")
                .build();

        StubAttribute attr1 = new StubAttribute("javaName1", "fhirName1");
        StubAttribute attr2 = new StubAttribute("javaName2", "fhirName2");

        info.addAttribute(attr1);
        info.addAttribute(attr2);

        ImmutableList<ITypeAttribute> attrs = info.getAttributes();
        assertEquals(2, attrs.size());
        assertSame(attr1, attrs.get(0));
        assertSame(attr2, attrs.get(1));

        // Verify that the returned list is immutable – attempting to modify should throw
        try {
            attrs.add(new StubAttribute("x", "y"));
            fail("Expected UnsupportedOperationException when modifying returned attribute list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // Ensure internal list is not affected by external modification attempts
        assertEquals(2, info.getAttributes().size());
    }

    @Test
    public void addFixedValueAndGetFixedValuesReturnImmutableCopy() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Test")
                .build();

        StubFixedValue val1 = new StubFixedValue("id1", TypeName.get(Integer.class));
        StubFixedValue val2 = new StubFixedValue("id2", TypeName.get(Boolean.class));

        info.addFixedValue(val1);
        info.addFixedValue(val2);

        ImmutableList<ITypeFixedValue> vals = info.getFixedValues();
        assertEquals(2, vals.size());
        assertSame(val1, vals.get(0));
        assertSame(val2, vals.get(1));

        try {
            vals.remove(0);
            fail("Expected UnsupportedOperationException when modifying returned fixed‑value list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // internal state unchanged
        assertEquals(2, info.getFixedValues().size());
    }

    @Test
    public void addNestedTypeAndGetNestedTypesReturnImmutableCopy() {
        TypeInformation parent = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Parent")
                .build();

        TypeInformation child = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(Long.class))
                .withDefinitionName("Child")
                .build();

        parent.addNestedType(child);

        ImmutableList<ITypeInformation> nested = parent.getNestedTypes();
        assertEquals(1, nested.size());
        assertSame(child, nested.get(0));

        try {
            nested.clear();
            fail("Expected UnsupportedOperationException when modifying returned nested‑type list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // internal list still contains the child
        assertEquals(1, parent.getNestedTypes().size());
    }

    @Test
    public void equalsAndHashCodeRespectAllFields() {
        TypeInformation a = buildFullInstance();
        TypeInformation b = buildFullInstance();

        // they are built with identical data → should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a single field and equality must break
        TypeInformation c = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withElementId(Optional.of("different"))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("DefName")
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(new StructureDefinitionClassConfiguration()))
                .withNestedConfiguration(Optional.of(new NestedClassConfiguration()))
                .withParentTypeName(Optional.of(TypeName.get(Integer.class)))
                .build();

        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void addingNullAttributeDoesNotThrowButIsReturnedInList() {
        // The API does not forbid null, so we verify the current behaviour.
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Test")
                .build();

        info.addAttribute(null);
        ImmutableList<ITypeAttribute> attrs = info.getAttributes();
        assertEquals(1, attrs.size());
        assertNull(attrs.get(0));
    }

    @Test
    public void addingNullFixedValueDoesNotThrowButIsReturnedInList() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Test")
                .build();

        info.addFixedValue(null);
        ImmutableList<ITypeFixedValue> vals = info.getFixedValues();
        assertEquals(1, vals.size());
        assertNull(vals.get(0));
    }

    @Test
    public void addingNullNestedTypeDoesNotThrowButIsReturnedInList() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(DUMMY_URI)
                .withResource(DUMMY_RESOURCE)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Test")
                .build();

        info.addNestedType(null);
        ImmutableList<ITypeInformation> nested = info.getNestedTypes();
        assertEquals(1, nested.size());
        assertNull(nested.get(0));
    }
}

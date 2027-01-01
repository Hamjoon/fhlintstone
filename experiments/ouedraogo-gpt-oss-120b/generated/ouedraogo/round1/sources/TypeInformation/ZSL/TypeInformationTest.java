package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TypeInformationTest {

    /** Simple stub for {@link IElementDefinitionAccessor}. */
    private static class DummyElementAccessor implements IElementDefinitionAccessor {
        // No behaviour needed for the tests.
    }

    /** Simple stub for {@link IMappedType}. */
    private static class DummyMappedType implements IMappedType {
        // No behaviour needed for the tests.
    }

    /** Minimal implementation of {@link ITypeAttribute} used in the tests. */
    private static class SimpleAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final IElementDefinitionAccessor element;
        private final int min;
        private final int max;
        private final TypeName attributeType;
        private final ImmutableList<IMappedType> modelTypes;
        private final boolean extension;
        private final boolean modifier;
        private final Optional<String> extensionUrl;
        private final Optional<String> definition;
        private final Optional<String> shortDefinition;
        private final Optional<String> bindingValueSet;

        SimpleAttribute(String javaName, String fhirName) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = "elem-" + javaName;
            this.element = new DummyElementAccessor();
            this.min = 0;
            this.max = 1;
            this.attributeType = TypeName.get(String.class);
            this.modelTypes = ImmutableList.of(new DummyMappedType());
            this.extension = false;
            this.modifier = false;
            this.extensionUrl = Optional.empty();
            this.definition = Optional.empty();
            this.shortDefinition = Optional.empty();
            this.bindingValueSet = Optional.empty();
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public IElementDefinitionAccessor getElement() { return element; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Minimal implementation of {@link ITypeFixedValue} used in the tests. */
    private static class SimpleFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;

        SimpleFixedValue(boolean complex, String elementId, TypeName type) {
            this.complex = complex;
            this.elementId = elementId;
            this.elementPath = elementId + ".path";
            this.localName = elementId + ".local";
            this.type = type;
            this.value = Optional.empty();
        }

        @Override public boolean isComplex() { return complex; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return value; }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return ImmutableList.of(); }
    }

    /** Helper to create a minimal {@link TypeInformation} instance with required fields only. */
    private static TypeInformation minimalInstance() {
        return TypeInformation.builder()
                .withResourceURI(URI.create("urn:test:resource"))
                .withResource(new Patient())
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("TestDefinition")
                .build();
    }

    @Test
    public void testBuilderDefaultsAndGetters() {
        TypeInformation ti = minimalInstance();

        assertEquals(URI.create("urn:test:resource"), ti.getResourceURI());
        assertTrue(ti.getResource() instanceof Patient);
        assertFalse(ti.isGenerated());
        assertEquals(TypeName.get(String.class), ti.getTypeName());
        assertEquals("TestDefinition", ti.getDefinitionName());

        // Optional fields should be empty by default
        assertEquals(Optional.empty(), ti.getElementId());
        assertEquals(Optional.empty(), ti.getDescription());
        assertEquals(Optional.empty(), ti.getClassAnnotation());
        assertEquals(Optional.empty(), ti.getTopLevelConfiguration());
        assertEquals(Optional.empty(), ti.getNestedConfiguration());
        assertEquals(Optional.empty(), ti.getParentTypeName());

        // Collections should be empty
        assertTrue(ti.getAttributes().isEmpty());
        assertTrue(ti.getFixedValues().isEmpty());
        assertTrue(ti.getNestedTypes().isEmpty());
    }

    @Test
    public void testOptionalFieldsSetViaBuilder() {
        StructureDefinitionClassConfiguration topConfig = new StructureDefinitionClassConfiguration();
        NestedClassConfiguration nestedConfig = new NestedClassConfiguration();

        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test:opt"))
                .withResource(new Patient())
                .withGenerated(true)
                .withTypeName(TypeName.get(Integer.class))
                .withDefinitionName("OptDef")
                .withElementId(Optional.of("elemId"))
                .withDescription(Optional.of("A description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withTopLevelConfiguration(Optional.of(topConfig))
                .withNestedConfiguration(Optional.of(nestedConfig))
                .withParentTypeName(Optional.of(TypeName.get(Long.class)))
                .build();

        assertEquals(Optional.of("elemId"), ti.getElementId());
        assertEquals(Optional.of("A description"), ti.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), ti.getClassAnnotation());
        assertEquals(Optional.of(topConfig), ti.getTopLevelConfiguration());
        assertEquals(Optional.of(nestedConfig), ti.getNestedConfiguration());
        assertEquals(Optional.of(TypeName.get(Long.class)), ti.getParentTypeName());
    }

    @Test
    public void testAddAttributeAndImmutability() {
        TypeInformation ti = minimalInstance();
        SimpleAttribute attr = new SimpleAttribute("javaName", "fhirName");

        ti.addAttribute(attr);

        ImmutableList<ITypeAttribute> attrsFirst = ti.getAttributes();
        assertThat(attrsFirst, hasSize(1));
        assertSame(attr, attrsFirst.get(0));

        // The list returned must be immutable
        try {
            attrsFirst.add(new SimpleAttribute("another", "another"));
            fail("Expected UnsupportedOperationException when modifying immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Adding another attribute should not affect the previously obtained list
        SimpleAttribute attr2 = new SimpleAttribute("java2", "fhir2");
        ti.addAttribute(attr2);
        assertThat(ti.getAttributes(), contains(attr, attr2));
        assertThat(attrsFirst, hasSize(1)); // still the old snapshot
    }

    @Test
    public void testAddFixedValueAndImmutability() {
        TypeInformation ti = minimalInstance();
        SimpleFixedValue fv = new SimpleFixedValue(false, "fixed1", TypeName.get(Boolean.class));

        ti.addFixedValue(fv);

        ImmutableList<ITypeFixedValue> fvFirst = ti.getFixedValues();
        assertThat(fvFirst, hasSize(1));
        assertSame(fv, fvFirst.get(0));

        // Verify immutability
        try {
            fvFirst.add(new SimpleFixedValue(true, "fixed2", TypeName.get(Integer.class)));
            fail("Expected UnsupportedOperationException when modifying immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Add another fixed value and ensure snapshot remains unchanged
        SimpleFixedValue fv2 = new SimpleFixedValue(true, "fixed2", TypeName.get(Integer.class));
        ti.addFixedValue(fv2);
        assertThat(ti.getFixedValues(), contains(fv, fv2));
        assertThat(fvFirst, hasSize(1));
    }

    @Test
    public void testAddNestedTypeAndImmutability() {
        TypeInformation parent = minimalInstance();
        TypeInformation child = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test:child"))
                .withResource(new Patient())
                .withGenerated(false)
                .withTypeName(TypeName.get(Double.class))
                .withDefinitionName("ChildDef")
                .build();

        parent.addNestedType(child);

        ImmutableList<ITypeInformation> nestedFirst = parent.getNestedTypes();
        assertThat(nestedFirst, hasSize(1));
        assertSame(child, nestedFirst.get(0));

        // Immutability test
        try {
            nestedFirst.add(minimalInstance());
            fail("Expected UnsupportedOperationException when modifying immutable nested list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Add another nested type and check snapshot
        TypeInformation child2 = TypeInformation.builder()
                .withResourceURI(URI.create("urn:test:child2"))
                .withResource(new Patient())
                .withGenerated(false)
                .withTypeName(TypeName.get(Float.class))
                .withDefinitionName("Child2Def")
                .build();

        parent.addNestedType(child2);
        assertThat(parent.getNestedTypes(), contains(child, child2));
        assertThat(nestedFirst, hasSize(1));
    }

    @Test
    public void testEqualsAndHashCodeBehaviour() {
        TypeInformation ti1 = minimalInstance();
        TypeInformation ti2 = minimalInstance();

        // Both have the same data and empty mutable collections → equal
        assertEquals(ti1, ti2);
        assertEquals(ti1.hashCode(), ti2.hashCode());

        // Adding an attribute to one breaks equality because attributeList participates in Lombok's equals
        ti1.addAttribute(new SimpleAttribute("a", "b"));
        assertNotEquals(ti1, ti2);
        assertNotEquals(ti1.hashCode(), ti2.hashCode());

        // Symmetric check after adding same attribute to the second instance
        ti2.addAttribute(new SimpleAttribute("a", "b"));
        assertEquals(ti1, ti2);
        assertEquals(ti1.hashCode(), ti2.hashCode());
    }
}

/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWithString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWithString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test suite for {@link DependencyNode}.
 */
public class DependencyNodeTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI VALUE_SET_URI = URI.create("http://example.com/fhir/ValueSet/lab-codes");
    private static final URI OTHER_URI = URI.create("http://example.com/fhir/ValueSet/other-codes");

    // ------------------------------------------------------------------
    // Builder defaults
    // ------------------------------------------------------------------

    @Test
    public void testBuilderDefaultsToEmptyOptionals() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertThat(node.getResourceURI(), is(equalTo(PATIENT_URI)));
        assertThat(node.getResource(), is(Optional.empty()));
        assertThat(node.getResourceType(), is(Optional.empty()));
        assertThat(node.getFrameworkType(), is(Optional.empty()));
    }

    @Test
    public void testEmptyBuilderProducesEmptyOptionals() {
        final DependencyNode node = DependencyNode.builder().build();

        assertNull(node.getResourceURI());
        assertThat(node.getResource(), is(Optional.empty()));
        assertThat(node.getResourceType(), is(Optional.empty()));
        assertThat(node.getFrameworkType(), is(Optional.empty()));
    }

    @Test
    public void testBuilderAllowsNullResourceURI() {
        final DependencyNode node = DependencyNode.builder().build();

        assertNull("resourceURI is not wrapped in an Optional and may therefore be null", node.getResourceURI());
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    @Test
    public void testGetResourceURI() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(VALUE_SET_URI).build();

        assertSame(VALUE_SET_URI, node.getResourceURI());
        assertThat(node.getResourceURI().toString(), is(equalTo(VALUE_SET_URI.toString())));
    }

    @Test
    public void testGetResource() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).withResource(resource).build();

        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
    }

    @Test
    public void testGetResourceType() {
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResourceType(FhirResourceType.VALUE_SET)
                .build();

        assertTrue(node.getResourceType().isPresent());
        assertSame(FhirResourceType.VALUE_SET, node.getResourceType().get());
    }

    @Test
    public void testGetFrameworkType() {
        final TypeName typeName = TypeName.get(String.class);
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(typeName)
                .build();

        assertTrue(node.getFrameworkType().isPresent());
        assertSame(typeName, node.getFrameworkType().get());
        assertEquals("java.lang.String", node.getFrameworkType().get().toString());
    }

    @Test
    public void testGetFrameworkTypePrimitive() {
        final TypeName typeName = TypeName.get(int.class);
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(typeName)
                .build();

        assertTrue(node.getFrameworkType().isPresent());
        assertEquals("int", node.getFrameworkType().get().toString());
    }

    @Test
    public void testAllValuesSet() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final TypeName typeName = TypeName.get(String.class);

        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.VALUE_SET)
                .withFrameworkType(typeName)
                .build();

        assertThat(node.getResourceURI(), is(equalTo(VALUE_SET_URI)));
        assertSame(resource, node.getResource().get());
        assertSame(FhirResourceType.VALUE_SET, node.getResourceType().get());
        assertSame(typeName, node.getFrameworkType().get());
    }

    @Test
    public void testBuilderValuesCanBeOverwritten() {
        final IBaseResource firstResource = Mockito.mock(IBaseResource.class);
        final IBaseResource secondResource = Mockito.mock(IBaseResource.class);

        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(firstResource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(TypeName.get(String.class))
                .withResourceURI(VALUE_SET_URI)
                .withResource(secondResource)
                .withResourceType(FhirResourceType.CONCEPT_MAP)
                .withFrameworkType(TypeName.get(int.class))
                .build();

        assertEquals(VALUE_SET_URI, node.getResourceURI());
        assertSame(secondResource, node.getResource().get());
        assertSame(FhirResourceType.CONCEPT_MAP, node.getResourceType().get());
        assertEquals("int", node.getFrameworkType().get().toString());
    }

    @Test
    public void testResourceMustNotBeNull() {
        try {
            DependencyNode.builder().withResourceURI(PATIENT_URI).withResource(null).build();
            fail("Expected a NullPointerException for a null resource");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testResourceTypeMustNotBeNull() {
        try {
            DependencyNode.builder().withResourceURI(PATIENT_URI).withResourceType(null).build();
            fail("Expected a NullPointerException for a null resource type");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testFrameworkTypeMustNotBeNull() {
        try {
            DependencyNode.builder().withResourceURI(PATIENT_URI).withFrameworkType(null).build();
            fail("Expected a NullPointerException for a null framework type");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // Interface contract
    // ------------------------------------------------------------------

    @Test
    public void testIsAnIDependencyNode() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(TypeName.get(String.class))
                .build();

        assertTrue(node instanceof IDependencyNode);

        final IDependencyNode asInterface = node;
        assertEquals(PATIENT_URI, asInterface.getResourceURI());
        assertSame(resource, asInterface.getResource().get());
        assertSame(FhirResourceType.STRUCTURE_DEFINITION, asInterface.getResourceType().get());
        assertEquals(TypeName.get(String.class), asInterface.getFrameworkType().get());
    }

    @Test
    public void testInterfaceWithEmptyOptionals() {
        final IDependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertEquals(PATIENT_URI, node.getResourceURI());
        assertFalse(node.getResource().isPresent());
        assertFalse(node.getResourceType().isPresent());
        assertFalse(node.getFrameworkType().isPresent());
    }

    @Test
    public void testAllFhirResourceTypesCanBeUsed() {
        for (final FhirResourceType type : FhirResourceType.values()) {
            final DependencyNode node = DependencyNode.builder()
                    .withResourceURI(URI.create("http://example.com/fhir/" + type.name()))
                    .withResourceType(type)
                    .build();

            assertSame(type, node.getResourceType().get());
        }
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringWithoutFrameworkType() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        final String result = node.toString();

        assertThat(result, is(equalTo("DependencyNode [resourceURI=" + PATIENT_URI + "]")));
        assertThat(result, startsWithString("DependencyNode [resourceURI="));
        assertThat(result, endsWithString("]"));
        assertThat(result, containsString(PATIENT_URI.toString()));
        assertThat(result, not(containsString("frameworkType")));
    }

    @Test
    public void testToStringWithFrameworkType() {
        final TypeName typeName = TypeName.get(String.class);
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(typeName)
                .build();

        final String result = node.toString();

        assertThat(result,
                is(equalTo("DependencyNode [resourceURI=" + PATIENT_URI + ", frameworkType" + typeName + "]")));
        assertThat(result, containsString("frameworkType"));
        assertThat(result, containsString("java.lang.String"));
    }

    @Test
    public void testToStringIgnoresResourceAndResourceType() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final DependencyNode node = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.VALUE_SET)
                .build();

        final String result = node.toString();

        assertThat(result, is(equalTo("DependencyNode [resourceURI=" + VALUE_SET_URI + "]")));
        assertThat(result, not(containsString(FhirResourceType.VALUE_SET.toString())));
    }

    @Test
    public void testToStringWithNullResourceURI() {
        final DependencyNode node = DependencyNode.builder().build();

        assertThat(node.toString(), is(equalTo("DependencyNode [resourceURI=null]")));
    }

    @Test
    public void testToStringIsStableAndNotNull() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertNotNull(node.toString());
        assertEquals(node.toString(), node.toString());
        assertThat(node.toString(), is(notNullValue()));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsWithIdenticalValues() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final TypeName typeName = TypeName.get(String.class);

        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(typeName)
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(typeName)
                .build();

        assertEquals(one, other);
        assertEquals(other, one);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testEqualsIsReflexive() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertEquals(node, node);
    }

    @Test
    public void testEqualsWithDefaults() {
        final DependencyNode one = DependencyNode.builder().withResourceURI(PATIENT_URI).build();
        final DependencyNode other = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertEquals(one, other);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testEqualsWithNull() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertFalse(node.equals(null));
    }

    @Test
    public void testEqualsWithOtherType() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertFalse(node.equals("DependencyNode [resourceURI=" + PATIENT_URI + "]"));
        assertFalse(node.equals(new Object()));
    }

    @Test
    public void testNotEqualsDifferentResourceURI() {
        final DependencyNode one = DependencyNode.builder().withResourceURI(PATIENT_URI).build();
        final DependencyNode other = DependencyNode.builder().withResourceURI(OTHER_URI).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsDifferentResource() {
        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Mockito.mock(IBaseResource.class))
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(Mockito.mock(IBaseResource.class))
                .build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsDifferentResourceType() {
        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResourceType(FhirResourceType.VALUE_SET)
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResourceType(FhirResourceType.CODE_SYSTEM)
                .build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsDifferentFrameworkType() {
        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(TypeName.get(String.class))
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(TypeName.get(int.class))
                .build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsPresentVersusEmptyFrameworkType() {
        final DependencyNode present = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withFrameworkType(TypeName.get(String.class))
                .build();
        final DependencyNode empty = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        assertNotEquals(present, empty);
        assertNotEquals(empty, present);
    }

    @Test
    public void testHashCodeIsConsistent() {
        final DependencyNode node = DependencyNode.builder().withResourceURI(PATIENT_URI).build();

        final int first = node.hashCode();
        final int second = node.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testEqualNodesHaveEqualHashCodesForAllFields() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final TypeName typeName = TypeName.get(String.class);

        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.CONCEPT_MAP)
                .withFrameworkType(typeName)
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(VALUE_SET_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.CONCEPT_MAP)
                .withFrameworkType(typeName)
                .build();

        assertEquals(one, other);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testNodesWithDifferentURIsAreNotEqualEvenWithSameOtherFields() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final TypeName typeName = TypeName.get(String.class);

        final DependencyNode one = DependencyNode.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(typeName)
                .build();
        final DependencyNode other = DependencyNode.builder()
                .withResourceURI(OTHER_URI)
                .withResource(resource)
                .withResourceType(FhirResourceType.STRUCTURE_DEFINITION)
                .withFrameworkType(typeName)
                .build();

        assertNotEquals(one, other);
    }
}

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
package de.fhlintstone.systemtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.StringType;

/**
 * Implementation of the tests of the aspects of the behavior of a class
 * generated for a StructureDefinition that are related to a repeating
 * attribute of a primitive type.
 *
 * Since the class under test will be derived from {@link DomainResource}, that is what
 * the object under test is called throughout this class.
 *
 * @param <T1> the generated type under test (the domain resource type)
 * @param <T2> the type of the attribute under test (e.g. {@link StringType})
 * @param <T3> the primitive type of the value the attribute carries (e.g {@link String})
 *
 */
@Builder(setterPrefix = "with")
public class MultiplePrimitiveDomainResourceAttributeTester<T1 extends DomainResource, T2 extends Element, T3> {

    /**
     * The name of the attribute under test.
     */
    @Getter
    @NonNull
    private final String attributeName;

    /**
     * The expected individual names of the properties.
     * If not set, the attributeName will be used.
     */
    @Getter
    private List<String> propertyNames;

    /**
     * The expected type code of the attribute.
     */
    @Getter
    @NonNull
    private String attributeTypeCode;

    /**
     * The expected individual type codes of the property.
     * If not set, the attributeTypeCode will be used.
     */
    @Getter
    private List<String> propertyTypeCodes;

    /**
     * The expected minimum cardinality
     */
    @Getter
    @NonNull
    private Integer attributeMinCardinality;

    /**
     * The expected maximum cardinality.
     */
    @Getter
    @NonNull
    private Integer attributeMaxCardinality;

    /**
     * Creates a new domain resource (object under test).
     */
    @Getter
    @NonNull
    private final Supplier<T1> domainResourceSupplier;

    /**
     * Creates a new empty instance of the type of the attribute under test.
     */
    @Getter
    @NonNull
    private final Supplier<T2> attributeSupplier;

    /**
     * Provides one of two mutually different values to perform tests.
     */
    @Getter
    @NonNull
    private final T3 valueRed;

    /**
     * Provides one of two mutually different values to perform tests.
     */
    @Getter
    @NonNull
    private final T3 valueBlue;

    /**
     * The method used to add an initial instance to the attribute (e.g.
     * {@link Address#addLineElement()}).
     */
    @Getter
    @NonNull
    private final Function<T1, T2> addInitialMethod;

    /**
     * The method used to add an instance to the attribute based on a primitive
     * value (e.g. {@link Address#addLine(String)}).
     */
    @Getter
    @NonNull
    private final BiFunction<T1, T2, T1> addWithValueMethod;

    /**
     * The method used to perform an existence check (e.g.
     * {@link Address#hasLine()}).
     */
    @Getter
    @NonNull
    private final Predicate<T1> hasMethod;

    /**
     * The method used to retrieve the list of values (e.g.
     * {@link Address#getLine()}).
     */
    @Getter
    @NonNull
    private final Function<T1, List<T2>> getMethod;

    /**
     * The method used to retrieve the first domainResource list of values. This method
     * will auto-create an domainResource if necessary.
     */
    @Getter
    @NonNull
    private final Function<T1, T2> getFirstRepMethod;

    /**
     * The method used to change the entire list of values (e.g.
     * {@link Address#setLine(List)}).
     */
    @Getter
    @NonNull
    private final BiConsumer<T1, List<T2>> setMethod;

    /**
     * The method of the attribute type to set its value from the primitive type
     * (e.h. {@link StringType#getValue()}).
     */
    @Getter
    @NonNull
    private final Function<T2, T3> attributeGetMethod;

    /**
     * The method of the attribute type to retrieve its value as the primitive type
     * (e.h. {@link StringType#setValue()}).
     */
    @Getter
    @NonNull
    private final BiConsumer<T2, T3> attributeSetMethod;

    /**
     * Executes the tests.
     */
    public void runTests() {
        testHasGetSet();
        testAddInitial();
        testAddWithValue();
        testAddNullValue();
        testAddChild();
        testGetFirstRep();
        testGetNamedPropertyWithoutHash();
        testGetNamedPropertyWithHash();
        testGetProperty();
        testGetTypesForProperty();
        testCopy();
        testIsEmpty();
        testEqualsDeep();
        testEqualsShallow();
        testListChildren();
        testMakeProperty();
        testRemoveChild();
        testSetPropertyWithoutHash();
        testSetPropertyWithHash();
    }

    /**
     * Ensures that the accessors that use a list type of the primitive type
     * (getAttribute, hasAttribute, setAttribute) work correctly.
     */
    private void testHasGetSet() {
        var domainResource = this.domainResourceSupplier.get();
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... before adding value")
                .isFalse();
        var attribute = attributeSupplier.get();
        attributeSetMethod.accept(attribute, valueRed);
        this.setMethod.accept(domainResource, List.of(attribute));
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an initial attribute values works
     * correctly.
     */
    private void testAddInitial() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an attribute value based on a primitive
     * value works correctly.
     */
    private void testAddWithValue() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = attributeSupplier.get();
        attributeSetMethod.accept(attribute, valueRed);
        var domainResource2 = this.addWithValueMethod.apply(domainResource, attribute);
        assertThat(domainResource2).as("reference returned from add...").isSameAs(domainResource);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an attribute value based on a primitive
     * value handles null values correctly.
     */
    private void testAddNullValue() {
        var domainResource = this.domainResourceSupplier.get();
        var domainResource2 = this.addWithValueMethod.apply(domainResource, null);
        assertThat(domainResource2).as("reference returned from add...").isSameAs(domainResource);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after attempting to add null value")
                .isFalse();
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after attempting to add null value")
                .isEmpty();
    }

    /**
     * Ensures that the generic method to add a child object
     * ({@link DomainResource#addChild(String)}) correctly creates a new initial instance
     * of the attribute type.
     */
    private void testAddChild() {
        var domainResource = this.domainResourceSupplier.get();
        @SuppressWarnings("unchecked")
        var attribute = (T2) domainResource.addChild(this.attributeName);
        attributeSetMethod.accept(attribute, valueRed);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to get the first repetition of the list works
     * correctly.
     */
    private void testGetFirstRep() {
        var domainResource = this.domainResourceSupplier.get();
        var attributeRed = this.getFirstRepMethod.apply(domainResource);
        attributeSetMethod.accept(attributeRed, valueRed);
        assertThat(this.getFirstRepMethod.apply(domainResource))
                .as("result of get...FirstRep after adding first value")
                .isEqualTo(attributeRed);
        var attributeBlue = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attributeBlue, valueBlue);
        assertThat(this.getFirstRepMethod.apply(domainResource))
                .as("result of get...FirstRep after adding second value")
                .isEqualTo(attributeRed);
    }

    /**
     * Ensures that the generic method {@link DomainResource#getNamedProperty(String)}
     * returns a correct initial property object.
     */
    void testGetNamedPropertyWithoutHash() {
        var names = propertyNames != null ? propertyNames : List.of(attributeName);
        for (var propertyName : names) {
            var domainResource = this.domainResourceSupplier.get();
            var property = domainResource.getNamedProperty(propertyName);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(propertyName);
            assertThat(property.getTypeCode())
                    .as("type code of property generated for attribute")
                    .isEqualTo(this.attributeTypeCode);
            assertThat(property.getMinCardinality())
                    .as("minimum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMinCardinality);
            assertThat(property.getMaxCardinality())
                    .as("maximum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMaxCardinality);
            assertThat(property.hasValues())
                    .as("result of hasValues of property before setting a value")
                    .isFalse();
            assertThat(property.getValues())
                    .as("result of getValues of property before setting a value")
                    .isEmpty();
        }
    }

    /**
     * Ensures that the generic method {@link DomainResource#getNamedProperty(int, String, boolean)}
     * returns a correct initial property object.
     */
    void testGetNamedPropertyWithHash() {
        var names = propertyNames != null ? propertyNames : List.of(attributeName);
        for (var propertyName : names) {
            var domainResource = this.domainResourceSupplier.get();
            var property = domainResource.getNamedProperty(propertyName.hashCode(), propertyName, false);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(propertyName);
            assertThat(property.getTypeCode())
                    .as("type code of property generated for attribute")
                    .isEqualTo(this.attributeTypeCode);
            assertThat(property.getMinCardinality())
                    .as("minimum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMinCardinality);
            assertThat(property.getMaxCardinality())
                    .as("maximum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMaxCardinality);
            assertThat(property.hasValues())
                    .as("result of hasValues of property before setting a value")
                    .isFalse();
            assertThat(property.getValues())
                    .as("result of getValues of property before setting a value")
                    .isEmpty();
        }
    }

    /**
     * Ensures that {@link DomainResource#getProperty(int, String, boolean)} correctly
     * reacts to a write access to the attribute.
     */
    void testGetProperty() {
        var domainResource = this.domainResourceSupplier.get();
        final var hash = this.attributeName.hashCode();

        var properties = domainResource.getProperty(hash, this.attributeName, true);
        assertThat(properties).as("properties before value is set").isEmpty();

        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);
        properties = domainResource.getProperty(hash, this.attributeName, true);
        assertThat(properties)
                .singleElement()
                .as("value of property")
                .usingRecursiveComparison()
                .isEqualTo(attribute);
    }

    /**
     * Ensures that the method {@link DomainResource#getTypesForProperty(int, String)}
     * returns the correct type information.
     */
    private void testGetTypesForProperty() {
        var domainResource = this.domainResourceSupplier.get();
        final var hash = this.attributeName.hashCode();
        if (propertyTypeCodes != null) {
            assertThat(domainResource.getTypesForProperty(hash, attributeName))
                    .as("types reported for property")
                    .containsAll(propertyTypeCodes);
        } else {
            assertThat(domainResource.getTypesForProperty(hash, attributeName))
                    .as("types reported for property")
                    .containsExactly(attributeTypeCode);
        }
    }

    /**
     * Ensures that the method {@link DomainResource#copy()} correctly copies the value of
     * the attribute.
     */
    private void testCopy() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);

        @SuppressWarnings("unchecked")
        T1 domainResourceCopy = (T1) domainResource.copy();

        // DateTimeTypes might differ in the time zone naming when cloned (Europe/Berlin vs. GMT+01:00)
        BiPredicate<DateTimeType, DateTimeType> dateTimeComparison = (d1, d2) -> d1.equalsShallow(d2);

        assertThat(this.hasMethod.test(domainResourceCopy))
                .as("result of has... after copying domainResource")
                .isTrue();
        assertThat(this.getMethod.apply(domainResourceCopy))
                .as("result of get... after copying domainResource")
                .singleElement()
                .usingRecursiveComparison()
                .withEqualsForType(dateTimeComparison, DateTimeType.class)
                .isEqualTo(attribute);
    }

    /**
     * Ensures that the method {@link DomainResource#isEmpty()} correctly considers the
     * attribute under test.
     */
    private void testIsEmpty() {
        var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.isEmpty())
                .as("result of isEmpty after creation")
                .isTrue();
        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);
        assertThat(domainResource.isEmpty())
                .as("result of isEmpty after setting a value")
                .isFalse();
    }

    /**
     * Ensures that the method
     * {@link DomainResource#equalsDeep(org.hl7.fhir.r4.model.Base)} correctly considers
     * the attribute under test.
     */
    private void testEqualsDeep() {
        var domainResourceRed = this.domainResourceSupplier.get();
        var domainResourceBlue = this.domainResourceSupplier.get();
        assertThat(domainResourceRed.equalsDeep(domainResourceBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        var attributeRed = addInitialMethod.apply(domainResourceRed);
        attributeSetMethod.accept(attributeRed, valueRed);
        var attributeBlue = addInitialMethod.apply(domainResourceBlue);
        attributeSetMethod.accept(attributeBlue, valueBlue);
        assertThat(domainResourceRed.equalsDeep(domainResourceBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        attributeSetMethod.accept(attributeBlue, valueRed);
        assertThat(domainResourceRed.equalsDeep(domainResourceBlue))
                .as("result of equalsDeep when comparing two identical objects")
                .isTrue();
    }

    /**
     * Ensures that the method
     * {@link DomainResource#equalsShallow(org.hl7.fhir.r4.model.Base)} correctly considers
     * the attribute under test.
     */
    private void testEqualsShallow() {
        var domainResourceRed = this.domainResourceSupplier.get();
        var domainResourceBlue = this.domainResourceSupplier.get();
        assertThat(domainResourceRed.equalsShallow(domainResourceBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        var attributeRed = addInitialMethod.apply(domainResourceRed);
        attributeSetMethod.accept(attributeRed, valueRed);
        var attributeBlue = addInitialMethod.apply(domainResourceBlue);
        attributeSetMethod.accept(attributeBlue, valueBlue);
        assertThat(domainResourceRed.equalsShallow(domainResourceBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        attributeSetMethod.accept(attributeBlue, valueRed);
        assertThat(domainResourceRed.equalsShallow(domainResourceBlue))
                .as("result of equalsDeep when comparing two identical objects")
                .isTrue();
    }

    /**
     * Ensures that the method {@link DomainResource#children()} (which internally calls
     * the overridden method <code>listChildren</code>) correctly considers the
     * attribute under test.
     */
    private void testListChildren() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);

        var isChoiceField = (propertyTypeCodes != null) && (!propertyTypeCodes.isEmpty());
        var propertyName = isChoiceField ? attributeName + "[x]" : attributeName;
        var children = domainResource.children();
        assertThat(children)
                .filteredOn(c -> c.getName().equals(propertyName))
                .as("list of child elements with attribute name %s", propertyName)
                .singleElement()
                .satisfies(property -> {
                    assertThat(property.getTypeCode())
                            .as("type code of property generated for attribute")
                            .isEqualTo(this.attributeTypeCode);
                    assertThat(property.getMinCardinality())
                            .as("minimum cardinality of property generated for attribute")
                            .isEqualTo(this.attributeMinCardinality);
                    assertThat(property.getMaxCardinality())
                            .as("maximum cardinality of property generated for attribute")
                            .isEqualTo(this.attributeMaxCardinality);
                    assertThat(property.hasValues())
                            .as("result of hasValues of property")
                            .isTrue();
                    assertThat(property.getValues())
                            .singleElement()
                            .as("value of property")
                            .usingRecursiveComparison()
                            .isEqualTo(attribute);
                });
    }

    /**
     * Ensures that the method {@link DomainResource#makeProperty(int, String)} correctly
     * returns the representation of the attribute under test.
     */
    private void testMakeProperty() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = attributeSupplier.get();
        var isChoiceField = (propertyTypeCodes != null) && (!propertyTypeCodes.isEmpty());
        var propertyName = isChoiceField ? attributeName + "[x]" : attributeName;
        var property = domainResource.makeProperty(propertyName.hashCode(), propertyName);
        if (isChoiceField) {
            // for choice fields, auto-creation is not possible
            assertThat(property).isNull();
        } else {
            assertThat(property).usingRecursiveComparison().isEqualTo(attribute);
        }
    }

    /**
     * Ensures that the method
     * {@link DomainResource#removeChild(String, org.hl7.fhir.r4.model.Base)} correctly
     * handles the attribute under test.
     */
    private void testRemoveChild() {
        var domainResource = this.domainResourceSupplier.get();
        var attribute = addInitialMethod.apply(domainResource);
        attributeSetMethod.accept(attribute, valueRed);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... before removing value")
                .isTrue();
        domainResource.removeChild(attributeName, attribute);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... after removing value")
                .isFalse();
    }

    /**
     * Ensures that the method
     * {@link DomainResource#setProperty(String, org.hl7.fhir.r4.model.Base)} correctly
     * transfers the value of the attribute under test.
     */
    private void testSetPropertyWithoutHash() {
        var domainResource = this.domainResourceSupplier.get();
        var propertyRed = this.attributeSupplier.get();
        attributeSetMethod.accept(propertyRed, valueRed);
        domainResource.setProperty(attributeName, propertyRed);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        var propertyBlue = this.attributeSupplier.get();
        attributeSetMethod.accept(propertyBlue, valueBlue);
        domainResource.setProperty(attributeName, propertyBlue);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding second value")
                .containsExactly(propertyRed, propertyBlue);
    }

    /**
     * Ensures that the method
     * {@link DomainResource#setProperty(int, String, org.hl7.fhir.r4.model.Base)} correctly
     * transfers the value of the attribute under test.
     */
    private void testSetPropertyWithHash() {
        var domainResource = this.domainResourceSupplier.get();
        var propertyRed = this.attributeSupplier.get();
        attributeSetMethod.accept(propertyRed, valueRed);
        domainResource.setProperty(attributeName.hashCode(), attributeName, propertyRed);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        var propertyBlue = this.attributeSupplier.get();
        attributeSetMethod.accept(propertyBlue, valueBlue);
        domainResource.setProperty(attributeName.hashCode(), attributeName, propertyBlue);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding second value")
                .containsExactly(propertyRed, propertyBlue);
    }
}

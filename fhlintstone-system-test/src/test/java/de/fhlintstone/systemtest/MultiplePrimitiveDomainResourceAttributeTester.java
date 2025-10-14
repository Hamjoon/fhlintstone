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
import lombok.Singular;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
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
    private final List<String> propertyNames;

    /**
     * The expected type codes of the attribute. If multiple type codes are given, they all have to be present separated
     * by pipe in any order.
     */
    @Getter
    @Singular
    @NonNull
    private final List<String> attributeTypeCodes;

    /**
     * The expected individual type codes of the property.
     * If not set, the attributeTypeCode will be used.
     */
    @Getter
    @Singular
    private final List<String> propertyTypeCodes;

    /**
     * The expected minimum cardinality
     */
    @Getter
    @NonNull
    private final Integer attributeMinCardinality;

    /**
     * The expected maximum cardinality.
     */
    @Getter
    @NonNull
    private final Integer attributeMaxCardinality;

    /**
     * Whether the attribute is an extension attribute
     */
    @Getter
    @Builder.Default
    private final Boolean isExtension = false;

    /**
     * Whether the attribute is a modifier extension attribute
     */
    @Getter
    @Builder.Default
    private final Boolean isModifierExtension = false;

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
        if (this.domainResourceSupplier.get().isPrimitive()) {
            testGetExtension();
            testHasExtension();
            testGetModifierExtension();
            testHasModifierExtension();
        }
    }

    /**
     * Ensures that the accessors that use a list type of the primitive type
     * (getAttribute, hasAttribute, setAttribute) work correctly.
     */
    private void testHasGetSet() {
        final var domainResource = this.domainResourceSupplier.get();
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... before adding value")
                .isFalse();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        final var domainResource2 = this.addWithValueMethod.apply(domainResource, attribute);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var domainResource2 = this.addWithValueMethod.apply(domainResource, null);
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
        final var domainResource = this.domainResourceSupplier.get();
        @SuppressWarnings("unchecked")
        final var attribute = (T2) domainResource.addChild(this.attributeName);
        this.attributeSetMethod.accept(attribute, this.valueRed);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attributeRed = this.getFirstRepMethod.apply(domainResource);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        assertThat(this.getFirstRepMethod.apply(domainResource))
                .as("result of get...FirstRep after adding first value")
                .isEqualTo(attributeRed);
        final var attributeBlue = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(this.getFirstRepMethod.apply(domainResource))
                .as("result of get...FirstRep after adding second value")
                .isEqualTo(attributeRed);
    }

    /**
     * Ensures that the generic method {@link DomainResource#getNamedProperty(String)}
     * returns a correct initial property object.
     */
    void testGetNamedPropertyWithoutHash() {
        final var names = this.propertyNames != null ? this.propertyNames : List.of(this.attributeName);
        for (final var propertyName : names) {
            final var domainResource = this.domainResourceSupplier.get();
            final var property = domainResource.getNamedProperty(propertyName);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(propertyName);
            assertThat(property.getTypeCode().split("\\|"))
                    .as("type code of property generated for attribute")
                    .containsAll(this.attributeTypeCodes);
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
        final var names = this.propertyNames != null ? this.propertyNames : List.of(this.attributeName);
        for (final var propertyName : names) {
            final var domainResource = this.domainResourceSupplier.get();
            final var property = domainResource.getNamedProperty(propertyName.hashCode(), propertyName, false);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(propertyName);
            assertThat(property.getTypeCode().split("\\|"))
                    .as("type code of property generated for attribute")
                    .containsAll(this.attributeTypeCodes);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var hash = this.attributeName.hashCode();

        var properties = domainResource.getProperty(hash, this.attributeName, true);
        assertThat(properties).as("properties before value is set").isEmpty();

        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var hash = this.attributeName.hashCode();
        if (this.propertyTypeCodes != null) {
            assertThat(domainResource.getTypesForProperty(hash, this.attributeName))
                    .as("types reported for property")
                    .containsAll(this.propertyTypeCodes);
        } else {
            assertThat(domainResource.getTypesForProperty(hash, this.attributeName))
                    .as("types reported for property")
                    .containsAll(this.attributeTypeCodes);
        }
    }

    /**
     * Ensures that the method {@link DomainResource#copy()} correctly copies the value of
     * the attribute.
     */
    private void testCopy() {
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);

        @SuppressWarnings("unchecked")
        final T1 domainResourceCopy = (T1) domainResource.copy();

        // DateTimeTypes might differ in the time zone naming when cloned (Europe/Berlin vs. GMT+01:00)
        final BiPredicate<DateTimeType, DateTimeType> dateTimeComparison = Base::equalsShallow;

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
        final var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.isEmpty())
                .as("result of isEmpty after creation")
                .isTrue();
        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);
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
        final var domainResourceRed = this.domainResourceSupplier.get();
        final var domainResourceBlue = this.domainResourceSupplier.get();
        assertThat(domainResourceRed.equalsDeep(domainResourceBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        final var attributeRed = this.addInitialMethod.apply(domainResourceRed);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        final var attributeBlue = this.addInitialMethod.apply(domainResourceBlue);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(domainResourceRed.equalsDeep(domainResourceBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        this.attributeSetMethod.accept(attributeBlue, this.valueRed);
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
        final var domainResourceRed = this.domainResourceSupplier.get();
        final var domainResourceBlue = this.domainResourceSupplier.get();
        assertThat(domainResourceRed.equalsShallow(domainResourceBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        final var attributeRed = this.addInitialMethod.apply(domainResourceRed);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        final var attributeBlue = this.addInitialMethod.apply(domainResourceBlue);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(domainResourceRed.equalsShallow(domainResourceBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        this.attributeSetMethod.accept(attributeBlue, this.valueRed);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);

        final var isChoiceField = (this.propertyTypeCodes != null) && (!this.propertyTypeCodes.isEmpty());
        final var propertyName = isChoiceField ? this.attributeName + "[x]" : this.attributeName;
        final var children = domainResource.children();
        assertThat(children)
                .filteredOn(c -> c.getName().equals(propertyName))
                .as("list of child elements with attribute name %s", propertyName)
                .singleElement()
                .satisfies(property -> {
                    assertThat(property.getTypeCode().split("\\|"))
                            .as("type code of property generated for attribute")
                            .containsAll(this.attributeTypeCodes);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.attributeSupplier.get();
        final var isChoiceField = (this.propertyTypeCodes != null) && (!this.propertyTypeCodes.isEmpty());
        final var propertyName = isChoiceField ? this.attributeName + "[x]" : this.attributeName;
        final var property = domainResource.makeProperty(propertyName.hashCode(), propertyName);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var attribute = this.addInitialMethod.apply(domainResource);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        assertThat(this.hasMethod.test(domainResource))
                .as("result of has... before removing value")
                .isTrue();
        domainResource.removeChild(this.attributeName, attribute);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var propertyRed = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyRed, this.valueRed);
        domainResource.setProperty(this.attributeName, propertyRed);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        final var propertyBlue = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyBlue, this.valueBlue);
        domainResource.setProperty(this.attributeName, propertyBlue);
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
        final var domainResource = this.domainResourceSupplier.get();
        final var propertyRed = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyRed, this.valueRed);
        domainResource.setProperty(this.attributeName.hashCode(), this.attributeName, propertyRed);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        final var propertyBlue = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyBlue, this.valueBlue);
        domainResource.setProperty(this.attributeName.hashCode(), this.attributeName, propertyBlue);
        assertThat(this.getMethod.apply(domainResource))
                .as("result of get... after adding second value")
                .containsExactly(propertyRed, propertyBlue);
    }

    /**
     * Ensures that the method {@link DomainResource#getExtension()} returns the attribute correctly.
     */
    private void testGetExtension() {
        final var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.getExtension())
                .as("result of getExtension before setting attribute value")
                .isEmpty();
        final var attribute1 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute1, this.valueRed);
        final var attribute2 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute2, this.valueBlue);
        this.setMethod.accept(domainResource, List.of(attribute1, attribute2));
        if (isExtension)
            assertThat(domainResource.getExtension())
                    .as("result of getExtension after setting attribute value which is an extension")
                    .hasSize(2)
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueRed)))
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueBlue)));
        else
            assertThat(domainResource.getExtension())
                    .as("result of getExtension after setting attribute value which is not an extension")
                    .isEmpty();
    }

    /**
     * Ensures that the method {@link DomainResource#hasExtension()} considers the attribute correctly.
     */
    private void testHasExtension() {
        final var domainResource = this.domainResourceSupplier.get();

        assertThat(domainResource.hasExtension())
                .as("result of hasExtension before setting attribute value")
                .isFalse();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        this.setMethod.accept(domainResource, List.of(attribute));
        if (isExtension)
            assertThat(domainResource.hasExtension())
                    .as("result of hasExtension after setting attribute value which is an extension")
                    .isTrue();
        else
            assertThat(domainResource.hasExtension())
                    .as("result of hasExtension after setting attribute value which is not an extension")
                    .isFalse();
    }

    /**
     * Ensures that the method {@link DomainResource#getModifierExtension()} returns the attribute correctly.
     */
    private void testGetModifierExtension() {
        final var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.getModifierExtension())
                .as("result of getModifierExtension before setting attribute value")
                .isEmpty();
        final var attribute1 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute1, this.valueRed);
        final var attribute2 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute2, this.valueBlue);
        this.setMethod.accept(domainResource, List.of(attribute1, attribute2));
        if (isModifierExtension)
            assertThat(domainResource.getModifierExtension())
                    .as("result of getModifierExtension after setting attribute value which is a modifier extension")
                    .hasSize(2)
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueRed)))
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueBlue)));
        else
            assertThat(domainResource.getModifierExtension())
                    .as(
                            "result of getModifierExtension after setting attribute value which is not a modifier extension")
                    .isEmpty();
    }

    /**
     * Ensures that the method {@link DomainResource#hasModifierExtension()} considers the attribute correctly.
     */
    private void testHasModifierExtension() {
        final var domainResource = this.domainResourceSupplier.get();

        assertThat(domainResource.hasModifierExtension())
                .as("result of hasModifierExtension before setting attribute value")
                .isFalse();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        this.setMethod.accept(domainResource, List.of(attribute));
        if (isModifierExtension)
            assertThat(domainResource.hasModifierExtension())
                    .as("result of hasModifierExtension after setting attribute value which is a modifier extension")
                    .isTrue();
        else
            assertThat(domainResource.hasModifierExtension())
                    .as(
                            "result of hasModifierExtension after setting attribute value which is not a modifier extension")
                    .isFalse();
    }
}

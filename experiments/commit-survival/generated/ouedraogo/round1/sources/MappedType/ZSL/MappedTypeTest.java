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
package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;

/**
 * Tests for {@link MappedType}.
 */
public class MappedTypeTest {

    private static final String PROFILE = "http://example.org/StructureDefinition/patient";
    private static final String PROFILE_URI_VALUE = "http://example.org/StructureDefinition/patient";
    private static final String TYPE_CODE = "Patient";
    private static final String TYPE_CODE_URI_VALUE = "http://hl7.org/fhir/R4/patient.html";
    private static final URI PROFILE_URI = URI.create(PROFILE_URI_VALUE);
    private static final URI TYPE_CODE_URI = URI.create(TYPE_CODE_URI_VALUE);
    private static final TypeName PREFERRED_TYPE = TypeName.get(String.class);
    private static final TypeName FRAMEWORK_TYPE = TypeName.get(Integer.class);

    // ------------------------------------------------------------------
    // builder defaults
    // ------------------------------------------------------------------

    @Test
    public void builderWithoutAnyValuesProducesEmptyOptionals() {
        MappedType mappedType = MappedType.builder().build();

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getType());
    }

    @Test
    public void builderWithExplicitEmptyOptionalsProducesEmptyOptionals() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.empty())
                .withProfileURI(Optional.empty())
                .withTypeCode(Optional.empty())
                .withTypeCodeURI(Optional.empty())
                .withPreferredType(Optional.empty())
                .withFrameworkType(Optional.empty())
                .build();

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getType());
    }

    @Test
    public void builderCreatesNonNullInstance() {
        MappedType mappedType = MappedType.builder().build();

        assertNotNull(mappedType);
    }

    // ------------------------------------------------------------------
    // single value getters
    // ------------------------------------------------------------------

    @Test
    public void getProfileReturnsConfiguredProfile() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .build();

        assertEquals(Optional.of(PROFILE), mappedType.getProfile());
        assertTrue(mappedType.getProfile().isPresent());
        assertEquals(PROFILE, mappedType.getProfile().get());
    }

    @Test
    public void getProfileURIReturnsConfiguredProfileURI() {
        MappedType mappedType = MappedType.builder()
                .withProfileURI(Optional.of(PROFILE_URI))
                .build();

        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertTrue(mappedType.getProfileURI().isPresent());
        assertEquals(PROFILE_URI, mappedType.getProfileURI().get());
    }

    @Test
    public void getTypeCodeReturnsConfiguredTypeCode() {
        MappedType mappedType = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .build();

        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertTrue(mappedType.getTypeCode().isPresent());
        assertEquals(TYPE_CODE, mappedType.getTypeCode().get());
    }

    @Test
    public void getTypeCodeURIReturnsConfiguredTypeCodeURI() {
        MappedType mappedType = MappedType.builder()
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertTrue(mappedType.getTypeCodeURI().isPresent());
        assertEquals(TYPE_CODE_URI, mappedType.getTypeCodeURI().get());
    }

    @Test
    public void getPreferredTypeReturnsConfiguredPreferredType() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .build();

        assertEquals(Optional.of(PREFERRED_TYPE), mappedType.getPreferredType());
        assertTrue(mappedType.getPreferredType().isPresent());
        assertEquals(PREFERRED_TYPE, mappedType.getPreferredType().get());
    }

    @Test
    public void getFrameworkTypeReturnsConfiguredFrameworkType() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertEquals(Optional.of(FRAMEWORK_TYPE), mappedType.getFrameworkType());
        assertTrue(mappedType.getFrameworkType().isPresent());
        assertEquals(FRAMEWORK_TYPE, mappedType.getFrameworkType().get());
    }

    @Test
    public void allValuesCanBeSetTogether() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertEquals(Optional.of(PROFILE), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(Optional.of(PREFERRED_TYPE), mappedType.getPreferredType());
        assertEquals(Optional.of(FRAMEWORK_TYPE), mappedType.getFrameworkType());
        assertEquals(Optional.of(PREFERRED_TYPE), mappedType.getType());
    }

    @Test
    public void settingAValueDoesNotAffectOtherValues() {
        MappedType mappedType = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .build();

        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
    }

    @Test
    public void gettersDoNotReturnNull() {
        MappedType mappedType = MappedType.builder().build();

        assertNotNull(mappedType.getProfile());
        assertNotNull(mappedType.getProfileURI());
        assertNotNull(mappedType.getTypeCode());
        assertNotNull(mappedType.getTypeCodeURI());
        assertNotNull(mappedType.getPreferredType());
        assertNotNull(mappedType.getFrameworkType());
        assertNotNull(mappedType.getType());
    }

    // ------------------------------------------------------------------
    // getType() resolution logic
    // ------------------------------------------------------------------

    @Test
    public void getTypeReturnsPreferredTypeWhenPreferredTypeIsPresent() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        Optional<TypeName> type = mappedType.getType();

        assertTrue(type.isPresent());
        assertEquals(Optional.of(PREFERRED_TYPE), type);
        assertEquals(PREFERRED_TYPE, type.get());
    }

    @Test
    public void getTypeReturnsPreferredTypeOnlyEvenWhenFrameworkTypeIsPresent() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .build();

        assertEquals(Optional.of(PREFERRED_TYPE), mappedType.getType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
    }

    @Test
    public void getTypeReturnsFrameworkTypeWhenPreferredTypeIsAbsent() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        Optional<TypeName> type = mappedType.getType();

        assertTrue(type.isPresent());
        assertEquals(Optional.of(FRAMEWORK_TYPE), type);
        assertEquals(FRAMEWORK_TYPE, type.get());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
    }

    @Test
    public void getTypeReturnsEmptyWhenPreferredAndFrameworkTypesAreAbsent() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        Optional<TypeName> type = mappedType.getType();

        assertFalse(type.isPresent());
        assertEquals(Optional.empty(), type);
    }

    @Test
    public void getTypeReturnsEmptyWhenNoValuesAreSet() {
        MappedType mappedType = MappedType.builder().build();

        assertFalse(mappedType.getType().isPresent());
        assertNull(mappedType.getType().orElse(null));
    }

    @Test
    public void getTypeIsStableAcrossInvocations() {
        MappedType withPreferred = MappedType.builder()
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();
        MappedType withFrameworkOnly = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();
        MappedType withoutTypes = MappedType.builder().build();

        assertEquals(withPreferred.getType(), withPreferred.getType());
        assertEquals(withFrameworkOnly.getType(), withFrameworkOnly.getType());
        assertEquals(withoutTypes.getType(), withoutTypes.getType());
        assertEquals(Optional.of(PREFERRED_TYPE), withPreferred.getType());
        assertEquals(Optional.of(FRAMEWORK_TYPE), withFrameworkOnly.getType());
        assertEquals(Optional.empty(), withoutTypes.getType());
    }

    @Test
    public void getTypeUsesPreferredTypeEvenIfTypeCodeAndProfileAreSet() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertEquals(Optional.of(PREFERRED_TYPE), mappedType.getType());
    }

    // ------------------------------------------------------------------
    // interface implementation
    // ------------------------------------------------------------------

    @Test
    public void mappedTypeImplementsIMappedType() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertTrue(mappedType instanceof IMappedType);

        IMappedType asInterface = mappedType;
        assertEquals(Optional.of(PROFILE), asInterface.getProfile());
        assertEquals(Optional.of(PROFILE_URI), asInterface.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), asInterface.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), asInterface.getTypeCodeURI());
        assertEquals(Optional.of(PREFERRED_TYPE), asInterface.getPreferredType());
        assertEquals(Optional.of(FRAMEWORK_TYPE), asInterface.getFrameworkType());
        assertEquals(Optional.of(PREFERRED_TYPE), asInterface.getType());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexive() {
        MappedType mappedType = fullyPopulated();

        assertEquals(mappedType, mappedType);
    }

    @Test
    public void equalsForDefaultBuiltInstances() {
        assertEquals(MappedType.builder().build(), MappedType.builder().build());
        assertEquals(MappedType.builder().build().hashCode(), MappedType.builder().build().hashCode());
    }

    @Test
    public void equalsForFullyPopulatedInstancesWithSameValues() {
        MappedType first = fullyPopulated();
        MappedType second = fullyPopulated();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equalsIgnoresObjectIdentity() {
        MappedType first = fullyPopulated();
        MappedType second = fullyPopulated();

        assertNotEquals(System.identityHashCode(first), System.identityHashCode(second));
        assertEquals(first, second);
    }

    @Test
    public void notEqualsToNull() {
        assertFalse(fullyPopulated().equals(null));
        assertFalse(MappedType.builder().build().equals(null));
    }

    @Test
    public void notEqualsToOtherType() {
        assertFalse(fullyPopulated().equals(new Object()));
        assertFalse(fullyPopulated().equals(PROFILE));
        assertFalse(fullyPopulated().equals(Optional.of(PROFILE)));
    }

    @Test
    public void notEqualsWhenProfileDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = fullyPopulated().toBuilderWithProfile("http://example.org/other");

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void notEqualsWhenProfileURIDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(URI.create("http://example.org/StructureDefinition/other")))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void notEqualsWhenTypeCodeDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of("Observation"))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void notEqualsWhenTypeCodeURIDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(URI.create("http://hl7.org/fhir/R4/observation.html")))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void notEqualsWhenPreferredTypeDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(FRAMEWORK_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void notEqualsWhenFrameworkTypeDiffers() {
        MappedType first = fullyPopulated();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(TypeName.get(Long.class)))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void notEqualsWhenOnlyTypePresenceDiffers() {
        MappedType empty = MappedType.builder().build();
        MappedType withProfile = MappedType.builder().withProfile(Optional.of(PROFILE)).build();

        assertNotEquals(empty, withProfile);
        assertNotEquals(withProfile, empty);
    }

    @Test
    public void hashCodeIsConsistentForEqualInstances() {
        MappedType first = fullyPopulated();
        MappedType second = fullyPopulated();

        int firstHash = first.hashCode();
        int secondHash = second.hashCode();

        assertEquals(firstHash, secondHash);
        assertEquals(firstHash, first.hashCode());
        assertEquals(secondHash, second.hashCode());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private MappedType fullyPopulated() {
        return MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();
    }

    /**
     * Builds a copy of {@link MappedTypeTest#fullyPopulated()} with a different profile value.
     */
    private MappedType fullyPopulatedWithProfile(String profile) {
        return MappedType.builder()
                .withProfile(Optional.of(profile))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE))
                .build();
    }
}

Note: the helper method reference `fullyPopulated().toBuilderWithProfile(...)` used in `notEqualsWhenProfileDiffers` is replaced below by the provided helper `fullyPopulatedWithProfile(...)`; the final version of that test is:

@Test
public void notEqualsWhenProfileDiffers() {
    MappedType first = fullyPopulated();
    MappedType second = fullyPopulatedWithProfile("http://example.org/other");

    assertNotEquals(first, second);
    assertNotEquals(second, first);
}

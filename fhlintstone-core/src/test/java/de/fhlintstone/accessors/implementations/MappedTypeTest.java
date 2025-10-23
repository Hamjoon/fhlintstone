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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import java.net.URI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class MappedTypeTest {

    MockitoSession mockito;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_ForTypeSpecification_WithTypeCodeOnly() {
        // GIVEN a target type name to use
        final var typeName = mock(TypeName.class, "target type name");

        // GIVEN a known type code
        final var typeCodeText = "TypeCode";
        final var typeCodeCanonical = mock(URI.class, "type code canonical");
        final var typeCode = mock(ITypeSpecification.TypeReference.class, "type code reference");
        when(typeCode.code()).thenReturn(typeCodeText);
        when(typeCode.canonical()).thenReturn(typeCodeCanonical);

        // GIVEN a type specification with a known type code and without profiles
        final var typeSpecification = mock(ITypeSpecification.class, "source type specification");
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.hasProfiles()).thenReturn(false);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.of());

        // WHEN the mapped types are generated
        final var mappedTypes = MappedType.forTypeSpecification(typeSpecification, typeName);

        // THEN the resulting list must contain a single entry
        assertThat(mappedTypes).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo(typeCodeText);
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeCanonical);
            assertThat(mappedType.getProfile()).isEmpty();
            assertThat(mappedType.getProfileURI()).isEmpty();
            assertThat(mappedType.getType()).isEqualTo(typeName);
        });
    }

    @Test
    void test_ForTypeSpecification_WithProfiles() {
        // GIVEN a target type name to use
        final var typeName = mock(TypeName.class, "target type name");

        // GIVEN a known type code
        final var typeCodeText = "TypeCode";
        final var typeCodeCanonical = mock(URI.class, "type code canonical");
        final var typeCode = mock(ITypeSpecification.TypeReference.class, "type code reference");
        when(typeCode.code()).thenReturn(typeCodeText);
        when(typeCode.canonical()).thenReturn(typeCodeCanonical);

        // GIVEN two profiles
        final var profile1Text = "Profile1";
        final var profile1Canonical = mock(URI.class, "profile 1 canonical");
        final var profile1 = mock(ITypeSpecification.TypeReference.class, "profile 1 reference");
        when(profile1.code()).thenReturn(profile1Text);
        when(profile1.canonical()).thenReturn(profile1Canonical);

        final var profile2Text = "Profile2";
        final var profile2Canonical = mock(URI.class, "profile 2 canonical");
        final var profile2 = mock(ITypeSpecification.TypeReference.class, "profile 2 reference");
        when(profile2.code()).thenReturn(profile2Text);
        when(profile2.canonical()).thenReturn(profile2Canonical);

        // GIVEN a type specification with a known type code and two profiles
        final var typeSpecification = mock(ITypeSpecification.class, "source type specification");
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.hasProfiles()).thenReturn(true);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.of(profile1, profile2));

        // WHEN the mapped types are generated
        final var mappedTypes = MappedType.forTypeSpecification(typeSpecification, typeName);

        // THEN the resulting list must contain a single entry
        assertThat(mappedTypes)
                .hasSize(2)
                .allSatisfy(mappedType -> {
                    assertThat(mappedType.getTypeCode()).isEqualTo(typeCodeText);
                    assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeCanonical);
                    assertThat(mappedType.getType()).isEqualTo(typeName);
                })
                .anySatisfy(mappedType -> {
                    assertThat(mappedType.getProfile()).contains(profile1Text);
                    assertThat(mappedType.getProfileURI()).contains(profile1Canonical);
                })
                .anySatisfy(mappedType -> {
                    assertThat(mappedType.getProfile()).contains(profile2Text);
                    assertThat(mappedType.getProfileURI()).contains(profile2Canonical);
                });
    }
}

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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import de.fhlintstone.accessors.implementations.TypeSpecification;
import java.net.URI;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class TypeSpecificationTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(TypeSpecification.class).verify();
    }

    @Test
    void test_hasProfile_withoutProfiles() {
        final var spec = TypeSpecification.builder()
                .withType("type code", mock(URI.class))
                .build();
        assertThat(spec.hasProfiles()).isFalse();
    }

    @Test
    void test_hasProfile_withProfile() {
        final var spec = TypeSpecification.builder()
                .withType("type code", mock(URI.class))
                .withProfile("profile", mock(URI.class))
                .build();
        assertThat(spec.hasProfiles()).isTrue();
    }

    @Test
    void test_hasTargetProfile_withoutProfiles() {
        final var spec = TypeSpecification.builder()
                .withType("type code", mock(URI.class))
                .build();
        assertThat(spec.hasTargetProfiles()).isFalse();
    }

    @Test
    void test_hasTargetProfile_withProfile() {
        final var spec = TypeSpecification.builder()
                .withType("type code", mock(URI.class))
                .withTargetProfile("target profile", mock(URI.class))
                .build();
        assertThat(spec.hasTargetProfiles()).isTrue();
    }
}

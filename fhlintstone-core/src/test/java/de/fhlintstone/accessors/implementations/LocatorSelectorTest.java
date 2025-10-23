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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import java.util.Optional;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class LocatorSelectorTest {

    @Test
    void test_R4() {
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var selector = new LocatorSelector(contextProvider);
        assertThat(selector.getBaseType()).isEqualTo(ClassName.get(org.hl7.fhir.r4.model.Base.class));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_R4B() {
        // TODO #15 provide type locator for release R4B
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        final var selector = new LocatorSelector(contextProvider);
        assertThat(selector.getBaseType()).isEqualTo(ClassName.get(org.hl7.fhir.r4b.model.Base.class));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_R5() {
        // TODO #15 provide type locator for release R5
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final var selector = new LocatorSelector(contextProvider);
        assertThat(selector.getBaseType()).isEqualTo(ClassName.get(org.hl7.fhir.r5.model.Base.class));
    }

    @Test
    void test_UninitializedContext() {
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        final var selector = new LocatorSelector(contextProvider);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_UnsupportedVersion() {
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        final var selector = new LocatorSelector(contextProvider);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBaseType);
    }
}

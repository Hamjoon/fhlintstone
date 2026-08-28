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
package de.fhlintstone.config.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.palantir.javapoet.ClassName;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class IValueSetRuleTest {

    @Test
    void test_getEffectiveTargetNamespace_UsesOwnValueWhenSet() {
        final var rule = mock(IValueSetRule.class, CALLS_REAL_METHODS);
        when(rule.getTargetNamespace()).thenReturn(Optional.of("own.namespace"));
        final var configuration = mock(IConfiguration.class);
        when(configuration.getDefaultNamespace()).thenReturn(Optional.of("default.namespace"));

        assertThat(rule.getEffectiveTargetNamespace(configuration)).contains("own.namespace");
    }

    @Test
    void test_getEffectiveTargetNamespace_FallsBackToConfigurationDefault() {
        final var rule = mock(IValueSetRule.class, CALLS_REAL_METHODS);
        when(rule.getTargetNamespace()).thenReturn(Optional.empty());
        final var configuration = mock(IConfiguration.class);
        when(configuration.getDefaultNamespace()).thenReturn(Optional.of("default.namespace"));

        assertThat(rule.getEffectiveTargetNamespace(configuration)).contains("default.namespace");
    }

    @Test
    void test_getEffectiveTargetNamespace_EmptyWhenNeitherSet() {
        final var rule = mock(IValueSetRule.class, CALLS_REAL_METHODS);
        when(rule.getTargetNamespace()).thenReturn(Optional.empty());
        final var configuration = mock(IConfiguration.class);
        when(configuration.getDefaultNamespace()).thenReturn(Optional.empty());

        assertThat(rule.getEffectiveTargetNamespace(configuration)).isEmpty();
    }

    @Test
    void test_getResolvedClassName_WhenNamespaceResolvable() {
        final var rule = mock(IValueSetRule.class, CALLS_REAL_METHODS);
        when(rule.getTargetNamespace()).thenReturn(Optional.of("de.fhlintstone.test"));
        when(rule.getEnumName()).thenReturn("ExampleValueSet");
        final var configuration = mock(IConfiguration.class);

        assertThat(rule.getResolvedClassName(configuration))
                .contains(ClassName.get("de.fhlintstone.test", "ExampleValueSet"));
    }

    @Test
    void test_getResolvedClassName_WhenNamespaceNotResolvable() {
        final var rule = mock(IValueSetRule.class, CALLS_REAL_METHODS);
        when(rule.getTargetNamespace()).thenReturn(Optional.empty());
        final var configuration = mock(IConfiguration.class);
        when(configuration.getDefaultNamespace()).thenReturn(Optional.empty());

        assertThat(rule.getResolvedClassName(configuration)).isEmpty();
    }
}

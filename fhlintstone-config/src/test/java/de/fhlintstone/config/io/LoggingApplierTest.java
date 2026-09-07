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
package de.fhlintstone.config.io;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.ILoggingConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.event.Level;

@Tag("UnitTest")
class LoggingApplierTest {

    private static final String DEFAULT_LEVEL_PROPERTY = "org.slf4j.simpleLogger.defaultLogLevel";
    private static final String PROCESSOR_LEVEL_PROPERTY = "org.slf4j.simpleLogger.log.de.fhlintstone.core.Processor";
    private static final String GENERATOR_LEVEL_PROPERTY = "org.slf4j.simpleLogger.log.de.fhlintstone.core.Generator";

    @AfterEach
    void clearSystemProperties() {
        System.clearProperty(DEFAULT_LEVEL_PROPERTY);
        System.clearProperty(PROCESSOR_LEVEL_PROPERTY);
        System.clearProperty(GENERATOR_LEVEL_PROPERTY);
    }

    private static ILoggingConfig loggingConfig(Level defaultLevel, ImmutableMap<String, Level> classLevels) {
        final var config = Mockito.mock(ILoggingConfig.class);
        Mockito.doReturn(defaultLevel).when(config).getDefaultLevel();
        Mockito.doReturn(classLevels).when(config).getClassLevels();
        return config;
    }

    @Test
    void test_Apply_SetsDefaultLogLevelSystemProperty() {
        LoggingApplier.apply(loggingConfig(Level.DEBUG, ImmutableMap.of()));
        assertThat(System.getProperty(DEFAULT_LEVEL_PROPERTY)).isEqualTo("debug");
    }

    @Test
    void test_Apply_SetsPerClassLogLevelSystemProperties() {
        LoggingApplier.apply(loggingConfig(
                Level.INFO,
                ImmutableMap.of(
                        "de.fhlintstone.core.Processor", Level.TRACE,
                        "de.fhlintstone.core.Generator", Level.WARN)));
        assertThat(System.getProperty(PROCESSOR_LEVEL_PROPERTY)).isEqualTo("trace");
        assertThat(System.getProperty(GENERATOR_LEVEL_PROPERTY)).isEqualTo("warn");
    }

    @Test
    void test_Apply_WithNoClassLevels_OnlySetsDefaultLevel() {
        LoggingApplier.apply(loggingConfig(Level.ERROR, ImmutableMap.of()));
        assertThat(System.getProperty(DEFAULT_LEVEL_PROPERTY)).isEqualTo("error");
        assertThat(System.getProperty(PROCESSOR_LEVEL_PROPERTY)).isNull();
    }
}

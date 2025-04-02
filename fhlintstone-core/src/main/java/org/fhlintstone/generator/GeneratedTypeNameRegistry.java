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
package org.fhlintstone.generator;

import com.google.common.base.Strings;
import com.palantir.javapoet.ClassName;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.lang.model.SourceVersion;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IGeneratedTypeNameRegistry}.
 */
@Named
@Singleton
public class GeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {

    final XLogger logger = XLoggerFactory.getXLogger(GeneratedTypeNameRegistry.class);

    private final Map<URI, ClassName> enumNames = new HashMap<>();
    private final Map<URI, ClassName> classNames = new HashMap<>();

    @Override
    public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
        this.logger.entry(configuration);
        this.enumNames.clear();
        this.classNames.clear();
        for (final var valueSetConfiguration : configuration.getValueSetEnums()) {
            this.enumNames.put(
                    valueSetConfiguration.getValueSet(), determineEnumName(configuration, valueSetConfiguration));
        }
        for (final var structureDefinitionConfiguration : configuration.getStructureDefinitionClasses()) {
            this.classNames.put(
                    structureDefinitionConfiguration.getStructureDefinition(),
                    determineClassName(configuration, structureDefinitionConfiguration));
        }
        this.logger.exit();
    }

    @Override
    public Optional<ClassName> getEnumName(URI valueSetURI) {
        if (this.enumNames.containsKey(valueSetURI)) {
            return Optional.of(this.enumNames.get(valueSetURI));
        }
        return Optional.empty();
    }

    @Override
    public Optional<ClassName> getClassName(URI structureDefinitionURI) {
        if (this.classNames.containsKey(structureDefinitionURI)) {
            return Optional.of(this.classNames.get(structureDefinitionURI));
        }
        return Optional.empty();
    }

    private ClassName determineEnumName(
            ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
            throws GeneratorException {
        this.logger.entry(vsConfiguration);
        var namespace = "";
        final var localNamespace = vsConfiguration.getTargetNamespace();
        if (localNamespace.isPresent()) {
            namespace = localNamespace.get();
        } else {
            final var globalNamespace = globalConfiguration.getDefaultNamespace();
            if (globalNamespace.isPresent()) {
                namespace = globalNamespace.get();
            } else {
                throw this.logger.throwing(
                        new GeneratorException(
                                "The target namespace must be specified (either as global default or for each ValueSet individually."));
            }
        }
        final var name = vsConfiguration.getEnumName();
        if (Strings.isNullOrEmpty(name)) {
            throw this.logger.throwing(new GeneratorException("The target enum name must be specified."));
        } else {
            if (!SourceVersion.isName(name)) {
                throw this.logger.throwing(new GeneratorException(
                        String.format("The target enum name %s is not a valid Java type name.", name)));
            }
        }
        return this.logger.exit(ClassName.get(namespace, name));
    }

    private ClassName determineClassName(
            ProcessConfiguration globalConfiguration, StructureDefinitionClassConfiguration sdConfiguration)
            throws GeneratorException {
        this.logger.entry(sdConfiguration);
        var namespace = "";
        final var localNamespace = sdConfiguration.getTargetNamespace();
        if (localNamespace.isPresent()) {
            namespace = localNamespace.get();
        } else {
            final var globalNamespace = globalConfiguration.getDefaultNamespace();
            if (globalNamespace.isPresent()) {
                namespace = globalNamespace.get();
            } else {
                throw this.logger.throwing(
                        new GeneratorException(
                                "The target namespace must be specified (either as global default or for each StructureDefinition individually."));
            }
        }
        final var name = sdConfiguration.getClassName();
        if (Strings.isNullOrEmpty(name)) {
            throw this.logger.throwing(new GeneratorException("The target class name must be specified."));
        } else {
            if (!SourceVersion.isName(name)) {
                throw this.logger.throwing(new GeneratorException(
                        String.format("The target class name %s is not a valid Java type name.", name)));
            }
        }
        return this.logger.exit(ClassName.get(namespace, name));
    }
}

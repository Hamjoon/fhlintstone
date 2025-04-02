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
package org.fhlintstone.cli;

import com.google.inject.ConfigurationException;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.eclipse.sisu.space.SpaceModule;
import org.eclipse.sisu.space.URLClassSpace;
import org.eclipse.sisu.wire.WireModule;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.IFactory;

/**
 * Factory to create objects via dependency injection.
 */
public class CommandLineFactory implements IFactory {

    final XLogger logger = XLoggerFactory.getXLogger(CommandLineFactory.class);

    private final Injector injector;

    /**
     * Default constructor.
     */
    public CommandLineFactory() {
        this.injector = Guice.createInjector(new WireModule(
                new SpaceModule(new URLClassSpace(getClass().getClassLoader()), SpaceModule.GLOBAL_INDEX, true)));
    }

    @Override
    public <K> K create(Class<K> aClass) throws Exception {
        try {
            return this.injector.getInstance(aClass);
        } catch (final ConfigurationException ex) {
            return CommandLine.defaultFactory().create(aClass);
        }
    }
}

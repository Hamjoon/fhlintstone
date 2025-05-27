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
package org.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.accessors.model.BaseAccessorR4B;
import org.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import org.fhlintstone.accessors.model.ElementAccessorR4B;
import org.fhlintstone.accessors.model.MetadataResourceAccessorR4B;
import org.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.fhlintstone.accessors.model.ResourceAccessorR4B;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.MetadataResource;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.Resource;

/**
 * Implementation of {@link IAccessorCache} for FHIR release 4B.
 */
@XSlf4j
public class AccessorCacheR4B extends AccessorCache {

    @Override
    protected CacheLoader<Object, IAccessor> provideCacheLoader() {
        return new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(Object key) throws Exception {
                logger.entry(key);
                final var result =
                        switch (key) {
                            case final Property castKey -> new PropertyAccessorR4B(AccessorCacheR4B.this, castKey);
                            case final MetadataResource castKey -> new MetadataResourceAccessorR4B(
                                    AccessorCacheR4B.this, castKey);
                            case final DomainResource castKey -> new DomainResourceAccessorR4B(
                                    AccessorCacheR4B.this, castKey);
                            case final Resource castKey -> new ResourceAccessorR4B(AccessorCacheR4B.this, castKey);
                            case final Element castKey -> new ElementAccessorR4B(AccessorCacheR4B.this, castKey);
                            case final Base castKey -> new BaseAccessorR4B(AccessorCacheR4B.this, castKey);
                            default -> throw logger.throwing(new UnsupportedTypeException(key));
                        };
                return logger.exit(result);
            }
        };
    }
}

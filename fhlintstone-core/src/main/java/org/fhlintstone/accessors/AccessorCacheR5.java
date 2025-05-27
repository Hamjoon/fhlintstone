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
import org.fhlintstone.accessors.model.BaseAccessorR5;
import org.fhlintstone.accessors.model.DomainResourceAccessorR5;
import org.fhlintstone.accessors.model.ElementAccessorR5;
import org.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import org.fhlintstone.accessors.model.PropertyAccessorR5;
import org.fhlintstone.accessors.model.ResourceAccessorR5;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Resource;

/**
 * Implementation of {@link IAccessorCache} for FHIR release 5.
 */
@XSlf4j
public class AccessorCacheR5 extends AccessorCache {

    @Override
    protected CacheLoader<Object, IAccessor> provideCacheLoader() {
        return new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(Object key) throws Exception {
                logger.entry(key);
                final var result =
                        switch (key) {
                            case final Property castKey -> new PropertyAccessorR5(AccessorCacheR5.this, castKey);
                            case final MetadataResource castKey -> new MetadataResourceAccessorR5(
                                    AccessorCacheR5.this, castKey);
                            case final DomainResource castKey -> new DomainResourceAccessorR5(
                                    AccessorCacheR5.this, castKey);
                            case final Resource castKey -> new ResourceAccessorR5(AccessorCacheR5.this, castKey);
                            case final Element castKey -> new ElementAccessorR5(AccessorCacheR5.this, castKey);
                            case final Base castKey -> new BaseAccessorR5(AccessorCacheR5.this, castKey);
                            default -> throw logger.throwing(new UnsupportedTypeException(key));
                        };
                return logger.exit(result);
            }
        };
    }
}

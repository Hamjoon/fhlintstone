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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Property;
// JavaPoet types used to describe/validate the returned TypeName
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.WildcardTypeName;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getPropertyType_Test {

    /**
     * Mocked dependency of the target class (given phase of the existing test class).
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private FrameworkTypeLocatorR4 locator;

    /**
     * Expected result of {@code getPropertyType()}.
     */
    private TypeName expectedPropertyType;

    @BeforeEach
    void setupBeforeEach() {
        // given: a context provider mock plus a fresh instance of the target class
        this.expectedPropertyType = ClassName.get(Property.class);
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so that no state leaks into the next test case
        this.locator = null;
        this.expectedPropertyType = null;
    }

    @Test
    void test_GetPropertyType_ReturnsPropertyTypeName() {
        // when
        final TypeName actual = this.locator.getPropertyType();
        // then: the contract promises a non-null result and no exception is thrown
        assertNotNull(actual, "getPropertyType() must not return null");
        assertEquals(this.expectedPropertyType, actual);
    }

    @Test
    void test_GetPropertyType_RepresentsFhirR4PropertyClass() {
        // when
        final TypeName actual = this.locator.getPropertyType();
        // then
        assertInstanceOf(ClassName.class, actual);
        final ClassName className = (ClassName) actual;
        assertEquals("org.hl7.fhir.r4.model.Property", className.packageName() + "." + className.simpleName());
        assertEquals(Property.class.getName(), className.toString());
    }

    @Test
    void test_GetPropertyType_IsStableOnRepeatedInvocations() {
        // when
        final TypeName first = this.locator.getPropertyType();
        final TypeName second = this.locator.getPropertyType();
        // then
        assertEquals(first, second);
        assertEquals(this.expectedPropertyType, first);
    }

    @Test
    void test_GetPropertyType_DoesNotDependOnContextProvider() {
        // when
        reset(this.contextProvider);
        final TypeName actual = this.locator.getPropertyType();
        // then
        assertEquals(this.expectedPropertyType, actual);
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    void test_GetPropertyType_ReturnsPlainClassNameWithRawNameProperty() {
        // when
        final TypeName actual = this.locator.getPropertyType();
        // then: the concrete implementation must be a plain ClassName (no generics, no array)
        assertInstanceOf(ClassName.class, actual, "getPropertyType() must return a com.palantir.javapoet.ClassName");
        final ClassName className = (ClassName) actual;
        // and: the raw (simple) name of the represented class is 'Property'
        assertEquals("Property", className.simpleName());
    }

    @Test
    void test_GetPropertyType_ToStringIsFullyQualifiedName() {
        // when
        final String rendered = this.locator.getPropertyType().toString();
        // then: rendering yields the fully qualified name of the HAPI FHIR R4 Property model
        assertEquals("org.hl7.fhir.r4.model.Property", rendered);
    }

    @Test
    void test_GetPropertyType_PackageAndCanonicalNamePointToFhirR4ModelPackage() {
        // given
        final ClassName actual = (ClassName) this.locator.getPropertyType();
        // when / then: package component
        assertEquals("org.hl7.fhir.r4.model", actual.packageName());
        // and: canonical name component (unboxed, i.e. without boxing conversions)
        assertEquals("org.hl7.fhir.r4.model.Property", actual.canonicalName());
    }

    @Test
    void test_GetPropertyType_EqualsJavaPoetClassNameOfPropertyClass() {
        // when
        final TypeName actual = this.locator.getPropertyType();
        // then: exactly the expected constant expression is returned
        assertEquals(ClassName.get(Property.class), actual);
        assertEquals(this.expectedPropertyType, actual);
    }

    @Test
    void test_GetPropertyType_IdentityOrEqualitySemanticsAreStable() {
        // when: the method is called repeatedly on the very same instance
        final TypeName first = this.locator.getPropertyType();
        final TypeName second = this.locator.getPropertyType();
        final TypeName third = this.locator.getPropertyType();
        // then: callers may cache the result - either the identical instance or an equal one
        assertTrue(first == second && second == third || first.equals(second) && second.equals(third), "repeated lookups must yield the same or an equal TypeName");
        // and: repeated lookups did not mutate any observable locator state
        assertEquals(this.expectedPropertyType, this.locator.getPropertyType());
    }

    @Test
    void test_GetPropertyType_WorksWithNullContextProvider() {
        // given: a locator that was built without any context/provider argument
        final FrameworkTypeLocatorR4 locatorWithoutContext = assertDoesNotThrow(() -> new FrameworkTypeLocatorR4((IContextProvider) null));
        // when / then: the lookup neither throws nor deviates from the expected type name
        assertDoesNotThrow(() -> {
            final TypeName actual = locatorWithoutContext.getPropertyType();
            assertEquals(this.expectedPropertyType, actual);
        });
    }

    @Test
    void test_GetPropertyType_SameResultForSeparatelyConstructedInstances() {
        // given: two independent locator instances (different collaborators)
        final FrameworkTypeLocatorR4 firstLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        final FrameworkTypeLocatorR4 secondLocator = new FrameworkTypeLocatorR4(mock(IContextProvider.class));
        // when
        final TypeName firstResult = firstLocator.getPropertyType();
        final TypeName secondResult = secondLocator.getPropertyType();
        // then: the result depends solely on the class level constant, not on instance identity
        assertEquals(firstResult, secondResult);
        assertEquals(this.expectedPropertyType, firstResult);
        assertEquals(this.expectedPropertyType, secondResult);
    }

    @Test
    void test_GetPropertyType_UnaffectedBySiblingLookups() {
        // given / when: all sibling lookups are invoked first (they must not touch shared state)
        this.locator.getBackboneElementType();
        this.locator.getBaseType();
        this.locator.getCodingType();
        this.locator.getConfigurationType();
        this.locator.getExtensionType();
        this.locator.getGenericType();
        // then: the property lookup still resolves to the very same type name
        assertEquals(this.expectedPropertyType, this.locator.getPropertyType());
    }

    @Test
    void test_GetPropertyType_IsNotAliasedToOtherDatatypes() {
        // when
        final TypeName propertyType = this.locator.getPropertyType();
        // then: the property lookup is mapped to its own dedicated FHIR R4 model class
        assertNotEquals(this.locator.getBackboneElementType(), propertyType, "Property must not be aliased to BackboneElement");
        assertNotEquals(this.locator.getExtensionType(), propertyType, "Property must not be aliased to Extension");
        assertNotEquals(this.locator.getCodingType(), propertyType, "Property must not be aliased to Coding");
        assertNotEquals(this.locator.getConfigurationType(), propertyType, "Property must not be aliased to Configuration");
        assertNotEquals(this.locator.getBaseType(), propertyType, "Property must not be aliased to the generic base type");
    }

    @Test
    void test_GetPropertyType_IsNotConsideredAPrimitiveType() {
        // given: the type name produced by the focal method
        final TypeName propertyType = this.locator.getPropertyType();
        // when: the locator classifies its own produced type name
        final boolean primitiveClassification = this.locator.isDerivedFromPrimitiveType(propertyType);
        // then: org.hl7.fhir.r4.model.Property is a complex (BackboneElement derived) type
        assertFalse(primitiveClassification, "Property is a complex type and must not be reported as a primitive datatype");
    }

    @Test
    void test_GetPropertyType_ViaBaseClassReference() {
        // given: access through the abstraction instead of the concrete class
        final FrameworkTypeLocatorBase baseReference = this.locator;
        // when
        final TypeName viaAbstraction = baseReference.getPropertyType();
        final TypeName directCall = this.locator.getPropertyType();
        // then: the @Override binding is dispatched correctly
        assertEquals(directCall, viaAbstraction);
        assertEquals(this.expectedPropertyType, viaAbstraction);
    }

    @Test
    void test_GetPropertyType_InheritedUnchangedBySubclass() {
        // given: a subclass that overrides nothing (extension scenario)
        final FrameworkTypeLocatorR4 subclass = new FrameworkTypeLocatorR4(this.contextProvider) {
        };
        // when
        final TypeName inherited = subclass.getPropertyType();
        // then: the concrete implementation is inherited unchanged
        assertEquals(this.expectedPropertyType, inherited);
        assertEquals(this.locator.getPropertyType(), inherited);
    }

    @Test
    void test_GetPropertyType_CanBeUsedAsHashMapKey() {
        // given: a map keyed by generated types
        final Map<TypeName, String> generatedTypes = new HashMap<>();
        // when: storing under the focal method's result and looking up with an independently
        // obtained ClassName (equals()/hashCode() must agree across instances)
        generatedTypes.put(this.locator.getPropertyType(), "org.hl7.fhir.r4.model.Property");
        final String retrieved = generatedTypes.get(ClassName.get(Property.class));
        // then
        assertEquals("org.hl7.fhir.r4.model.Property", retrieved);
        assertEquals(ClassName.get(Property.class).hashCode(), this.locator.getPropertyType().hashCode());
    }

    @Test
    void test_GetPropertyType_DuplicatesSuppressedInHashSet() {
        // given: a set containing the focal method's result
        final Set<TypeName> types = new HashSet<>();
        types.add(this.locator.getPropertyType());
        // when: adding another, equal ClassName for the same FHIR R4 model class
        types.add(ClassName.get(Property.class));
        // then: duplicate suppression holds -> normal value object, not unique-per-call instance
        assertEquals(1, types.size());
        assertTrue(types.contains(ClassName.get(Property.class)));
    }

    @Test
    void test_GetPropertyType_IsThreadSafe() throws Exception {
        // given: a single shared locator instance used concurrently (parallel code generation)
        final int threadCount = 8;
        final int iterationsPerThread = 500;
        final FrameworkTypeLocatorR4 sharedLocator = this.locator;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<TypeName>>> futures = new ArrayList<>();
        try {
            // when: many threads invoke the method simultaneously
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    final List<TypeName> results = new ArrayList<>(iterationsPerThread);
                    for (int i = 0; i < iterationsPerThread; i++) {
                        results.add(sharedLocator.getPropertyType());
                    }
                    return results;
                }));
            }
            startSignal.countDown();
            // then: every single result equals the expected type name and no exception occurred
            for (final Future<List<TypeName>> future : futures) {
                for (final TypeName result : future.get(30, TimeUnit.SECONDS)) {
                    assertEquals(this.expectedPropertyType, result);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void test_GetPropertyType_RefersToLoadablePublicClass() throws ClassNotFoundException {
        // given: the canonical name rendered by the focal method
        final TypeName actual = this.locator.getPropertyType();
        // note: canonicalName() is only available on ClassName, therefore down-cast first
        assertInstanceOf(ClassName.class, actual);
        final ClassName actualClassName = (ClassName) actual;
        final String canonicalName = actualClassName.canonicalName();
        // when: the referenced class is loaded reflectively
        final Class<?> resolved = Class.forName(canonicalName);
        // then: it is the public, non primitive FHIR R4 Property model class
        assertEquals(Property.class, resolved);
        assertTrue(Modifier.isPublic(resolved.getModifiers()), "the emitted type must reference a public class so JavaPoet can use it");
        assertFalse(resolved.isPrimitive());
        assertTrue(Property.class.isAssignableFrom(resolved));
    }

    @Test
    void test_GetPropertyType_StructuralShapeIsPlainClassReference() {
        // given
        final TypeName actual = this.locator.getPropertyType();
        // then: a plain, unparameterized class reference suitable for declaring a variable
        assertFalse(actual.isPrimitive());
        assertFalse(actual instanceof ParameterizedTypeName, "the property type must not be parameterized");
        assertFalse(actual instanceof ArrayTypeName, "the property type must not be an array type");
        assertFalse(actual instanceof WildcardTypeName, "the property type must not be a wildcard type");
        // and: no type annotations are attached
        assertTrue(actual.annotations().isEmpty(), "the property type must carry no type annotations");
    }
}

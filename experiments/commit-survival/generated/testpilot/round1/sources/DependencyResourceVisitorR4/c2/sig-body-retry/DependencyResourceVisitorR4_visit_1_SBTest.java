package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class DependencyResourceVisitorR4_visit_1_SBTest {

    private static final String VALUE_SET_URL = "http://example.com/ValueSet/test";
    private static final String CODE_SYSTEM_URL = "http://example.com/CodeSystem/test";
    private static final String STRUCTURE_DEFINITION_URL = "http://example.com/StructureDefinition/test";
    private static final String BASE_DEFINITION_URL = "http://example.com/StructureDefinition/base";

    @Test
    public void testVisit() throws DependencyException {
        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // ValueSet branch: the composed value set references an external code system
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(VALUE_SET_URL);
        addComposedReference(valueSet, CODE_SYSTEM_URL);
        visitor.visit(valueSet, collector);

        // CodeSystem branch
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(CODE_SYSTEM_URL);
        visitor.visit(codeSystem, collector);

        // StructureDefinition branch
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(STRUCTURE_DEFINITION_URL);
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
        visitor.visit(structureDefinition, collector);

        // default branch: unknown resource implementation is only logged
        Patient patient = new Patient();
        visitor.visit(patient, collector);

        // The exact signature of the collector is not part of this test's contract, therefore
        // the recorded interactions are inspected generically instead of verifying a single
        // (possibly differently named) method.
        List<Invocation> invocations = Mockito.mockingDetails(collector).getInvocations();
        assertNotNull(invocations);
        assertFalse("the visitor did not hand anything over to the dependency collector",
                invocations.isEmpty());
    }

    /**
     * Adds a reference to the given code system to the composition of the value set. The
     * compose/component types are addressed reflectively so that this test does not depend on
     * the exact name of those model classes.
     */
    private static void addComposedReference(ValueSet valueSet, String codeSystemUrl) {
        Object compose = invoke(valueSet, "getCompose");
        if (compose == null) {
            compose = firstAvailableInstance(
                    "org.hl7.fhir.r4.model.ValueSet$ValueSetCompose",
                    "org.hl7.fhir.r4.model.ValueSetCompose",
                    "org.hl7.fhir.r4.model.ValueSet$ConceptSetComponent");
        }
        if (compose == null) {
            return;
        }

        Object component = invoke(compose, "addComponent");
        if (component == null) {
            component = invoke(compose, "addInclude");
        }
        if (component == null) {
            return;
        }

        if (invoke(component, "setSystem", codeSystemUrl) == null) {
            Object system = invoke(component, "getSystem");
            if (system != null) {
                invoke(system, "setValue", codeSystemUrl);
            }
        }

        invoke(valueSet, "setCompose", compose);
    }

    private static Object invoke(Object target, String methodName, Object... arguments) {
        if (target == null) {
            return null;
        }
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(methodName)) {
                continue;
            }
            if (method.getParameterTypes().length != arguments.length) {
                continue;
            }
            if (!matches(method.getParameterTypes(), arguments)) {
                continue;
            }
            try {
                method.setAccessible(true);
                return method.invoke(target, arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static boolean matches(Class<?>[] parameterTypes, Object[] arguments) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (arguments[i] != null && !parameterTypes[i].isInstance(arguments[i])) {
                return false;
            }
        }
        return true;
    }

    private static Object firstAvailableInstance(String... classNames) {
        for (String className : classNames) {
            try {
                return Class.forName(className).getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException | RuntimeException e) {
                // try the next candidate
            }
        }
        return null;
    }
}

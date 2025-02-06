package the.name.space.fhlintstone.maven.plugin;

import java.net.URI;

import org.apache.maven.plugins.annotations.Parameter;

/**
 * The configuration used to generate an {@link Class} for a
 * FHIR <a href="https://hl7.org/fhir/structuredefinition.html">StructureDefinition</a>.
 */
public class StructureDefinitionClass {

	@Parameter(name = "structureDefinition", required = true)
	private URI structureDefinition = null;

	@Parameter(name = "targetNamespace")
	private String targetNamespace = null;

	@Parameter(name = "enumName", required = true)
	private String className = null;

	@Parameter(name = "instantiation")
	private String instantiation;

	/**
	 * @return the URI of the StructureDefinition
	 */
	public URI getStructureDefinition() {
		return this.structureDefinition;
	}

	/**
	 * @param structureDefinition the URI of the StructureDefinition to set
	 */
	public void setStructureDefinition(URI structureDefinition) {
		this.structureDefinition = structureDefinition;
	}

	/**
	 * @return the target namespace
	 */
	public String getTargetNamespace() {
		return this.targetNamespace;
	}

	/**
	 * @param targetNamespace the target namespace to set
	 */
	public void setTargetNamespace(String targetNamespace) {
		this.targetNamespace = targetNamespace;
	}

	/**
	 * @return the class name
	 */
	public String getClassName() {
		return this.className;
	}

	/**
	 * @param className the class name to set
	 */
	public void setClassName(String className) {
		this.className = className;
	}

	/**
	 * @return the instantiation mode
	 */
	public String getInstantiation() {
		return this.instantiation;
	}

	/**
	 * @param instantiation the instantiation mode to set
	 */
	public void setInstantiation(String instantiation) {
		this.instantiation = instantiation;
	}

}

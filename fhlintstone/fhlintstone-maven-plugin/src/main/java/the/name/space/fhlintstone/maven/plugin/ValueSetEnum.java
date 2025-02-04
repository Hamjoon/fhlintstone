package the.name.space.fhlintstone.maven.plugin;

import java.net.URI;

import org.apache.maven.plugins.annotations.Parameter;

/**
 * The configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public class ValueSetEnum {

	@Parameter(name = "valueSet", required = true)
	private URI valueSet = null;

	@Parameter(name = "targetNamespace")
	private String targetNamespace = null;

	@Parameter(name = "enumName", required = true)
	private String enumName = null;

	/**
	 * @return the URI of the ValueSet
	 */
	public URI getValueSet() {
		return this.valueSet;
	}

	/**
	 * @param valueSet the URI of the ValueSet to set
	 */
	public void setValueSet(URI valueSet) {
		this.valueSet = valueSet;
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
	 * @return the enum name
	 */
	public String getEnumName() {
		return this.enumName;
	}

	/**
	 * @param enumName the enum name to set
	 */
	public void setEnumName(String enumName) {
		this.enumName = enumName;
	}

}

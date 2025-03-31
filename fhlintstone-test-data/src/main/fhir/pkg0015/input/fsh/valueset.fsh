ValueSet: FhlintstoneFilteredVS
Id: fhlintstone-filtered-vs
Title: "A ValueSet containing a CodeSystem with filters"
* ^url = "http://fhlintstone.org/test/pkg0015/filtered-value-set"
// Filtered codes from the Codesystem. Filter output only "Grandchild"
* include codes from system http://fhlintstone.org/test/pkg0015/cs/hierarchy where concept is-a #Parent and exampleProperty exists true

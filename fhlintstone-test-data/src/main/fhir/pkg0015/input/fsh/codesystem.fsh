CodeSystem: FhlintstoneTestHierarchyCS
Id: fhlintstone-test-hierarchy-cs
Title: "A CodeSystem with a simple hierarchy"
* ^url = "http://fhlintstone.org/test/pkg0015/cs/hierarchy"
* ^caseSensitive = false
* ^content = #complete
* ^property[0].code = #exampleProperty
* ^property[=].description = "An example property for demonstration"
* ^property[=].type = #string
* #Parent "Parent"
* #Parent #Child1 "Child 1"
* #Parent #Child2 "Child 2"
* #Parent #Child2 #Grandchild "Grandchild"
* #Parent #Child2 #Grandchild ^property[0].code = #exampleProperty
* #Parent #Child2 #Grandchild ^property[0].valueString = "myExampleValue"

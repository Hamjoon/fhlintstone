ValueSet: FhlintstoneReferencedValueSetsVS
Id: fhlintstone-referenced-value-sets-vs
Title: "A ValueSet containing two other referenced ValueSets"
* ^url = "http://fhlintstone.de/test/pkg0024/referenced-value-sets"
// Intersection of codes from two referenced ValueSets
* include codes from valueset FhlintstoneIntersectionVS1 and FhlintstoneIntersectionVS2
//Intersection of codes from FhlintstoneIntersectionVS3 and a CodeSystem concept
* FhlintstoneTestLettersCS#D from valueset FhlintstoneIntersectionVS3

ValueSet: FhlintstoneIntersectionVS1
Id: fhlintstone-intersection-vs1
Title: "A Referenced ValueSet used for intersection with FhlintstoneIntersectionVS2"
* ^url = "http://fhlintstone.de/test/pkg0024/letters1"
* FhlintstoneTestLettersCS#A
* FhlintstoneTestLettersCS#B
* FhlintstoneTestLettersCS#C "My custom display"

ValueSet: FhlintstoneIntersectionVS2
Id: fhlintstone-intersection-vs2
Title: "A Referenced ValueSet used for intersection with FhlintstoneIntersectionVS1"
* ^url = "http://fhlintstone.de/test/pkg0024/letters2"
* FhlintstoneTestLettersCS#C "My custom display"
* FhlintstoneTestLettersCS#D
* FhlintstoneTestLettersCS#E

ValueSet: FhlintstoneIntersectionVS3
Id: fhlintstone-intersection-vs3
Title: "A Referenced ValueSet used for intersection with a CodeSystem concept"
* ^url = "http://fhlintstone.de/test/pkg0024/letters3"
* FhlintstoneTestLettersCS#D
* FhlintstoneTestLettersCS#E
* FhlintstoneTestLettersCS#F

ValueSet: FhlintstoneHierarchicalVS
Id: fhlintstone-hierarchical-vs
Title: "A ValueSet containing a hierarchical CodeSystem"
* ^url = "http://fhlintstone.de/test/pkg0024/hierarchical-value-set"
* include codes from system http://fhlintstone.de/test/pkg0024/cs/hierarchy

ValueSet: FhlintstoneFilteredVS
Id: fhlintstone-filtered-vs
Title: "A ValueSet containing a CodeSystem with filters"
* ^url = "http://fhlintstone.de/test/pkg0024/filtered-value-set"
// Filtered codes from the Codesystem. Filter output only "Grandchild"
* include codes from system http://fhlintstone.de/test/pkg0024/cs/hierarchy where concept is-a #Parent and exampleProperty exists true

ValueSet: FhlintstoneTestLettersVS
Id: fhlintstone-test-letters-vs
Title: "Letters according to NATO phonetic alphabet."
* ^url = "http://fhlintstone.de/test/pkg0024/letters"
* include codes from system FhlintstoneTestLettersCS

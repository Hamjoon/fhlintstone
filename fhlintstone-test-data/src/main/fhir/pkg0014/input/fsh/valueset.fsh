ValueSet: FhlintstoneReferencedValueSetsVS
Id: fhlintstone-referenced-value-sets-vs
Title: "A ValueSet containing two other referenced ValueSets"
* ^url = "http://fhlintstone.de/test/pkg0014/referenced-value-sets"
// Intersection of codes from two referenced ValueSets
* include codes from valueset FhlintstoneIntersectionVS1 and FhlintstoneIntersectionVS2
//Intersection of codes from FhlintstoneIntersectionVS3 and a CodeSystem concept
* FhlintstoneTestLettersCS#D from valueset FhlintstoneIntersectionVS3

ValueSet: FhlintstoneIntersectionVS1
Id: fhlintstone-intersection-vs1
Title: "A Referenced ValueSet used for intersection with FhlintstoneIntersectionVS2"
* ^url = "http://fhlintstone.de/test/pkg0014/letters1"
* FhlintstoneTestLettersCS#A
* FhlintstoneTestLettersCS#B
* FhlintstoneTestLettersCS#C "My custom display"

ValueSet: FhlintstoneIntersectionVS2
Id: fhlintstone-intersection-vs2
Title: "A Referenced ValueSet used for intersection with FhlintstoneIntersectionVS1"
* ^url = "http://fhlintstone.de/test/pkg0014/letters2"
* FhlintstoneTestLettersCS#C "My custom display"
* FhlintstoneTestLettersCS#D
* FhlintstoneTestLettersCS#E

ValueSet: FhlintstoneIntersectionVS3
Id: fhlintstone-intersection-vs3
Title: "A Referenced ValueSet used for intersection with a CodeSystem concept"
* ^url = "http://fhlintstone.de/test/pkg0014/letters3"
* FhlintstoneTestLettersCS#D
* FhlintstoneTestLettersCS#E
* FhlintstoneTestLettersCS#F

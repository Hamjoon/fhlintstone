CodeSystem: FhlintstoneTestLettersCS
Id: fhlintstone-test-letters-cs
Title: "Letters according to NATO phonetic alphabet."
* ^url = "http://fhlintstone.org/test/pkg0024/cs/letters"
* ^caseSensitive = false
* ^content = #complete
* #A "Alfa"
* #B "Bravo"
* #C "Charlie"
* #D "Delta"
* #E "Echo"
* #F "Foxtrot"
* #G "Golf"
* #H "Hotel"
* #I "India"
* #J "Juliett"
* #K "Kilo"
* #L "Lima"
* #M "Mike"
* #N "November"
* #O "Oscar"
* #P "Papa"
* #Q "Quebec"
* #R "Romeo"
* #S "Sierra"
* #T "Tango"
* #U "Uniform"
* #V "Victor"
* #W "Whiskey"
* #X "Xray"
* #Y "Yankee"
* #Z "Zulu"

CodeSystem: FhlintstoneTestHierarchyCS
Id: fhlintstone-test-hierarchy-cs
Title: "A CodeSystem with a simple hierarchy"
* ^url = "http://fhlintstone.org/test/pkg0024/cs/hierarchy"
* ^caseSensitive = false
* ^content = #complete
* ^property[0].code = #exampleProperty
* ^property[=].description = "An example property for demonstration"
* ^property[=].type = #string
* #Parent "The Parent"
* #Parent #Child1 "Child 1"
* #Parent #Child2 "Child 2"
* #Parent #Child2 #Grandchild "Grandchild of Child 2"
* #Parent #Child2 #Grandchild ^property[0].code = #exampleProperty
* #Parent #Child2 #Grandchild ^property[0].valueString = "myExampleValue"

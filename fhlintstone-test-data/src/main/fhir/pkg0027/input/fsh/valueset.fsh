ValueSet: FhlintstoneTestLettersVSV1rc
Id: fhlintstone-test-letters-vs-v1-rc
Title: "First Letters according to NATO phonetic alphabet."
* ^url = "http://fhlintstone.de/test/pkg0027/letters"
* ^version = "1.0.0-rc1"
* include codes from system FhlintstoneTestLettersCSV1

ValueSet: FhlintstoneTestLettersVSV1
Id: fhlintstone-test-letters-vs-v1
Title: "Some Letters according to NATO phonetic alphabet."
* ^url = "http://fhlintstone.de/test/pkg0027/letters"
* ^version = "1.0.0"
* include codes from system FhlintstoneTestLettersCSV2

ValueSet: FhlintstoneTestLettersVSV1Pinned
Id: fhlintstone-test-letters-vs-v1-pinned
Title: "Some Letters according to NATO phonetic alphabet."
Description: "References the versioned Letters CodeSystem but pins an include.version that differs from the CodeSystem.version resolved from the package registry, in order to verify that compose.include.version takes precedence over CodeSystem.version."
* ^url = "http://fhlintstone.de/test/pkg0027/letters-pinned"
* ^version = "1.0.0"
* include codes from system http://fhlintstone.de/test/pkg0027/cs/letters|1.0.0

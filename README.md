# Fhlintstone

## Introduction

Fhlintstone is a Java code generator to support [FHIR developers](https://hl7.org/fhir/) using the popular [HAPI FHIR](https://github.com/hapifhir) framework. 
Based on a [FHIR package](https://hl7.org/fhir/packages.html) containing a specification, it can be used to 

* generate Java enums for [ValueSets](https://www.hl7.org/fhir/valueset.html)
* generate Java classes to implement [custom resource and extension classes]( https://hapifhir.io/hapi-fhir/docs/model/custom_structures.html) and
* facilitate [handling profiles and extensions](https://hapifhir.io/hapi-fhir/docs/model/profiles_and_extensions.html) by providing builders tailored to the specific FHIR adaptations described by the package contents.

The main objectives of Fhlintstone are

* to support developers by automating repetitive tasks as much as possible,
* to produce high-quality (i.e. easily human-readable) code to support debugging,
* to support FHIR profiles and packages out-of-the-box (i.e. without local adaptation) as much as possible and
* to integrate itself into both manual and automated development workflows easily. 

## Usage 

Fhlintstone can be used as a command line application or integrated into the build process as a plugin to Apache Maven. Both scenarios use a common configuration schema to specify which packages to read and how and where to generate the Java code.

### Apache Maven

Currently, Fhlintstone is not published to a Maven artifact repository, so you have to compile and install it to your local repository before using it. 

An example on how to use Fhlintstone in a Maven environment is available in the [fhlintstone-demo](fhlintstone-demo/) project.

### Command Line Interface

(tbd)

## Further Documentation

* [Architecture](doc/architecture/fhlintstone-architecture.adoc)
* License: [Apache 2.0](LICENSES/Apache-2.0.txt)

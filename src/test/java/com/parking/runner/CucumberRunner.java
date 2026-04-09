package com.parking.runner;

/**
Filename: CucumberRunner.java
 Author: Stephen Ajuebor & Abban Kelvin Kwabena
  Date: Apr 4, 2026 6:51:19 AM
Description: JUnit Platform Suite that discovers and executes all Cucumber feature files
*            located under src/test/resources/features.
*
*/

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME,   value = "com.parking.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, json:target/cucumber-report.json")
public class CucumberRunner {
   
}

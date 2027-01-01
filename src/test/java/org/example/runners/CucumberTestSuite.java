package org.example.runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

// Glue, tags and parallelism are in src/test/resources/junit-platform.properties,
// where -Dcucumber.filter.tags="..." can override them.
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class CucumberTestSuite {}

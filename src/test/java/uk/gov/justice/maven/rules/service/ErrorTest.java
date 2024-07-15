package uk.gov.justice.maven.rules.service;

import net.diibadaaba.zipdiff.Differences;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;

public class ErrorTest {

    @Test
    public void tostringWithDifferences() throws Exception {
        final Error error = new Error(new Dependency(), "bla", new Differences());

        assertThat(error.toString(), containsString("'Total differences: 0"));
    }

    @Test
    public void tostringWithNoDifferences() throws Exception {
        final Error error = new Error(new Dependency(), "bla");
        assertThat(error.toString(), not(containsString("differences")));
    }
}
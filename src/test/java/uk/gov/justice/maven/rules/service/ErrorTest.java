package uk.gov.justice.maven.rules.service;

import net.diibadaaba.zipdiff.Differences;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public class ErrorTest {

    private static final String RELEASED_VERSION = "25.104.52";
    private static final String RELEASED_JAR = "usersgroups-query-api-25.104.52-raml.jar";
    private static final String CHANGED_SCHEMA = "raml/json/schema/group-details-schema.json";

    @Test
    public void tostringWithDifferences() throws Exception {
        final Error error = new Error(new Dependency(), RELEASED_VERSION, new Differences());

        assertThat(error.toString(), containsString("'Total differences: 0"));
    }

    @Test
    public void tostringWithNoDifferences() throws Exception {
        final Error error = new Error(new Dependency(), RELEASED_VERSION);
        assertThat(error.toString(), not(containsString("differences")));
    }

    @Test
    public void shouldListEveryFileAddedRemovedAndChangedWithTheSizesOfChangedFiles() {

        final Differences differences = new Differences();
        differences.setFilename2(RELEASED_JAR);
        differences.fileAdded("raml/json/schema/new-schema.json", new ZipArchiveEntry("raml/json/schema/new-schema.json"));
        differences.fileRemoved("raml/json/schema/old-schema.json", new ZipArchiveEntry("raml/json/schema/old-schema.json"));
        differences.fileChanged(CHANGED_SCHEMA, zipArchiveEntryWithSize(938), zipArchiveEntryWithSize(945));

        final Error error = new Error(new Dependency(), RELEASED_VERSION, differences);

        assertThat(error.toString(differences), is(
                "1 files were added to " + RELEASED_JAR + "\n" +
                "\t[added] raml/json/schema/new-schema.json\n" +
                "1 files were removed from " + RELEASED_JAR + "\n" +
                "\t[removed] raml/json/schema/old-schema.json\n" +
                "1 files changed\n" +
                "\t[changed] " + CHANGED_SCHEMA + "  ( size 938 : 945 )\n" +
                "Total differences: 3"));
    }

    private ZipArchiveEntry zipArchiveEntryWithSize(final long size) {
        final ZipArchiveEntry zipArchiveEntry = new ZipArchiveEntry(CHANGED_SCHEMA);
        zipArchiveEntry.setSize(size);
        return zipArchiveEntry;
    }
}

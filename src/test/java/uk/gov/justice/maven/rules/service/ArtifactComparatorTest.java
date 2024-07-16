package uk.gov.justice.maven.rules.service;

import net.diibadaaba.zipdiff.Differences;
import org.apache.maven.plugin.logging.Log;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsNull.notNullValue;
import static org.hamcrest.core.IsNull.nullValue;

@ExtendWith(MockitoExtension.class)
public class ArtifactComparatorTest {

    private static final String FILTER = "^((?!file4).)*$";

    @Mock
    private Log log;

    private ArtifactComparator artifactComparator;
    private File file1;
    private File file2;

    @BeforeEach
    public void setup() {
        ClassLoader classLoader = getClass().getClassLoader();
        file1 = new File(classLoader.getResource("jars/version1.jar").getFile());
        file2 = new File(classLoader.getResource("jars/version2.jar").getFile());
        artifactComparator = new ArtifactComparator(FILTER, log);
    }

    @Test
    public void findDifferences() throws Exception {
        Optional<Differences> differencesOptional = artifactComparator.findDifferences(file1, file2);

        Differences differences = differencesOptional.get();

        assertThat(differences.getAdded().size(), is(0));
        assertThat(differences.getRemoved().size(), is(1));
        assertThat(differences.getChanged().size(), is(1));

        assertThat(differences.getAdded().get("file3"), nullValue());
        assertThat(differences.getRemoved().get("file2"), notNullValue());
        assertThat(differences.getChanged().get("file1"), notNullValue());

        assertThat(differences.toString().contains("[added] file3"), is(false));
        assertThat(differences.toString().contains("[removed] file2"), is(true));
        assertThat(differences.toString().contains("[changed] file1"), is(true));
    }


}
package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VersionValidatorTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "latest version greater than dependency version, 1.0.1, 1.0.0, true",
            "latest version same as dependency version, 1.0.0, 1.0.0, false",
            "latest version less than dependency version (not possible practically), 1.0.0, 1.0.1, false"
    })
    void validate(String scenario, String latestReleasedVersion, String dependencyVersion, boolean expectedResult) {
        final Artifact latestReleasedArtifact = mock(Artifact.class);
        when(latestReleasedArtifact.getVersion()).thenReturn(latestReleasedVersion);
        final Dependency dependency = mock(Dependency.class);
        when(dependency.getVersion()).thenReturn(dependencyVersion);

        VersionValidator versionValidator = new VersionValidator();
        final boolean isLatestReleasedVersion = versionValidator.isLastReleaseVersionGreaterThanVersionOf(dependency)
                .apply(latestReleasedArtifact);

        assertThat(isLatestReleasedVersion, is(expectedResult));
    }
}
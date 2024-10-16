package uk.gov.justice.maven.rules.service;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VersionValidatorTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "latest version greater than dependency version, 1.0.1, 1.0.0, true",
            "latest version same as dependency version, 1.0.0, 1.0.0, false",
            "latest version less than dependency version (not possible practically), 1.0.0, 1.0.1, false"
    })
    void validateWithLatestReleaseVersion(String scenario, String latestReleasedVersion, String dependencyVersion, boolean expectedResult) {
        final Artifact latestReleasedArtifact = mock(Artifact.class);
        when(latestReleasedArtifact.getVersion()).thenReturn(latestReleasedVersion);
        final Dependency dependency = mock(Dependency.class);
        when(dependency.getVersion()).thenReturn(dependencyVersion);

        VersionValidator versionValidator = new VersionValidator();
        final boolean releaseVersionsIsGreater = versionValidator.isLastReleaseVersionGreaterThanVersionOf(dependency)
                .apply(latestReleasedArtifact);

        assertThat(releaseVersionsIsGreater, is(expectedResult));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "latest patch greater than current, 1.0.10, 1.0.4, false",
            "latest versions same as current, 1.0.5, 1.0.5, false",
            "latest minor greater than current, 2.2.0, 2.1.10, true",
            "latest major greater than current-1, 3.1.0, 2.1.0, true",
            "latest major greater than current-2, 3.1.0, 2.11.10, true",
            "latest major greater than current-3, 1.0.0, 0.9.0, true"
    })
    void validateWithLatestMajorMinorReleaseVersion(String scenario, String latestReleasedVersion, String dependencyVersion, boolean expectedResult) {
        final Artifact latestReleasedArtifact = mock(Artifact.class);
        when(latestReleasedArtifact.getVersion()).thenReturn(latestReleasedVersion);
        final Dependency dependency = mock(Dependency.class);
        when(dependency.getVersion()).thenReturn(dependencyVersion);

        VersionValidator versionValidator = new VersionValidator();
        final boolean releaseVersionsIsGreater = versionValidator.isLastReleaseMajorMinorVersionGreaterThanMajorMinorVersionOf(dependency)
                .apply(latestReleasedArtifact);

        assertThat(releaseVersionsIsGreater, is(expectedResult));
    }
}